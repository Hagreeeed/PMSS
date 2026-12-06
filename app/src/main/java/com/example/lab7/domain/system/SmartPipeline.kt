package com.example.lab7.domain.system

import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.LogTags
import com.example.lab7.core.logging.SilentLogger
import com.example.lab7.domain.device.Actuator
import com.example.lab7.domain.device.HubLink
import com.example.lab7.domain.device.LightClassifier
import com.example.lab7.domain.device.NetworkMonitor
import com.example.lab7.domain.device.SensorSource
import com.example.lab7.domain.engine.DecisionEngine
import com.example.lab7.domain.engine.LightWindow
import com.example.lab7.domain.engine.MedianFilter
import com.example.lab7.domain.engine.RuleEngine
import com.example.lab7.domain.engine.Spike
import com.example.lab7.domain.engine.SpikeMonitor
import com.example.lab7.domain.error.ConnectionException
import com.example.lab7.domain.error.ServerUnavailableException
import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.model.CloudStatus
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.LightClass
import com.example.lab7.domain.model.Prediction
import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.SensorSnapshot
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.model.SyncPhase
import com.example.lab7.domain.model.SystemError
import com.example.lab7.domain.model.SystemState
import com.example.lab7.domain.repository.ReadingRepository
import com.example.lab7.domain.repository.RemoteCommandRepository
import com.example.lab7.domain.repository.RuleRepository
import com.example.lab7.domain.repository.SettingsRepository
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Наскрізний сценарій ЛР7:
 * датчик → медіанний фільтр → TFLite → рішення → Room → хмара, а для критичного стану
 * ще й актуатор і команда на BLE-хаб. Пороги беруться з налаштувань користувача.
 * Усі зміни стану виконуються в [scope] (головний потік), inference — у [computeDispatcher].
 */
class SmartPipeline(
    private val sensors: SensorSource,
    private val classifierFactory: () -> LightClassifier,
    private val readings: ReadingRepository,
    private val rules: RuleRepository,
    private val settingsRepository: SettingsRepository,
    private val network: NetworkMonitor,
    private val actuator: Actuator,
    private val hub: HubLink,
    private val remote: RemoteCommandRepository,
    private val scope: CoroutineScope,
    private val computeDispatcher: CoroutineDispatcher,
    private val clock: () -> Long = System::currentTimeMillis,
    private val logger: AppLogger = SilentLogger,
    private val config: PipelineConfig = PipelineConfig(),
) : SmartSystem {
    private val mutableState = MutableStateFlow(SystemState(recordIntervalMs = config.recordMs))
    override val state: StateFlow<SystemState> = mutableState.asStateFlow()

    private val mutableErrors = MutableSharedFlow<SystemError>(
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val errors: Flow<SystemError> = mutableErrors.asSharedFlow()

    private val filter = MedianFilter()
    private val decisionEngine = DecisionEngine()
    private val ruleEngine = RuleEngine()
    private val spikes = SpikeMonitor()
    private val syncMutex = Mutex()
    private var latest = SensorSnapshot()
    private var ruleList = emptyList<SmartRule>()
    private var settings = AlertSettings()
    private var shadowUntil = 0L
    private var shadowVotes = 0
    private var running: Job? = null
    private var remoteJob: Job? = null
    private var remoteFailing = false

    override fun start() {
        if (running?.isActive == true) return
        mutableState.update { it.copy(running = true) }
        log("Моніторинг запущено")
        running = scope.launch {
            launch { sensors.readings().collect { snapshot -> latest = snapshot; mutableState.update { it.copy(sensors = snapshot) } } }
            launch { rules.rules.collect { ruleList = it } }
            launch { settingsRepository.settings.collect(::applySettings) }
            launch { readings.pendingCount.collect { n -> updateCloud { it.copy(pending = n) } } }
            launch { network.online.collect(::onNetworkChanged) }
            launch { processLoop() }
            launch { recordLoop() }
            launch { syncLoop() }
        }
        restartRemote()
    }

    override fun stop() {
        running?.cancel()
        remoteJob?.cancel()
        running = null
        remoteJob = null
        filter.reset()
        spikes.reset()
        decisionEngine.reset()
        ruleEngine.reset()
        shadowUntil = 0
        shadowVotes = 0
        latest = SensorSnapshot()
        actuator.release()
        mutableState.update {
            it.copy(
                running = false, lampOn = false, lampReason = "Застосунок у фоні: усе вимкнено",
                prediction = null, windowFill = 0, filteredLux = null, critical = false, activeRules = emptyList(),
            )
        }
        log("Моніторинг зупинено, актуатори вимкнено")
    }

    override fun setMode(mode: ControlMode) {
        if (state.value.mode == mode) return
        mutableState.update { it.copy(mode = mode, remoteStatus = "—") }
        decisionEngine.reset()
        setLamp(false, "Режим ${mode.label}")
        log("Режим ${mode.label}")
        restartRemote()
    }

    override fun manualLamp(on: Boolean) {
        if (state.value.mode == ControlMode.MANUAL) setLamp(on, "Ручне керування")
    }

    override fun testVibration() {
        actuator.vibrate()
        log("Тест вібрації")
    }

    override fun syncNow() {
        scope.launch { sync() }
    }

    private fun applySettings(new: AlertSettings) {
        try {
            decisionEngine.configure(new.lampOnBelowLux, new.lampOffAtLux, new.confirmMs)
        } catch (error: IllegalArgumentException) {
            // Репозиторій перевіряє значення, тож сюди потрапляє лише пошкоджене сховище.
            logger.e(LogTags.SYSTEM, "Відхилено некоректні налаштування", error)
            return
        }
        val changed = new != settings
        settings = new
        if (!new.aiEnabled) {
            shadowVotes = 0
            shadowUntil = 0
        }
        mutableState.update { it.copy(settings = new) }
        if (changed) log("Нові пороги: ON < ${new.lampOnBelowLux.toInt()} лк, OFF ≥ ${new.lampOffAtLux.toInt()} лк")
    }

    private suspend fun processLoop() {
        val classifier = try {
            withContext(computeDispatcher) { classifierFactory() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            logger.e(LogTags.SYSTEM, "Не вдалося завантажити модель", error)
            mutableState.update { it.copy(modelError = true) }
            mutableErrors.tryEmit(SystemError(SystemError.Source.MODEL, error))
            null
        }
        val window = LightWindow(classifier?.windowSize ?: 20)
        mutableState.update { it.copy(windowSize = window.size) }
        var ticks = 0
        try {
            while (currentCoroutineContext().isActive) {
                delay(config.tickMs)
                val raw = latest.lux
                val filtered = raw?.let(filter::add)
                if (filtered == null) {
                    filter.reset()
                    window.clear()
                } else {
                    window.add(filtered)
                    spikes.update(raw, filtered)?.let(::onSpike)
                }
                ticks++
                var prediction = state.value.prediction.takeIf { filtered != null }
                if (classifier != null && window.full && ticks % config.predictEveryTicks == 0) {
                    val input = window.snapshot()
                    prediction = withContext(computeDispatcher) { classifier.classify(input) }
                    // Затемнення підтверджується, лише якщо світло досі значно нижче за максимум у вікні.
                    val stillDark = filtered != null && filtered < window.maxLux() * config.shadowDropRatio
                    val shadow = settings.aiEnabled && prediction.accepted(settings.aiMinConfidence) == LightClass.SHADOW
                    shadowVotes = if (shadow && stillDark) shadowVotes + 1 else 0
                }
                if (filtered == null) shadowVotes = 0
                step(filtered, prediction, window.count)
            }
        } finally {
            classifier?.let { withContext(NonCancellable + computeDispatcher) { it.close() } }
        }
    }

    private fun onSpike(spike: Spike) {
        mutableState.update { it.copy(filteredSpikes = it.filteredSpikes + 1) }
        log("Фільтр поглинув викид до ${spike.peakLux.toInt()} лк (~${spike.ticks * config.tickMs} мс)")
    }

    private fun step(filtered: Float?, prediction: Prediction?, windowFill: Int) {
        val now = clock()
        val accepted = prediction?.accepted(settings.aiMinConfidence)
        if (shadowVotes >= config.shadowVotes) {
            if (now >= shadowUntil) log("AI: різке затемнення підтверджено (${(prediction!!.confidence * 100).toInt()} %)")
            shadowUntil = now + settings.shadowHoldMs
        }
        val decision = decisionEngine.evaluate(filtered, now)
        val ruleResult = ruleEngine.evaluate(ruleList, filtered, latest)
        ruleResult.fired.forEach { runRule(it, filtered) }
        val ruleLamp = ruleResult.active.firstOrNull { it.action == RuleAction.LAMP_ON }
        val shadow = now < shadowUntil
        val critical = filtered != null && (decision.lowLight || shadow)
        val interval = if (accepted == LightClass.CHANGING || accepted == LightClass.SHADOW) config.fastRecordMs else config.recordMs
        mutableState.update {
            it.copy(
                filteredLux = filtered, prediction = prediction, windowFill = windowFill, critical = critical,
                activeRules = ruleResult.active, recordIntervalMs = interval,
            )
        }
        if (state.value.mode == ControlMode.AUTO) {
            val reason = when {
                shadow -> "AI: різке затемнення"
                decision.lowLight -> decision.reason
                ruleLamp != null -> "Правило: ${ruleLamp.title}"
                else -> decision.reason
            }
            setLamp(critical || ruleLamp != null, reason)
        }
    }

    private fun runRule(rule: SmartRule, lux: Float?) {
        log("Правило: ${rule.title}")
        when (rule.action) {
            RuleAction.VIBRATE -> actuator.vibrate()
            RuleAction.BLE_ALERT -> sendToHub("ALERT")
            RuleAction.LAMP_ON -> Unit // лампа тримається, поки умова правила виконується
        }
        recordEvent("Правило: ${rule.title}", lux)
    }

    private fun setLamp(on: Boolean, reason: String) {
        val current = state.value
        if (current.lampOn == on) {
            if (current.lampReason != reason) mutableState.update { it.copy(lampReason = reason) }
            return
        }
        mutableState.update { it.copy(lampOn = on, lampReason = reason) }
        actuator.lamp(on)
        if (on && settings.vibrateOnAlert) actuator.vibrate()
        sendToHub(if (on) "LAMP:ON" else "LAMP:OFF")
        log("Лампа ${if (on) "ON" else "OFF"}: $reason")
        if (on) recordEvent("Лампа ON: $reason", state.value.filteredLux)
    }

    private fun sendToHub(command: String) {
        if (hub.connected) hub.send(command)
        else log("BLE-хаб не підключено, команду $command не надіслано")
    }

    private suspend fun recordLoop() {
        while (currentCoroutineContext().isActive) {
            delay(state.value.recordIntervalMs)
            val lux = state.value.filteredLux ?: continue
            save(newReading(lux, event = null))
        }
    }

    private fun recordEvent(event: String, lux: Float?) {
        val reading = newReading(lux, event)
        scope.launch { save(reading) }
    }

    private fun newReading(lux: Float?, event: String?): Reading {
        val prediction = state.value.prediction
        return Reading(
            sampleId = UUID.randomUUID().toString(),
            timestamp = clock(),
            rawLux = latest.lux,
            lux = lux,
            lightClass = prediction?.lightClass,
            confidence = prediction?.confidence,
            event = event,
        )
    }

    private suspend fun save(reading: Reading) {
        try {
            readings.save(reading)
            if (state.value.storageError) mutableState.update { it.copy(storageError = false) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            // Наприклад, SQLiteFullException: моніторинг і актуатори працюють далі без запису.
            logger.e(LogTags.SYSTEM, "Помилка запису в Room", error)
            if (!state.value.storageError) mutableErrors.tryEmit(SystemError(SystemError.Source.STORAGE, error))
            mutableState.update { it.copy(storageError = true) }
        }
    }

    private fun onNetworkChanged(online: Boolean) {
        val wasOnline = state.value.cloud.online
        updateCloud {
            it.copy(
                online = online,
                phase = if (online) SyncPhase.IDLE else SyncPhase.OFFLINE,
                message = if (online) "Мережа є" else "Немає мережі: записи чекають у Room",
            )
        }
        if (online == wasOnline) return
        if (online) {
            log("Мережу відновлено, досилаємо записи")
            scope.launch { sync() }
        } else {
            log("Мережа зникла")
        }
    }

    private suspend fun syncLoop() {
        while (currentCoroutineContext().isActive) {
            delay(settings.syncIntervalMs)
            sync()
        }
    }

    private suspend fun sync() = syncMutex.withLock {
        if (!state.value.cloud.online || state.value.cloud.pending == 0) return@withLock
        val failedBefore = state.value.cloud.phase == SyncPhase.ERROR
        updateCloud { it.copy(phase = SyncPhase.SYNCING, message = "Відправка...") }
        try {
            var sent = 0
            do {
                val batch = readings.syncPending()
                sent += batch
            } while (batch > 0 && state.value.cloud.online && sent < 200)
            updateCloud { it.copy(phase = SyncPhase.SYNCED, lastSyncAt = clock(), message = "Відправлено: $sent") }
            if (sent > 0) logger.i(LogTags.SYSTEM, "Синхронізовано записів: $sent")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            logger.e(LogTags.SYSTEM, "Помилка синхронізації", error)
            val retry = "повтор через ${settings.syncIntervalMs / 1000} с"
            val reason = if (error is ConnectionException || error is ServerUnavailableException) "Сервер недоступний" else "Помилка відправки"
            updateCloud { it.copy(phase = SyncPhase.ERROR, message = "$reason, $retry") }
            if (!failedBefore) mutableErrors.tryEmit(SystemError(SystemError.Source.SYNC, error))
        }
    }

    private fun restartRemote() {
        remoteJob?.cancel()
        remoteFailing = false
        if (running?.isActive != true || state.value.mode != ControlMode.REMOTE) return
        remoteJob = scope.launch {
            while (isActive) {
                try {
                    val command = remote.fetch()
                    remoteFailing = false
                    mutableState.update { it.copy(remoteStatus = "Команда #${command.id}: ${if (command.lampOn) "ON" else "OFF"}") }
                    setLamp(command.lampOn, "Команда хаба #${command.id}")
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    logger.e(LogTags.SYSTEM, "Не вдалося отримати команду хаба", error)
                    if (!remoteFailing) mutableErrors.tryEmit(SystemError(SystemError.Source.REMOTE, error))
                    remoteFailing = true
                    mutableState.update { it.copy(remoteStatus = "Хаб недоступний") }
                    setLamp(false, "Немає зв'язку з хабом: безпечний OFF")
                }
                delay(config.remotePollMs)
            }
        }
    }

    private fun updateCloud(change: (CloudStatus) -> CloudStatus) =
        mutableState.update { it.copy(cloud = change(it.cloud)) }

    private fun log(message: String) {
        logger.i(LogTags.SYSTEM, message)
        val time = TIME_FORMAT.format(Instant.ofEpochMilli(clock()))
        mutableState.update { it.copy(log = (listOf("$time  $message") + it.log).take(config.logSize)) }
    }

    private companion object {
        val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault())
    }
}

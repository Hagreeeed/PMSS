package com.example.lab7.fakes

import com.example.lab7.core.logging.AppLogger
import com.example.lab7.domain.device.Actuator
import com.example.lab7.domain.device.BleHub
import com.example.lab7.domain.device.HubLink
import com.example.lab7.domain.device.LightClassifier
import com.example.lab7.domain.device.NetworkMonitor
import com.example.lab7.domain.device.SensorSource
import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.LightClass
import com.example.lab7.domain.model.Prediction
import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.model.RemoteCommand
import com.example.lab7.domain.model.SensorSnapshot
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.model.SystemError
import com.example.lab7.domain.model.SystemState
import com.example.lab7.domain.model.ble.BleState
import com.example.lab7.domain.repository.ReadingRepository
import com.example.lab7.domain.repository.RemoteCommandRepository
import com.example.lab7.domain.repository.RuleRepository
import com.example.lab7.domain.repository.SettingsRepository
import com.example.lab7.domain.system.SmartSystem
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FakeSensors : SensorSource {
    val snapshot = MutableStateFlow(SensorSnapshot(lightAvailable = true, accelerometerAvailable = true))
    override fun readings(): Flow<SensorSnapshot> = snapshot
    fun lux(value: Float) {
        snapshot.value = snapshot.value.copy(lux = value)
    }
}

/** Замість TFLite: «різке затемнення», якщо нормалізоване значення впало більше ніж на 0,1 за вікно. */
class FakeClassifier : LightClassifier {
    override val windowSize = 20
    var closed = false
    override fun classify(window: FloatArray): Prediction {
        val shadow = window.first() - window.last() > 0.1f
        return if (shadow) Prediction(LightClass.SHADOW, listOf(0.02f, 0.03f, 0.95f))
        else Prediction(LightClass.STABLE, listOf(0.97f, 0.02f, 0.01f))
    }
    override fun close() {
        closed = true
    }
}

class FakeReadings : ReadingRepository {
    val stored = MutableStateFlow<List<Reading>>(emptyList())
    var failWrites = false
    var syncError: Exception? = null
    var uploads = 0

    override fun latest(limit: Int) = stored.map { it.takeLast(limit).reversed() }
    override fun measurements(limit: Int) = stored.map { list -> list.filter { !it.isEvent }.takeLast(limit) }
    override fun events(limit: Int) = stored.map { list -> list.filter { it.isEvent }.takeLast(limit) }
    override val pendingCount: Flow<Int> = stored.map { list -> list.count { !it.synced } }

    override suspend fun save(reading: Reading) {
        if (failWrites) throw IOException("database or disk is full")
        stored.value = stored.value + reading
    }

    override suspend fun syncPending(batch: Int): Int {
        syncError?.let { throw it }
        val pending = stored.value.filter { !it.synced }.take(batch)
        uploads += pending.size
        val ids = pending.map { it.sampleId }.toSet()
        stored.value = stored.value.map { if (it.sampleId in ids) it.copy(synced = true) else it }
        return pending.size
    }
}

class FakeRules(initial: List<SmartRule> = emptyList()) : RuleRepository {
    val flow = MutableStateFlow(initial)
    var fail: Exception? = null
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1
    override val rules: Flow<List<SmartRule>> = flow
    override suspend fun upsert(rule: SmartRule) {
        fail?.let { throw it }
        val stored = if (rule.id == 0L) rule.copy(id = nextId++) else rule
        flow.value = flow.value.filter { it.id != stored.id } + stored
    }
    override suspend fun delete(id: Long) {
        fail?.let { throw it }
        flow.value = flow.value.filter { it.id != id }
    }
}

class FakeSettings(initial: AlertSettings = AlertSettings()) : SettingsRepository {
    val flow = MutableStateFlow(initial)
    var fail: Exception? = null
    override val settings: Flow<AlertSettings> = flow
    override suspend fun save(settings: AlertSettings) {
        fail?.let { throw it }
        flow.value = settings
    }
    override suspend fun reset() {
        fail?.let { throw it }
        flow.value = AlertSettings()
    }
}

class FakeNetwork : NetworkMonitor {
    override val online = MutableStateFlow(true)
}

class FakeActuator : Actuator {
    var vibrations = 0
    var lamp = false
    var released = 0
    override fun vibrate() {
        vibrations++
    }
    override fun lamp(on: Boolean) {
        lamp = on
    }
    override fun release() {
        lamp = false
        released++
    }
}

class FakeHub : HubLink {
    override var connected = true
    val sent = mutableListOf<String>()
    override fun send(command: String) {
        sent += command
    }
}

class FakeRemote : RemoteCommandRepository {
    var command = RemoteCommand(1, false)
    var error: Exception? = null
    override suspend fun fetch(): RemoteCommand {
        error?.let { throw it }
        return command
    }
}

/** Система для тестів ViewModel: стан задається вручну, виклики записуються. */
class FakeSmartSystem(initial: SystemState = SystemState()) : SmartSystem {
    override val state = MutableStateFlow(initial)
    val errorFlow = MutableSharedFlow<SystemError>(extraBufferCapacity = 8)
    override val errors: Flow<SystemError> = errorFlow
    val calls = mutableListOf<String>()

    override fun start() {
        calls += "start"
    }
    override fun stop() {
        calls += "stop"
    }
    override fun setMode(mode: ControlMode) {
        calls += "mode:$mode"
        state.value = state.value.copy(mode = mode)
    }
    override fun manualLamp(on: Boolean) {
        calls += "lamp:$on"
    }
    override fun testVibration() {
        calls += "vibrate"
    }
    override fun syncNow() {
        calls += "sync"
    }
}

class FakeBleHub : BleHub {
    override val state = MutableStateFlow(BleState())
    override var connected = false
    val calls = mutableListOf<String>()
    override fun send(command: String) {
        calls += "send:$command"
    }
    override fun scan() {
        calls += "scan"
    }
    override fun connect() {
        calls += "connect"
    }
    override fun quickConnect() {
        calls += "quickConnect"
    }
    override fun disconnect() {
        calls += "disconnect"
    }
    override fun readData() {
        calls += "read"
    }
    override fun setNotifications(enabled: Boolean) {
        calls += "notify:$enabled"
    }
    override fun simulateInterference() {
        calls += "interference"
    }
}

/** Запам'ятовує, що й з яким винятком було залоговано. */
class RecordingLogger : AppLogger {
    val errors = mutableListOf<Pair<String, Throwable>>()
    val messages = mutableListOf<String>()
    override fun d(tag: String, message: String) {
        messages += message
    }
    override fun i(tag: String, message: String) {
        messages += message
    }
    override fun w(tag: String, message: String, error: Throwable?) {
        messages += message
    }
    override fun e(tag: String, message: String, error: Throwable) {
        errors += message to error
    }
}

/** Потік, який одразу падає: для перевірки обробки помилок у ViewModel. */
fun <T> failingFlow(error: Throwable): Flow<T> = flow { throw error }

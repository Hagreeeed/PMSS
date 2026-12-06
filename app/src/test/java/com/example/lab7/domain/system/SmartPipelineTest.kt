package com.example.lab7.domain.system

import com.example.lab7.domain.error.ConnectionException
import com.example.lab7.domain.model.Acceleration
import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.RemoteCommand
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.model.SyncPhase
import com.example.lab7.domain.model.SystemError
import com.example.lab7.fakes.FakeActuator
import com.example.lab7.fakes.FakeClassifier
import com.example.lab7.fakes.FakeHub
import com.example.lab7.fakes.FakeNetwork
import com.example.lab7.fakes.FakeReadings
import com.example.lab7.fakes.FakeRemote
import com.example.lab7.fakes.FakeRules
import com.example.lab7.fakes.FakeSensors
import com.example.lab7.fakes.FakeSettings
import com.example.lab7.fakes.RecordingLogger
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Наскрізні сценарії ЛР7 на фейках, у віртуальному часі. */
@OptIn(ExperimentalCoroutinesApi::class)
class SmartPipelineTest {
    private val sensors = FakeSensors()
    private val classifier = FakeClassifier()
    private val readings = FakeReadings()
    private val settings = FakeSettings()
    private val network = FakeNetwork()
    private val actuator = FakeActuator()
    private val hub = FakeHub()
    private val remote = FakeRemote()
    private val logger = RecordingLogger()

    private fun TestScope.pipeline(
        rules: List<SmartRule> = emptyList(),
        classifierFactory: () -> com.example.lab7.domain.device.LightClassifier = { classifier },
    ): SmartPipeline {
        val dispatcher = StandardTestDispatcher(testScheduler)
        return SmartPipeline(
            sensors, classifierFactory, readings, FakeRules(rules), settings, network, actuator, hub, remote,
            scope = backgroundScope, computeDispatcher = dispatcher, clock = { testScheduler.currentTime }, logger = logger,
        )
    }

    private fun TestScope.collectErrors(system: SmartPipeline): MutableList<SystemError> {
        val errors = mutableListOf<SystemError>()
        backgroundScope.launch { system.errors.toList(errors) }
        return errors
    }

    @Test fun lowLightActivatesLampVibrationHubAndEvent() = runTest {
        val system = pipeline()
        sensors.lux(600f)
        system.start()
        system.start() // повторний виклик нічого не ламає
        advanceTimeBy(3_000); runCurrent()
        assertFalse(system.state.value.lampOn)

        sensors.lux(200f)
        advanceTimeBy(3_000); runCurrent()
        assertTrue(system.state.value.critical)
        assertTrue(actuator.lamp)
        assertEquals(1, actuator.vibrations)
        assertTrue("LAMP:ON" in hub.sent)
        assertTrue(readings.stored.value.any { it.event?.startsWith("Лампа ON") == true })
    }

    @Test fun userThresholdsChangeDecisionWithoutRestart() = runTest {
        val system = pipeline()
        sensors.lux(500f)
        system.start()
        advanceTimeBy(3_000); runCurrent()
        assertFalse(system.state.value.lampOn)

        settings.flow.value = AlertSettings(lampOnBelowLux = 800f, lampOffAtLux = 900f, confirmMs = 200, vibrateOnAlert = false)
        advanceTimeBy(1_000); runCurrent()
        assertTrue(system.state.value.lampOn)
        assertEquals(800f, system.state.value.settings.lampOnBelowLux)
        assertEquals(0, actuator.vibrations) // вібрацію при тривозі вимкнено
        assertTrue(system.state.value.log.any { "ON < 800" in it })
    }

    @Test fun corruptedSettingsAreIgnored() = runTest {
        val system = pipeline()
        sensors.lux(500f)
        system.start()
        settings.flow.value = AlertSettings(lampOnBelowLux = 900f, lampOffAtLux = 100f)
        advanceTimeBy(3_000); runCurrent()
        assertEquals(300f, system.state.value.settings.lampOnBelowLux)
        assertTrue(logger.errors.any { it.second is IllegalArgumentException })
    }

    @Test fun shortSpikeIsFilteredAndDoesNotTriggerActuator() = runTest {
        val system = pipeline()
        sensors.lux(500f)
        system.start()
        advanceTimeBy(3_000); runCurrent()
        sensors.lux(20f)
        advanceTimeBy(150); runCurrent() // викид довжиною 3 такти по 50 мс
        sensors.lux(500f)
        advanceTimeBy(3_000); runCurrent()
        assertFalse(system.state.value.lampOn)
        assertEquals(0, actuator.vibrations)
        assertTrue(readings.stored.value.none { it.isEvent })
        assertEquals(1, system.state.value.filteredSpikes)
    }

    @Test fun briefDarknessIsNotConfirmedAsShadow() = runTest {
        val system = pipeline()
        sensors.lux(600f)
        system.start()
        advanceTimeBy(3_000); runCurrent()
        sensors.lux(20f)
        advanceTimeBy(400); runCurrent() // рука над датчиком на 0,4 с
        sensors.lux(600f)
        advanceTimeBy(3_000); runCurrent()
        assertFalse(system.state.value.lampOn)
        assertTrue(readings.stored.value.none { it.isEvent })
    }

    @Test fun offlineReadingsStayPendingAndSyncAfterReconnect() = runTest {
        network.online.value = false
        val system = pipeline()
        sensors.lux(500f)
        system.start()
        advanceTimeBy(20_000); runCurrent()
        assertTrue(readings.stored.value.count { !it.synced } >= 8)
        assertEquals(0, readings.uploads)
        assertEquals(SyncPhase.OFFLINE, system.state.value.cloud.phase)

        network.online.value = true
        advanceTimeBy(100); runCurrent()
        assertTrue(readings.stored.value.all { it.synced })
        assertEquals(SyncPhase.SYNCED, system.state.value.cloud.phase)

        network.online.value = false
        advanceTimeBy(100); runCurrent()
        assertTrue(system.state.value.log.any { "Мережа зникла" in it })
    }

    @Test fun serverErrorKeepsRecordsAndReportsOnce() = runTest {
        readings.syncError = ConnectionException(IOException("refused"))
        val system = pipeline()
        val errors = collectErrors(system)
        sensors.lux(500f)
        system.start()
        advanceTimeBy(16_000); runCurrent()
        assertEquals(SyncPhase.ERROR, system.state.value.cloud.phase)
        assertTrue(system.state.value.cloud.message.startsWith("Сервер недоступний"))
        assertTrue(readings.stored.value.none { it.synced })
        assertEquals(1, errors.count { it.source == SystemError.Source.SYNC })
        assertTrue(logger.errors.any { it.second is ConnectionException })

        readings.syncError = null
        system.syncNow()
        advanceTimeBy(100); runCurrent()
        assertEquals(SyncPhase.SYNCED, system.state.value.cloud.phase)
        assertTrue(readings.uploads >= 3)
    }

    @Test fun brokenServerResponseIsReportedAsSendError() = runTest {
        readings.syncError = IllegalStateException("bad ack")
        val system = pipeline()
        sensors.lux(500f)
        system.start()
        advanceTimeBy(6_000); runCurrent()
        assertTrue(system.state.value.cloud.message.startsWith("Помилка відправки"))
    }

    @Test fun aiShadowTurnsLampOnAboveThreshold() = runTest {
        val system = pipeline()
        sensors.lux(1_700f)
        system.start()
        advanceTimeBy(3_000); runCurrent()
        sensors.lux(380f) // вище порога 350 лк, але різкий спад
        advanceTimeBy(1_500); runCurrent()
        assertTrue(system.state.value.lampOn)
        assertEquals("AI: різке затемнення", system.state.value.lampReason)
        advanceTimeBy(12_000); runCurrent()
        assertFalse(system.state.value.lampOn)
    }

    @Test fun disabledAiIgnoresShadow() = runTest {
        settings.flow.value = AlertSettings(aiEnabled = false)
        val system = pipeline()
        sensors.lux(1_700f)
        system.start()
        advanceTimeBy(3_000); runCurrent()
        sensors.lux(380f)
        advanceTimeBy(1_500); runCurrent()
        assertFalse(system.state.value.lampOn)
    }

    @Test fun modelFailureFallsBackToThresholdAndIsReported() = runTest {
        val system = pipeline(classifierFactory = { error("model file is broken") })
        val errors = collectErrors(system)
        sensors.lux(100f)
        system.start()
        advanceTimeBy(3_000); runCurrent()
        assertTrue(system.state.value.modelError)
        assertTrue(system.state.value.lampOn)
        assertEquals(SystemError.Source.MODEL, errors.single().source)
    }

    @Test fun userRuleVibratesOnceWhenAccelerationXAboveTen() = runTest {
        val rule = SmartRule(1, RuleMetric.ACCEL_X, RuleOperator.GREATER, 10f, RuleAction.VIBRATE)
        val system = pipeline(listOf(rule))
        sensors.lux(500f)
        system.start()
        advanceTimeBy(1_000); runCurrent()
        sensors.snapshot.value = sensors.snapshot.value.copy(acceleration = Acceleration(12f, 0f, 9.8f))
        advanceTimeBy(2_000); runCurrent()
        assertEquals(1, actuator.vibrations)
        assertTrue(readings.stored.value.any { it.event?.contains("Прискорення X > 10") == true })
        assertFalse(system.state.value.lampOn)
    }

    @Test fun lampAndAlertRulesUseHub() = runTest {
        val rules = listOf(
            SmartRule(1, RuleMetric.LUX, RuleOperator.GREATER, 5_000f, RuleAction.BLE_ALERT),
            SmartRule(2, RuleMetric.LUX, RuleOperator.GREATER, 5_000f, RuleAction.LAMP_ON),
        )
        val system = pipeline(rules)
        sensors.lux(8_000f)
        system.start()
        advanceTimeBy(2_000); runCurrent()
        assertTrue("ALERT" in hub.sent)
        assertTrue(system.state.value.lampOn)
        assertTrue(system.state.value.lampReason.startsWith("Правило"))

        hub.connected = false
        sensors.lux(4_000f) // плавніший спад, щоб AI не побачив «різке затемнення»
        advanceTimeBy(2_000); runCurrent()
        assertFalse(system.state.value.lampOn)
        assertTrue(system.state.value.log.any { "не підключено" in it })
    }

    @Test fun fullStorageDoesNotStopActuators() = runTest {
        readings.failWrites = true
        val system = pipeline()
        val errors = collectErrors(system)
        sensors.lux(600f)
        system.start()
        advanceTimeBy(5_000); runCurrent()
        assertTrue(system.state.value.storageError)
        assertEquals(1, errors.count { it.source == SystemError.Source.STORAGE })
        sensors.lux(100f)
        advanceTimeBy(3_000); runCurrent()
        assertTrue(actuator.lamp)
        readings.failWrites = false
        advanceTimeBy(3_000); runCurrent()
        assertFalse(system.state.value.storageError)
    }

    @Test fun manualModeControlsLampOnlyInManual() = runTest {
        val system = pipeline()
        sensors.lux(600f)
        system.start()
        system.manualLamp(true)
        assertFalse(system.state.value.lampOn)
        system.setMode(ControlMode.MANUAL)
        system.setMode(ControlMode.MANUAL)
        system.manualLamp(true)
        assertTrue(system.state.value.lampOn)
        system.testVibration()
        assertEquals(2, actuator.vibrations)
        sensors.lux(100f)
        advanceTimeBy(3_000); runCurrent()
        assertTrue(system.state.value.lampOn) // AUTO-логіка не втручається
        system.manualLamp(false)
        assertFalse(system.state.value.lampOn)
    }

    @Test fun remoteModeFollowsHubCommandAndStopReleasesEverything() = runTest {
        val system = pipeline()
        sensors.lux(600f)
        system.start()
        system.setMode(ControlMode.REMOTE)
        remote.command = RemoteCommand(5, true)
        advanceTimeBy(3_500); runCurrent()
        assertTrue(system.state.value.lampOn)
        assertEquals("Команда #5: ON", system.state.value.remoteStatus)
        system.stop()
        runCurrent()
        assertFalse(actuator.lamp)
        assertFalse(system.state.value.running)
        assertTrue(classifier.closed)
    }

    @Test fun unreachableRemoteTurnsLampOffSafely() = runTest {
        val system = pipeline()
        val errors = collectErrors(system)
        sensors.lux(600f)
        system.start()
        system.setMode(ControlMode.REMOTE)
        remote.command = RemoteCommand(2, true)
        advanceTimeBy(500); runCurrent()
        assertTrue(system.state.value.lampOn)
        remote.error = IllegalArgumentException("Некоректний id")
        advanceTimeBy(7_000); runCurrent()
        assertFalse(system.state.value.lampOn)
        assertEquals("Хаб недоступний", system.state.value.remoteStatus)
        assertEquals(1, errors.count { it.source == SystemError.Source.REMOTE })
    }
}

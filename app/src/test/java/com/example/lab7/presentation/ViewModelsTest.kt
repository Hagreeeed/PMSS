package com.example.lab7.presentation

import com.example.lab7.domain.error.ConnectionException
import com.example.lab7.domain.model.Acceleration
import com.example.lab7.domain.model.CloudStatus
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SensorSnapshot
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.model.SyncPhase
import com.example.lab7.domain.model.SystemError
import com.example.lab7.domain.model.SystemState
import com.example.lab7.domain.model.ble.BlePhase
import com.example.lab7.domain.model.ble.BleState
import com.example.lab7.domain.model.ble.HubAction
import com.example.lab7.domain.repository.ReadingRepository
import com.example.lab7.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7.domain.usecase.history.ObserveLatestReadingsUseCase
import com.example.lab7.domain.usecase.hub.ControlHubUseCase
import com.example.lab7.domain.usecase.hub.ObserveHubUseCase
import com.example.lab7.domain.usecase.rules.AddRuleUseCase
import com.example.lab7.domain.usecase.rules.DeleteRuleUseCase
import com.example.lab7.domain.usecase.rules.ObserveRulesUseCase
import com.example.lab7.domain.usecase.rules.ToggleRuleUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemErrorsUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemStateUseCase
import com.example.lab7.domain.usecase.system.SetControlModeUseCase
import com.example.lab7.domain.usecase.system.SetManualLampUseCase
import com.example.lab7.domain.usecase.system.SyncNowUseCase
import com.example.lab7.domain.usecase.system.TestVibrationUseCase
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.domain.validation.RuleValidator
import com.example.lab7.fakes.FakeBleHub
import com.example.lab7.fakes.FakeReadings
import com.example.lab7.fakes.FakeRules
import com.example.lab7.fakes.FakeSmartSystem
import com.example.lab7.fakes.RecordingLogger
import com.example.lab7.fakes.failingFlow
import com.example.lab7.presentation.common.error.ErrorMessageMapper
import com.example.lab7.presentation.connection.ConnectionAction
import com.example.lab7.presentation.connection.ConnectionEvent
import com.example.lab7.presentation.connection.ConnectionViewModel
import com.example.lab7.presentation.dashboard.DashboardAction
import com.example.lab7.presentation.dashboard.DashboardEvent
import com.example.lab7.presentation.dashboard.DashboardViewModel
import com.example.lab7.presentation.history.HistoryAction
import com.example.lab7.presentation.history.HistoryEvent
import com.example.lab7.presentation.history.HistoryRange
import com.example.lab7.presentation.history.HistoryViewModel
import com.example.lab7.presentation.root.RootEvent
import com.example.lab7.presentation.root.RootViewModel
import com.example.lab7.presentation.rules.RulesAction
import com.example.lab7.presentation.rules.RulesEvent
import com.example.lab7.presentation.rules.RulesViewModel
import com.example.lab7.presentation.sensors.SensorsViewModel
import com.example.lab7.util.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {
    @get:Rule val main = MainDispatcherRule()

    private val system = FakeSmartSystem()
    private val hub = FakeBleHub()
    private val readings = FakeReadings()
    private val logger = RecordingLogger()
    private val mapper = ErrorMessageMapper()

    private fun dashboard() = DashboardViewModel(
        ObserveSystemStateUseCase(system), ObserveHubUseCase(hub), ObserveLatestReadingsUseCase(readings),
        SetControlModeUseCase(system), SetManualLampUseCase(system), TestVibrationUseCase(system), SyncNowUseCase(system),
        ControlHubUseCase(hub),
    )

    @Test fun dashboardMirrorsSystemAndDelegatesActions() = runTest {
        val vm = dashboard()
        system.state.value = SystemState(running = true, filteredLux = 420f)
        hub.state.value = BleState(phase = BlePhase.CONNECTED)
        readings.stored.value = listOf(Reading(sampleId = "a", timestamp = 1, rawLux = 1f, lux = 1f, lightClass = null, confidence = null))
        assertEquals(420f, vm.state.value.system.filteredLux)
        assertEquals(BlePhase.CONNECTED, vm.state.value.blePhase)
        assertEquals(1, vm.state.value.latest.size)

        vm.onAction(DashboardAction.Lamp(true))
        assertTrue((vm.events.first() as DashboardEvent.ShowMessage).text.contains("Вручну"))
        vm.onAction(DashboardAction.SetMode(ControlMode.MANUAL))
        vm.onAction(DashboardAction.Lamp(false))
        vm.onAction(DashboardAction.TestVibration)
        vm.onAction(DashboardAction.ConnectHub)
        vm.onAction(DashboardAction.DisconnectHub)
        assertEquals(listOf("mode:MANUAL", "lamp:false", "vibrate"), system.calls)
        assertEquals(listOf("quickConnect", "disconnect"), hub.calls)

        vm.onAction(DashboardAction.SyncNow)
        assertTrue((vm.events.first() as DashboardEvent.ShowMessage).text.startsWith("Немає мережі"))
        system.state.value = system.state.value.copy(cloud = CloudStatus(online = true, phase = SyncPhase.SYNCED))
        vm.onAction(DashboardAction.SyncNow)
        assertEquals("sync", system.calls.last())
    }

    @Test fun dashboardWarnsOnceWhenNetworkDisappears() = runTest {
        val vm = dashboard()
        system.state.value = SystemState(cloud = CloudStatus(online = true, phase = SyncPhase.IDLE))
        system.state.value = SystemState(cloud = CloudStatus(phase = SyncPhase.OFFLINE, message = "x"))
        assertEquals("Немає мережі. Дані зберігаються локально", (vm.events.first() as DashboardEvent.ShowMessage).text)
    }

    @Test fun rootShowsMappedSystemErrors() = runTest {
        val vm = RootViewModel(ObserveSystemErrorsUseCase(system), ObserveSystemStateUseCase(system), mapper)
        system.state.value = SystemState(running = true)
        assertTrue(vm.state.value.running)
        system.errorFlow.emit(SystemError(SystemError.Source.SYNC, IllegalStateException("broken json")))
        assertEquals(RootEvent.ShowMessage(ErrorMessageMapper.GENERIC), vm.events.first())
        system.errorFlow.emit(SystemError(SystemError.Source.SYNC, ConnectionException(IOException())))
        assertEquals("Хмара недоступна: записи чекають у черзі", (vm.events.first() as RootEvent.ShowMessage).text)
    }

    @Test fun historySwitchesRangeAndReportsReadErrors() = runTest {
        readings.stored.value = List(80) { Reading(sampleId = "$it", timestamp = it.toLong(), rawLux = 1f, lux = it.toFloat(), lightClass = null, confidence = null) }
        val vm = HistoryViewModel(ObserveHistoryUseCase(readings), mapper, logger)
        assertFalse(vm.state.value.loading)
        assertEquals(60, vm.state.value.summary.measurements.size)
        vm.onAction(HistoryAction.SelectRange(HistoryRange.SHORT))
        assertEquals(HistoryRange.SHORT, vm.state.value.range)
        assertEquals(30, vm.state.value.summary.measurements.size)

        val broken = object : ReadingRepository by readings {
            override fun measurements(limit: Int): Flow<List<Reading>> = failingFlow(IllegalStateException("cursor"))
        }
        val failing = HistoryViewModel(ObserveHistoryUseCase(broken), mapper, logger)
        assertEquals(HistoryEvent.ShowMessage(ErrorMessageMapper.GENERIC), failing.events.first())
        assertTrue(logger.errors.single().second is IllegalStateException)
    }

    private fun rules(repo: FakeRules) = RulesViewModel(
        ObserveRulesUseCase(repo), ObserveSystemStateUseCase(system), AddRuleUseCase(repo, RuleValidator()),
        ToggleRuleUseCase(repo), DeleteRuleUseCase(repo), mapper, logger,
    )

    @Test fun rulesFormValidatesAndAddsRule() = runTest {
        val repo = FakeRules()
        val vm = rules(repo)
        vm.onAction(RulesAction.SelectMetric(RuleMetric.LUX))
        vm.onAction(RulesAction.SelectOperator(RuleOperator.GREATER))
        vm.onAction(RulesAction.SelectAction(RuleAction.BLE_ALERT))
        vm.onAction(RulesAction.ThresholdChanged("500000"))
        assertEquals("500000", vm.state.value.threshold)
        vm.onAction(RulesAction.Add)
        assertEquals(FieldError.OutOfRange(0f, 100_000f), vm.state.value.thresholdError)

        vm.onAction(RulesAction.ThresholdChanged("-5000лк"))
        assertEquals("5000", vm.state.value.threshold) // мінус і літери відсіяно
        assertNull(vm.state.value.thresholdError)
        vm.onAction(RulesAction.Add)
        assertTrue((vm.events.first() as RulesEvent.ShowMessage).text.startsWith("Додано"))
        assertEquals("", vm.state.value.threshold)
        assertEquals(1, vm.state.value.rules.size)

        vm.onAction(RulesAction.ThresholdChanged("5000"))
        vm.onAction(RulesAction.Add)
        assertEquals(RulesEvent.ShowMessage("Таке правило вже є"), vm.events.first())

        vm.onAction(RulesAction.SelectMetric(RuleMetric.ACCEL_X))
        vm.onAction(RulesAction.ThresholdChanged("-12"))
        assertEquals("-12", vm.state.value.threshold)
    }

    @Test fun rulesToggleDeleteActiveAndErrors() = runTest {
        val rule = SmartRule(1, RuleMetric.ACCEL_X, RuleOperator.GREATER, 10f, RuleAction.VIBRATE)
        val repo = FakeRules(listOf(rule))
        val vm = rules(repo)
        system.state.value = SystemState(activeRules = listOf(rule))
        assertEquals(setOf(1L), vm.state.value.activeIds)
        vm.onAction(RulesAction.Toggle(rule))
        assertFalse(vm.state.value.rules.single().enabled)
        vm.onAction(RulesAction.Delete(rule))
        assertEquals(RulesEvent.ShowMessage("Правило видалено"), vm.events.first())
        assertTrue(vm.state.value.rules.isEmpty())

        repo.fail = IllegalStateException("SQLITE_FULL")
        vm.onAction(RulesAction.Toggle(rule))
        assertEquals(RulesEvent.ShowMessage(ErrorMessageMapper.GENERIC), vm.events.first())
        vm.onAction(RulesAction.ThresholdChanged("1"))
        vm.onAction(RulesAction.Add)
        assertEquals(RulesEvent.ShowMessage(ErrorMessageMapper.GENERIC), vm.events.first())
        assertFalse(vm.state.value.saving)
        assertEquals(2, logger.errors.size)
    }

    @Test fun rulesLimitAndBrokenStream() = runTest {
        val full = FakeRules(List(AddRuleUseCase.MAX_RULES) { SmartRule(it + 1L, RuleMetric.LUX, RuleOperator.LESS, it.toFloat(), RuleAction.VIBRATE) })
        val vm = rules(full)
        vm.onAction(RulesAction.ThresholdChanged("999"))
        vm.onAction(RulesAction.Add)
        assertTrue((vm.events.first() as RulesEvent.ShowMessage).text.contains("не більше"))

        val broken = object : com.example.lab7.domain.repository.RuleRepository by full {
            override val rules: Flow<List<SmartRule>> = failingFlow(IllegalStateException("db"))
        }
        val failing = RulesViewModel(
            ObserveRulesUseCase(broken), ObserveSystemStateUseCase(system), AddRuleUseCase(broken, RuleValidator()),
            ToggleRuleUseCase(broken), DeleteRuleUseCase(broken), mapper, logger,
        )
        assertEquals(RulesEvent.ShowMessage(ErrorMessageMapper.GENERIC), failing.events.first())
    }

    @Test fun connectionScreenControlsHubAndSync() = runTest {
        val vm = ConnectionViewModel("http://hub/", ObserveHubUseCase(hub), ObserveSystemStateUseCase(system), ControlHubUseCase(hub), SyncNowUseCase(system))
        assertEquals("http://hub/", vm.state.value.hubUrl)
        system.state.value = SystemState(mode = ControlMode.REMOTE, remoteStatus = "Команда #2: ON", log = listOf("a"))
        assertEquals("Команда #2: ON", vm.state.value.remoteStatus)
        assertEquals(listOf("a"), vm.state.value.log)

        vm.onAction(ConnectionAction.Hub(HubAction.SCAN))
        vm.onAction(ConnectionAction.ToggleNotifications)
        hub.state.value = BleState(notificationsEnabled = true)
        vm.onAction(ConnectionAction.ToggleNotifications)
        assertEquals(listOf("scan", "notify:true", "notify:false"), hub.calls)

        vm.onAction(ConnectionAction.SyncNow)
        assertTrue(vm.events.first() is ConnectionEvent.ShowMessage)
        system.state.value = SystemState(cloud = CloudStatus(online = true))
        vm.onAction(ConnectionAction.SyncNow)
        assertEquals("sync", system.calls.last())
    }

    @Test fun sensorsScreenComputesTilt() = runTest {
        val vm = SensorsViewModel(ObserveSystemStateUseCase(system))
        assertEquals(0f, vm.state.value.tilt.x)
        system.state.value = SystemState(running = true, sensors = SensorSnapshot(lux = 10f, acceleration = Acceleration(0f, 9.80665f, 0f)))
        assertTrue(vm.state.value.running)
        assertEquals(-1f, vm.state.value.tilt.y, 0.001f)
    }
}

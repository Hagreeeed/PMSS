package com.example.lab7.domain.usecase

import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.model.CloudStatus
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.model.SystemState
import com.example.lab7.domain.model.ble.HubAction
import com.example.lab7.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7.domain.usecase.history.ObserveLatestReadingsUseCase
import com.example.lab7.domain.usecase.hub.ControlHubUseCase
import com.example.lab7.domain.usecase.hub.ObserveHubUseCase
import com.example.lab7.domain.usecase.rules.AddRuleResult
import com.example.lab7.domain.usecase.rules.AddRuleUseCase
import com.example.lab7.domain.usecase.rules.DeleteRuleUseCase
import com.example.lab7.domain.usecase.rules.ObserveRulesUseCase
import com.example.lab7.domain.usecase.rules.ToggleRuleUseCase
import com.example.lab7.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7.domain.usecase.settings.ResetSettingsUseCase
import com.example.lab7.domain.usecase.settings.SaveSettingsUseCase
import com.example.lab7.domain.usecase.settings.ValidateSettingsUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemErrorsUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemStateUseCase
import com.example.lab7.domain.usecase.system.SetControlModeUseCase
import com.example.lab7.domain.usecase.system.SetManualLampUseCase
import com.example.lab7.domain.usecase.system.SyncNowUseCase
import com.example.lab7.domain.usecase.system.TestVibrationUseCase
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.domain.validation.RuleValidator
import com.example.lab7.domain.validation.SettingsInput
import com.example.lab7.domain.validation.SettingsValidation
import com.example.lab7.domain.validation.SettingsValidator
import com.example.lab7.fakes.FakeBleHub
import com.example.lab7.fakes.FakeReadings
import com.example.lab7.fakes.FakeRules
import com.example.lab7.fakes.FakeSettings
import com.example.lab7.fakes.FakeSmartSystem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesTest {
    private val system = FakeSmartSystem()

    @Test fun systemUseCasesDelegateAndGuard() {
        assertSame(system.state, ObserveSystemStateUseCase(system)())
        assertSame(system.errors, ObserveSystemErrorsUseCase(system)())
        SetControlModeUseCase(system)(ControlMode.REMOTE)
        TestVibrationUseCase(system)()
        assertEquals(listOf("mode:REMOTE", "vibrate"), system.calls)

        val lamp = SetManualLampUseCase(system)
        assertFalse(lamp(true))
        system.state.value = SystemState(mode = ControlMode.MANUAL)
        assertTrue(lamp(true))
        assertEquals("lamp:true", system.calls.last())

        val sync = SyncNowUseCase(system)
        assertFalse(sync())
        system.state.value = SystemState(cloud = CloudStatus(online = true))
        assertTrue(sync())
        assertEquals("sync", system.calls.last())
    }

    @Test fun historySummaryComputesStatistics() = runTest {
        val readings = FakeReadings()
        fun reading(id: String, lux: Float?, event: String? = null) =
            Reading(sampleId = id, timestamp = 1, rawLux = lux, lux = lux, lightClass = null, confidence = null, event = event)
        readings.stored.value = listOf(reading("a", 100f), reading("b", 300f), reading("c", null), reading("e", 50f, "Лампа ON"))
        val summary = ObserveHistoryUseCase(readings)(measurementLimit = 10).first()
        assertEquals(3, summary.measurements.size)
        assertEquals(1, summary.events.size)
        assertEquals(100f, summary.minLux)
        assertEquals(300f, summary.maxLux)
        assertEquals(200f, summary.averageLux)
        assertEquals(4, ObserveLatestReadingsUseCase(readings)(5).first().size)

        readings.stored.value = emptyList()
        assertNull(ObserveHistoryUseCase(readings)().first().averageLux)
    }

    @Test fun addRuleValidatesThresholdDuplicatesAndLimit() = runTest {
        val rules = FakeRules()
        val add = AddRuleUseCase(rules, RuleValidator())
        val added = add(RuleMetric.LUX, RuleOperator.GREATER, "5000", RuleAction.BLE_ALERT)
        assertTrue(added is AddRuleResult.Added)
        assertEquals(1, rules.flow.value.size)
        assertEquals(AddRuleResult.Duplicate, add(RuleMetric.LUX, RuleOperator.GREATER, "5000", RuleAction.BLE_ALERT))
        assertEquals(AddRuleResult.InvalidThreshold(FieldError.Empty), add(RuleMetric.LUX, RuleOperator.GREATER, " ", RuleAction.VIBRATE))

        repeat(AddRuleUseCase.MAX_RULES - 1) { i -> add(RuleMetric.ACCEL_X, RuleOperator.GREATER, "$i", RuleAction.VIBRATE) }
        assertEquals(AddRuleUseCase.MAX_RULES, rules.flow.value.size)
        assertEquals(AddRuleResult.LimitReached, add(RuleMetric.ACCEL_Y, RuleOperator.LESS, "1", RuleAction.VIBRATE))
    }

    @Test fun toggleDeleteAndObserveRules() = runTest {
        val rule = SmartRule(1, RuleMetric.LUX, RuleOperator.LESS, 100f, RuleAction.VIBRATE)
        val rules = FakeRules(listOf(rule))
        ToggleRuleUseCase(rules)(rule)
        assertFalse(ObserveRulesUseCase(rules)().first().single().enabled)
        DeleteRuleUseCase(rules)(1)
        assertTrue(rules.flow.value.isEmpty())
    }

    @Test fun settingsAreSavedOnlyWhenValid() = runTest {
        val repository = FakeSettings()
        val validator = SettingsValidator()
        val save = SaveSettingsUseCase(repository, validator)
        val input = SettingsInput.from(AlertSettings())
        assertTrue(save(input.copy(lampOffAt = "305")) is SettingsValidation.Invalid)
        assertEquals(AlertSettings(), repository.flow.value)

        assertTrue(save(input.copy(lampOnBelow = "200")) is SettingsValidation.Valid)
        assertEquals(200f, ObserveSettingsUseCase(repository)().first().lampOnBelowLux)
        assertTrue(ValidateSettingsUseCase(validator)(input) is SettingsValidation.Valid)

        ResetSettingsUseCase(repository)()
        assertEquals(AlertSettings(), repository.flow.value)
    }

    @Test fun hubActionsMapToConnectorCalls() {
        val hub = FakeBleHub()
        assertSame(hub.state, ObserveHubUseCase(hub)())
        val control = ControlHubUseCase(hub)
        HubAction.entries.forEach { control(it) }
        assertEquals(
            listOf("scan", "connect", "quickConnect", "disconnect", "read", "notify:true", "notify:false", "interference"),
            hub.calls,
        )
    }
}

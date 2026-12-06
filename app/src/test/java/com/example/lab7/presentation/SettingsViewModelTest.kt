package com.example.lab7.presentation

import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.repository.SettingsRepository
import com.example.lab7.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7.domain.usecase.settings.ResetSettingsUseCase
import com.example.lab7.domain.usecase.settings.SaveSettingsUseCase
import com.example.lab7.domain.usecase.settings.ValidateSettingsUseCase
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.domain.validation.SettingsField
import com.example.lab7.domain.validation.SettingsLimits
import com.example.lab7.domain.validation.SettingsValidator
import com.example.lab7.fakes.FakeSettings
import com.example.lab7.fakes.RecordingLogger
import com.example.lab7.fakes.failingFlow
import com.example.lab7.presentation.common.error.ErrorMessageMapper
import com.example.lab7.presentation.settings.SettingsAction
import com.example.lab7.presentation.settings.SettingsEvent
import com.example.lab7.presentation.settings.SettingsViewModel
import com.example.lab7.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val repository = FakeSettings()
    private val logger = RecordingLogger()
    private val validator = SettingsValidator()

    private fun viewModel(repo: SettingsRepository = repository) = SettingsViewModel(
        ObserveSettingsUseCase(repo), ValidateSettingsUseCase(validator), SaveSettingsUseCase(repo, validator),
        ResetSettingsUseCase(repo), ErrorMessageMapper(), logger,
    )

    @Test fun loadsSavedSettingsIntoForm() {
        repository.flow.value = AlertSettings(lampOnBelowLux = 120f, lampOffAtLux = 180f)
        val vm = viewModel()
        val state = vm.state.value
        assertFalse(state.loading)
        assertEquals("120", state.input.lampOnBelow)
        assertFalse(state.dirty)
        assertFalse(state.canSave)
        assertFalse(state.isDefault)
    }

    @Test fun invalidInputBlocksSaveAndShowsFieldErrors() {
        val vm = viewModel()
        vm.onAction(SettingsAction.FieldChanged(SettingsField.LAMP_ON_BELOW, "abc"))
        assertEquals("", vm.state.value.input.lampOnBelow) // літери не потрапляють у поле
        assertEquals(FieldError.Empty, vm.state.value.errors[SettingsField.LAMP_ON_BELOW])
        vm.onAction(SettingsAction.FieldChanged(SettingsField.LAMP_ON_BELOW, "345"))
        assertEquals(
            FieldError.TooCloseTo(SettingsField.LAMP_ON_BELOW, SettingsLimits.MIN_HYSTERESIS),
            vm.state.value.errors[SettingsField.LAMP_OFF_AT],
        )
        assertTrue(vm.state.value.dirty)
        assertFalse(vm.state.value.canSave)
        vm.onAction(SettingsAction.FieldChanged(SettingsField.CONFIRM_SECONDS, "123456789"))
        assertEquals("12345678", vm.state.value.input.confirmSeconds)

        vm.onAction(SettingsAction.Save) // кнопка вимкнена, але дія все одно перевіряється
        assertEquals(SettingsEvent.ShowMessage("Перевірте виділені поля"), runTestFirst(vm))
        assertEquals(AlertSettings(), repository.flow.value)

        vm.onAction(SettingsAction.Discard)
        assertFalse(vm.state.value.dirty)
        assertTrue(vm.state.value.errors.isEmpty())
    }

    @Test fun validChangeIsSavedAndFormNormalized() = runTest {
        val vm = viewModel()
        vm.onAction(SettingsAction.FieldChanged(SettingsField.LAMP_ON_BELOW, "150.0"))
        vm.onAction(SettingsAction.FieldChanged(SettingsField.LAMP_OFF_AT, "200"))
        vm.onAction(SettingsAction.AiEnabledChanged(false))
        vm.onAction(SettingsAction.VibrateChanged(false))
        assertTrue(vm.state.value.canSave)
        vm.onAction(SettingsAction.Save)
        assertEquals(SettingsEvent.ShowMessage("Налаштування збережено"), vm.events.first())
        assertEquals(150f, repository.flow.value.lampOnBelowLux)
        assertFalse(repository.flow.value.aiEnabled)
        assertEquals("150", vm.state.value.input.lampOnBelow)
        assertFalse(vm.state.value.dirty)
        assertFalse(vm.state.value.saving)

        vm.onAction(SettingsAction.ResetDefaults)
        assertEquals(SettingsEvent.ShowMessage("Відновлено стандартні значення"), vm.events.first())
        assertTrue(vm.state.value.isDefault)
        assertEquals("300", vm.state.value.input.lampOnBelow)
    }

    @Test fun editsSurviveExternalUpdate() {
        val vm = viewModel()
        vm.onAction(SettingsAction.FieldChanged(SettingsField.SYNC_INTERVAL_SECONDS, "60"))
        repository.flow.value = AlertSettings(shadowHoldMs = 20_000)
        assertEquals("60", vm.state.value.input.syncIntervalSeconds)
        assertEquals(20_000, vm.state.value.saved.shadowHoldMs)
    }

    @Test fun storageFailuresShowGenericMessageAndAreLogged() = runTest {
        val vm = viewModel()
        repository.fail = IllegalStateException("disk")
        vm.onAction(SettingsAction.FieldChanged(SettingsField.LAMP_ON_BELOW, "200"))
        vm.onAction(SettingsAction.Save)
        assertEquals(SettingsEvent.ShowMessage(ErrorMessageMapper.GENERIC), vm.events.first())
        vm.onAction(SettingsAction.ResetDefaults)
        assertEquals(SettingsEvent.ShowMessage(ErrorMessageMapper.GENERIC), vm.events.first())
        assertEquals(2, logger.errors.size)

        val broken = object : SettingsRepository by repository {
            override val settings: Flow<AlertSettings> = failingFlow(IllegalStateException("corrupt"))
        }
        val failing = viewModel(broken)
        assertEquals(SettingsEvent.ShowMessage(ErrorMessageMapper.GENERIC), failing.events.first())
        assertFalse(failing.state.value.loading)
    }

    private fun runTestFirst(vm: SettingsViewModel): SettingsEvent {
        var event: SettingsEvent? = null
        runTest { event = vm.events.first() }
        return event!!
    }
}

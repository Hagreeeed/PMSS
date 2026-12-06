package com.example.lab7.presentation.settings

import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.domain.validation.SettingsField
import com.example.lab7.domain.validation.SettingsInput

data class SettingsState(
    val loading: Boolean = true,
    val saved: AlertSettings = AlertSettings(),
    val input: SettingsInput = SettingsInput.from(AlertSettings()),
    val errors: Map<SettingsField, FieldError> = emptyMap(),
    val saving: Boolean = false,
) {
    /** Форма відрізняється від збережених значень. */
    val dirty: Boolean get() = input != SettingsInput.from(saved)
    val canSave: Boolean get() = dirty && errors.isEmpty() && !saving && !loading
    val isDefault: Boolean get() = saved == AlertSettings()
}

sealed interface SettingsAction {
    data class FieldChanged(val field: SettingsField, val text: String) : SettingsAction
    data class AiEnabledChanged(val enabled: Boolean) : SettingsAction
    data class VibrateChanged(val enabled: Boolean) : SettingsAction
    data object Save : SettingsAction
    data object Discard : SettingsAction
    data object ResetDefaults : SettingsAction
}

sealed interface SettingsEvent {
    data class ShowMessage(val text: String) : SettingsEvent
}

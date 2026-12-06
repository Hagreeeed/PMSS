package com.example.lab7.domain.validation

import com.example.lab7.domain.model.AlertSettings

sealed interface SettingsValidation {
    data class Valid(val settings: AlertSettings) : SettingsValidation
    data class Invalid(val errors: Map<SettingsField, FieldError>) : SettingsValidation
}

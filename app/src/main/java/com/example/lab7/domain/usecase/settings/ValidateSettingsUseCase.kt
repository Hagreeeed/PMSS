package com.example.lab7.domain.usecase.settings

import com.example.lab7.domain.validation.SettingsInput
import com.example.lab7.domain.validation.SettingsValidation
import com.example.lab7.domain.validation.SettingsValidator

class ValidateSettingsUseCase(private val validator: SettingsValidator) {
    operator fun invoke(input: SettingsInput): SettingsValidation = validator.validate(input)
}

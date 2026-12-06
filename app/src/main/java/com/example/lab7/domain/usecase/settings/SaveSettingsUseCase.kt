package com.example.lab7.domain.usecase.settings

import com.example.lab7.domain.repository.SettingsRepository
import com.example.lab7.domain.validation.SettingsInput
import com.example.lab7.domain.validation.SettingsValidation
import com.example.lab7.domain.validation.SettingsValidator

/** Зберігає налаштування лише тоді, коли вся форма пройшла перевірку. */
class SaveSettingsUseCase(
    private val repository: SettingsRepository,
    private val validator: SettingsValidator,
) {
    suspend operator fun invoke(input: SettingsInput): SettingsValidation {
        val result = validator.validate(input)
        if (result is SettingsValidation.Valid) repository.save(result.settings)
        return result
    }
}

package com.example.lab7.domain.usecase.settings

import com.example.lab7.domain.repository.SettingsRepository

class ResetSettingsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke() = repository.reset()
}

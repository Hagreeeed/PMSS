package com.example.lab7.domain.usecase.settings

import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase(private val repository: SettingsRepository) {
    operator fun invoke(): Flow<AlertSettings> = repository.settings
}

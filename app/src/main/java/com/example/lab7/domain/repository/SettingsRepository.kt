package com.example.lab7.domain.repository

import com.example.lab7.domain.model.AlertSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AlertSettings>
    suspend fun save(settings: AlertSettings)
    suspend fun reset()
}

package com.example.lab7.domain.device

import com.example.lab7.domain.model.SensorSnapshot
import kotlinx.coroutines.flow.Flow

interface SensorSource {
    /** Холодний потік: слухач реєструється при збиранні й знімається при скасуванні. */
    fun readings(): Flow<SensorSnapshot>
}

package com.example.lab7.domain.repository

import com.example.lab7.domain.model.Reading
import kotlinx.coroutines.flow.Flow

interface ReadingRepository {
    fun latest(limit: Int): Flow<List<Reading>>
    fun measurements(limit: Int): Flow<List<Reading>>
    fun events(limit: Int): Flow<List<Reading>>
    val pendingCount: Flow<Int>
    suspend fun save(reading: Reading)

    /** Відправляє невідправлені записи. Повертає кількість підтверджених сервером. */
    suspend fun syncPending(batch: Int = 20): Int
}

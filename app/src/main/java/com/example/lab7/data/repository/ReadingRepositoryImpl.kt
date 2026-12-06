package com.example.lab7.data.repository

import com.example.lab7.data.local.dao.ReadingDao
import com.example.lab7.data.mapper.toDomain
import com.example.lab7.data.mapper.toDto
import com.example.lab7.data.mapper.toEntity
import com.example.lab7.data.remote.api.CloudApi
import com.example.lab7.data.remote.error.networkCall
import com.example.lab7.domain.error.ServerUnavailableException
import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.repository.ReadingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Єдине джерело історії: спершу запис у Room, потім відправка в хмару.
 * Запис позначається synced тільки після підтвердження сервером того самого sampleId.
 */
class ReadingRepositoryImpl(
    private val dao: ReadingDao,
    private val api: CloudApi,
    private val deviceId: String,
    private val keepRecords: Int = 5_000,
) : ReadingRepository {
    private var insertsSinceTrim = 0

    override fun latest(limit: Int): Flow<List<Reading>> =
        dao.observeLatest(limit).distinctUntilChanged().map { list -> list.map { it.toDomain() } }

    override fun measurements(limit: Int): Flow<List<Reading>> =
        dao.observeByKind(isEvent = false, limit).distinctUntilChanged()
            .map { list -> list.map { it.toDomain() }.asReversed() }

    override fun events(limit: Int): Flow<List<Reading>> =
        dao.observeByKind(isEvent = true, limit).distinctUntilChanged().map { list -> list.map { it.toDomain() } }

    override val pendingCount: Flow<Int> = dao.observePendingCount().distinctUntilChanged()

    override suspend fun save(reading: Reading) {
        dao.insert(reading.toEntity())
        if (++insertsSinceTrim >= TRIM_EVERY) {
            insertsSinceTrim = 0
            dao.trimSynced(keepRecords)
        }
    }

    override suspend fun syncPending(batch: Int): Int {
        val pending = dao.pending(batch)
        var confirmed = 0
        for (entity in pending) {
            val response = networkCall { api.upload(entity.toDto(deviceId)) }
            if (!response.isSuccessful) throw ServerUnavailableException(response.code())
            val ack = response.body()
            check(ack?.sampleId == entity.sampleId) { "Сервер не підтвердив ${entity.sampleId}: $ack" }
            dao.markSynced(listOf(entity.sampleId))
            confirmed++
        }
        return confirmed
    }

    private companion object {
        const val TRIM_EVERY = 100
    }
}

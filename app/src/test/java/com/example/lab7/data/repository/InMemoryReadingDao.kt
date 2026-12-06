package com.example.lab7.data.repository

import com.example.lab7.data.local.dao.ReadingDao
import com.example.lab7.data.local.entity.ReadingEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class InMemoryReadingDao : ReadingDao {
    val rows = MutableStateFlow<List<ReadingEntity>>(emptyList())
    var trims = 0
    private var nextId = 1L

    override suspend fun insert(reading: ReadingEntity): Long {
        if (rows.value.any { it.sampleId == reading.sampleId }) return -1
        rows.value = rows.value + reading.copy(id = nextId)
        return nextId++
    }
    override fun observeLatest(limit: Int): Flow<List<ReadingEntity>> = rows.map { it.reversed().take(limit) }
    override fun observeByKind(isEvent: Boolean, limit: Int) = rows.map { l -> l.filter { it.isEvent == isEvent }.reversed().take(limit) }
    override fun observePendingCount() = rows.map { l -> l.count { !it.synced } }
    override suspend fun pending(limit: Int) = rows.value.filter { !it.synced }.take(limit)
    override suspend fun markSynced(sampleIds: List<String>) {
        rows.value = rows.value.map { if (it.sampleId in sampleIds) it.copy(synced = true) else it }
    }
    override suspend fun trimSynced(keep: Int): Int {
        trims++
        val keepIds = rows.value.takeLast(keep).map { it.id }.toSet()
        val before = rows.value.size
        rows.value = rows.value.filter { !it.synced || it.id in keepIds }
        return before - rows.value.size
    }
}

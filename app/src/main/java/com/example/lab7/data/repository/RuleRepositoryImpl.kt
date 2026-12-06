package com.example.lab7.data.repository

import com.example.lab7.data.local.dao.RuleDao
import com.example.lab7.data.mapper.toDomain
import com.example.lab7.data.mapper.toEntity
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.repository.RuleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RuleRepositoryImpl(private val dao: RuleDao) : RuleRepository {
    override val rules: Flow<List<SmartRule>> = dao.observeAll().map { list -> list.mapNotNull { it.toDomain() } }
    override suspend fun upsert(rule: SmartRule) = dao.upsert(rule.toEntity())
    override suspend fun delete(id: Long) = dao.delete(id)
}

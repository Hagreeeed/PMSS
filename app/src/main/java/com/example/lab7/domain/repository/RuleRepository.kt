package com.example.lab7.domain.repository

import com.example.lab7.domain.model.SmartRule
import kotlinx.coroutines.flow.Flow

interface RuleRepository {
    val rules: Flow<List<SmartRule>>
    suspend fun upsert(rule: SmartRule)
    suspend fun delete(id: Long)
}

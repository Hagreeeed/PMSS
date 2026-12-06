package com.example.lab7.data.repository

import com.example.lab7.data.local.dao.RuleDao
import com.example.lab7.data.local.entity.RuleEntity
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SmartRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RuleRepositoryImplTest {
    private class InMemoryRuleDao : RuleDao {
        val rows = MutableStateFlow(listOf(RuleEntity(9, "BROKEN", "LESS", 1f, "VIBRATE", true)))
        override fun observeAll(): Flow<List<RuleEntity>> = rows
        override suspend fun upsert(rule: RuleEntity) {
            val stored = if (rule.id == 0L) rule.copy(id = (rows.value.maxOf { it.id }) + 1) else rule
            rows.value = rows.value.filter { it.id != stored.id } + stored
        }
        override suspend fun delete(id: Long) {
            rows.value = rows.value.filter { it.id != id }
        }
    }

    @Test fun storesRulesAndSkipsBrokenRows() = runTest {
        val dao = InMemoryRuleDao()
        val repo = RuleRepositoryImpl(dao)
        assertEquals(emptyList<SmartRule>(), repo.rules.first())
        repo.upsert(SmartRule(metric = RuleMetric.LUX, operator = RuleOperator.LESS, threshold = 50f, action = RuleAction.LAMP_ON))
        val stored = repo.rules.first().single()
        assertEquals(10L, stored.id)
        repo.delete(10)
        assertEquals(1, dao.rows.value.size)
    }
}

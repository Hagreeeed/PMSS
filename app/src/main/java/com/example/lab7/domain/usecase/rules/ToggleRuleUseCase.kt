package com.example.lab7.domain.usecase.rules

import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.repository.RuleRepository

class ToggleRuleUseCase(private val repository: RuleRepository) {
    suspend operator fun invoke(rule: SmartRule) = repository.upsert(rule.copy(enabled = !rule.enabled))
}

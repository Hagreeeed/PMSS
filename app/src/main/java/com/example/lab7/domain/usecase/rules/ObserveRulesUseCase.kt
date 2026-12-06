package com.example.lab7.domain.usecase.rules

import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.repository.RuleRepository
import kotlinx.coroutines.flow.Flow

class ObserveRulesUseCase(private val repository: RuleRepository) {
    operator fun invoke(): Flow<List<SmartRule>> = repository.rules
}

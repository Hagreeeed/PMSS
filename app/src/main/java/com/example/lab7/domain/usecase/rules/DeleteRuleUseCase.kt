package com.example.lab7.domain.usecase.rules

import com.example.lab7.domain.repository.RuleRepository

class DeleteRuleUseCase(private val repository: RuleRepository) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}

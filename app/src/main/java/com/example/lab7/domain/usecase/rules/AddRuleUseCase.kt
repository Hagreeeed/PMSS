package com.example.lab7.domain.usecase.rules

import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.repository.RuleRepository
import com.example.lab7.domain.validation.RuleValidator
import kotlinx.coroutines.flow.first

/** Додає правило після перевірки порога, дублікатів і загальної кількості правил. */
class AddRuleUseCase(
    private val repository: RuleRepository,
    private val validator: RuleValidator,
) {
    suspend operator fun invoke(metric: RuleMetric, operator: RuleOperator, thresholdText: String, action: RuleAction): AddRuleResult {
        val threshold = when (val result = validator.validateThreshold(thresholdText, metric)) {
            is RuleValidator.ThresholdResult.Invalid -> return AddRuleResult.InvalidThreshold(result.error)
            is RuleValidator.ThresholdResult.Valid -> result.value
        }
        val rule = SmartRule(metric = metric, operator = operator, threshold = threshold, action = action)
        val existing = repository.rules.first()
        if (existing.any { it.sameAs(rule) }) return AddRuleResult.Duplicate
        if (existing.size >= MAX_RULES) return AddRuleResult.LimitReached
        repository.upsert(rule)
        return AddRuleResult.Added(rule)
    }

    companion object {
        const val MAX_RULES = 20
    }
}

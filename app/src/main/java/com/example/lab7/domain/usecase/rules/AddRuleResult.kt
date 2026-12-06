package com.example.lab7.domain.usecase.rules

import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.validation.FieldError

sealed interface AddRuleResult {
    data class Added(val rule: SmartRule) : AddRuleResult
    data class InvalidThreshold(val error: FieldError) : AddRuleResult
    data object Duplicate : AddRuleResult
    data object LimitReached : AddRuleResult
}

package com.example.lab7.presentation.rules

import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.validation.FieldError

data class RulesState(
    val rules: List<SmartRule> = emptyList(),
    val activeIds: Set<Long> = emptySet(),
    val metric: RuleMetric = RuleMetric.LUX,
    val operator: RuleOperator = RuleOperator.LESS,
    val threshold: String = "",
    val action: RuleAction = RuleAction.VIBRATE,
    val thresholdError: FieldError? = null,
    val saving: Boolean = false,
)

sealed interface RulesAction {
    data class SelectMetric(val metric: RuleMetric) : RulesAction
    data class SelectOperator(val operator: RuleOperator) : RulesAction
    data class ThresholdChanged(val text: String) : RulesAction
    data class SelectAction(val action: RuleAction) : RulesAction
    data object Add : RulesAction
    data class Toggle(val rule: SmartRule) : RulesAction
    data class Delete(val rule: SmartRule) : RulesAction
}

sealed interface RulesEvent {
    data class ShowMessage(val text: String) : RulesEvent
}

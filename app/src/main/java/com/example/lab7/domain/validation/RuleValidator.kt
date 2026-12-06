package com.example.lab7.domain.validation

import com.example.lab7.domain.model.RuleMetric

/** Поріг правила: число з не більше ніж одним знаком після коми в межах метрики. */
class RuleValidator {
    fun validateThreshold(text: String, metric: RuleMetric): ThresholdResult {
        val allowNegative = metric.min < 0f
        return when (val parsed = NumberInput.parse(text, allowNegative = allowNegative, maxDecimals = 1)) {
            is NumberInput.Result.Error -> ThresholdResult.Invalid(parsed.error)
            is NumberInput.Result.Value ->
                if (parsed.value in metric.min..metric.max) ThresholdResult.Valid(parsed.value)
                else ThresholdResult.Invalid(FieldError.OutOfRange(metric.min, metric.max))
        }
    }

    sealed interface ThresholdResult {
        data class Valid(val value: Float) : ThresholdResult
        data class Invalid(val error: FieldError) : ThresholdResult
    }
}

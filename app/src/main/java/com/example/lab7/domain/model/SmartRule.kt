package com.example.lab7.domain.model

import java.util.Locale

/** Користувацький сценарій «якщо метрика > / < поріг, то дія». */
data class SmartRule(
    val id: Long = 0,
    val metric: RuleMetric,
    val operator: RuleOperator,
    val threshold: Float,
    val action: RuleAction,
    val enabled: Boolean = true,
) {
    val title: String
        get() = "Якщо ${metric.label} ${operator.symbol} ${formatNumber(threshold)} ${metric.unit} → ${action.label}"

    /** Два правила з однаковою умовою і дією вважаються дублікатами. */
    fun sameAs(other: SmartRule): Boolean =
        metric == other.metric && operator == other.operator && threshold == other.threshold && action == other.action
}

fun formatNumber(value: Float): String =
    if (value % 1f == 0f) value.toLong().toString() else String.format(Locale.US, "%.1f", value)

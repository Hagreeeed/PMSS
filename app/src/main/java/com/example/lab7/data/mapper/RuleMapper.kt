package com.example.lab7.data.mapper

import com.example.lab7.data.local.entity.RuleEntity
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SmartRule

/** Рядок з невідомим значенням enum (наприклад, після даунгрейду) пропускається. */
fun RuleEntity.toDomain(): SmartRule? {
    return SmartRule(
    id = id,
    metric = RuleMetric.entries.firstOrNull { it.name == metric } ?: return null,
    operator = RuleOperator.entries.firstOrNull { it.name == operator } ?: return null,
    threshold = threshold.takeIf { it.isFinite() } ?: return null,
    action = RuleAction.entries.firstOrNull { it.name == action } ?: return null,
    enabled = enabled,
    )
}

fun SmartRule.toEntity() = RuleEntity(id, metric.name, operator.name, threshold, action.name, enabled)

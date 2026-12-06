package com.example.lab7.presentation.rules.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.formatNumber
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.text.toText
import com.example.lab7.presentation.rules.RulesAction
import com.example.lab7.presentation.rules.RulesState
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Конструктор правила: «Якщо [метрика] [> / <] [поріг], то [дія]». */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuleEditorCard(state: RulesState, onAction: (RulesAction) -> Unit, modifier: Modifier = Modifier) {
    SectionCard("Нове правило", modifier = modifier, icon = Icons.Outlined.AddCircleOutline) {
        Text("Якщо", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RuleMetric.entries.forEach { metric ->
                FilterChip(state.metric == metric, { onAction(RulesAction.SelectMetric(metric)) }, { Text(metric.label) })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RuleOperator.entries.forEach { op ->
                FilterChip(state.operator == op, { onAction(RulesAction.SelectOperator(op)) }, { Text(op.symbol) })
            }
            OutlinedTextField(
                value = state.threshold,
                onValueChange = { onAction(RulesAction.ThresholdChanged(it)) },
                label = { Text("Поріг, ${state.metric.unit}") },
                placeholder = { Text("${formatNumber(state.metric.min)}…${formatNumber(state.metric.max)}") },
                isError = state.thresholdError != null,
                supportingText = state.thresholdError?.let { error -> { Text(error.toText(state.metric.unit)) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onAction(RulesAction.Add) }),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        Text("то", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RuleAction.entries.forEach { action ->
                FilterChip(state.action == action, { onAction(RulesAction.SelectAction(action)) }, { Text(action.label) })
            }
        }
        Button(onClick = { onAction(RulesAction.Add) }, enabled = !state.saving, modifier = Modifier.fillMaxWidth()) {
            Text("Додати правило")
        }
    }
}

@Preview
@Composable
private fun RuleEditorCardPreview() {
    LightTrackerTheme { RuleEditorCard(RulesState(threshold = "5000", metric = RuleMetric.LUX), onAction = {}) }
}

@Preview
@Composable
private fun RuleEditorCardErrorPreview() {
    LightTrackerTheme {
        RuleEditorCard(
            RulesState(threshold = "500000", metric = RuleMetric.LUX, thresholdError = FieldError.OutOfRange(0f, 100_000f)),
            onAction = {},
        )
    }
}

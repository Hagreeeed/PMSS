package com.example.lab7.presentation.rules.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.presentation.common.components.StatusBadge
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.example.lab7.presentation.theme.StatusColors

@Composable
fun RuleItem(rule: SmartRule, active: Boolean, onToggle: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(rule.title, style = MaterialTheme.typography.bodyMedium)
                when {
                    !rule.enabled -> StatusBadge("вимкнено", StatusColors.Neutral)
                    active -> StatusBadge("умова виконується", StatusColors.Warning)
                    else -> StatusBadge("очікує", StatusColors.Ok)
                }
            }
            Switch(checked = rule.enabled, onCheckedChange = { onToggle() })
            IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, contentDescription = "Видалити правило") }
        }
    }
}

@Preview
@Composable
private fun RuleItemPreview() {
    LightTrackerTheme { RuleItem(PreviewData.rules.first(), active = true, onToggle = {}, onDelete = {}) }
}

@Preview
@Composable
private fun RuleItemDisabledPreview() {
    LightTrackerTheme { RuleItem(PreviewData.rules.last(), active = false, onToggle = {}, onDelete = {}) }
}

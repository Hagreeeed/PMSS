package com.example.lab7.presentation.dashboard.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.SystemState
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.dashboard.DashboardAction
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.example.lab7.presentation.theme.StatusColors

/** Лампа (актуатор ЛР4): стан, причина, режим і ручні кнопки. */
@Composable
fun LampControlCard(system: SystemState, onAction: (DashboardAction) -> Unit, modifier: Modifier = Modifier) {
    val manual = system.mode == ControlMode.MANUAL
    SectionCard("Лампа", modifier = modifier, icon = Icons.Outlined.Lightbulb) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LampIndicator(system.lampOn)
            Column(Modifier.weight(1f)) {
                Text(if (system.lampOn) "Увімкнена" else "Вимкнена", style = MaterialTheme.typography.titleLarge)
                Text(system.lampReason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        ModeSelector(system.mode, onSelect = { onAction(DashboardAction.SetMode(it)) })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { onAction(DashboardAction.Lamp(true)) }, enabled = manual) { Text("Увімкнути") }
            OutlinedButton(onClick = { onAction(DashboardAction.Lamp(false)) }, enabled = manual) { Text("Вимкнути") }
            OutlinedButton(onClick = { onAction(DashboardAction.TestVibration) }) {
                Icon(Icons.Outlined.Vibration, contentDescription = "Тест вібрації", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun LampIndicator(on: Boolean) {
    val color by animateColorAsState(if (on) StatusColors.LampOn else MaterialTheme.colorScheme.surfaceContainerHighest, label = "lamp")
    Box(Modifier.size(56.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
        Icon(
            if (on) Icons.Filled.Lightbulb else Icons.Outlined.Lightbulb,
            contentDescription = null,
            tint = if (on) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(30.dp),
        )
    }
}

@Preview
@Composable
private fun LampControlCardOnPreview() {
    LightTrackerTheme { LampControlCard(PreviewData.critical, onAction = {}) }
}

@Preview
@Composable
private fun LampControlCardManualPreview() {
    LightTrackerTheme { LampControlCard(PreviewData.normal.copy(mode = ControlMode.MANUAL), onAction = {}) }
}

package com.example.lab7.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.CloudStatus
import com.example.lab7.domain.model.ble.BlePhase
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.components.StatusBadge
import com.example.lab7.presentation.common.format.formatTime
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.common.status.bleColor
import com.example.lab7.presentation.common.status.cloudColor
import com.example.lab7.presentation.dashboard.DashboardAction
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Хмара (ЛР3) і BLE-хаб (ЛР2) одним блоком. */
@Composable
fun ConnectionStatusCard(cloud: CloudStatus, blePhase: BlePhase, onAction: (DashboardAction) -> Unit, modifier: Modifier = Modifier) {
    SectionCard("Зв'язок", modifier = modifier, icon = Icons.Outlined.Hub) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Хмара · Pending: ${cloud.pending}", style = MaterialTheme.typography.titleSmall)
                Text(
                    cloud.message + (cloud.lastSyncAt?.let { " · ${formatTime(it)}" } ?: ""),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusBadge(cloud.phase.name, cloudColor(cloud.phase))
        }
        OutlinedButton(onClick = { onAction(DashboardAction.SyncNow) }) { Text("Синхронізувати") }
        HorizontalDivider()
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("BLE-хаб", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            StatusBadge(blePhase.name, bleColor(blePhase))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { onAction(DashboardAction.ConnectHub) }, enabled = blePhase == BlePhase.DISCONNECTED) {
                Text("Підключити")
            }
            OutlinedButton(onClick = { onAction(DashboardAction.DisconnectHub) }, enabled = blePhase != BlePhase.DISCONNECTED) {
                Text("Відключити")
            }
        }
    }
}

@Preview
@Composable
private fun ConnectionStatusCardPreview() {
    LightTrackerTheme { ConnectionStatusCard(PreviewData.normal.cloud, BlePhase.CONNECTED, onAction = {}) }
}

@Preview
@Composable
private fun ConnectionStatusCardOfflinePreview() {
    LightTrackerTheme { ConnectionStatusCard(PreviewData.critical.cloud, BlePhase.DISCONNECTED, onAction = {}) }
}

package com.example.lab7.presentation.connection.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.ble.BlePhase
import com.example.lab7.domain.model.ble.BleState
import com.example.lab7.domain.model.ble.HubAction
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.components.StatusBadge
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.connection.ConnectionAction
import com.example.lab7.presentation.common.status.bleColor
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Mock BLE-хаб (ЛР2): пошук, підключення, Read / Notify і імітація перешкоди. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BleHubCard(ble: BleState, onAction: (ConnectionAction) -> Unit, modifier: Modifier = Modifier) {
    val connected = ble.phase == BlePhase.CONNECTED
    SectionCard("Mock BLE-хаб", modifier = modifier, icon = Icons.Outlined.Bluetooth, trailing = { StatusBadge(ble.phase.name, bleColor(ble.phase)) }) {
        if (ble.phase.isBusy) LinearProgressIndicator(Modifier.fillMaxWidth())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { onAction(ConnectionAction.Hub(HubAction.SCAN)) }, enabled = ble.phase == BlePhase.DISCONNECTED) { Text("Пошук") }
            FilledTonalButton(
                onClick = { onAction(ConnectionAction.Hub(HubAction.CONNECT)) },
                enabled = ble.phase == BlePhase.DISCONNECTED && ble.devices.isNotEmpty(),
            ) { Text("Підключити") }
            OutlinedButton(onClick = { onAction(ConnectionAction.Hub(HubAction.DISCONNECT)) }, enabled = ble.phase != BlePhase.DISCONNECTED) {
                Text("Відключити")
            }
        }
        ble.devices.forEach {
            Text("${it.name} · ${it.address} · RSSI ${it.rssi} dBm", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onAction(ConnectionAction.Hub(HubAction.READ)) }, enabled = connected) { Text("Read") }
            OutlinedButton(onClick = { onAction(ConnectionAction.ToggleNotifications) }, enabled = connected) {
                Text(if (ble.notificationsEnabled) "Notify ON" else "Notify OFF")
            }
            OutlinedButton(onClick = { onAction(ConnectionAction.Hub(HubAction.INTERFERENCE)) }, enabled = connected) { Text("Перешкода") }
        }
        Text("Read: ${ble.lastRead}", style = MaterialTheme.typography.bodySmall)
        Text("Notify: ${ble.lastNotification}", style = MaterialTheme.typography.bodySmall)
    }
}

@Preview
@Composable
private fun BleHubCardPreview() {
    LightTrackerTheme { BleHubCard(PreviewData.ble, onAction = {}) }
}

@Preview
@Composable
private fun BleHubCardScanningPreview() {
    LightTrackerTheme { BleHubCard(BleState(phase = BlePhase.SCANNING), onAction = {}) }
}

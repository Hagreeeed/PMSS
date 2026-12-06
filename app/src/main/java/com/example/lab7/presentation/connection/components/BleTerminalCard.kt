package com.example.lab7.presentation.connection.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.domain.model.ble.BleLogEntry
import com.example.lab7.presentation.common.components.EmptyState
import com.example.lab7.presentation.common.components.LogLine
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Термінал BLE: останні пакети, новіші зверху. */
@Composable
fun BleTerminalCard(logs: List<BleLogEntry>, modifier: Modifier = Modifier, visible: Int = 12) {
    SectionCard("Термінал BLE", modifier = modifier, icon = Icons.Outlined.Terminal) {
        if (logs.isEmpty()) EmptyState("Пакетів ще не було")
        logs.asReversed().take(visible).forEach { LogLine("${it.time} [${it.direction}] ${it.message}") }
    }
}

@Preview
@Composable
private fun BleTerminalCardPreview() {
    LightTrackerTheme { BleTerminalCard(PreviewData.ble.logs) }
}

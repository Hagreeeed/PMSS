package com.example.lab7.presentation.connection.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.domain.model.CloudStatus
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.components.StatusBadge
import com.example.lab7.presentation.common.format.formatTime
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.common.status.cloudColor
import com.example.lab7.presentation.theme.LightTrackerTheme

/** REST-хмара (ЛР3) і команди хаба в режимі REMOTE (ЛР4). */
@Composable
fun CloudSyncCard(
    cloud: CloudStatus,
    hubUrl: String,
    mode: ControlMode,
    remoteStatus: String,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard("Хмара (REST)", modifier = modifier, icon = Icons.Outlined.CloudSync, trailing = { StatusBadge(cloud.phase.name, cloudColor(cloud.phase)) }) {
        Text("${hubUrl}readings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Мережа: ${if (cloud.online) "є" else "немає"} · Pending: ${cloud.pending}", style = MaterialTheme.typography.bodyMedium)
        Text(cloud.message + (cloud.lastSyncAt?.let { " · ${formatTime(it)}" } ?: ""), style = MaterialTheme.typography.bodySmall)
        if (mode == ControlMode.REMOTE) Text("Команди хаба: $remoteStatus", style = MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick = onSyncNow) { Text("Синхронізувати зараз") }
    }
}

@Preview
@Composable
private fun CloudSyncCardPreview() {
    LightTrackerTheme {
        CloudSyncCard(PreviewData.normal.cloud, "http://127.0.0.1:8787/", ControlMode.REMOTE, "Команда #3: ON", onSyncNow = {})
    }
}

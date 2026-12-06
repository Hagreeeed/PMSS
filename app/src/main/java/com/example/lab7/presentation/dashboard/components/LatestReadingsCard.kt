package com.example.lab7.presentation.dashboard.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.domain.model.Reading
import com.example.lab7.presentation.common.components.EmptyState
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.theme.LightTrackerTheme

@Composable
fun LatestReadingsCard(latest: List<Reading>, modifier: Modifier = Modifier) {
    SectionCard("Останні записи в БД", modifier = modifier, icon = Icons.Outlined.Storage) {
        if (latest.isEmpty()) EmptyState("Записів ще немає")
        latest.forEach { ReadingRow(it) }
        Text("Зелена точка: запис підтверджено хмарою", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview
@Composable
private fun LatestReadingsCardPreview() {
    LightTrackerTheme { LatestReadingsCard(PreviewData.readings.takeLast(5).reversed()) }
}

@Preview
@Composable
private fun LatestReadingsCardEmptyPreview() {
    LightTrackerTheme { LatestReadingsCard(emptyList()) }
}

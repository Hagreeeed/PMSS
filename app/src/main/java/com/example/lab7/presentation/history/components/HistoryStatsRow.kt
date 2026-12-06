package com.example.lab7.presentation.history.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.usecase.history.HistorySummary
import com.example.lab7.presentation.common.components.MetricTile
import com.example.lab7.presentation.common.format.formatLux
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Мінімум, середнє і максимум освітленості для вибраного діапазону. */
@Composable
fun HistoryStatsRow(summary: HistorySummary, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricTile("Мінімум", formatLux(summary.minLux), Modifier.weight(1f))
        MetricTile(
            "Середнє", formatLux(summary.averageLux), Modifier.weight(1f),
            container = MaterialTheme.colorScheme.primaryContainer, content = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        MetricTile("Максимум", formatLux(summary.maxLux), Modifier.weight(1f))
    }
}

@Preview
@Composable
private fun HistoryStatsRowPreview() {
    LightTrackerTheme { HistoryStatsRow(HistorySummary(minLux = 158f, maxLux = 612f, averageLux = 431.4f)) }
}

package com.example.lab7.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.Reading
import com.example.lab7.presentation.common.components.StatusDot
import com.example.lab7.presentation.common.format.formatLux
import com.example.lab7.presentation.common.format.formatTime
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.example.lab7.presentation.theme.MonoStyle
import com.example.lab7.presentation.theme.StatusColors

/** Один запис з Room. Зелена точка: сервер підтвердив запис. */
@Composable
fun ReadingRow(reading: Reading, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusDot(if (reading.synced) StatusColors.Ok else StatusColors.Neutral, size = 9.dp)
        Text(formatTime(reading.timestamp), style = MonoStyle)
        Text("${formatLux(reading.lux)} лк", style = MonoStyle)
        Text(
            reading.event ?: reading.lightClass?.label ?: "—",
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReadingRowPreview() {
    LightTrackerTheme { ReadingRow(PreviewData.events.first()) }
}

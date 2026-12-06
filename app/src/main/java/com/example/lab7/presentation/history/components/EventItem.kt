package com.example.lab7.presentation.history.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.Reading
import com.example.lab7.presentation.common.components.StatusDot
import com.example.lab7.presentation.common.format.formatLux
import com.example.lab7.presentation.common.format.formatTime
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.example.lab7.presentation.theme.StatusColors

/** Подія з історії: ввімкнення лампи або спрацювання правила. */
@Composable
fun EventItem(event: Reading, modifier: Modifier = Modifier) {
    val isLamp = event.event?.startsWith("Лампа") == true
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                if (isLamp) Icons.Outlined.Lightbulb else Icons.Outlined.Bolt,
                contentDescription = null,
                tint = if (isLamp) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(24.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(event.event.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                Text("${formatTime(event.timestamp)} · ${formatLux(event.lux)} лк", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusDot(if (event.synced) StatusColors.Ok else StatusColors.Neutral, size = 9.dp)
        }
    }
}

@Preview
@Composable
private fun EventItemPreview() {
    LightTrackerTheme { EventItem(PreviewData.events.first()) }
}

package com.example.lab7.presentation.dashboard.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.domain.model.SystemState
import com.example.lab7.domain.model.formatNumber
import com.example.lab7.presentation.common.format.formatLux
import com.example.lab7.presentation.common.format.formatPercent
import com.example.lab7.presentation.common.format.formatSeconds
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.example.lab7.presentation.theme.StatusColors

/** Головна картка: стан системи, освітленість після фільтра, висновок AI і поточні пороги. */
@Composable
fun LightHeroCard(system: SystemState, onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    val gradient = when {
        !system.running -> StatusColors.StoppedGradient
        system.critical -> StatusColors.CriticalGradient
        else -> StatusColors.NormalGradient
    }
    val start by animateColorAsState(gradient[0], label = "heroStart")
    val end by animateColorAsState(gradient[1], label = "heroEnd")
    Box(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.linearGradient(listOf(start, end)))
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HeroStatus(system)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(formatLux(system.filteredLux), style = MaterialTheme.typography.displayLarge, color = Color.White)
                Text(" лк", style = MaterialTheme.typography.titleLarge, color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 10.dp))
            }
            Text(
                "Датчик: ${formatLux(system.sensors.lux)} лк · відфільтровано викидів: ${system.filteredSpikes}",
                style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f),
            )
            AiLine(system)
            ThresholdChip(system, onOpenSettings)
        }
    }
}

@Composable
private fun HeroStatus(system: SystemState) {
    val (icon, text) = when {
        !system.running -> Icons.Filled.PauseCircle to "Моніторинг зупинено"
        system.critical -> Icons.Filled.Warning to "Критичний стан"
        else -> Icons.Filled.CheckCircle to "Стан у нормі"
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        Text(text.uppercase(), style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AiLine(system: SystemState) {
    val prediction = system.prediction
    when {
        system.modelError -> Text("AI недоступний: працює лише пороговий режим", color = Color.White, style = MaterialTheme.typography.bodyMedium)
        !system.settings.aiEnabled -> Text("AI вимкнено в налаштуваннях", color = Color.White, style = MaterialTheme.typography.bodyMedium)
        prediction == null -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("AI: збираємо вікно ${system.windowFill} / ${system.windowSize}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(
                progress = { system.windowFill / system.windowSize.toFloat() },
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f),
            )
        }
        else -> Text(
            "AI: ${prediction.lightClass.label} · ${formatPercent(prediction.confidence)}",
            color = Color.White, style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun ThresholdChip(system: SystemState, onOpenSettings: () -> Unit) {
    val settings = system.settings
    Surface(
        color = Color.White.copy(alpha = 0.18f),
        contentColor = Color.White,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = Modifier.clip(MaterialTheme.shapes.extraLarge).clickable(onClick = onOpenSettings),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Outlined.Tune, contentDescription = "Змінити пороги", modifier = Modifier.size(16.dp))
            Text(
                "ON < ${formatNumber(settings.lampOnBelowLux)} · OFF ≥ ${formatNumber(settings.lampOffAtLux)} лк · ${formatSeconds(settings.confirmMs)}",
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Preview
@Composable
private fun LightHeroCardNormalPreview() {
    LightTrackerTheme { LightHeroCard(PreviewData.normal, onOpenSettings = {}) }
}

@Preview
@Composable
private fun LightHeroCardCriticalPreview() {
    LightTrackerTheme { LightHeroCard(PreviewData.critical, onOpenSettings = {}) }
}

@Preview
@Composable
private fun LightHeroCardWarmingUpPreview() {
    LightTrackerTheme { LightHeroCard(PreviewData.warmingUp, onOpenSettings = {}) }
}

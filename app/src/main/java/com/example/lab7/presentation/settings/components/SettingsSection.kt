package com.example.lab7.presentation.settings.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.theme.LightTrackerTheme

@Composable
fun SettingsSection(
    title: String,
    description: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    SectionCard(title, modifier = modifier, icon = icon) {
        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Preview
@Composable
private fun SettingsSectionPreview() {
    LightTrackerTheme {
        SettingsSection("Пороги освітленості", "Коли вмикати й вимикати лампу", Icons.Outlined.LightMode) {
            Text("…")
        }
    }
}

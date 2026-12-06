package com.example.lab7.presentation.connection.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.presentation.common.components.EmptyState
import com.example.lab7.presentation.common.components.LogLine
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Журнал рішень системи (той самий текст іде в Logcat з тегом LightSystem у debug-збірці). */
@Composable
fun SystemLogCard(log: List<String>, modifier: Modifier = Modifier) {
    SectionCard("Журнал системи", modifier = modifier, icon = Icons.AutoMirrored.Outlined.ListAlt) {
        if (log.isEmpty()) EmptyState("Журнал порожній")
        log.forEach { LogLine(it) }
    }
}

@Preview
@Composable
private fun SystemLogCardPreview() {
    LightTrackerTheme { SystemLogCard(PreviewData.normal.log) }
}

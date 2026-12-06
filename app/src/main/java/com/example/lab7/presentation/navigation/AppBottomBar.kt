package com.example.lab7.presentation.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.presentation.theme.LightTrackerTheme

@Composable
fun AppBottomBar(selected: Destination, onSelect: (Destination) -> Unit) {
    NavigationBar {
        Destination.entries.filter { it.inBottomBar }.forEach { destination ->
            NavigationBarItem(
                selected = selected == destination,
                onClick = { onSelect(destination) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(destination.label, maxLines = 1) },
            )
        }
    }
}

@Preview
@Composable
private fun AppBottomBarPreview() {
    LightTrackerTheme { AppBottomBar(Destination.DASHBOARD, onSelect = {}) }
}

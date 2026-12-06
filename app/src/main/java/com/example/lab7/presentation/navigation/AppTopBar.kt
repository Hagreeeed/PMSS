package com.example.lab7.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.presentation.theme.LightTrackerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(destination: Destination, onBack: () -> Unit, onOpenSettings: () -> Unit) {
    TopAppBar(
        title = { Text(destination.title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (!destination.inBottomBar) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад") }
            }
        },
        actions = {
            if (destination.inBottomBar) {
                IconButton(onClick = onOpenSettings) { Icon(Icons.Outlined.Settings, contentDescription = "Налаштування") }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Preview
@Composable
private fun AppTopBarPreview() {
    LightTrackerTheme { AppTopBar(Destination.DASHBOARD, onBack = {}, onOpenSettings = {}) }
}

@Preview
@Composable
private fun AppTopBarSettingsPreview() {
    LightTrackerTheme { AppTopBar(Destination.SETTINGS, onBack = {}, onOpenSettings = {}) }
}

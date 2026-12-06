package com.example.lab7.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class Destination(val label: String, val title: String, val icon: ImageVector, val inBottomBar: Boolean = true) {
    DASHBOARD("Панель", "Light Exposure Tracker", Icons.Outlined.Dashboard),
    HISTORY("Історія", "Історія освітленості", Icons.AutoMirrored.Outlined.ShowChart),
    RULES("Правила", "Smart-сценарії", Icons.Outlined.Rule),
    CONNECTION("Зв'язок", "BLE-хаб і хмара", Icons.Outlined.Hub),
    SENSORS("Датчики", "Датчики", Icons.Outlined.Sensors),
    SETTINGS("Налаштування", "Налаштування тривоги", Icons.Outlined.Settings, inBottomBar = false),
}

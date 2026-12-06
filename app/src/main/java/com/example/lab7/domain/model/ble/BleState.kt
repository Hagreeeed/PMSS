package com.example.lab7.domain.model.ble

data class BleState(
    val phase: BlePhase = BlePhase.DISCONNECTED,
    val devices: List<BleDevice> = emptyList(),
    val notificationsEnabled: Boolean = false,
    val lastRead: String = "—",
    val lastNotification: String = "—",
    val logs: List<BleLogEntry> = emptyList(),
)

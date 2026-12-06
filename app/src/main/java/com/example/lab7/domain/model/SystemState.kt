package com.example.lab7.domain.model

/** Знімок усієї системи, який бачать екрани. */
data class SystemState(
    val running: Boolean = false,
    val sensors: SensorSnapshot = SensorSnapshot(),
    val filteredLux: Float? = null,
    val windowFill: Int = 0,
    val windowSize: Int = 20,
    val prediction: Prediction? = null,
    val modelError: Boolean = false,
    val critical: Boolean = false,
    val mode: ControlMode = ControlMode.AUTO,
    val lampOn: Boolean = false,
    val lampReason: String = "Очікування датчика",
    val activeRules: List<SmartRule> = emptyList(),
    val recordIntervalMs: Long = 2_000,
    val cloud: CloudStatus = CloudStatus(),
    val remoteStatus: String = "—",
    val storageError: Boolean = false,
    val filteredSpikes: Int = 0,
    val settings: AlertSettings = AlertSettings(),
    val log: List<String> = emptyList(),
)

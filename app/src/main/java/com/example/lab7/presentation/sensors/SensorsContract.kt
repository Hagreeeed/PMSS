package com.example.lab7.presentation.sensors

import com.example.lab7.domain.model.SensorSnapshot

/** ЛР1: сирі значення датчиків для перегляду. */
data class SensorsState(
    val running: Boolean = false,
    val sensors: SensorSnapshot = SensorSnapshot(),
    val tilt: TiltPosition = TiltPosition(0f, 0f),
)

/** Екран лише показує дані, дій користувача на ньому немає. */
sealed interface SensorsAction

sealed interface SensorsEvent

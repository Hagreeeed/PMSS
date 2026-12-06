package com.example.lab7.domain.model

/** Останні значення з датчиків. null означає, що датчик ще нічого не надіслав. */
data class SensorSnapshot(
    val lux: Float? = null,
    val acceleration: Acceleration? = null,
    val lightAvailable: Boolean = false,
    val accelerometerAvailable: Boolean = false,
)

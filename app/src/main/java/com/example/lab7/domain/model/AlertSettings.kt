package com.example.lab7.domain.model

/**
 * Параметри тривоги, які користувач змінює на екрані «Налаштування».
 * Значення за замовчуванням збігаються з порогами з попередніх лабораторних.
 */
data class AlertSettings(
    val lampOnBelowLux: Float = 300f,
    val lampOffAtLux: Float = 350f,
    val confirmMs: Long = 1_000,
    val aiEnabled: Boolean = true,
    val aiMinConfidence: Float = 0.8f,
    val shadowHoldMs: Long = 10_000,
    val vibrateOnAlert: Boolean = true,
    val syncIntervalMs: Long = 5_000,
)

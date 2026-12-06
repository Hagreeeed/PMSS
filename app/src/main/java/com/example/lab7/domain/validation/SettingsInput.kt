package com.example.lab7.domain.validation

import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.model.formatNumber

/** Значення форми налаштувань у тому вигляді, як їх ввів користувач. */
data class SettingsInput(
    val lampOnBelow: String,
    val lampOffAt: String,
    val confirmSeconds: String,
    val aiConfidencePercent: String,
    val shadowHoldSeconds: String,
    val syncIntervalSeconds: String,
    val aiEnabled: Boolean,
    val vibrateOnAlert: Boolean,
) {
    fun text(field: SettingsField): String = when (field) {
        SettingsField.LAMP_ON_BELOW -> lampOnBelow
        SettingsField.LAMP_OFF_AT -> lampOffAt
        SettingsField.CONFIRM_SECONDS -> confirmSeconds
        SettingsField.AI_CONFIDENCE_PERCENT -> aiConfidencePercent
        SettingsField.SHADOW_HOLD_SECONDS -> shadowHoldSeconds
        SettingsField.SYNC_INTERVAL_SECONDS -> syncIntervalSeconds
    }

    fun with(field: SettingsField, text: String): SettingsInput = when (field) {
        SettingsField.LAMP_ON_BELOW -> copy(lampOnBelow = text)
        SettingsField.LAMP_OFF_AT -> copy(lampOffAt = text)
        SettingsField.CONFIRM_SECONDS -> copy(confirmSeconds = text)
        SettingsField.AI_CONFIDENCE_PERCENT -> copy(aiConfidencePercent = text)
        SettingsField.SHADOW_HOLD_SECONDS -> copy(shadowHoldSeconds = text)
        SettingsField.SYNC_INTERVAL_SECONDS -> copy(syncIntervalSeconds = text)
    }

    companion object {
        fun from(settings: AlertSettings) = SettingsInput(
            lampOnBelow = formatNumber(settings.lampOnBelowLux),
            lampOffAt = formatNumber(settings.lampOffAtLux),
            confirmSeconds = formatNumber(settings.confirmMs / 1000f),
            aiConfidencePercent = formatNumber(settings.aiMinConfidence * 100f),
            shadowHoldSeconds = formatNumber(settings.shadowHoldMs / 1000f),
            syncIntervalSeconds = formatNumber(settings.syncIntervalMs / 1000f),
            aiEnabled = settings.aiEnabled,
            vibrateOnAlert = settings.vibrateOnAlert,
        )
    }
}

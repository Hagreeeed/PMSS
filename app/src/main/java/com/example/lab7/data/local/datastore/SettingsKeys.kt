package com.example.lab7.data.local.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey

/** Ключі DataStore для налаштувань тривоги. */
object SettingsKeys {
    val LAMP_ON_BELOW = floatPreferencesKey("lamp_on_below_lux")
    val LAMP_OFF_AT = floatPreferencesKey("lamp_off_at_lux")
    val CONFIRM_MS = longPreferencesKey("confirm_ms")
    val AI_ENABLED = booleanPreferencesKey("ai_enabled")
    val AI_MIN_CONFIDENCE = floatPreferencesKey("ai_min_confidence")
    val SHADOW_HOLD_MS = longPreferencesKey("shadow_hold_ms")
    val VIBRATE_ON_ALERT = booleanPreferencesKey("vibrate_on_alert")
    val SYNC_INTERVAL_MS = longPreferencesKey("sync_interval_ms")
}

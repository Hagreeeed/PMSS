package com.example.lab7.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.LogTags
import com.example.lab7.data.local.datastore.SettingsKeys
import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.repository.SettingsRepository
import com.example.lab7.domain.validation.SettingsValidator
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Налаштування в DataStore. Якщо файл пошкоджений або значення не проходять перевірку,
 * система працює зі значеннями за замовчуванням, а не падає.
 */
class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val validator: SettingsValidator,
    private val logger: AppLogger,
) : SettingsRepository {
    private val defaults = AlertSettings()

    override val settings: Flow<AlertSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                logger.e(LogTags.SYSTEM, "Не вдалося прочитати налаштування", error)
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map(::read)
        .distinctUntilChanged()

    override suspend fun save(settings: AlertSettings) {
        require(validator.isValid(settings)) { "Налаштування не пройшли перевірку: $settings" }
        dataStore.edit { prefs ->
            prefs[SettingsKeys.LAMP_ON_BELOW] = settings.lampOnBelowLux
            prefs[SettingsKeys.LAMP_OFF_AT] = settings.lampOffAtLux
            prefs[SettingsKeys.CONFIRM_MS] = settings.confirmMs
            prefs[SettingsKeys.AI_ENABLED] = settings.aiEnabled
            prefs[SettingsKeys.AI_MIN_CONFIDENCE] = settings.aiMinConfidence
            prefs[SettingsKeys.SHADOW_HOLD_MS] = settings.shadowHoldMs
            prefs[SettingsKeys.VIBRATE_ON_ALERT] = settings.vibrateOnAlert
            prefs[SettingsKeys.SYNC_INTERVAL_MS] = settings.syncIntervalMs
        }
    }

    override suspend fun reset() {
        dataStore.edit { it.clear() }
    }

    private fun read(prefs: Preferences): AlertSettings {
        val stored = AlertSettings(
            lampOnBelowLux = prefs[SettingsKeys.LAMP_ON_BELOW] ?: defaults.lampOnBelowLux,
            lampOffAtLux = prefs[SettingsKeys.LAMP_OFF_AT] ?: defaults.lampOffAtLux,
            confirmMs = prefs[SettingsKeys.CONFIRM_MS] ?: defaults.confirmMs,
            aiEnabled = prefs[SettingsKeys.AI_ENABLED] ?: defaults.aiEnabled,
            aiMinConfidence = prefs[SettingsKeys.AI_MIN_CONFIDENCE] ?: defaults.aiMinConfidence,
            shadowHoldMs = prefs[SettingsKeys.SHADOW_HOLD_MS] ?: defaults.shadowHoldMs,
            vibrateOnAlert = prefs[SettingsKeys.VIBRATE_ON_ALERT] ?: defaults.vibrateOnAlert,
            syncIntervalMs = prefs[SettingsKeys.SYNC_INTERVAL_MS] ?: defaults.syncIntervalMs,
        )
        if (validator.isValid(stored)) return stored
        logger.w(LogTags.SYSTEM, "Збережені налаштування некоректні, використовуються стандартні: $stored")
        return defaults
    }
}

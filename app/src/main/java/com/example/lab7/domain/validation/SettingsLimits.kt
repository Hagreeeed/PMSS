package com.example.lab7.domain.validation

/**
 * Межі, у яких налаштування мають сенс. Наприклад, поріг ON понад 10 000 лк вмикав би лампу
 * навіть при денному світлі, а підтвердження 0 с повернуло б «мерехтіння» біля порога.
 */
object SettingsLimits {
    val lampOnBelow = 10f..10_000f
    val lampOffAt = 20f..20_000f

    /** Мінімальний гістерезис між OFF і ON, лк. */
    const val MIN_HYSTERESIS = 10f
    val confirmSeconds = 0.2f..10f
    val aiConfidencePercent = 50f..99f
    val shadowHoldSeconds = 1f..120f
    val syncIntervalSeconds = 2f..300f

    /** Більше символів в одному полі не потрібно для жодного діапазону. */
    const val MAX_INPUT_LENGTH = 8

    fun rangeOf(field: SettingsField): ClosedFloatingPointRange<Float> = when (field) {
        SettingsField.LAMP_ON_BELOW -> lampOnBelow
        SettingsField.LAMP_OFF_AT -> lampOffAt
        SettingsField.CONFIRM_SECONDS -> confirmSeconds
        SettingsField.AI_CONFIDENCE_PERCENT -> aiConfidencePercent
        SettingsField.SHADOW_HOLD_SECONDS -> shadowHoldSeconds
        SettingsField.SYNC_INTERVAL_SECONDS -> syncIntervalSeconds
    }
}

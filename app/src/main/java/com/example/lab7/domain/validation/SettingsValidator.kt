package com.example.lab7.domain.validation

import com.example.lab7.domain.model.AlertSettings
import kotlin.math.roundToLong

/** Перевіряє форму налаштувань: формат числа, діапазон і зв'язок між порогами ON/OFF. */
class SettingsValidator {
    fun validate(input: SettingsInput): SettingsValidation {
        val errors = mutableMapOf<SettingsField, FieldError>()
        val values = mutableMapOf<SettingsField, Float>()
        for (field in SettingsField.entries) {
            val decimals = if (field == SettingsField.AI_CONFIDENCE_PERCENT) 0 else 1
            when (val parsed = NumberInput.parse(input.text(field), maxDecimals = decimals)) {
                is NumberInput.Result.Error -> errors[field] = parsed.error
                is NumberInput.Result.Value -> {
                    val range = SettingsLimits.rangeOf(field)
                    if (parsed.value in range) values[field] = parsed.value
                    else errors[field] = FieldError.OutOfRange(range.start, range.endInclusive)
                }
            }
        }
        val on = values[SettingsField.LAMP_ON_BELOW]
        val off = values[SettingsField.LAMP_OFF_AT]
        if (on != null && off != null && off - on < SettingsLimits.MIN_HYSTERESIS) {
            errors[SettingsField.LAMP_OFF_AT] = FieldError.TooCloseTo(SettingsField.LAMP_ON_BELOW, SettingsLimits.MIN_HYSTERESIS)
        }
        if (errors.isNotEmpty()) return SettingsValidation.Invalid(errors)
        return SettingsValidation.Valid(
            AlertSettings(
                lampOnBelowLux = values.getValue(SettingsField.LAMP_ON_BELOW),
                lampOffAtLux = values.getValue(SettingsField.LAMP_OFF_AT),
                confirmMs = (values.getValue(SettingsField.CONFIRM_SECONDS) * 1000).roundToLong(),
                aiEnabled = input.aiEnabled,
                aiMinConfidence = values.getValue(SettingsField.AI_CONFIDENCE_PERCENT) / 100f,
                shadowHoldMs = (values.getValue(SettingsField.SHADOW_HOLD_SECONDS) * 1000).roundToLong(),
                vibrateOnAlert = input.vibrateOnAlert,
                syncIntervalMs = (values.getValue(SettingsField.SYNC_INTERVAL_SECONDS) * 1000).roundToLong(),
            ),
        )
    }

    /** Те саме для вже збережених значень: захищає від пошкодженого сховища. */
    fun isValid(settings: AlertSettings): Boolean {
        fun ok(field: SettingsField, value: Float) = value.isFinite() && value in SettingsLimits.rangeOf(field)
        return ok(SettingsField.LAMP_ON_BELOW, settings.lampOnBelowLux) &&
            ok(SettingsField.LAMP_OFF_AT, settings.lampOffAtLux) &&
            settings.lampOffAtLux - settings.lampOnBelowLux >= SettingsLimits.MIN_HYSTERESIS &&
            ok(SettingsField.CONFIRM_SECONDS, settings.confirmMs / 1000f) &&
            ok(SettingsField.AI_CONFIDENCE_PERCENT, settings.aiMinConfidence * 100f) &&
            ok(SettingsField.SHADOW_HOLD_SECONDS, settings.shadowHoldMs / 1000f) &&
            ok(SettingsField.SYNC_INTERVAL_SECONDS, settings.syncIntervalMs / 1000f)
    }
}

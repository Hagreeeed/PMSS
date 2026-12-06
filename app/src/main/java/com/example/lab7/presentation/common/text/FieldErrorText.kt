package com.example.lab7.presentation.common.text

import com.example.lab7.domain.model.formatNumber
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.domain.validation.SettingsField

/** Повідомлення під полем вводу. */
fun FieldError.toText(unit: String = ""): String {
    val suffix = if (unit.isEmpty()) "" else " $unit"
    return when (this) {
        FieldError.Empty -> "Введіть значення"
        FieldError.NotANumber -> "Потрібне число, наприклад 120 або 0,5"
        FieldError.TooManyDecimals -> "Забагато знаків після коми"
        is FieldError.OutOfRange -> "Від ${formatNumber(min)} до ${formatNumber(max)}$suffix"
        is FieldError.TooCloseTo -> "Має бути більше за ${field.shortName()} щонайменше на ${formatNumber(minGap)}$suffix"
    }
}

private fun SettingsField.shortName(): String = when (this) {
    SettingsField.LAMP_ON_BELOW -> "поріг увімкнення"
    SettingsField.LAMP_OFF_AT -> "поріг вимкнення"
    SettingsField.CONFIRM_SECONDS -> "час підтвердження"
    SettingsField.AI_CONFIDENCE_PERCENT -> "упевненість AI"
    SettingsField.SHADOW_HOLD_SECONDS -> "утримання"
    SettingsField.SYNC_INTERVAL_SECONDS -> "інтервал синхронізації"
}

package com.example.lab7.presentation.settings.components

import com.example.lab7.domain.model.formatNumber
import com.example.lab7.domain.validation.SettingsField
import com.example.lab7.domain.validation.SettingsLimits

/** Підписи полів налаштувань. */
data class SettingsFieldUi(val label: String, val unit: String, val hint: String)

fun SettingsField.ui(): SettingsFieldUi {
    val range = SettingsLimits.rangeOf(this)
    val bounds = "${formatNumber(range.start)}–${formatNumber(range.endInclusive)}"
    return when (this) {
        SettingsField.LAMP_ON_BELOW -> SettingsFieldUi("Увімкнути лампу нижче", "лк", "Критичний стан, $bounds лк")
        SettingsField.LAMP_OFF_AT -> SettingsFieldUi(
            "Вимкнути лампу від", "лк",
            "Щонайменше на ${formatNumber(SettingsLimits.MIN_HYSTERESIS)} лк вище за поріг увімкнення",
        )
        SettingsField.CONFIRM_SECONDS -> SettingsFieldUi("Час підтвердження", "с", "Скільки умова має триматися, $bounds с")
        SettingsField.AI_CONFIDENCE_PERCENT -> SettingsFieldUi("Мінімальна впевненість AI", "%", "Нижчі прогнози ігноруються, $bounds %")
        SettingsField.SHADOW_HOLD_SECONDS -> SettingsFieldUi("Утримання після затемнення", "с", "Скільки горить лампа після AI-тривоги, $bounds с")
        SettingsField.SYNC_INTERVAL_SECONDS -> SettingsFieldUi("Інтервал синхронізації", "с", "Як часто відправляти записи в хмару, $bounds с")
    }
}

package com.example.lab7.domain.validation

/** Причина, чому введене значення не прийнято. */
sealed interface FieldError {
    data object Empty : FieldError
    data object NotANumber : FieldError
    data object TooManyDecimals : FieldError
    data class OutOfRange(val min: Float, val max: Float) : FieldError
    data class TooCloseTo(val field: SettingsField, val minGap: Float) : FieldError
}

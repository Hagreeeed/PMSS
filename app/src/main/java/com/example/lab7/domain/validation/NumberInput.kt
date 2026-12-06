package com.example.lab7.domain.validation

/**
 * Розбір числа, яке користувач ввів текстом. Приймає «12», «12.5», «12,5», «-3» (якщо дозволено).
 * Відкидає порожній рядок, «NaN», «Infinity», «1e5», зайві символи і понад [maxDecimals] знаки після коми.
 */
object NumberInput {
    private val pattern = Regex("""^(-?)(\d{1,7})(?:[.,](\d+))?$""")

    fun parse(text: String, allowNegative: Boolean = false, maxDecimals: Int = 1): Result {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return Result.Error(FieldError.Empty)
        if (trimmed.length > SettingsLimits.MAX_INPUT_LENGTH) return Result.Error(FieldError.NotANumber)
        val match = pattern.matchEntire(trimmed) ?: return Result.Error(FieldError.NotANumber)
        val (sign, _, decimals) = match.destructured
        if (sign.isNotEmpty() && !allowNegative) return Result.Error(FieldError.NotANumber)
        if (decimals.length > maxDecimals) return Result.Error(FieldError.TooManyDecimals)
        val value = trimmed.replace(',', '.').toFloat()
        return Result.Value(value)
    }

    /** Відсікає символи, які не можуть бути частиною числа, і обрізає довжину. */
    fun sanitize(text: String, allowNegative: Boolean = false): String =
        text.filter { it in '0'..'9' || it == '.' || it == ',' || (allowNegative && it == '-') }
            .take(SettingsLimits.MAX_INPUT_LENGTH)

    sealed interface Result {
        data class Value(val value: Float) : Result
        data class Error(val error: FieldError) : Result
    }
}

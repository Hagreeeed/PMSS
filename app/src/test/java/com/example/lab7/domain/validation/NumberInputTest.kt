package com.example.lab7.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Test

class NumberInputTest {
    private fun value(text: String, negative: Boolean = false, decimals: Int = 1) =
        (NumberInput.parse(text, negative, decimals) as NumberInput.Result.Value).value

    private fun error(text: String, negative: Boolean = false, decimals: Int = 1) =
        (NumberInput.parse(text, negative, decimals) as NumberInput.Result.Error).error

    @Test fun acceptsDotCommaAndSpaces() {
        assertEquals(300f, value("300"))
        assertEquals(0.5f, value("0,5"))
        assertEquals(12.5f, value(" 12.5 "))
        assertEquals(-3f, value("-3", negative = true))
    }

    @Test fun rejectsEverythingThatIsNotAPlainNumber() {
        assertEquals(FieldError.Empty, error(""))
        assertEquals(FieldError.Empty, error("   "))
        for (bad in listOf("abc", "NaN", "Infinity", "1e5", "1..2", ".5", "5.", "--1", "1,2,3", "+5", "0x10", "١٢")) {
            assertEquals(bad, FieldError.NotANumber, error(bad))
        }
        assertEquals(FieldError.NotANumber, error("-3"))
        assertEquals(FieldError.NotANumber, error("123456789"))
        assertEquals(FieldError.TooManyDecimals, error("1.25"))
        assertEquals(FieldError.TooManyDecimals, error("80.5", decimals = 0))
    }

    @Test fun sanitizeRemovesForeignCharactersAndCapsLength() {
        assertEquals("12.5", NumberInput.sanitize("1a2.5лк"))
        assertEquals("5", NumberInput.sanitize("-5"))
        assertEquals("-5", NumberInput.sanitize("-5", allowNegative = true))
        assertEquals("12345678", NumberInput.sanitize("1234567890"))
    }
}

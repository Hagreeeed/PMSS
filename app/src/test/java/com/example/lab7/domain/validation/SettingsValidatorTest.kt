package com.example.lab7.domain.validation

import com.example.lab7.domain.model.AlertSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsValidatorTest {
    private val validator = SettingsValidator()
    private val defaults = SettingsInput.from(AlertSettings())

    private fun errors(input: SettingsInput) = (validator.validate(input) as SettingsValidation.Invalid).errors

    @Test fun defaultsRoundTripThroughForm() {
        assertEquals("300", defaults.lampOnBelow)
        assertEquals("1", defaults.confirmSeconds)
        assertEquals("80", defaults.aiConfidencePercent)
        val result = validator.validate(defaults)
        assertEquals(SettingsValidation.Valid(AlertSettings()), result)
    }

    @Test fun customValuesAreConvertedToUnits() {
        val input = defaults.copy(lampOnBelow = "150", lampOffAt = "200,5", confirmSeconds = "0.5",
            aiConfidencePercent = "90", shadowHoldSeconds = "30", syncIntervalSeconds = "60", aiEnabled = false, vibrateOnAlert = false)
        val settings = (validator.validate(input) as SettingsValidation.Valid).settings
        assertEquals(AlertSettings(150f, 200.5f, 500, false, 0.9f, 30_000, false, 60_000), settings)
    }

    @Test fun offThresholdMustBeAboveOnWithGap() {
        assertEquals(
            FieldError.TooCloseTo(SettingsField.LAMP_ON_BELOW, SettingsLimits.MIN_HYSTERESIS),
            errors(defaults.copy(lampOffAt = "305"))[SettingsField.LAMP_OFF_AT],
        )
        assertTrue(SettingsField.LAMP_OFF_AT in errors(defaults.copy(lampOnBelow = "500", lampOffAt = "400")))
        assertTrue(validator.validate(defaults.copy(lampOffAt = "310")) is SettingsValidation.Valid)
    }

    @Test fun everyFieldChecksItsRange() {
        for (field in SettingsField.entries) {
            val range = SettingsLimits.rangeOf(field)
            val tooBig = defaults.with(field, "9999999")
            assertEquals(field.name, FieldError.OutOfRange(range.start, range.endInclusive), errors(tooBig)[field])
            assertTrue(field in errors(defaults.with(field, "")))
            assertEquals("", defaults.with(field, "").text(field))
        }
        assertTrue(SettingsField.CONFIRM_SECONDS in errors(defaults.copy(confirmSeconds = "0")))
    }

    @Test fun storedSettingsAreCheckedToo() {
        assertTrue(validator.isValid(AlertSettings()))
        assertFalse(validator.isValid(AlertSettings(lampOnBelowLux = Float.NaN)))
        assertFalse(validator.isValid(AlertSettings(lampOnBelowLux = 345f)))
        assertFalse(validator.isValid(AlertSettings(syncIntervalMs = 0)))
        assertFalse(validator.isValid(AlertSettings(aiMinConfidence = 1.5f)))
    }
}

package com.example.lab7.domain.validation

import com.example.lab7.domain.model.RuleMetric
import org.junit.Assert.assertEquals
import org.junit.Test

class RuleValidatorTest {
    private val validator = RuleValidator()

    @Test fun luxThresholdMustBeNonNegativeAndBounded() {
        assertEquals(RuleValidator.ThresholdResult.Valid(5_000f), validator.validateThreshold("5000", RuleMetric.LUX))
        assertEquals(RuleValidator.ThresholdResult.Invalid(FieldError.NotANumber), validator.validateThreshold("-1", RuleMetric.LUX))
        assertEquals(
            RuleValidator.ThresholdResult.Invalid(FieldError.OutOfRange(0f, 100_000f)),
            validator.validateThreshold("500000", RuleMetric.LUX),
        )
    }

    @Test fun accelerationAllowsNegativeValues() {
        assertEquals(RuleValidator.ThresholdResult.Valid(-9.8f), validator.validateThreshold("-9,8", RuleMetric.ACCEL_Z))
        assertEquals(
            RuleValidator.ThresholdResult.Invalid(FieldError.OutOfRange(-40f, 40f)),
            validator.validateThreshold("41", RuleMetric.ACCEL_X),
        )
        assertEquals(RuleValidator.ThresholdResult.Invalid(FieldError.Empty), validator.validateThreshold("", RuleMetric.ACCEL_Y))
    }
}

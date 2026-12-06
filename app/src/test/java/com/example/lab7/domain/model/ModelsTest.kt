package com.example.lab7.domain.model

import com.example.lab7.domain.model.ble.BlePhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {
    @Test fun ruleTitleAndDuplicateCheck() {
        val rule = SmartRule(1, RuleMetric.LUX, RuleOperator.GREATER, 5_000f, RuleAction.BLE_ALERT)
        assertEquals("Якщо Освітленість > 5000 лк → сигнал на BLE-хаб", rule.title)
        assertTrue(rule.sameAs(rule.copy(id = 7, enabled = false)))
        assertFalse(rule.sameAs(rule.copy(threshold = 4_999f)))
    }

    @Test fun formatNumberDropsTrailingZero() {
        assertEquals("10", formatNumber(10f))
        assertEquals("2.5", formatNumber(2.5f))
        assertEquals("-3", formatNumber(-3f))
    }

    @Test fun predictionIsAcceptedOnlyAboveConfidence() {
        val prediction = Prediction(LightClass.SHADOW, listOf(0.1f, 0.1f, 0.8f))
        assertEquals(0.8f, prediction.confidence)
        assertEquals(LightClass.SHADOW, prediction.accepted(0.8f))
        assertNull(prediction.accepted(0.9f))
    }

    @Test fun accelerationMagnitudeAndReadingKind() {
        assertEquals(5f, Acceleration(3f, 4f, 0f).magnitude)
        val reading = Reading(sampleId = "a", timestamp = 1, rawLux = 1f, lux = 1f, lightClass = null, confidence = null)
        assertFalse(reading.isEvent)
        assertTrue(reading.copy(event = "Лампа ON").isEvent)
    }

    @Test fun blePhaseFlags() {
        assertTrue(BlePhase.CONNECTED.isConnected)
        assertTrue(BlePhase.DATA_TRANSFER.isConnected && BlePhase.DATA_TRANSFER.isBusy)
        assertFalse(BlePhase.DISCONNECTED.isConnected || BlePhase.DISCONNECTED.isBusy)
        assertTrue(BlePhase.SCANNING.isBusy && BlePhase.CONNECTING.isBusy)
    }
}

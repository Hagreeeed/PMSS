package com.example.lab7.domain.engine

import com.example.lab7.domain.model.Acceleration
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SensorSnapshot
import com.example.lab7.domain.model.SmartRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnginesTest {
    @Test fun medianFilterDropsShortSpikeButKeepsStep() {
        val filter = MedianFilter(9)
        repeat(9) { filter.add(500f) }
        // три викиди поспіль у вікні з дев'яти значень не змінюють медіану
        repeat(3) { assertEquals(500f, filter.add(20f)) }
        assertEquals(500f, filter.add(500f))
        // стійкий перехід проходить після половини вікна
        val after = (1..9).map { filter.add(100f) }
        assertEquals(100f, after.last())
        filter.reset()
        assertEquals(7f, filter.add(7f))
    }

    @Test(expected = IllegalArgumentException::class)
    fun medianFilterNeedsOddSize() {
        MedianFilter(4)
    }

    @Test fun spikeMonitorReportsAbsorbedSpikeButNotRealStep() {
        val filter = MedianFilter(9)
        val monitor = SpikeMonitor()
        fun feed(raw: Float) = monitor.update(raw, filter.add(raw))
        repeat(9) { assertNull(feed(500f)) }
        repeat(3) { assertNull(feed(20f)) }
        val spike = feed(500f)
        assertEquals(20f, spike!!.peakLux)
        assertEquals(3, spike.ticks)
        // перехід на новий рівень не вважається викидом
        val results = (1..9).map { feed(100f) }
        assertTrue(results.all { it == null })
        monitor.reset()
        assertNull(monitor.update(500f, 500f))
    }

    @Test fun decisionUsesHysteresisAndConfirmation() {
        val engine = DecisionEngine(onBelow = 300f, offAt = 350f, confirmMs = 1_000)
        assertFalse(engine.evaluate(250f, now = 0).lowLight)
        assertTrue(engine.evaluate(250f, now = 500).reason.startsWith("Перевірка"))
        assertFalse(engine.evaluate(250f, now = 999).lowLight)
        assertTrue(engine.evaluate(250f, now = 1_000).lowLight)
        // 320 лк між порогами: стан не змінюється
        assertTrue(engine.evaluate(320f, now = 5_000).lowLight)
        assertTrue(engine.evaluate(400f, now = 6_000).lowLight)
        val off = engine.evaluate(400f, now = 7_000)
        assertFalse(off.lowLight)
        assertEquals("Достатньо світла: ≥ 350 лк", off.reason)
        assertEquals("300–350 лк: стан без змін", engine.evaluate(320f, now = 8_000).reason)
    }

    @Test fun shortDipDoesNotSwitchDecision() {
        val engine = DecisionEngine(confirmMs = 1_000)
        engine.evaluate(500f, 0)
        engine.evaluate(100f, 100)
        assertFalse(engine.evaluate(500f, 600).lowLight)
        assertFalse(engine.evaluate(100f, 700).lowLight)
        assertFalse(engine.evaluate(100f, 1_600).lowLight)
    }

    @Test fun invalidLuxResetsDecision() {
        val engine = DecisionEngine(confirmMs = 0)
        assertTrue(engine.evaluate(100f, 0).lowLight)
        for (bad in listOf(null, Float.NaN, -5f, Float.POSITIVE_INFINITY)) {
            val decision = engine.evaluate(bad, 10)
            assertFalse(decision.lowLight)
            assertEquals("Немає даних датчика", decision.reason)
        }
    }

    @Test fun reconfiguredThresholdsApplyImmediately() {
        val engine = DecisionEngine(confirmMs = 0)
        assertFalse(engine.evaluate(500f, 0).lowLight)
        engine.configure(onBelow = 800f, offAt = 900f, confirmMs = 0)
        assertTrue(engine.evaluate(500f, 1).lowLight)
        assertEquals("Мало світла: < 800 лк", engine.evaluate(500f, 2).reason)
        assertEquals(800f, engine.onBelow)
        assertEquals(900f, engine.offAt)
    }

    @Test fun invalidThresholdsAreRejected() {
        val engine = DecisionEngine()
        for ((on, off) in listOf(400f to 300f, 300f to 300f, -1f to 50f, Float.NaN to 10f)) {
            assertTrue(runCatching { engine.configure(on, off, 1_000) }.isFailure)
        }
        assertTrue(runCatching { engine.configure(100f, 200f, -1) }.isFailure)
        assertEquals(300f, engine.onBelow)
    }

    @Test fun ruleFiresOnceWhenConditionBecomesTrue() {
        val rule = SmartRule(1, RuleMetric.ACCEL_X, RuleOperator.GREATER, 10f, RuleAction.VIBRATE)
        val engine = RuleEngine()
        fun at(x: Float) = engine.evaluate(listOf(rule), 500f, SensorSnapshot(acceleration = Acceleration(x, 0f, 9.8f)))
        assertTrue(at(5f).fired.isEmpty())
        assertEquals(listOf(rule), at(12f).fired)
        assertTrue(at(13f).fired.isEmpty())
        assertEquals(listOf(rule), at(13f).active)
        assertTrue(at(4f).active.isEmpty())
        assertEquals(listOf(rule), at(11f).fired)
        engine.reset()
        assertEquals(listOf(rule), at(11f).fired)
    }

    @Test fun ruleMetricsReadMatchingAxis() {
        val engine = RuleEngine()
        val sensors = SensorSnapshot(acceleration = Acceleration(1f, -20f, 30f))
        val rules = listOf(
            SmartRule(1, RuleMetric.ACCEL_Y, RuleOperator.LESS, -10f, RuleAction.VIBRATE),
            SmartRule(2, RuleMetric.ACCEL_Z, RuleOperator.GREATER, 25f, RuleAction.BLE_ALERT),
            SmartRule(3, RuleMetric.LUX, RuleOperator.LESS, 100f, RuleAction.LAMP_ON),
        )
        assertEquals(listOf(1L, 2L, 3L), engine.evaluate(rules, 50f, sensors).active.map { it.id })
    }

    @Test fun disabledRuleAndMissingValueAreIgnored() {
        val engine = RuleEngine()
        val disabled = SmartRule(1, RuleMetric.LUX, RuleOperator.LESS, 100f, RuleAction.VIBRATE, enabled = false)
        val needsAccel = SmartRule(2, RuleMetric.ACCEL_Z, RuleOperator.GREATER, 0f, RuleAction.VIBRATE)
        assertTrue(engine.evaluate(listOf(disabled, needsAccel), 10f, SensorSnapshot()).active.isEmpty())
    }

    @Test fun lightWindowNormalizesAndKeepsOrder() {
        val window = LightWindow(3)
        assertFalse(window.full)
        assertEquals(0f, window.maxLux())
        assertTrue(runCatching { window.snapshot() }.isFailure)
        window.add(0f); window.add(200_000f); window.add(500_000f); window.add(10f)
        assertTrue(window.full)
        assertEquals(500_000f, window.maxLux())
        val snapshot = window.snapshot()
        assertEquals(1f, snapshot[0], 0.0001f)
        assertEquals(1f, snapshot[1], 0.0001f) // значення понад 200 000 обрізається
        assertTrue(snapshot[2] in 0.1f..0.3f)
        window.clear()
        assertEquals(0, window.count)
    }
}

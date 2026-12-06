package com.example.lab7.presentation.common.preview

import com.example.lab7.domain.model.Acceleration
import com.example.lab7.domain.model.CloudStatus
import com.example.lab7.domain.model.LightClass
import com.example.lab7.domain.model.Prediction
import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.model.RuleAction
import com.example.lab7.domain.model.RuleMetric
import com.example.lab7.domain.model.RuleOperator
import com.example.lab7.domain.model.SensorSnapshot
import com.example.lab7.domain.model.SmartRule
import com.example.lab7.domain.model.SyncPhase
import com.example.lab7.domain.model.SystemState
import com.example.lab7.domain.model.ble.BleLogEntry
import com.example.lab7.domain.model.ble.BlePhase
import com.example.lab7.domain.model.ble.BleState

/** Тестові дані для @Preview. */
object PreviewData {
    private const val NOW = 1_764_000_000_000L

    val sensors = SensorSnapshot(lux = 512f, acceleration = Acceleration(0.4f, 9.7f, 0.6f), lightAvailable = true, accelerometerAvailable = true)

    val normal = SystemState(
        running = true,
        sensors = sensors,
        filteredLux = 498.6f,
        windowFill = 20,
        prediction = Prediction(LightClass.STABLE, listOf(0.97f, 0.02f, 0.01f)),
        lampReason = "Достатньо світла: ≥ 350 лк",
        cloud = CloudStatus(online = true, phase = SyncPhase.SYNCED, pending = 0, lastSyncAt = NOW, message = "Відправлено: 4"),
        filteredSpikes = 2,
        log = listOf("12:04:10  Моніторинг запущено", "12:04:12  Нові пороги: ON < 300 лк, OFF ≥ 350 лк"),
    )

    val critical = normal.copy(
        sensors = sensors.copy(lux = 140f),
        filteredLux = 142.3f,
        prediction = Prediction(LightClass.SHADOW, listOf(0.02f, 0.05f, 0.93f)),
        critical = true,
        lampOn = true,
        lampReason = "Мало світла: < 300 лк",
        cloud = CloudStatus(online = false, phase = SyncPhase.OFFLINE, pending = 14, message = "Немає мережі: записи чекають у Room"),
    )

    val warmingUp = normal.copy(prediction = null, windowFill = 9, filteredLux = 505f)

    val readings = List(24) { i ->
        Reading(
            id = i.toLong(), sampleId = "s$i", timestamp = NOW - (24 - i) * 2_000L,
            rawLux = 480f + i * 6, lux = if (i in 15..18) 160f else 470f + i * 5,
            lightClass = if (i in 15..18) LightClass.SHADOW else LightClass.STABLE, confidence = 0.95f, synced = i < 20,
        )
    }

    val events = listOf(
        Reading(id = 100, sampleId = "e1", timestamp = NOW - 20_000, rawLux = 150f, lux = 160f, lightClass = LightClass.SHADOW,
            confidence = 0.93f, event = "Лампа ON: Мало світла: < 300 лк", synced = true),
        Reading(id = 101, sampleId = "e2", timestamp = NOW - 60_000, rawLux = 520f, lux = 520f, lightClass = LightClass.STABLE,
            confidence = 0.97f, event = "Правило: Якщо Прискорення X > 10 м/с² → вібрація"),
    )

    val rules = listOf(
        SmartRule(1, RuleMetric.ACCEL_X, RuleOperator.GREATER, 10f, RuleAction.VIBRATE),
        SmartRule(2, RuleMetric.LUX, RuleOperator.GREATER, 5_000f, RuleAction.BLE_ALERT, enabled = false),
    )

    val ble = BleState(
        phase = BlePhase.CONNECTED,
        devices = listOf(com.example.lab7.data.ble.BleProfile.DEVICE),
        lastRead = "L:0.0;T:500;LAMP:1;A:0",
        logs = listOf(
            BleLogEntry(1, "12:04:01", "STATE", "Connected; service discovered"),
            BleLogEntry(2, "12:04:05", "TX", "WRITE ← LAMP:ON"),
            BleLogEntry(3, "12:04:05", "RX", "ACK:LAMP"),
        ),
    )
}

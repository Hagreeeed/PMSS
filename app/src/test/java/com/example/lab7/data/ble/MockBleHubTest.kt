package com.example.lab7.data.ble

import com.example.lab7.domain.model.ble.BlePhase
import com.example.lab7.fakes.RecordingLogger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MockBleHubTest {
    private fun TestScope.connected(): MockBleHub {
        val ble = MockBleHub(this)
        ble.scan(); advanceTimeBy(2_000); runCurrent()
        ble.connect(); advanceTimeBy(800); runCurrent()
        assertEquals(BlePhase.CONNECTED, ble.state.value.phase)
        return ble
    }

    @Test fun scannerFindsHubOnlyAfterTwoSeconds() = runTest {
        val ble = MockBleHub(this)
        ble.scan()
        assertEquals(BlePhase.SCANNING, ble.state.value.phase)
        ble.scan() // повторний пошук під час пошуку відхиляється
        advanceTimeBy(1_999)
        assertTrue(ble.state.value.devices.isEmpty())
        advanceTimeBy(1); runCurrent()
        assertEquals(listOf(BleProfile.DEVICE), ble.state.value.devices)
        assertEquals(BlePhase.DISCONNECTED, ble.state.value.phase)
    }

    @Test fun writeReadAndNotifyPreserveProtocolValues() = runTest {
        val logger = RecordingLogger()
        val ble = MockBleHub(this, logger = logger)
        ble.scan(); advanceTimeBy(2_000); runCurrent()
        ble.connect(); advanceTimeBy(800); runCurrent()
        ble.setNotifications(true); advanceTimeBy(350); runCurrent()
        ble.send("LUX:420.0"); advanceTimeBy(350); runCurrent()
        assertEquals("L:420.0;T:500;LAMP:0;A:0", ble.state.value.lastNotification)
        ble.send("SET:800"); advanceTimeBy(350); runCurrent()
        ble.readData(); advanceTimeBy(350); runCurrent()
        assertEquals("L:420.0;T:800;LAMP:0;A:0", ble.state.value.lastRead)
        assertTrue(ble.state.value.logs.any { it.message == "ACK:LUX" })
        ble.setNotifications(false); advanceTimeBy(350); runCurrent()
        assertFalse(ble.state.value.notificationsEnabled)
        assertTrue(logger.messages.any { it.startsWith("RX") })
    }

    @Test fun disconnectCancelsScanAndConnection() = runTest {
        val ble = MockBleHub(this)
        ble.scan(); advanceTimeBy(500); ble.disconnect()
        advanceTimeBy(3_000); runCurrent()
        assertTrue(ble.state.value.devices.isEmpty())
        ble.scan(); advanceTimeBy(2_000); runCurrent()
        ble.connect(); advanceTimeBy(100); ble.disconnect()
        advanceTimeBy(1_000); runCurrent()
        assertEquals(BlePhase.DISCONNECTED, ble.state.value.phase)
        assertFalse(ble.state.value.logs.any { it.message.startsWith("Connected;") })
    }

    @Test fun lostConnectionDoesNotAcknowledgeOrApplyPendingWrite() = runTest {
        val ble = connected()
        ble.send("LUX:420.0"); advanceTimeBy(100)
        ble.simulateInterference(); advanceTimeBy(1_000); runCurrent()
        assertFalse(ble.state.value.logs.any { it.message == "ACK:LUX" })
        ble.simulateInterference() // уже відключено: нічого не відбувається
        ble.connect(); advanceTimeBy(800); runCurrent()
        ble.readData(); advanceTimeBy(350); runCurrent()
        assertEquals("L:0.0;T:500;LAMP:0;A:0", ble.state.value.lastRead)
        assertFalse(ble.state.value.notificationsEnabled)
    }

    @Test fun invalidPacketsAreRejectedAndQueuedOnesKeepOrder() = runTest {
        val ble = MockBleHub(this)
        ble.send("LUX:420.0")
        ble.readData()
        ble.connect()
        assertEquals(BlePhase.DISCONNECTED, ble.state.value.phase)
        assertTrue(ble.state.value.logs.count { it.direction == "ERROR" } >= 3)
        ble.scan(); advanceTimeBy(2_000); runCurrent()
        ble.connect(); advanceTimeBy(800); runCurrent()
        for (packet in listOf("SET:0", "LUX:NaN", "LUX:-1", "LUX:200001", "X".repeat(21), "HELLO")) {
            ble.send(packet)
            assertEquals(BlePhase.CONNECTED, ble.state.value.phase)
        }
        ble.send("LUX:50.0")
        ble.send("LUX:1000.0") // канал зайнятий: пакет чекає в черзі й не обганяє перший
        advanceTimeBy(350); runCurrent()
        assertTrue(ble.state.value.logs.any { it.message.endsWith("LUX:50.0") })
        advanceTimeBy(350); runCurrent()
        ble.readData(); advanceTimeBy(350); runCurrent()
        assertEquals("L:1000.0;T:500;LAMP:0;A:0", ble.state.value.lastRead)
    }

    @Test fun connectionTimeoutAllowsRetry() = runTest {
        val ble = MockBleHub(this, connectionDelayMs = 4_000)
        ble.scan(); advanceTimeBy(2_000); runCurrent()
        ble.connect(); advanceTimeBy(3_000); runCurrent()
        assertEquals(BlePhase.DISCONNECTED, ble.state.value.phase)
        assertTrue(ble.state.value.logs.last().message.contains("Тайм-аут"))
        ble.connect()
        assertEquals(BlePhase.CONNECTING, ble.state.value.phase)
        ble.disconnect()
    }

    @Test fun pipelineCommandsAreQueuedAndChangeHubStatus() = runTest {
        val ble = MockBleHub(this)
        ble.quickConnect(); advanceTimeBy(2_000); runCurrent(); advanceTimeBy(800); runCurrent()
        assertTrue(ble.connected)
        ble.quickConnect() // уже підключено
        ble.send("LAMP:ON")
        ble.send("ALERT")
        advanceTimeBy(700); runCurrent()
        ble.send("LAMP:OFF"); advanceTimeBy(350); runCurrent()
        ble.readData(); advanceTimeBy(350); runCurrent()
        assertEquals("L:0.0;T:500;LAMP:0;A:1", ble.state.value.lastRead)
        assertEquals("1.5", BleProfile.decimal(1.5f))
    }
}

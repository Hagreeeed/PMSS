package com.example.lab7.data.ble

import com.example.lab7.domain.model.ble.BleDevice
import java.util.Locale
import java.util.UUID

/** Власний GATT-профіль mock-хаба. UUID не належать до стандартних сервісів Bluetooth SIG. */
object BleProfile {
    val SERVICE_UUID: UUID = UUID.fromString("8f4b1000-6a6b-4d91-a922-42d0a62f0100")
    val STATUS_UUID: UUID = UUID.fromString("8f4b1001-6a6b-4d91-a922-42d0a62f0100")
    val COMMAND_UUID: UUID = UUID.fromString("8f4b1002-6a6b-4d91-a922-42d0a62f0100")
    const val MAX_PACKET_BYTES = 20 // корисне навантаження ATT при MTU 23
    val DEVICE = BleDevice("02:00:00:00:00:02", "Light Smart Hub", -48)

    fun decimal(value: Float): String = String.format(Locale.US, "%.1f", value)
}

package com.example.lab7.domain.device

/** Канал до BLE-хаба, яким користується SmartPipeline. */
interface HubLink {
    val connected: Boolean
    fun send(command: String)
}

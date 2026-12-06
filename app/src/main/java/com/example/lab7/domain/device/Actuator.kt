package com.example.lab7.domain.device

interface Actuator {
    fun vibrate()
    fun lamp(on: Boolean)
    fun release()
}

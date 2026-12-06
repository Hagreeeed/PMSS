package com.example.lab7.di

import org.koin.core.qualifier.named

object Qualifiers {
    val AppScope = named("appScope")
    val HubUrl = named("hubUrl")
    val DeviceId = named("deviceId")
    val ComputeDispatcher = named("compute")
}

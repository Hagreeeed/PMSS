package com.example.lab7.data.mapper

import com.example.lab7.data.local.entity.ReadingEntity
import com.example.lab7.data.remote.dto.ReadingDto
import com.example.lab7.domain.model.LightClass
import com.example.lab7.domain.model.Reading

fun ReadingEntity.toDomain() = Reading(
    id = id,
    sampleId = sampleId,
    timestamp = timestamp,
    rawLux = rawLux,
    lux = lux,
    lightClass = lightClass?.let { name -> LightClass.entries.firstOrNull { it.name == name } },
    confidence = confidence,
    event = event,
    synced = synced,
)

fun Reading.toEntity() = ReadingEntity(
    sampleId = sampleId,
    timestamp = timestamp,
    rawLux = rawLux,
    lux = lux,
    lightClass = lightClass?.name,
    confidence = confidence,
    event = event,
    isEvent = event != null,
    synced = false,
)

fun ReadingEntity.toDto(deviceId: String) = ReadingDto(
    sampleId = sampleId,
    deviceId = deviceId,
    timestamp = timestamp,
    type = "light",
    value = lux,
    rawValue = rawLux,
    state = lightClass,
    confidence = confidence,
    event = event,
)

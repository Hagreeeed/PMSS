package com.example.lab7.presentation.common.format

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault())

fun formatLux(value: Float?): String = value?.let { String.format(Locale.US, "%.1f", it) } ?: "—"

fun formatPercent(value: Float): String = "${(value * 100).toInt()} %"

fun formatTime(millis: Long): String = timeFormat.format(Instant.ofEpochMilli(millis))

fun formatSeconds(millis: Long): String =
    if (millis % 1000 == 0L) "${millis / 1000} с" else String.format(Locale.US, "%.1f с", millis / 1000.0)

fun formatAxis(value: Float?): String = value?.let { String.format(Locale.US, "%.2f", it) } ?: "—"

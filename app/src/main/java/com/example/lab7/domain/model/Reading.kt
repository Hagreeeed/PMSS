package com.example.lab7.domain.model

/** Один рядок історії: вимірювання або подія (ввімкнення лампи, спрацювання правила). */
data class Reading(
    val id: Long = 0,
    val sampleId: String,
    val timestamp: Long,
    val rawLux: Float?,
    val lux: Float?,
    val lightClass: LightClass?,
    val confidence: Float?,
    val event: String? = null,
    val synced: Boolean = false,
) {
    val isEvent: Boolean get() = event != null
}

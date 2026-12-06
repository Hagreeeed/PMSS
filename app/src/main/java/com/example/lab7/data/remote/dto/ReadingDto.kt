package com.example.lab7.data.remote.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

/** JSON, який отримує хмара. Окремий від Room-сутності, щоб схема БД не залежала від API. */
@Keep
data class ReadingDto(
    @SerializedName("sampleId") val sampleId: String,
    @SerializedName("deviceId") val deviceId: String,
    @SerializedName("timestamp") val timestamp: Long,
    @SerializedName("type") val type: String,
    @SerializedName("value") val value: Float?,
    @SerializedName("rawValue") val rawValue: Float?,
    @SerializedName("state") val state: String?,
    @SerializedName("confidence") val confidence: Float?,
    @SerializedName("event") val event: String?,
)

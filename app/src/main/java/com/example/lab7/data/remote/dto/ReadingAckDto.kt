package com.example.lab7.data.remote.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

/** Підтвердження сервера: той самий sampleId означає, що запис збережено. */
@Keep
data class ReadingAckDto(
    @SerializedName("id") val id: Long?,
    @SerializedName("sampleId") val sampleId: String?,
)

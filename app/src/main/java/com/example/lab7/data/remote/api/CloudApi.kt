package com.example.lab7.data.remote.api

import com.example.lab7.data.remote.dto.ReadingAckDto
import com.example.lab7.data.remote.dto.ReadingDto
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface CloudApi {
    @POST("readings")
    suspend fun upload(@Body reading: ReadingDto): Response<ReadingAckDto>

    /** Команда приходить як довільний JSON і перевіряється вручну в CommandMapper. */
    @GET("command")
    suspend fun command(): Response<JsonObject>
}

package com.example.lab7.data.repository

import com.example.lab7.data.mapper.toRemoteCommand
import com.example.lab7.data.remote.api.CloudApi
import com.example.lab7.data.remote.error.networkCall
import com.example.lab7.domain.error.ServerUnavailableException
import com.example.lab7.domain.model.RemoteCommand
import com.example.lab7.domain.repository.RemoteCommandRepository

/** Команда для лампи з хаба (ЛР4): GET /command. */
class RemoteCommandRepositoryImpl(private val api: CloudApi) : RemoteCommandRepository {
    override suspend fun fetch(): RemoteCommand {
        val response = networkCall { api.command() }
        if (!response.isSuccessful) throw ServerUnavailableException(response.code())
        val body = checkNotNull(response.body()) { "Порожня відповідь /command" }
        return body.toRemoteCommand()
    }
}

package com.example.lab7.domain.repository

import com.example.lab7.domain.model.RemoteCommand

interface RemoteCommandRepository {
    suspend fun fetch(): RemoteCommand
}

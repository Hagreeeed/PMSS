package com.example.lab7.domain.error

/** Сервер відповів, але не обробив запит (HTTP 5xx / 4xx). */
class ServerUnavailableException(val code: Int) : Exception("HTTP $code")

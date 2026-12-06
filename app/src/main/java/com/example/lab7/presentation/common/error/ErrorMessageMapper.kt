package com.example.lab7.presentation.common.error

import com.example.lab7.domain.error.ConnectionException
import com.example.lab7.domain.error.ServerUnavailableException
import com.example.lab7.domain.model.SystemError

/**
 * Текст помилки для користувача. Зрозумілі ситуації (немає зв'язку, сервер недоступний) описуються прямо,
 * а технічні (зламаний JSON, помилка БД, модель) показуються як «Щось пішло не так».
 * Оригінальний виняток зі stacktrace пишеться в Logcat у місці, де його перехоплено.
 */
class ErrorMessageMapper {
    fun map(error: Throwable): String = when (error) {
        is ConnectionException -> "Немає зв'язку з сервером"
        is ServerUnavailableException -> "Сервер тимчасово недоступний"
        else -> GENERIC
    }

    fun map(error: SystemError): String = when (error.source) {
        SystemError.Source.SYNC -> when (error.cause) {
            is ConnectionException, is ServerUnavailableException -> "Хмара недоступна: записи чекають у черзі"
            else -> GENERIC
        }
        SystemError.Source.REMOTE -> when (error.cause) {
            is ConnectionException, is ServerUnavailableException -> "Хаб команд недоступний: лампу вимкнено"
            else -> GENERIC
        }
        SystemError.Source.STORAGE, SystemError.Source.MODEL -> GENERIC
    }

    companion object {
        const val GENERIC = "Щось пішло не так"
    }
}

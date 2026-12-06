package com.example.lab7.data.remote.error

import com.example.lab7.domain.error.ConnectionException
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import java.io.IOException
import kotlinx.coroutines.CancellationException

/**
 * Переводить мережеві винятки в доменні. Збій зв'язку стає [ConnectionException],
 * а пошкоджений JSON лишається технічною помилкою і доходить до UI як «Щось пішло не так».
 */
internal suspend fun <T> networkCall(block: suspend () -> T): T = try {
    block()
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (broken: MalformedJsonException) {
    throw JsonParseException(broken)
} catch (error: IOException) {
    throw ConnectionException(error)
}

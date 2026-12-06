package com.example.lab7.domain.model

/** Помилка, яку система пережила й про яку треба повідомити користувача. */
data class SystemError(val source: Source, val cause: Throwable) {
    enum class Source { SYNC, REMOTE, STORAGE, MODEL }
}

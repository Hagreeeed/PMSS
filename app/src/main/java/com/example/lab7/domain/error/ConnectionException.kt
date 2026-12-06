package com.example.lab7.domain.error

/** Сервер недосяжний: немає мережі, тайм-аут, відмова у з'єднанні. Користувачу це зрозуміло. */
class ConnectionException(cause: Throwable) : Exception("Немає з'єднання з сервером", cause)

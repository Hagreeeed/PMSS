package com.example.lab7.core.logging

/** Логер для release-збірки і тестів: нічого не виводить. */
object SilentLogger : AppLogger {
    override fun d(tag: String, message: String) = Unit
    override fun i(tag: String, message: String) = Unit
    override fun w(tag: String, message: String, error: Throwable?) = Unit
    override fun e(tag: String, message: String, error: Throwable) = Unit
}

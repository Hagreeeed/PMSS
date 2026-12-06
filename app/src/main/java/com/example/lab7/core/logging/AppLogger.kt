package com.example.lab7.core.logging

/**
 * Логер застосунку. У debug-збірці пише в Logcat (помилки зі stacktrace),
 * у release нічого не пише: реалізацію обирає модуль DI конкретного build type.
 */
interface AppLogger {
    fun d(tag: String, message: String)
    fun i(tag: String, message: String)
    fun w(tag: String, message: String, error: Throwable? = null)
    fun e(tag: String, message: String, error: Throwable)
}

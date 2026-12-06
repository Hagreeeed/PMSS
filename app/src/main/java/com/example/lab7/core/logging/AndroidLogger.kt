package com.example.lab7.core.logging

import android.util.Log

/** Logcat-логер для debug-збірки. Помилки виводяться разом з оригінальним stacktrace. */
class AndroidLogger : AppLogger {
    override fun d(tag: String, message: String) {
        Log.d(tag, message)
    }

    override fun i(tag: String, message: String) {
        Log.i(tag, message)
    }

    override fun w(tag: String, message: String, error: Throwable?) {
        Log.w(tag, message, error)
    }

    override fun e(tag: String, message: String, error: Throwable) {
        Log.e(tag, message, error)
    }
}

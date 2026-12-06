package com.example.lab7.di

import com.example.lab7.core.logging.AndroidLogger
import com.example.lab7.core.logging.AppLogger
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module

/** Debug: повні логи в Logcat (помилки зі stacktrace) і HTTP-лог запитів. */
val buildTypeModule = module {
    single<AppLogger> { AndroidLogger() }
    single { HttpLoggingInterceptor.Level.BASIC }
}

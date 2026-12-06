package com.example.lab7.di

import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.SilentLogger
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module

/** Release: жодних логів, HTTP-лог вимкнено. */
val buildTypeModule = module {
    single<AppLogger> { SilentLogger }
    single { HttpLoggingInterceptor.Level.NONE }
}

package com.example.lab7

import android.app.Application
import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.LogTags
import com.example.lab7.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

class LightTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LightTrackerApp)
            modules(appModules)
        }
        // Якщо щось усе ж упаде, stacktrace потрапить у Logcat (у debug-збірці) перед стандартною обробкою.
        val logger = GlobalContext.get().get<AppLogger>()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            logger.e(LogTags.CRASH, "Неперехоплена помилка в потоці ${thread.name}", error)
            previous?.uncaughtException(thread, error)
        }
    }
}

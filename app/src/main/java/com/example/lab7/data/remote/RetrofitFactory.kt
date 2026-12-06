package com.example.lab7.data.remote

import com.example.lab7.data.remote.api.CloudApi
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitFactory {
    /**
     * [logLevel] задає build type: у debug видно запити, у release HTTP-лог вимкнено.
     */
    fun create(baseUrl: String, logLevel: HttpLoggingInterceptor.Level, logger: (String) -> Unit): CloudApi {
        val builder = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
        if (logLevel != HttpLoggingInterceptor.Level.NONE) {
            builder.addInterceptor(HttpLoggingInterceptor { logger(it) }.apply { level = logLevel })
        }
        return Retrofit.Builder().baseUrl(baseUrl).client(builder.build())
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(CloudApi::class.java)
    }
}

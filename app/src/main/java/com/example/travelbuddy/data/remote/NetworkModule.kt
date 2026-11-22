package com.example.travelbuddy.data.remote

import com.example.travelbuddy.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Builds the Retrofit client once and shares it with the whole app. */
object NetworkModule {

    private val okHttpClient: OkHttpClient by lazy {
        // BODY level prints the full request and response in Logcat (tag "OkHttp").
        // It is only switched on for debug builds.
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val guidesApi: GuidesApi by lazy {
        Retrofit.Builder()
            .baseUrl(GuidesApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GuidesApi::class.java)
    }
}

package com.example.mycinemapetproject.data.api

import com.example.mycinemapetproject.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object KinopoiskUnofficialApiClient {
    private const val BASE_URL = "https://kinopoiskapiunofficial.tech/"
    private const val API_KEY = BuildConfig.KINOPOISK_API_KEY

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("X-API-KEY", API_KEY)
                .build()
            chain.proceed(request)
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }).connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    //сделан для Hilt
    val apiService: KinopoiskUnofficialApi by lazy {
        retrofit.create(KinopoiskUnofficialApi::class.java)
    }
}
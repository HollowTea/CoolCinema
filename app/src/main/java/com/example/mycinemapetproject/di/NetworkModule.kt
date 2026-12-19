package com.example.mycinemapetproject.di

import com.example.mycinemapetproject.data.api.KinopoiskUnofficialApi
import com.example.mycinemapetproject.data.api.KinopoiskUnofficialApiClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideKinopoiskApi(): KinopoiskUnofficialApi {
        return KinopoiskUnofficialApiClient.apiService
    }
}
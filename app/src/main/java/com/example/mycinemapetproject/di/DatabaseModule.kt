package com.example.mycinemapetproject.di

import android.content.Context
import com.example.mycinemapetproject.data.local.db.AppDatabase
import com.example.mycinemapetproject.data.local.db.dao.ProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getDatabase(context)

    @Provides
    fun provideProfileDao(db: AppDatabase): ProfileDao = db.profileDao()
}
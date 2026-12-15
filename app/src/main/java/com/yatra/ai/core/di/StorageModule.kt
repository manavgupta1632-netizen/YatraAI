package com.yatra.ai.core.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.yatra.ai.core.database.YatraDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.yatraPreferences by preferencesDataStore(name = "yatra_preferences")

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): YatraDatabase =
        Room.databaseBuilder(context, YatraDatabase::class.java, "yatra.db").build()

    @Provides
    fun provideSavedTripDao(database: YatraDatabase) = database.savedTripDao()

    @Provides
    fun providePreferences(@ApplicationContext context: Context) = context.yatraPreferences
}

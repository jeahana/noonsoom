package com.noonsoom.app.core.di

import android.content.Context
import androidx.room.Room
import com.noonsoom.app.core.database.DailyUsageDao
import com.noonsoom.app.core.database.ExerciseSessionDao
import com.noonsoom.app.core.database.NoonsoomDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NoonsoomDatabase =
        Room.databaseBuilder(
            context,
            NoonsoomDatabase::class.java,
            "noonsoom.db"
        ).build()

    @Provides
    fun provideExerciseSessionDao(db: NoonsoomDatabase): ExerciseSessionDao = db.exerciseSessionDao()

    @Provides
    fun provideDailyUsageDao(db: NoonsoomDatabase): DailyUsageDao = db.dailyUsageDao()
}

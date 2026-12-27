package com.noonsoom.app.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.noonsoom.app.core.database.DailyUsageDao
import com.noonsoom.app.core.database.ExerciseSessionDao
import com.noonsoom.app.core.database.NoonsoomDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE daily_usage ADD COLUMN twentyRestCount INTEGER NOT NULL DEFAULT 0")
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE daily_usage ADD COLUMN lastBlinkTimestamp INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE daily_usage ADD COLUMN lastTwentyRestTimestamp INTEGER NOT NULL DEFAULT 0")
    }
}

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
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    @Provides
    fun provideExerciseSessionDao(db: NoonsoomDatabase): ExerciseSessionDao = db.exerciseSessionDao()

    @Provides
    fun provideDailyUsageDao(db: NoonsoomDatabase): DailyUsageDao = db.dailyUsageDao()
}

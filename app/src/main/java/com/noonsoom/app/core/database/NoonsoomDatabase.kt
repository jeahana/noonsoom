package com.noonsoom.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ExerciseSessionEntity::class, DailyUsageEntity::class],
    version = 3,
    exportSchema = false
)
abstract class NoonsoomDatabase : RoomDatabase() {
    abstract fun exerciseSessionDao(): ExerciseSessionDao
    abstract fun dailyUsageDao(): DailyUsageDao
}

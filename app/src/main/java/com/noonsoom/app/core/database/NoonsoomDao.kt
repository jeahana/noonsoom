package com.noonsoom.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseSessionDao {
    @Insert
    suspend fun insert(session: ExerciseSessionEntity): Long

    @Query("SELECT * FROM exercise_sessions WHERE timestamp >= :sinceTimestamp ORDER BY timestamp DESC")
    fun observeSince(sinceTimestamp: Long): Flow<List<ExerciseSessionEntity>>

    @Query("SELECT * FROM exercise_sessions ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 30): Flow<List<ExerciseSessionEntity>>

    @Query("DELETE FROM exercise_sessions WHERE timestamp < :cutoffTimestamp")
    suspend fun deleteOlderThan(cutoffTimestamp: Long)
}

@Dao
interface DailyUsageDao {
    @Query("SELECT * FROM daily_usage WHERE date = :date")
    fun observeByDate(date: String): Flow<DailyUsageEntity?>

    @Query("SELECT * FROM daily_usage WHERE date = :date")
    suspend fun getByDate(date: String): DailyUsageEntity?

    @Query("SELECT * FROM daily_usage WHERE date >= :sinceDate ORDER BY date ASC")
    fun observeSinceDate(sinceDate: String): Flow<List<DailyUsageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyUsageEntity)

    @Query("DELETE FROM daily_usage WHERE date < :cutoffDate")
    suspend fun deleteOlderThan(cutoffDate: String)
}

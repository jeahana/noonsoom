package com.noonsoom.app.core.database

import com.noonsoom.app.core.model.ExerciseType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseRepository @Inject constructor(
    private val sessionDao: ExerciseSessionDao,
    private val dailyUsageDao: DailyUsageDao
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayKey(): String = LocalDate.now().format(dateFormatter)

    fun observeTodayUsage(): Flow<DailyUsageEntity?> = dailyUsageDao.observeByDate(todayKey())

    fun observeDailyUsage(days: Int): Flow<List<DailyUsageEntity>> {
        val since = LocalDate.now().minusDays((days - 1).coerceAtLeast(0).toLong()).format(dateFormatter)
        return dailyUsageDao.observeSinceDate(since)
    }

    fun observeSessionsSinceDays(days: Int): Flow<List<ExerciseSessionEntity>> {
        val sinceMillis = System.currentTimeMillis() - days.toLong() * 24L * 60L * 60L * 1000L
        return sessionDao.observeSince(sinceMillis)
    }

    suspend fun recordExerciseSession(
        type: ExerciseType,
        durationSeconds: Int,
        primaryMetric: Float,
        detailJson: String = "{}"
    ) {
        sessionDao.insert(
            ExerciseSessionEntity(
                moduleType = type.name,
                timestamp = System.currentTimeMillis(),
                durationSeconds = durationSeconds,
                primaryMetric = primaryMetric,
                detailJson = detailJson
            )
        )
        val key = todayKey()
        val existing = dailyUsageDao.getByDate(key) ?: DailyUsageEntity(date = key)
        dailyUsageDao.upsert(
            existing.copy(completedExerciseCount = existing.completedExerciseCount + 1)
        )
    }

    suspend fun incrementBlinkTrigger() {
        val key = todayKey()
        val existing = dailyUsageDao.getByDate(key) ?: DailyUsageEntity(date = key)
        dailyUsageDao.upsert(
            existing.copy(blinkTriggerCount = existing.blinkTriggerCount + 1)
        )
    }

    suspend fun addActiveMinutes(minutes: Int) {
        if (minutes <= 0) return
        val key = todayKey()
        val existing = dailyUsageDao.getByDate(key) ?: DailyUsageEntity(date = key)
        dailyUsageDao.upsert(
            existing.copy(totalActiveMinutes = existing.totalActiveMinutes + minutes)
        )
    }
}

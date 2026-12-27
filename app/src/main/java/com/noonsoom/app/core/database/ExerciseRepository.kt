package com.noonsoom.app.core.database

import com.noonsoom.app.core.model.ExerciseType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class ExerciseRepository @Inject constructor(
    private val sessionDao: ExerciseSessionDao,
    private val dailyUsageDao: DailyUsageDao
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayKey(): String = LocalDate.now().format(dateFormatter)

    private fun observeCurrentDateFlow(): Flow<LocalDate> = flow {
        while (currentCoroutineContext().isActive) {
            val zone = ZoneId.systemDefault()
            val now = ZonedDateTime.now(zone)
            val today = now.toLocalDate()
            emit(today)

            val nextMidnight = today.plusDays(1).atStartOfDay(zone)
            val delayMs = Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1000L)
            delay(delayMs)
        }
    }.distinctUntilChanged()

    fun observeTodayUsage(): Flow<DailyUsageEntity?> =
        observeCurrentDateFlow().flatMapLatest { date ->
            dailyUsageDao.observeByDate(date.format(dateFormatter))
        }

    fun observeDailyUsage(days: Int): Flow<List<DailyUsageEntity>> =
        observeCurrentDateFlow().flatMapLatest { date ->
            val since = date.minusDays((days - 1).coerceAtLeast(0).toLong()).format(dateFormatter)
            dailyUsageDao.observeSinceDate(since)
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
            existing.copy(
                blinkTriggerCount = existing.blinkTriggerCount + 1,
                lastBlinkTimestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun incrementTwentyRestCount() {
        val key = todayKey()
        val existing = dailyUsageDao.getByDate(key) ?: DailyUsageEntity(date = key)
        dailyUsageDao.upsert(
            existing.copy(
                twentyRestCount = existing.twentyRestCount + 1,
                lastTwentyRestTimestamp = System.currentTimeMillis()
            )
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

    /** 90일(기본값) 초과 통계 데이터 자동 삭제 */
    suspend fun pruneOldRecords(retentionDays: Int = 90) {
        val cutoffDate = LocalDate.now().minusDays(retentionDays.toLong()).format(dateFormatter)
        val cutoffMillis = System.currentTimeMillis() - retentionDays.toLong() * 24L * 60L * 60L * 1000L
        dailyUsageDao.deleteOlderThan(cutoffDate)
        sessionDao.deleteOlderThan(cutoffMillis)
    }
}

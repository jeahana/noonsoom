package com.noonsoom.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercise_sessions")
data class ExerciseSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val moduleType: String, // FOCUS_SHIFT, PURSUIT_SACCADE, BLINK_BREATHE
    val timestamp: Long,
    val durationSeconds: Int,
    val primaryMetric: Float,
    val detailJson: String = "{}"
)

@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
    @PrimaryKey
    val date: String, // YYYY-MM-DD
    val totalActiveMinutes: Int = 0,
    val blinkTriggerCount: Int = 0,
    val twentyRestCount: Int = 0,
    val completedExerciseCount: Int = 0,
    val lastBlinkTimestamp: Long = 0L,
    val lastTwentyRestTimestamp: Long = 0L
)

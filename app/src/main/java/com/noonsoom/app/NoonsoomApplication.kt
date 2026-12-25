package com.noonsoom.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NoonsoomApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createMonitorNotificationChannel()
    }

    private fun createMonitorNotificationChannel() {
        val channel = NotificationChannel(
            MONITOR_CHANNEL_ID,
            "눈숨 백그라운드 케어",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "연속 화면 사용 측정 및 눈 깜박임 오버레이 유지용 상주 알림"
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val MONITOR_CHANNEL_ID = "noonsoom_monitor_channel"
    }
}

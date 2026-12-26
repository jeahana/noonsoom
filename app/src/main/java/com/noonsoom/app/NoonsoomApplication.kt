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
            getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = getString(R.string.notif_channel_desc)
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val MONITOR_CHANNEL_ID = "noonsoom_monitor_channel"
    }
}

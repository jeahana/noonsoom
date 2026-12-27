package com.noonsoom.app.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.noonsoom.app.MainActivity
import com.noonsoom.app.NoonsoomApplication
import com.noonsoom.app.R
import com.noonsoom.app.core.database.ExerciseRepository
import com.noonsoom.app.core.datastore.UserPreferencesRepository
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.ui.common.createLocalizedContext
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

@AndroidEntryPoint
class UsageMonitorService : LifecycleService() {

    @Inject lateinit var preferencesRepository: UserPreferencesRepository
    @Inject lateinit var exerciseRepository: ExerciseRepository
    @Inject lateinit var overlayManager: BlinkOverlayManager
    @Inject lateinit var runtimeState: ServiceRuntimeState

    private var currentConfig: BlinkConfig = BlinkConfig()
    private var screenReceiver: ScreenStateReceiver? = null
    private var tickJob: Job? = null
    private var graceJob: Job? = null

    private var isScreenInteractive: Boolean = true
    private var isPaused: Boolean = false
    private var continuousSeconds: Int = 0
    private var secondsSinceLastBlink: Int = 0
    private var secondsSinceLastNudge: Int = 0

    override fun onCreate() {
        super.onCreate()
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        isScreenInteractive = powerManager.isInteractive

        startForeground(NOTIFICATION_ID, buildNotification())
        runtimeState.update { it.copy(isRunning = true, isPaused = false, continuousActiveSeconds = 0) }

        val receiver = ScreenStateReceiver(
            onScreenActive = { handleScreenActive() },
            onScreenOff = { handleScreenOff() }
        )
        ContextCompat.registerReceiver(
            this,
            receiver,
            ScreenStateReceiver.intentFilter(),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        screenReceiver = receiver

        lifecycleScope.launch {
            preferencesRepository.blinkConfigFlow.collectLatest { config ->
                val languageChanged = currentConfig.appLanguage != config.appLanguage
                currentConfig = config
                if (!config.isServiceEnabled && !config.isTwentyRuleEnabled) {
                    stopSelf()
                } else if (languageChanged) {
                    updateNotification()
                }
            }
        }

        startTickLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        when (intent?.action) {
            ACTION_TOGGLE_PAUSE -> {
                isPaused = !isPaused
                if (isPaused) {
                    overlayManager.dismiss()
                }
                runtimeState.update { it.copy(isPaused = isPaused) }
                updateNotification()
            }
            ACTION_PREVIEW_BLINK -> {
                overlayManager.showBlinkOverlay(currentConfig, isSoftNudge = false)
            }
            ACTION_STOP -> {
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // 화면 회전 시 진행 중인 오버레이 안전 종료
        overlayManager.dismiss()
    }

    override fun onDestroy() {
        tickJob?.cancel()
        graceJob?.cancel()
        overlayManager.dismiss()
        screenReceiver?.let { runCatching { unregisterReceiver(it) } }
        screenReceiver = null
        runtimeState.update { MonitorRuntimeState(isRunning = false, isPaused = false, continuousActiveSeconds = 0) }
        super.onDestroy()
    }

    private fun handleScreenActive() {
        graceJob?.cancel()
        graceJob = null
        isScreenInteractive = true
    }

    private fun handleScreenOff() {
        isScreenInteractive = false
        overlayManager.dismiss()
        graceJob?.cancel()
        graceJob = lifecycleScope.launch {
            delay(currentConfig.gracePeriodSeconds.coerceAtLeast(5) * 1000L)
            if (!isScreenInteractive) {
                continuousSeconds = 0
                secondsSinceLastBlink = 0
                secondsSinceLastNudge = 0
                runtimeState.update { it.copy(continuousActiveSeconds = 0) }
            }
        }
    }

    private fun startTickLoop() {
        tickJob?.cancel()
        tickJob = lifecycleScope.launch {
            while (isActive) {
                delay(1000L)
                val anyCareEnabled = currentConfig.isServiceEnabled || currentConfig.isTwentyRuleEnabled
                if (!isScreenInteractive || isPaused || !anyCareEnabled) {
                    continue
                }

                continuousSeconds++
                if (currentConfig.isServiceEnabled) secondsSinceLastBlink++
                if (currentConfig.isTwentyRuleEnabled) secondsSinceLastNudge++
                runtimeState.update { it.copy(continuousActiveSeconds = continuousSeconds) }

                if (continuousSeconds % 60 == 0) {
                    exerciseRepository.addActiveMinutes(1)
                }

                val nudgeIntervalSec = currentConfig.nudgeIntervalMinutes.coerceAtLeast(2) * 60
                val blinkIntervalSec = currentConfig.blinkIntervalMinutes.coerceAtLeast(1) * 60

                if (currentConfig.isTwentyRuleEnabled && secondsSinceLastNudge >= nudgeIntervalSec) {
                    secondsSinceLastNudge = 0
                    triggerTwentyRestIfAllowed()
                } else if (currentConfig.isServiceEnabled && secondsSinceLastBlink >= blinkIntervalSec) {
                    secondsSinceLastBlink = 0
                    triggerOverlayIfAllowed()
                }
            }
        }
    }

    private suspend fun triggerOverlayIfAllowed() {
        if (isInCall() || isWithinDndNow() || !overlayManager.canDrawOverlays()) return
        if (overlayManager.isTwentyOverlayShowing()) return
        overlayManager.showBlinkOverlay(currentConfig, isSoftNudge = false)
        exerciseRepository.incrementBlinkTrigger()
    }

    private suspend fun triggerTwentyRestIfAllowed() {
        if (isInCall() || isWithinDndNow() || !overlayManager.canDrawOverlays()) return
        overlayManager.showTwentyRestOverlay(currentConfig)
        exerciseRepository.incrementTwentyRestCount()
    }

    private fun isInCall(): Boolean {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return audioManager.mode == AudioManager.MODE_IN_CALL ||
            audioManager.mode == AudioManager.MODE_IN_COMMUNICATION
    }

    private fun isWithinDndNow(): Boolean {
        val now = LocalTime.now()
        val minutesOfDay = now.hour * 60 + now.minute
        return currentConfig.isWithinDnd(minutesOfDay)
    }

    private fun updateNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val togglePauseIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, UsageMonitorService::class.java).apply { action = ACTION_TOGGLE_PAUSE },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val localized = createLocalizedContext(currentConfig.appLanguage)
        val statusText = localized.getString(
            if (isPaused) R.string.notif_status_paused else R.string.notif_status_running
        )
        val actionLabel = localized.getString(
            if (isPaused) R.string.notif_action_resume else R.string.notif_action_pause
        )

        return NotificationCompat.Builder(this, NoonsoomApplication.MONITOR_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(localized.getString(R.string.home_title))
            .setContentText(statusText)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setContentIntent(openAppIntent)
            .addAction(0, actionLabel, togglePauseIntent)
            .build()
    }

    companion object {
        const val NOTIFICATION_ID = 1001
        const val ACTION_TOGGLE_PAUSE = "com.noonsoom.app.action.TOGGLE_PAUSE"
        const val ACTION_PREVIEW_BLINK = "com.noonsoom.app.action.PREVIEW_BLINK"
        const val ACTION_STOP = "com.noonsoom.app.action.STOP"

        fun start(context: Context) {
            val intent = Intent(context, UsageMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, UsageMonitorService::class.java))
        }
    }
}

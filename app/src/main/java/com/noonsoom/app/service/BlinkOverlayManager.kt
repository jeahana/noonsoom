package com.noonsoom.app.service

import android.content.Context
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.noonsoom.app.R
import com.noonsoom.app.core.feedback.HapticFeedbackManager
import com.noonsoom.app.core.feedback.SoundWavePlayer
import com.noonsoom.app.core.model.AppThemeMode
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.core.model.OverlayEdge
import com.noonsoom.app.ui.common.createLocalizedContext
import com.noonsoom.app.ui.overlay.BlinkOverlayView
import com.noonsoom.app.ui.theme.NoonsoomTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlinkOverlayManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val haptic: HapticFeedbackManager,
    private val sound: SoundWavePlayer
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var activeView: ComposeView? = null
    private var activeLifecycleOwner: OverlayLifecycleOwner? = null

    private var activeTwentyView: ComposeView? = null
    private var activeTwentyLifecycleOwner: OverlayLifecycleOwner? = null

    fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)

    fun isTwentyOverlayShowing(): Boolean = activeTwentyView != null

    fun showBlinkOverlay(
        config: BlinkConfig,
        isSoftNudge: Boolean = false
    ) {
        if (!canDrawOverlays()) return
        mainHandler.post {
            if (activeTwentyView != null) return@post
            dismissBlinkImmediate()

            val resolvedEdge = when (config.overlayEdge) {
                OverlayEdge.RANDOM -> listOf(
                    OverlayEdge.LEFT,
                    OverlayEdge.RIGHT,
                    OverlayEdge.TOP,
                    OverlayEdge.BOTTOM
                ).random()
                else -> config.overlayEdge
            }

            val metrics = context.resources.displayMetrics
            val density = metrics.density
            val pos = config.overlayVerticalPosition
            // 설정 화면 시뮬레이션(미니 폰)과 실제 화면 이동 거리를 1:1(최대 약 12dp)로 일치
            val marginScale = 0.18f

            val (layoutGravity, xOffset, yOffset) = when (resolvedEdge) {
                OverlayEdge.LEFT -> Triple(
                    Gravity.START or Gravity.CENTER_VERTICAL,
                    (config.overlayPaddingLeftDp * marginScale * density).toInt(),
                    ((pos - 0.5f) * metrics.heightPixels * 0.7f).toInt()
                )
                OverlayEdge.RIGHT -> Triple(
                    Gravity.END or Gravity.CENTER_VERTICAL,
                    (config.overlayPaddingRightDp * marginScale * density).toInt(),
                    ((pos - 0.5f) * metrics.heightPixels * 0.7f).toInt()
                )
                OverlayEdge.TOP -> Triple(
                    Gravity.TOP or Gravity.CENTER_HORIZONTAL,
                    0,
                    (config.overlayPaddingTopDp * marginScale * density).toInt()
                )
                OverlayEdge.BOTTOM -> Triple(
                    Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
                    0,
                    (config.overlayPaddingBottomDp * marginScale * density).toInt()
                )
                OverlayEdge.RANDOM -> Triple(
                    Gravity.END or Gravity.CENTER_VERTICAL,
                    0,
                    0
                )
            }

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = layoutGravity
                x = xOffset
                y = yOffset
            }

            val lifecycleOwner = OverlayLifecycleOwner()
            lifecycleOwner.onCreate()
            lifecycleOwner.onResume()

            val localizedContext = context.createLocalizedContext(config.appLanguage)
            val composeView = ComposeView(localizedContext).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                setViewTreeLifecycleOwner(lifecycleOwner)
                setViewTreeSavedStateRegistryOwner(lifecycleOwner)
                setContent {
                    BlinkOverlayView(
                        character = config.animalCharacter,
                        edge = resolvedEdge,
                        blinkCount = config.blinkCount,
                        scale = config.overlayScale,
                        alpha = config.overlayAlpha,
                        isSoftNudge = isSoftNudge,
                        onFinished = { dismissBlink() }
                    )
                }
            }

            runCatching {
                windowManager.addView(composeView, params)
                activeView = composeView
                activeLifecycleOwner = lifecycleOwner
            }.onFailure {
                lifecycleOwner.onDestroy()
            }
        }
    }

    /**
     * 다른 앱 위에서도 표시되는 독립적인 20-20-20 원거리 휴식 오버레이 팝업 (20초 카운트다운 후 자동 종료).
     */
    fun showTwentyRestOverlay(config: BlinkConfig) {
        if (!canDrawOverlays()) return
        mainHandler.post {
            dismissBlinkImmediate()
            dismissTwentyImmediate()

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }

            val lifecycleOwner = OverlayLifecycleOwner()
            lifecycleOwner.onCreate()
            lifecycleOwner.onResume()

            val localizedContext = context.createLocalizedContext(config.appLanguage)
            val isSystemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
            val useDark = when (config.themeMode) {
                AppThemeMode.SYSTEM -> isSystemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            val composeView = ComposeView(localizedContext).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                setViewTreeLifecycleOwner(lifecycleOwner)
                setViewTreeSavedStateRegistryOwner(lifecycleOwner)
                setContent {
                    NoonsoomTheme(darkTheme = useDark, themeColor = config.themeColor) {
                        TwentyRestOverlayCard(
                            alpha = config.twentyRestAlpha,
                            onStartCue = {
                                haptic.pulseSingle()
                                sound.playSoftLowCue()
                            },
                            onFinishCue = {
                                haptic.pulseSingle()
                                sound.playSoftHighCue()
                            },
                            onDismiss = { dismissTwenty() }
                        )
                    }
                }
            }

            runCatching {
                windowManager.addView(composeView, params)
                activeTwentyView = composeView
                activeTwentyLifecycleOwner = lifecycleOwner
            }.onFailure {
                lifecycleOwner.onDestroy()
            }
        }
    }

    fun dismiss() {
        mainHandler.post {
            dismissBlinkImmediate()
            dismissTwentyImmediate()
        }
    }

    private fun dismissBlink() {
        mainHandler.post { dismissBlinkImmediate() }
    }

    private fun dismissTwenty() {
        mainHandler.post { dismissTwentyImmediate() }
    }

    private fun dismissBlinkImmediate() {
        activeView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
        }
        activeLifecycleOwner?.onDestroy()
        activeView = null
        activeLifecycleOwner = null
    }

    private fun dismissTwentyImmediate() {
        activeTwentyView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
        }
        activeTwentyLifecycleOwner?.onDestroy()
        activeTwentyView = null
        activeTwentyLifecycleOwner = null
    }

    private class OverlayLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner {
        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateController = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle get() = lifecycleRegistry
        override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

        fun onCreate() {
            savedStateController.performRestore(null)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        }

        fun onResume() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        fun onDestroy() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
    }
}

@Composable
private fun TwentyRestOverlayCard(
    alpha: Float,
    onStartCue: () -> Unit,
    onFinishCue: () -> Unit,
    onDismiss: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(20) }
    val isDone = secondsLeft == 0

    LaunchedEffect(Unit) {
        onStartCue()
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        onFinishCue()
        delay(500L)
        onDismiss()
    }

    Surface(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .widthIn(min = 280.dp, max = 340.dp)
            .alpha(alpha.coerceIn(0.4f, 1.0f)),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = stringResource(R.string.home_twenty_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isDone) {
                    stringResource(R.string.home_twenty_done)
                } else {
                    stringResource(R.string.home_twenty_desc)
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.unit_sec, secondsLeft),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            LinearProgressIndicator(
                progress = { ((20 - secondsLeft) / 20f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.common_close), fontWeight = FontWeight.Bold)
            }
        }
    }
}

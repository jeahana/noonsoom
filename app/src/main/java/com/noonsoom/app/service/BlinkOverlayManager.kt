package com.noonsoom.app.service

import android.content.Context
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.core.model.OverlayEdge
import com.noonsoom.app.ui.common.createLocalizedContext
import com.noonsoom.app.ui.overlay.BlinkOverlayView
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlinkOverlayManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var activeView: ComposeView? = null
    private var activeLifecycleOwner: OverlayLifecycleOwner? = null

    fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)

    fun showBlinkOverlay(
        config: BlinkConfig,
        isSoftNudge: Boolean = false
    ) {
        if (!canDrawOverlays()) return
        mainHandler.post {
            dismissImmediate()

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
                        onFinished = { dismiss() }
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

    fun dismiss() {
        mainHandler.post { dismissImmediate() }
    }

    private fun dismissImmediate() {
        activeView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
        }
        activeLifecycleOwner?.onDestroy()
        activeView = null
        activeLifecycleOwner = null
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

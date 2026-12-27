package com.noonsoom.app.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noonsoom.app.core.database.DailyUsageEntity
import com.noonsoom.app.core.database.ExerciseRepository
import com.noonsoom.app.core.datastore.UserPreferencesRepository
import com.noonsoom.app.core.feedback.HapticFeedbackManager
import com.noonsoom.app.core.feedback.SoundWavePlayer
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.service.BlinkOverlayManager
import com.noonsoom.app.service.MonitorRuntimeState
import com.noonsoom.app.service.ServiceRuntimeState
import com.noonsoom.app.service.UsageMonitorService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val config: BlinkConfig = BlinkConfig(),
    val runtime: MonitorRuntimeState = MonitorRuntimeState(),
    val todayUsage: DailyUsageEntity? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: UserPreferencesRepository,
    exerciseRepository: ExerciseRepository,
    runtimeState: ServiceRuntimeState,
    private val overlayManager: BlinkOverlayManager,
    val haptic: HapticFeedbackManager,
    val sound: SoundWavePlayer
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        preferencesRepository.blinkConfigFlow,
        runtimeState.state,
        exerciseRepository.observeTodayUsage()
    ) { config, runtime, today ->
        HomeUiState(config = config, runtime = runtime, todayUsage = today)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HomeUiState()
    )

    fun toggleService(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setServiceEnabled(enabled)
            val shouldRun = enabled || uiState.value.config.isTwentyRuleEnabled
            if (shouldRun) {
                UsageMonitorService.start(context)
            } else {
                UsageMonitorService.stop(context)
            }
        }
    }

    fun toggleTwentyRule(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setTwentyRuleEnabled(enabled)
            val shouldRun = enabled || uiState.value.config.isServiceEnabled
            if (shouldRun) {
                UsageMonitorService.start(context)
            } else {
                UsageMonitorService.stop(context)
            }
        }
    }

    fun previewBlink() {
        overlayManager.showBlinkOverlay(uiState.value.config, isSoftNudge = false)
    }

    fun previewTwentyRest() {
        overlayManager.showTwentyRestOverlay(uiState.value.config)
    }
}

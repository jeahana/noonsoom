package com.noonsoom.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noonsoom.app.core.datastore.UserPreferencesRepository
import com.noonsoom.app.core.model.AnimalCharacter
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.core.model.OverlayEdge
import com.noonsoom.app.service.BlinkOverlayManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val overlayManager: BlinkOverlayManager
) : ViewModel() {

    val config: StateFlow<BlinkConfig> = preferencesRepository.blinkConfigFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = BlinkConfig()
    )

    fun setCharacter(character: AnimalCharacter) = viewModelScope.launch {
        preferencesRepository.setAnimalCharacter(character)
    }

    fun setBlinkInterval(minutes: Int) = viewModelScope.launch {
        preferencesRepository.setBlinkIntervalMinutes(minutes)
    }

    fun setBlinkCount(count: Int) = viewModelScope.launch {
        preferencesRepository.setBlinkCount(count)
    }

    fun setOverlayEdge(edge: OverlayEdge) = viewModelScope.launch {
        preferencesRepository.setOverlayEdge(edge)
    }

    fun setVerticalPosition(pos: Float) = viewModelScope.launch {
        preferencesRepository.setOverlayVerticalPosition(pos)
    }

    fun setScale(scale: Float) = viewModelScope.launch {
        preferencesRepository.setOverlayScale(scale)
    }

    fun setAlpha(alpha: Float) = viewModelScope.launch {
        preferencesRepository.setOverlayAlpha(alpha)
    }

    fun setOverlayPaddingTop(dp: Int) = viewModelScope.launch {
        preferencesRepository.setOverlayPaddingTop(dp)
    }

    fun setOverlayPaddingBottom(dp: Int) = viewModelScope.launch {
        preferencesRepository.setOverlayPaddingBottom(dp)
    }

    fun setOverlayPaddingLeft(dp: Int) = viewModelScope.launch {
        preferencesRepository.setOverlayPaddingLeft(dp)
    }

    fun setOverlayPaddingRight(dp: Int) = viewModelScope.launch {
        preferencesRepository.setOverlayPaddingRight(dp)
    }

    fun resetOverlayPadding() = viewModelScope.launch {
        preferencesRepository.resetOverlayPadding()
    }

    fun setDndEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setDndEnabled(enabled)
    }

    fun setDndWindow(startMinutes: Int, endMinutes: Int) = viewModelScope.launch {
        preferencesRepository.setDndWindow(startMinutes, endMinutes)
    }

    fun previewOverlay() {
        overlayManager.showBlinkOverlay(config.value, isSoftNudge = false)
    }
}

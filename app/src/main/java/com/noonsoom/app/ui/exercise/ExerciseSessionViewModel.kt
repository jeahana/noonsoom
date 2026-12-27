package com.noonsoom.app.ui.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noonsoom.app.core.database.ExerciseRepository
import com.noonsoom.app.core.datastore.UserPreferencesRepository
import com.noonsoom.app.core.feedback.HapticFeedbackManager
import com.noonsoom.app.core.feedback.SoundWavePlayer
import com.noonsoom.app.core.model.AnimalCharacter
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.core.model.PursuitPattern
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseSessionViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val preferencesRepository: UserPreferencesRepository,
    val haptic: HapticFeedbackManager,
    val sound: SoundWavePlayer
) : ViewModel() {

    val config: StateFlow<BlinkConfig> = preferencesRepository.blinkConfigFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = BlinkConfig()
        )

    val selectedCharacter: StateFlow<AnimalCharacter> = preferencesRepository.blinkConfigFlow
        .map { it.animalCharacter }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AnimalCharacter.CAT
        )

    fun setFocusShiftSets(sets: Int) = viewModelScope.launch {
        preferencesRepository.setFocusShiftSets(sets)
    }

    fun setPursuitDurationSeconds(seconds: Int) = viewModelScope.launch {
        preferencesRepository.setPursuitDurationSeconds(seconds)
    }

    fun setBreatheDurationSeconds(seconds: Int) = viewModelScope.launch {
        preferencesRepository.setBreatheDurationSeconds(seconds)
    }

    fun toggleComboPursuitPattern(pattern: PursuitPattern) = viewModelScope.launch {
        preferencesRepository.toggleComboPursuitPattern(pattern)
    }

    fun resetExerciseSettings() = viewModelScope.launch {
        preferencesRepository.resetExerciseSettings()
    }

    fun saveSession(
        type: ExerciseType,
        durationSeconds: Int,
        primaryMetric: Float,
        detailJson: String = "{}"
    ) {
        viewModelScope.launch {
            exerciseRepository.recordExerciseSession(
                type = type,
                durationSeconds = durationSeconds,
                primaryMetric = primaryMetric,
                detailJson = detailJson
            )
        }
    }
}

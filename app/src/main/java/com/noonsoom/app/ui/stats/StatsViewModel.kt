package com.noonsoom.app.ui.stats

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noonsoom.app.core.billing.BillingManager
import com.noonsoom.app.core.billing.BillingUiState
import com.noonsoom.app.core.database.DailyUsageEntity
import com.noonsoom.app.core.database.ExerciseRepository
import com.noonsoom.app.core.database.ExerciseSessionEntity
import com.noonsoom.app.core.datastore.UserPreferencesRepository
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.core.model.ExerciseType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class StatsUiState(
    val selectedDays: Int = 7,
    val selectedFilter: ExerciseType? = null, // null = 전체
    val dailyUsage: List<DailyUsageEntity> = emptyList(),
    val sessions: List<ExerciseSessionEntity> = emptyList(),
    val config: BlinkConfig = BlinkConfig()
) {
    val isProUnlocked: Boolean get() = config.isProUnlocked
}

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    preferencesRepository: UserPreferencesRepository,
    private val billingManager: BillingManager
) : ViewModel() {

    private val selectedDays = MutableStateFlow(7)
    private val selectedFilter = MutableStateFlow<ExerciseType?>(null)

    val billingState: StateFlow<BillingUiState> = billingManager.uiState

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<StatsUiState> = combine(
        selectedDays,
        selectedFilter,
        selectedDays.flatMapLatest { exerciseRepository.observeDailyUsage(it) },
        selectedDays.flatMapLatest { exerciseRepository.observeSessionsSinceDays(it) },
        preferencesRepository.blinkConfigFlow
    ) { days, filter, daily, allSessions, config ->
        val effectiveDays = if (!config.isProUnlocked && days > 7) 7 else days
        val filtered = if (filter == null) {
            allSessions
        } else {
            allSessions.filter { it.moduleType == filter.name }
        }
        StatsUiState(
            selectedDays = effectiveDays,
            selectedFilter = filter,
            dailyUsage = daily,
            sessions = filtered,
            config = config
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StatsUiState()
    )

    fun setDays(days: Int) {
        selectedDays.value = days
    }

    fun setFilter(type: ExerciseType?) {
        selectedFilter.value = type
    }

    fun purchasePro(activity: Activity) {
        billingManager.launchProPurchase(activity)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun clearBillingMessage() {
        billingManager.clearMessage()
    }
}

package com.noonsoom.app.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class MonitorRuntimeState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val continuousActiveSeconds: Int = 0
)

@Singleton
class ServiceRuntimeState @Inject constructor() {
    private val _state = MutableStateFlow(MonitorRuntimeState())
    val state: StateFlow<MonitorRuntimeState> = _state.asStateFlow()

    fun update(transform: (MonitorRuntimeState) -> MonitorRuntimeState) {
        _state.value = transform(_state.value)
    }
}

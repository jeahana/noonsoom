package com.noonsoom.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.noonsoom.app.core.datastore.UserPreferencesRepository
import com.noonsoom.app.service.UsageMonitorService
import com.noonsoom.app.ui.common.PermissionUtils
import com.noonsoom.app.ui.navigation.NoonsoomNavGraph
import com.noonsoom.app.ui.navigation.Routes
import com.noonsoom.app.ui.theme.NoonsoomTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var preferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NoonsoomTheme {
                var startDestination by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    val config = preferencesRepository.blinkConfigFlow.first()
                    val hasOverlay = PermissionUtils.hasOverlayPermission(this@MainActivity)
                    if (config.onboardingCompleted && hasOverlay) {
                        if (config.isServiceEnabled) {
                            UsageMonitorService.start(this@MainActivity)
                        }
                        startDestination = Routes.HOME
                    } else {
                        startDestination = Routes.ONBOARDING
                    }
                }

                startDestination?.let { start ->
                    NoonsoomNavGraph(
                        startDestination = start,
                        onOnboardingCompleted = {
                            lifecycleScope.launch {
                                preferencesRepository.setOnboardingCompleted(true)
                                val config = preferencesRepository.blinkConfigFlow.first()
                                if (config.isServiceEnabled && PermissionUtils.hasOverlayPermission(this@MainActivity)) {
                                    UsageMonitorService.start(this@MainActivity)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

package com.noonsoom.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.noonsoom.app.core.database.ExerciseRepository
import com.noonsoom.app.core.datastore.UserPreferencesRepository
import com.noonsoom.app.core.model.AppThemeMode
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.service.UsageMonitorService
import com.noonsoom.app.ui.common.PermissionUtils
import com.noonsoom.app.ui.common.createLocalizedContext
import com.noonsoom.app.ui.common.resolveLocale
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
    @Inject lateinit var exerciseRepository: ExerciseRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            runCatching { exerciseRepository.pruneOldRecords(90) }
        }

        setContent {
            val config by preferencesRepository.blinkConfigFlow
                .collectAsStateWithLifecycle(initialValue = BlinkConfig())

            val darkTheme = when (config.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            val exerciseDarkTheme = when (config.exerciseThemeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            val baseContext = LocalContext.current
            val localizedContext = remember(config.appLanguage, baseContext) {
                baseContext.createLocalizedContext(config.appLanguage)
            }
            val layoutDirection = remember(config.appLanguage) {
                val lang = config.appLanguage.resolveLocale().language
                if (lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
            }

            LaunchedEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedContext.resources.configuration,
                LocalLayoutDirection provides layoutDirection
            ) {
                NoonsoomTheme(
                    darkTheme = darkTheme,
                    themeColor = config.themeColor
                ) {
                    var startDestination by remember { mutableStateOf<String?>(null) }

                    LaunchedEffect(Unit) {
                        val latest = preferencesRepository.blinkConfigFlow.first()
                        val hasOverlay = PermissionUtils.hasOverlayPermission(this@MainActivity)
                        if (latest.onboardingCompleted && hasOverlay) {
                            if (latest.isServiceEnabled) {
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
                            isAppDarkTheme = darkTheme,
                            isExerciseDarkTheme = exerciseDarkTheme,
                            themeColor = config.themeColor,
                            onOnboardingCompleted = {
                                lifecycleScope.launch {
                                    preferencesRepository.setOnboardingCompleted(true)
                                    val latest = preferencesRepository.blinkConfigFlow.first()
                                    if (latest.isServiceEnabled && PermissionUtils.hasOverlayPermission(this@MainActivity)) {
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
}

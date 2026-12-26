package com.noonsoom.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.noonsoom.app.R
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.exercise.ExerciseHubScreen
import com.noonsoom.app.ui.exercise.breathe.BlinkBreatheScreen
import com.noonsoom.app.ui.exercise.focus.FocusShiftScreen
import com.noonsoom.app.ui.exercise.pursuit.PursuitSaccadeScreen
import com.noonsoom.app.ui.home.HomeScreen
import com.noonsoom.app.ui.onboarding.OnboardingScreen
import com.noonsoom.app.ui.settings.SettingsScreen
import com.noonsoom.app.ui.stats.StatsScreen

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val EXERCISE = "exercise"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val EXERCISE_FOCUS = "exercise/focus"
    const val EXERCISE_PURSUIT = "exercise/pursuit"
    const val EXERCISE_BREATHE = "exercise/breathe"
}

private data class BottomNavTab(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomNavTab(Routes.HOME, R.string.nav_home, Icons.Rounded.Home),
    BottomNavTab(Routes.EXERCISE, R.string.nav_exercise, Icons.Rounded.RemoveRedEye),
    BottomNavTab(Routes.STATS, R.string.nav_stats, Icons.Rounded.BarChart),
    BottomNavTab(Routes.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings)
)

@Composable
fun NoonsoomNavGraph(
    startDestination: String,
    onOnboardingCompleted: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    fun navigateToExercise(type: ExerciseType) {
        val route = when (type) {
            ExerciseType.FOCUS_SHIFT -> Routes.EXERCISE_FOCUS
            ExerciseType.PURSUIT_SACCADE -> Routes.EXERCISE_PURSUIT
            ExerciseType.BLINK_BREATHE -> Routes.EXERCISE_BREATHE
        }
        navController.navigate(route)
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.ONBOARDING) {
                ConstrainedContentContainer {
                    OnboardingScreen(
                        onComplete = {
                            onOnboardingCompleted()
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }
            }
            composable(Routes.HOME) {
                ConstrainedContentContainer {
                    HomeScreen(onStartExercise = ::navigateToExercise)
                }
            }
            composable(Routes.EXERCISE) {
                ConstrainedContentContainer {
                    ExerciseHubScreen(onStartExercise = ::navigateToExercise)
                }
            }
            composable(Routes.STATS) {
                ConstrainedContentContainer {
                    StatsScreen()
                }
            }
            composable(Routes.SETTINGS) {
                ConstrainedContentContainer {
                    SettingsScreen()
                }
            }
            composable(Routes.EXERCISE_FOCUS) {
                ConstrainedContentContainer {
                    FocusShiftScreen(onBack = { navController.popBackStack() })
                }
            }
            composable(Routes.EXERCISE_PURSUIT) {
                // 안구 추적·도약 운동은 넓은 화면 전체를 활용해 시선 이동 범위를 확보
                PursuitSaccadeScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.EXERCISE_BREATHE) {
                ConstrainedContentContainer {
                    BlinkBreatheScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun ConstrainedContentContainer(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            content()
        }
    }
}

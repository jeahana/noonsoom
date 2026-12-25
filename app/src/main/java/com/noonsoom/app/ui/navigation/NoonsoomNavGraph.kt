package com.noonsoom.app.ui.navigation

import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomNavTab(Routes.HOME, "홈", Icons.Rounded.Home),
    BottomNavTab(Routes.EXERCISE, "눈운동", Icons.Rounded.RemoveRedEye),
    BottomNavTab(Routes.STATS, "통계", Icons.Rounded.BarChart),
    BottomNavTab(Routes.SETTINGS, "설정", Icons.Rounded.Settings)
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
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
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
                OnboardingScreen(
                    onComplete = {
                        onOnboardingCompleted()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(onStartExercise = ::navigateToExercise)
            }
            composable(Routes.EXERCISE) {
                ExerciseHubScreen(onStartExercise = ::navigateToExercise)
            }
            composable(Routes.STATS) {
                StatsScreen()
            }
            composable(Routes.SETTINGS) {
                SettingsScreen()
            }
            composable(Routes.EXERCISE_FOCUS) {
                FocusShiftScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.EXERCISE_PURSUIT) {
                PursuitSaccadeScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.EXERCISE_BREATHE) {
                BlinkBreatheScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

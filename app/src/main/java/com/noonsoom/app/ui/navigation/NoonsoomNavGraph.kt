package com.noonsoom.app.ui.navigation

import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.noonsoom.app.R
import com.noonsoom.app.core.model.AppThemeColor
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.common.findActivity
import com.noonsoom.app.ui.exercise.ExerciseHubScreen
import com.noonsoom.app.ui.exercise.breathe.BlinkBreatheScreen
import com.noonsoom.app.ui.exercise.convergence.ConvergenceScreen
import com.noonsoom.app.ui.exercise.focus.FocusShiftScreen
import com.noonsoom.app.ui.exercise.palming.PalmingScreen
import com.noonsoom.app.ui.exercise.pursuit.PursuitSaccadeScreen
import com.noonsoom.app.ui.home.HomeScreen
import com.noonsoom.app.ui.onboarding.OnboardingScreen
import com.noonsoom.app.ui.settings.SettingsScreen
import com.noonsoom.app.ui.stats.StatsScreen
import com.noonsoom.app.ui.theme.NoonsoomTheme

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val EXERCISE = "exercise"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val EXERCISE_FOCUS = "exercise/focus"
    const val EXERCISE_PURSUIT = "exercise/pursuit"
    const val EXERCISE_BREATHE = "exercise/breathe"
    const val EXERCISE_PALMING = "exercise/palming"
    const val EXERCISE_CONVERGENCE = "exercise/convergence"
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
    isAppDarkTheme: Boolean = false,
    isExerciseDarkTheme: Boolean = true,
    themeColor: AppThemeColor = AppThemeColor.SAGE,
    onOnboardingCompleted: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomTabs.map { it.route }
    val isExerciseRoute = currentRoute in setOf(
        Routes.EXERCISE_FOCUS,
        Routes.EXERCISE_PURSUIT,
        Routes.EXERCISE_BREATHE,
        Routes.EXERCISE_PALMING,
        Routes.EXERCISE_CONVERGENCE
    )
    val context = LocalContext.current
    val activity = context.findActivity() as? ComponentActivity

    // 눈운동 실행 화면 진입 시 설정된 눈운동 화면 모드에 맞춰 시스템 바 스타일 자동 전환
    LaunchedEffect(isExerciseRoute, isAppDarkTheme, isExerciseDarkTheme, activity) {
        val useDarkBars = if (isExerciseRoute) isExerciseDarkTheme else isAppDarkTheme
        activity?.enableEdgeToEdge(
            statusBarStyle = if (useDarkBars) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
            navigationBarStyle = if (useDarkBars) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
        )
    }

    fun navigateToExercise(type: ExerciseType) {
        val route = when (type) {
            ExerciseType.FOCUS_SHIFT -> Routes.EXERCISE_FOCUS
            ExerciseType.PURSUIT_SACCADE -> Routes.EXERCISE_PURSUIT
            ExerciseType.BLINK_BREATHE -> Routes.EXERCISE_BREATHE
            ExerciseType.PALMING -> Routes.EXERCISE_PALMING
            ExerciseType.CONVERGENCE -> Routes.EXERCISE_CONVERGENCE
        }
        navController.navigate(route)
    }

    Scaffold(
        containerColor = if (isExerciseRoute) {
            if (isExerciseDarkTheme) Color(0xFF101413) else Color(0xFFF7FAF7)
        } else {
            MaterialTheme.colorScheme.background
        },
        bottomBar = {
            if (showBottomBar) {
                OrganicBottomBar(
                    tabs = bottomTabs,
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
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
                    HomeScreen()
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
                NoonsoomTheme(darkTheme = isExerciseDarkTheme, themeColor = themeColor) {
                    ConstrainedContentContainer {
                        FocusShiftScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
            composable(Routes.EXERCISE_PURSUIT) {
                NoonsoomTheme(darkTheme = isExerciseDarkTheme, themeColor = themeColor) {
                    PursuitSaccadeScreen(onBack = { navController.popBackStack() })
                }
            }
            composable(Routes.EXERCISE_BREATHE) {
                NoonsoomTheme(darkTheme = isExerciseDarkTheme, themeColor = themeColor) {
                    ConstrainedContentContainer {
                        BlinkBreatheScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
            composable(Routes.EXERCISE_PALMING) {
                NoonsoomTheme(darkTheme = isExerciseDarkTheme, themeColor = themeColor) {
                    ConstrainedContentContainer {
                        PalmingScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
            composable(Routes.EXERCISE_CONVERGENCE) {
                NoonsoomTheme(darkTheme = isExerciseDarkTheme, themeColor = themeColor) {
                    ConstrainedContentContainer {
                        ConvergenceScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

@Composable
private fun OrganicBottomBar(
    tabs: List<BottomNavTab>,
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val barColor = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = barColor
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        val indicatorBg by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            label = "tabIndBg"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            label = "tabIconTint"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onSelect(tab.route) }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(32.dp)
                                    .clip(CircleShape)
                                    .background(indicatorBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = stringResource(tab.labelRes),
                                    tint = iconTint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = iconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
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

package com.noonsoom.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 눈의 피로를 줄이는 저자극 세이지/민트 + 딥 슬레이트 팔레트
private val DarkColors = darkColorScheme(
    primary = Color(0xFF7DD3B0),
    onPrimary = Color(0xFF0A2A1E),
    primaryContainer = Color(0xFF1F4B3B),
    onPrimaryContainer = Color(0xFFC8F5E3),
    secondary = Color(0xFF9AC5D8),
    onSecondary = Color(0xFF0E2936),
    secondaryContainer = Color(0xFF213C49),
    onSecondaryContainer = Color(0xFFD2EEF9),
    tertiary = Color(0xFFE7C28D),
    onTertiary = Color(0xFF332308),
    background = Color(0xFF10171B),
    onBackground = Color(0xFFE5ECEF),
    surface = Color(0xFF151E23),
    onSurface = Color(0xFFE5ECEF),
    surfaceVariant = Color(0xFF1F2B32),
    onSurfaceVariant = Color(0xFFA9B9C2),
    outline = Color(0xFF3A4B55)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2D7A5E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFF2E3),
    onPrimaryContainer = Color(0xFF0B3224),
    secondary = Color(0xFF3E6C80),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5ECF6),
    onSecondaryContainer = Color(0xFF113140),
    tertiary = Color(0xFF9C6D2E),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F7F5),
    onBackground = Color(0xFF182226),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF182226),
    surfaceVariant = Color(0xFFE5ECE9),
    onSurfaceVariant = Color(0xFF4C5D64),
    outline = Color(0xFFBCC8C3)
)

@Composable
fun NoonsoomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}

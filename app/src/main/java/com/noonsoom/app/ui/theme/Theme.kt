package com.noonsoom.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Direction 4: Warm Organic Unified 팔레트 (라이트 & 다크)
private val LightColors = lightColorScheme(
    primary = Color(0xFF005744),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8E7DA),
    onPrimaryContainer = Color(0xFF002018),
    secondary = Color(0xFF48645A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8F3ED),
    onSecondaryContainer = Color(0xFF1A352D),
    tertiary = Color(0xFF793930),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDAD5),
    onTertiaryContainer = Color(0xFF3A0A05),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFF7FAF7),
    onBackground = Color(0xFF181C1B),
    surface = Color(0xFFF7FAF7),
    onSurface = Color(0xFF181C1B),
    surfaceVariant = Color(0xFFE8EFEA),
    onSurfaceVariant = Color(0xFF3F4945),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5F2),
    surfaceContainer = Color(0xFFEBEFEB),
    surfaceContainerHigh = Color(0xFFE2E8E3),
    outline = Color(0xFF6C7572),
    outlineVariant = Color(0xFFCED8D2)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF88D5BC),
    onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF1D5E4C),
    onPrimaryContainer = Color(0xFFC8F5E3),
    secondary = Color(0xFFAFCDC1),
    onSecondary = Color(0xFF1A352D),
    secondaryContainer = Color(0xFF2B433B),
    onSecondaryContainer = Color(0xFFCDE6DC),
    tertiary = Color(0xFFFFB4A9),
    onTertiary = Color(0xFF561E17),
    tertiaryContainer = Color(0xFF6B352D),
    onTertiaryContainer = Color(0xFFFFD9D3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    background = Color(0xFF101413),
    onBackground = Color(0xFFE2E5E2),
    surface = Color(0xFF101413),
    onSurface = Color(0xFFE2E5E2),
    surfaceVariant = Color(0xFF212826),
    onSurfaceVariant = Color(0xFFB5C2BC),
    surfaceContainerLowest = Color(0xFF0B0F0D),
    surfaceContainerLow = Color(0xFF171C1B),
    surfaceContainer = Color(0xFF1D2321),
    surfaceContainerHigh = Color(0xFF262D2B),
    outline = Color(0xFF88938E),
    outlineVariant = Color(0xFF323C38)
)

private val OrganicShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
        shapes = OrganicShapes,
        content = content
    )
}

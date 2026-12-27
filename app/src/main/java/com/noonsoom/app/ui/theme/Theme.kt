package com.noonsoom.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.noonsoom.app.core.model.AppThemeColor

// 1. 세이지 그린 (기본 Warm Organic Unified)
private val SageLightColors = lightColorScheme(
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

private val SageDarkColors = darkColorScheme(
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

// 2. 오션 슬레이트 (차분한 딥 블루·틸)
private val OceanLightColors = lightColorScheme(
    primary = Color(0xFF165775),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDE6F4),
    onPrimaryContainer = Color(0xFF05202E),
    secondary = Color(0xFF4B6270),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6F0F6),
    onSecondaryContainer = Color(0xFF172D39),
    tertiary = Color(0xFF7B4836),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBD0),
    onTertiaryContainer = Color(0xFF381308),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFF6F9FB),
    onBackground = Color(0xFF171C1F),
    surface = Color(0xFFF6F9FB),
    onSurface = Color(0xFF171C1F),
    surfaceVariant = Color(0xFFE6EEF3),
    onSurfaceVariant = Color(0xFF404A50),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F4F7),
    surfaceContainer = Color(0xFFE9EFF3),
    surfaceContainerHigh = Color(0xFFE0E8ED),
    outline = Color(0xFF6B757C),
    outlineVariant = Color(0xFFCDD6DC)
)

private val OceanDarkColors = darkColorScheme(
    primary = Color(0xFF8ACAE8),
    onPrimary = Color(0xFF063449),
    primaryContainer = Color(0xFF1D4E67),
    onPrimaryContainer = Color(0xFFCDE8F8),
    secondary = Color(0xFFB1C8D6),
    onSecondary = Color(0xFF1C3340),
    secondaryContainer = Color(0xFF2C424F),
    onSecondaryContainer = Color(0xFFCFE4F1),
    tertiary = Color(0xFFFFB5A0),
    onTertiary = Color(0xFF542214),
    tertiaryContainer = Color(0xFF6A3727),
    onTertiaryContainer = Color(0xFFFFDBD0),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    background = Color(0xFF0F1418),
    onBackground = Color(0xFFE1E5E8),
    surface = Color(0xFF0F1418),
    onSurface = Color(0xFFE1E5E8),
    surfaceVariant = Color(0xFF1F272D),
    onSurfaceVariant = Color(0xFFB4C1C9),
    surfaceContainerLowest = Color(0xFF0A0E11),
    surfaceContainerLow = Color(0xFF161C20),
    surfaceContainer = Color(0xFF1C2227),
    surfaceContainerHigh = Color(0xFF252D33),
    outline = Color(0xFF879299),
    outlineVariant = Color(0xFF313B42)
)

// 3. 웜 앰버 (블루라이트 저감 느낌의 따뜻한 세피아)
private val AmberLightColors = lightColorScheme(
    primary = Color(0xFF8A5016),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF8DEC2),
    onPrimaryContainer = Color(0xFF2E1600),
    secondary = Color(0xFF6F5B47),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5ECE2),
    onSecondaryContainer = Color(0xFF281C11),
    tertiary = Color(0xFF4F654C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD5E9D0),
    onTertiaryContainer = Color(0xFF122411),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFFBF8F3),
    onBackground = Color(0xFF1F1B17),
    surface = Color(0xFFFBF8F3),
    onSurface = Color(0xFF1F1B17),
    surfaceVariant = Color(0xFFF1E9DF),
    onSurfaceVariant = Color(0xFF4F463D),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F1EA),
    surfaceContainer = Color(0xFFF0EAE1),
    surfaceContainerHigh = Color(0xFFE8E0D6),
    outline = Color(0xFF7B7166),
    outlineVariant = Color(0xFFDBD2C7)
)

private val AmberDarkColors = darkColorScheme(
    primary = Color(0xFFF2BE85),
    onPrimary = Color(0xFF492700),
    primaryContainer = Color(0xFF693D10),
    onPrimaryContainer = Color(0xFFFFE0BE),
    secondary = Color(0xFFD5C1AD),
    onSecondary = Color(0xFF3A2C1E),
    secondaryContainer = Color(0xFF4B3C2D),
    onSecondaryContainer = Color(0xFFF2DFCD),
    tertiary = Color(0xFFB5CFAF),
    onTertiary = Color(0xFF21361F),
    tertiaryContainer = Color(0xFF354B33),
    onTertiaryContainer = Color(0xFFD5E9D0),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    background = Color(0xFF16130F),
    onBackground = Color(0xFFE8E2DA),
    surface = Color(0xFF16130F),
    onSurface = Color(0xFFE8E2DA),
    surfaceVariant = Color(0xFF28221C),
    onSurfaceVariant = Color(0xFFC5BBAE),
    surfaceContainerLowest = Color(0xFF100E0B),
    surfaceContainerLow = Color(0xFF1E1A15),
    surfaceContainer = Color(0xFF24201A),
    surfaceContainerHigh = Color(0xFF2E2922),
    outline = Color(0xFF968B7E),
    outlineVariant = Color(0xFF3F372E)
)

// 4. 소프트 라벤더 (부드러운 미스트 퍼플)
private val LavenderLightColors = lightColorScheme(
    primary = Color(0xFF5A498A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE5DEFF),
    onPrimaryContainer = Color(0xFF1A0E3F),
    secondary = Color(0xFF605A71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFEBF8),
    onSecondaryContainer = Color(0xFF1E1A2C),
    tertiary = Color(0xFF7D4B5A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9E2),
    onTertiaryContainer = Color(0xFF330F1B),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFF8F7FC),
    onBackground = Color(0xFF1B1A20),
    surface = Color(0xFFF8F7FC),
    onSurface = Color(0xFF1B1A20),
    surfaceVariant = Color(0xFFECE9F5),
    onSurfaceVariant = Color(0xFF474452),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F1F9),
    surfaceContainer = Color(0xFFECEAF3),
    surfaceContainerHigh = Color(0xFFE5E2EE),
    outline = Color(0xFF74707F),
    outlineVariant = Color(0xFFD4D0DF)
)

private val LavenderDarkColors = darkColorScheme(
    primary = Color(0xFFC9B9F5),
    onPrimary = Color(0xFF2D1E59),
    primaryContainer = Color(0xFF443570),
    onPrimaryContainer = Color(0xFFE9E2FF),
    secondary = Color(0xFFC8C1DA),
    onSecondary = Color(0xFF312C41),
    secondaryContainer = Color(0xFF413C52),
    onSecondaryContainer = Color(0xFFE6DFF7),
    tertiary = Color(0xFFEDB7C7),
    onTertiary = Color(0xFF4A202D),
    tertiaryContainer = Color(0xFF613442),
    onTertiaryContainer = Color(0xFFFFD9E2),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    background = Color(0xFF131218),
    onBackground = Color(0xFFE4E2EA),
    surface = Color(0xFF131218),
    onSurface = Color(0xFFE4E2EA),
    surfaceVariant = Color(0xFF24222D),
    onSurfaceVariant = Color(0xFFBDB9C8),
    surfaceContainerLowest = Color(0xFF0E0D12),
    surfaceContainerLow = Color(0xFF1B1921),
    surfaceContainer = Color(0xFF211F28),
    surfaceContainerHigh = Color(0xFF2B2833),
    outline = Color(0xFF8E8A99),
    outlineVariant = Color(0xFF393645)
)

// 5. 모노 스톤 (무채색 눈휴식 미니멀 그레이)
private val StoneLightColors = lightColorScheme(
    primary = Color(0xFF424947),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE1DF),
    onPrimaryContainer = Color(0xFF171C1B),
    secondary = Color(0xFF59605E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECEFED),
    onSecondaryContainer = Color(0xFF1C2220),
    tertiary = Color(0xFF6C544B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3DDD5),
    onTertiaryContainer = Color(0xFF291711),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFF7F8F7),
    onBackground = Color(0xFF191B1A),
    surface = Color(0xFFF7F8F7),
    onSurface = Color(0xFF191B1A),
    surfaceVariant = Color(0xFFEAECEB),
    onSurfaceVariant = Color(0xFF454A48),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3F2),
    surfaceContainer = Color(0xFFECEEEC),
    surfaceContainerHigh = Color(0xFFE4E6E5),
    outline = Color(0xFF707674),
    outlineVariant = Color(0xFFD2D6D4)
)

private val StoneDarkColors = darkColorScheme(
    primary = Color(0xFFBFC8C4),
    onPrimary = Color(0xFF242A28),
    primaryContainer = Color(0xFF3B4340),
    onPrimaryContainer = Color(0xFFE3EAE7),
    secondary = Color(0xFFC2C9C6),
    onSecondary = Color(0xFF2B312F),
    secondaryContainer = Color(0xFF3A403E),
    onSecondaryContainer = Color(0xFFDFE5E2),
    tertiary = Color(0xFFDCC0B5),
    onTertiary = Color(0xFF3E2A22),
    tertiaryContainer = Color(0xFF543D34),
    onTertiaryContainer = Color(0xFFF3DDD5),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    background = Color(0xFF121313),
    onBackground = Color(0xFFE3E5E4),
    surface = Color(0xFF121313),
    onSurface = Color(0xFFE3E5E4),
    surfaceVariant = Color(0xFF232525),
    onSurfaceVariant = Color(0xFFBABFBD),
    surfaceContainerLowest = Color(0xFF0D0E0E),
    surfaceContainerLow = Color(0xFF191B1B),
    surfaceContainer = Color(0xFF202222),
    surfaceContainerHigh = Color(0xFF292C2B),
    outline = Color(0xFF8B908E),
    outlineVariant = Color(0xFF363A39)
)

private val OrganicShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun resolveColorScheme(themeColor: AppThemeColor, darkTheme: Boolean): ColorScheme =
    when (themeColor) {
        AppThemeColor.SAGE -> if (darkTheme) SageDarkColors else SageLightColors
        AppThemeColor.OCEAN -> if (darkTheme) OceanDarkColors else OceanLightColors
        AppThemeColor.AMBER -> if (darkTheme) AmberDarkColors else AmberLightColors
        AppThemeColor.LAVENDER -> if (darkTheme) LavenderDarkColors else LavenderLightColors
        AppThemeColor.STONE -> if (darkTheme) StoneDarkColors else StoneLightColors
    }

@Composable
fun NoonsoomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeColor: AppThemeColor = AppThemeColor.SAGE,
    content: @Composable () -> Unit
) {
    val colors = resolveColorScheme(themeColor, darkTheme)
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        shapes = OrganicShapes,
        content = content
    )
}

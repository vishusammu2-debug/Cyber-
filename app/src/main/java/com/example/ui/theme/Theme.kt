package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val label: String) {
    DARK("Luxury Dark (Default)"),
    LIGHT("Platinum Light"),
    SYSTEM("Follow System")
}

private val CybernexDarkColorScheme = darkColorScheme(
    primary = ChromeSilver,
    onPrimary = ObsidianBlack,
    primaryContainer = GraphiteElevated,
    onPrimaryContainer = PlatinumSilver,
    secondary = CyberEmerald,
    onSecondary = ObsidianBlack,
    secondaryContainer = Color(0xFF132C28),
    onSecondaryContainer = CyberEmerald,
    tertiary = BrushedSilver,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PlatinumSilver,
    surface = OnyxSurface,
    onSurface = PlatinumSilver,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = BrushedSilver,
    surfaceContainerLow = OnyxSurface,
    surfaceContainer = CarbonCard,
    surfaceContainerHigh = GraphiteElevated,
    outline = SteelBorder,
    outlineVariant = Color(0xFF232B38),
    error = CyberCrimson,
    onError = ObsidianBlack
)

private val CybernexLightColorScheme = lightColorScheme(
    primary = Color(0xFF1E293B),
    onPrimary = Color.White,
    primaryContainer = SlateCard,
    onPrimaryContainer = InkBlack,
    secondary = Color(0xFF0E8F6E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7F3EA),
    onSecondaryContainer = Color(0xFF084C3A),
    tertiary = SlateInk,
    onTertiary = Color.White,
    background = SilverMistBackground,
    onBackground = InkBlack,
    surface = PlatinumSurface,
    onSurface = InkBlack,
    surfaceVariant = SlateCard,
    onSurfaceVariant = SlateInk,
    surfaceContainerLow = PlatinumSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = Color(0xFFDCE4EE),
    outline = LightBorder,
    outlineVariant = Color(0xFFD8E0EB),
    error = Color(0xFFB91C1C),
    onError = Color.White
)

val CybernexShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

data class CybernexVisualTokens(
    val isDark: Boolean,
    val reduceMotion: Boolean,
    val silverGradient: Brush,
    val cardBorderBrush: Brush,
    val subtleBackgroundBrush: Brush,
    val emeraldAccent: Color,
    val amberAccent: Color,
    val crimsonAccent: Color
)

val LocalCybernexVisuals = staticCompositionLocalOf {
    CybernexVisualTokens(
        isDark = true,
        reduceMotion = false,
        silverGradient = Brush.horizontalGradient(listOf(ChromeSilver, PlatinumSilver, BrushedSilver)),
        cardBorderBrush = Brush.linearGradient(listOf(SteelBorder, Color(0xFF4B586E), SteelBorder)),
        subtleBackgroundBrush = Brush.verticalGradient(listOf(ObsidianBlack, OnyxSurface)),
        emeraldAccent = CyberEmerald,
        amberAccent = CyberAmber,
        crimsonAccent = CyberCrimson
    )
}

@Composable
fun CybernexTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) CybernexDarkColorScheme else CybernexLightColorScheme

    val visualTokens = if (useDark) {
        CybernexVisualTokens(
            isDark = true,
            reduceMotion = reduceMotion,
            silverGradient = Brush.horizontalGradient(
                listOf(Color(0xFFB6C2D4), Color(0xFFF1F5F9), Color(0xFFA0AEC0))
            ),
            cardBorderBrush = Brush.linearGradient(
                listOf(Color(0xFF475569), Color(0xFF222A38), Color(0xFF3C495E))
            ),
            subtleBackgroundBrush = Brush.verticalGradient(
                listOf(ObsidianBlack, OnyxSurface, ObsidianBlack)
            ),
            emeraldAccent = CyberEmerald,
            amberAccent = CyberAmber,
            crimsonAccent = CyberCrimson
        )
    } else {
        CybernexVisualTokens(
            isDark = false,
            reduceMotion = reduceMotion,
            silverGradient = Brush.horizontalGradient(
                listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF1E293B))
            ),
            cardBorderBrush = Brush.linearGradient(
                listOf(Color(0xFFCBD5E1), Color(0xFFE2E8F0), Color(0xFF94A3B8))
            ),
            subtleBackgroundBrush = Brush.verticalGradient(
                listOf(SilverMistBackground, Color(0xFFEDF2F7))
            ),
            emeraldAccent = Color(0xFF0E8F6E),
            amberAccent = Color(0xFFB45309),
            crimsonAccent = Color(0xFFB91C1C)
        )
    }

    CompositionLocalProvider(LocalCybernexVisuals provides visualTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CybernexTypography,
            shapes = CybernexShapes,
            content = content
        )
    }
}

package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.LauncherThemePreset

data class HaseebThemeColors(
    val accent: Color = LiquidCyan,
    val secondary: Color = LiquidCobalt,
    val tertiary: Color = LiquidMint,
    val glassTint: Color = Color(0xFF15223B),
    val backdropTop: Color = Color(0xFF071126),
    val backdropBottom: Color = Color(0xFF0A1D3B)
)

val LocalHaseebThemeColors = staticCompositionLocalOf { HaseebThemeColors() }

@Composable
fun HaseebLauncherTheme(
    themePreset: LauncherThemePreset = LauncherThemePreset.LIQUID_CYAN,
    content: @Composable () -> Unit
) {
    val themeColors = HaseebThemeColors(
        accent = themePreset.accentColor,
        secondary = themePreset.secondaryColor,
        tertiary = themePreset.tertiaryColor,
        glassTint = themePreset.glassTintColor,
        backdropTop = themePreset.backdropTopColor,
        backdropBottom = themePreset.backdropBottomColor
    )

    val colorScheme = darkColorScheme(
        primary = themePreset.accentColor,
        onPrimary = LiquidObsidian,
        primaryContainer = themePreset.secondaryColor,
        onPrimaryContainer = TextPrimary,
        secondary = themePreset.tertiaryColor,
        onSecondary = LiquidObsidian,
        tertiary = themePreset.secondaryColor,
        background = LiquidObsidian,
        onBackground = TextPrimary,
        surface = themePreset.glassTintColor,
        onSurface = TextPrimary,
        surfaceVariant = LiquidSurface,
        onSurfaceVariant = TextSecondary,
        error = LiquidCoral
    )

    CompositionLocalProvider(LocalHaseebThemeColors provides themeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

package com.dogo.klotinecommercemvvm.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

// Material sigue presente (textos, ripple, campos de terceros) pero toma todos sus colores de AppColors
private fun AppColors.toScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primarySoft,
        onPrimaryContainer = onPrimarySoft,
        inversePrimary = primarySoft,
        secondary = accent,
        onSecondary = if (isDark) Color(0xFF062A1E) else Color.White,
        secondaryContainer = primarySoft,
        onSecondaryContainer = onPrimarySoft,
        tertiary = accent,
        onTertiary = if (isDark) Color(0xFF062A1E) else Color.White,
        tertiaryContainer = accentSoft,
        onTertiaryContainer = accent,
        background = screen,
        onBackground = textPrimary,
        surface = card,
        onSurface = textPrimary,
        surfaceVariant = sunken,
        onSurfaceVariant = textSecondary,
        surfaceTint = Color.Transparent,
        surfaceBright = elevated,
        surfaceDim = sunken,
        surfaceContainerLowest = sunken,
        surfaceContainerLow = card,
        surfaceContainer = screen,
        surfaceContainerHigh = elevated,
        surfaceContainerHighest = elevated,
        inverseSurface = textPrimary,
        inverseOnSurface = screen,
        outline = border,
        outlineVariant = divider,
        error = danger,
        onError = if (isDark) Color(0xFF3A0A10) else Color.White,
        errorContainer = dangerSoft,
        onErrorContainer = danger,
        scrim = scrim
    )
}

private val LightScheme = LightAppColors.toScheme()
private val DarkScheme = DarkAppColors.toScheme()

fun ThemeMode.isDark(system: Boolean) = when (this) {
    ThemeMode.SYSTEM -> system
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun KlotinEcommerceMVVMTheme(
    mode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val dark = mode.isDark(isSystemInDarkTheme())
    CompositionLocalProvider(
        LocalAppColors provides if (dark) DarkAppColors else LightAppColors,
        LocalReducedMotion provides rememberSystemReducedMotion()
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = Typography,
            content = content
        )
    }
}

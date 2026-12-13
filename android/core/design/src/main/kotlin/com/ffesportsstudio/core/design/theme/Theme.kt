package com.ffesportsstudio.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The app is intentionally dark-only (esports look). No dynamic color.
private val FfDarkColorScheme = darkColorScheme(
    primary = FfColors.Primary,
    onPrimary = FfColors.OnPrimary,
    primaryContainer = FfColors.PrimaryDeep,
    onPrimaryContainer = FfColors.OnBackground,
    secondary = FfColors.Secondary,
    onSecondary = FfColors.OnSecondary,
    tertiary = FfColors.Tertiary,
    onTertiary = Color.White,
    background = FfColors.Background,
    onBackground = FfColors.OnBackground,
    surface = FfColors.Surface,
    onSurface = FfColors.OnBackground,
    surfaceVariant = FfColors.SurfaceVariant,
    onSurfaceVariant = FfColors.OnSurfaceVariant,
    outline = FfColors.Outline,
    error = FfColors.Error,
    onError = Color.White,
)

@Composable
fun FfEsportsStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FfDarkColorScheme,
        typography = FfTypography,
        shapes = FfShapes,
        content = content,
    )
}

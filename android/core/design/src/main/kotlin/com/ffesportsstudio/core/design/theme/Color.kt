package com.ffesportsstudio.core.design.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** FF ESPORTS STUDIO brand palette (dark esports look). */
object FfColors {
    val Primary = Color(0xFFFF6B1A)
    val PrimaryDeep = Color(0xFFE04E00)
    val Amber = Color(0xFFFFB020)
    val OnPrimary = Color(0xFF1A0A00)

    val Secondary = Color(0xFF22D3EE)
    val OnSecondary = Color(0xFF00252C)

    val Tertiary = Color(0xFF8B5CF6)

    val Background = Color(0xFF0A0A0F)
    val Surface = Color(0xFF12121A)
    val SurfaceVariant = Color(0xFF1B1B27)
    val Outline = Color(0xFF2E2E3F)

    val OnBackground = Color(0xFFF4F4F8)
    val OnSurfaceVariant = Color(0xFFA8A8BC)

    val Error = Color(0xFFFF4D4F)
}

object FfBrushes {
    val Brand: Brush = Brush.horizontalGradient(listOf(FfColors.Primary, FfColors.Amber))
    val BrandDiagonal: Brush =
        Brush.linearGradient(listOf(FfColors.Amber, FfColors.Primary, FfColors.PrimaryDeep))
}

package com.youplayertube.app.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/** Normal text pairs meet WCAG AA 4.5:1; meaningful icons meet 3:1. */
object AccessiblePalette {
    val action = Color(0xFFEF202B)
    val actionText = Color(0xFFFF8C98)
    val background = Color(0xFF0B0B0E)
    val surface = Color(0xFF17171C)
    val colors = darkColorScheme(primary = action, onPrimary = Color.Black,
        background = background, surface = surface, onBackground = Color.White, onSurface = Color.White,
        secondaryContainer = Color(0xFF3A151B), onSecondaryContainer = actionText)
}

package com.venkatvision.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Accent = Color(0xFF5EE0FF)
val GlassFill = Color(0xCC12141C)
val GlassBorder = Color(0x33FFFFFF)
val Ink = Color(0xFFF4F7FF)
val InkDim = Color(0xFFAAB4CC)

private val Scheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF001018),
    background = Color(0xFF05070C),
    surface = Color(0xFF12141C),
    onSurface = Ink,
    onBackground = Ink,
    error = Color(0xFFFF6B7A),
)

/** Always dark: spatial UI is designed for passthrough/dim backgrounds. */
@Composable
fun VenkatVisionTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}

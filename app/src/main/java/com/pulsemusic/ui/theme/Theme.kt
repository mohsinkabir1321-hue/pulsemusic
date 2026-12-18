package com.pulsemusic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PulseGreen = Color(0xFF1DB954)
val PulseBg = Color(0xFF121212)
val PulseSurface = Color(0xFF1E1E1E)
val PulseSurfaceElevated = Color(0xFF282828)
val PulseTextPrimary = Color(0xFFFFFFFF)
val PulseTextSecondary = Color(0xFFB3B3B3)

private val PulseDarkColors = darkColorScheme(
    primary = PulseGreen,
    onPrimary = Color.Black,
    secondary = PulseGreen,
    background = PulseBg,
    onBackground = PulseTextPrimary,
    surface = PulseSurface,
    onSurface = PulseTextPrimary,
    surfaceVariant = PulseSurfaceElevated,
    onSurfaceVariant = PulseTextSecondary
)

@Composable
fun PulseMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PulseDarkColors,
        typography = Typography(),
        content = content
    )
}

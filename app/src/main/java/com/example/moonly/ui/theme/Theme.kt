package com.example.moonly.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = MoonlyPlum,
    onPrimary = Color.White,
    primaryContainer = MoonlyPink,
    onPrimaryContainer = MoonlyPlumDark,
    background = MoonlyBackground,
    onBackground = MoonlyText,
    surface = Color.White,
    onSurface = MoonlyText,
    surfaceVariant = MoonlyPink,
    onSurfaceVariant = MoonlyMuted,
    outline = MoonlyOutline,
    error = MoonlyError
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE2B3DA),
    onPrimary = Color(0xFF3E1239),
    primaryContainer = MoonlyPlumDark,
    onPrimaryContainer = MoonlyPink,
    background = Color(0xFF1D1220),
    onBackground = Color(0xFFF0E4EE),
    surface = Color(0xFF2A1B2D),
    onSurface = Color(0xFFF0E4EE),
    outline = Color(0xFF8A7386),
    error = Color(0xFFF2B8B5)
)

@Composable
fun MoonlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
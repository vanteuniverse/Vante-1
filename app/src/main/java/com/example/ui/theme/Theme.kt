package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NeonCyan = Color(0xFF00E5FF)
val NeonPurple = Color(0xFFD500F9)
val NeonPink = Color(0xFFFF4081)

private val DarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    secondary = NeonPurple,
    tertiary = NeonPink,
    background = Color(0xFF0B0B14),
    surface = Color(0xFF16162C),
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = Color(0xFFE0E0FF),
    onSurface = Color(0xFFE0E0FF)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0061A4),
    secondary = Color(0xFF6B5779),
    tertiary = Color(0xFF7D5260),
    background = Color(0xFFF8F9FF),
    surface = Color(0xFFEFEFF9),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1A1B22),
    onSurface = Color(0xFF1A1B22)
)

@Composable
fun VanteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

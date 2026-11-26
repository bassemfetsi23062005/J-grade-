package com.bassemfetsi.jgrade.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF142B4A)
val Blue = Color(0xFF245B91)
val LightBlue = Color(0xFFEAF2FA)
val Gold = Color(0xFFD6AD52)
private val AppBackground = Color(0xFFF5F7FA)
private val DarkText = Color(0xFF172334)

data class ResultColors(val pass: Color, val fail: Color, val missing: Color)
val LocalResultColors = staticCompositionLocalOf { ResultColors(Color.Green, Color.Red, Color.Gray) }

private val Light = lightColorScheme(
    primary = Blue, onPrimary = Color.White,
    primaryContainer = LightBlue, onPrimaryContainer = Navy,
    secondary = Navy, onSecondary = Color.White,
    secondaryContainer = LightBlue, onSecondaryContainer = Navy,
    tertiary = Gold, onTertiary = Navy,
    background = AppBackground, onBackground = DarkText,
    surface = AppBackground, onSurface = DarkText,
    surfaceVariant = LightBlue, onSurfaceVariant = Color(0xFF4A5A70),
    surfaceContainer = Color.White, surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color.White, surfaceContainerHighest = LightBlue,
    outline = Color(0xFF8A9AB0), outlineVariant = Color(0xFFD5DFEB),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF8FC0F0), onPrimary = Navy,
    primaryContainer = Blue, onPrimaryContainer = Color.White,
    secondary = Color(0xFFB5CDE8), onSecondary = Navy,
    secondaryContainer = Color(0xFF234668), onSecondaryContainer = Color.White,
    tertiary = Gold, onTertiary = Navy,
    background = Color(0xFF0C1626), onBackground = Color(0xFFE6EDF6),
    surface = Color(0xFF0C1626), onSurface = Color(0xFFE6EDF6),
    surfaceVariant = Color(0xFF1D3150), onSurfaceVariant = Color(0xFFB4C3D8),
    surfaceContainer = Color(0xFF142238), surfaceContainerLow = Color(0xFF142238),
    surfaceContainerHigh = Color(0xFF1A2B45), surfaceContainerHighest = Color(0xFF1D3150),
    outline = Color(0xFF72849E), outlineVariant = Color(0xFF2A3E5C),
)

@Composable
fun JGradeTheme(dark: Boolean, content: @Composable () -> Unit) {
    val results = if (dark) ResultColors(Color(0xFF6FD08C), Color(0xFFFF8A80), Color(0xFF8D99AA))
    else ResultColors(Color(0xFF1B7F3B), Color(0xFFC0362C), Color(0xFF6E7A8A))
    CompositionLocalProvider(LocalResultColors provides results) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
    }
}

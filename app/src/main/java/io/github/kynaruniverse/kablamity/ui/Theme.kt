package io.github.kynaruniverse.kablamity.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppTokens {
    val Surface = Color(0xFF14123A)
    val SurfaceRaised = Color(0xFF1B1830)
    val SurfaceHigh = Color(0xFF262244)
    val Text = Color(0xFFF5F1FA)
    val TextMuted = Color(0xFFB9B3D6)
    val Accent = Color(0xFFFF3D8B)
    val Accent2 = Color(0xFFFF9A3C)
    val Focus = Color(0xFF3DE8FF)
    val Ok = Color(0xFF4FE3A0)
    val Warn = Color(0xFFFFC857)
    val Error = Color(0xFFFF6B6B)
    val InkBlack = Color(0xFF0B0B0D)
}

private val KablamityColors = darkColorScheme(
    primary = AppTokens.Accent,
    onPrimary = AppTokens.InkBlack,     // 5.4: pink buttons use ink-black labels (5.9:1)
    secondary = AppTokens.Accent2,
    onSecondary = AppTokens.InkBlack,
    background = AppTokens.Surface,
    onBackground = AppTokens.Text,
    surface = AppTokens.Surface,
    onSurface = AppTokens.Text,
    surfaceVariant = AppTokens.SurfaceRaised,
    onSurfaceVariant = AppTokens.TextMuted,
    error = AppTokens.Error,
    onError = AppTokens.InkBlack,
    outline = AppTokens.TextMuted,
)

@Composable
fun KablamityTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KablamityColors, content = content)
}
package io.github.kynaruniverse.kablamity.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.kynaruniverse.kablamity.R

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

// Variable fonts: weights selected via FontVariation on API 33 (D-026).
// FontVariation is @ExperimentalTextApi; opted in at this one use site (D-031).
@OptIn(ExperimentalTextApi::class)
private val Inter = FontFamily(
    Font(
        R.font.inter_variable,
        FontWeight.Normal,
        FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        R.font.inter_variable,
        FontWeight.SemiBold,
        FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
)
private val Limelight = FontFamily(Font(R.font.limelight_regular))

// 5.5: top-bar title 22 Limelight; headline 24 SemiBold; section 14 SemiBold;
// body 16; caption 12; button 16 SemiBold. All other UI text Inter.
private val KablamityTypography = Typography(
    titleLarge = TextStyle(fontFamily = Limelight, fontSize = 22.sp),
    headlineSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 24.sp),
    titleMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = Inter, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = Inter, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = Inter, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    labelMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
)

private val KablamityColors = darkColorScheme(
    primary = AppTokens.Accent,
    onPrimary = AppTokens.InkBlack,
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
    MaterialTheme(colorScheme = KablamityColors, typography = KablamityTypography, content = content)
}
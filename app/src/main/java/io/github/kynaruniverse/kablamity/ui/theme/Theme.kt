package io.github.kynaruniverse.kablamity.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import io.github.kynaruniverse.kablamity.R

private val InterTypography: Typography = Typography().let { defaults ->
    Typography(
        displayLarge = defaults.displayLarge.copy(fontFamily = InterFontFamily),
        displayMedium = defaults.displayMedium.copy(fontFamily = InterFontFamily),
        displaySmall = defaults.displaySmall.copy(fontFamily = InterFontFamily),
        headlineLarge = defaults.headlineLarge.copy(fontFamily = InterFontFamily),
        headlineMedium = defaults.headlineMedium.copy(fontFamily = InterFontFamily),
        headlineSmall = defaults.headlineSmall.copy(fontFamily = InterFontFamily),
        titleLarge = defaults.titleLarge.copy(fontFamily = InterFontFamily),
        titleMedium = defaults.titleMedium.copy(fontFamily = InterFontFamily),
        titleSmall = defaults.titleSmall.copy(fontFamily = InterFontFamily),
        bodyLarge = defaults.bodyLarge.copy(fontFamily = InterFontFamily),
        bodyMedium = defaults.bodyMedium.copy(fontFamily = InterFontFamily),
        bodySmall = defaults.bodySmall.copy(fontFamily = InterFontFamily),
        labelLarge = defaults.labelLarge.copy(fontFamily = InterFontFamily),
        labelMedium = defaults.labelMedium.copy(fontFamily = InterFontFamily),
        labelSmall = defaults.labelSmall.copy(fontFamily = InterFontFamily),
    )
}

@Composable
fun KablamityTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = colorResource(R.color.accent),
        onPrimary = colorResource(R.color.ink_black),
        secondary = colorResource(R.color.accent_2),
        onSecondary = colorResource(R.color.ink_black),
        background = colorResource(R.color.surface),
        onBackground = colorResource(R.color.text_primary),
        surface = colorResource(R.color.surface),
        onSurface = colorResource(R.color.text_primary),
        surfaceVariant = colorResource(R.color.surface_raised),
        onSurfaceVariant = colorResource(R.color.text_muted),
        error = colorResource(R.color.error),
        onError = colorResource(R.color.ink_black),
    )

    MaterialTheme(
        colorScheme = colors,
        typography = InterTypography,
        content = content,
    )
}

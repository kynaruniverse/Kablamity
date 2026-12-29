package io.github.kynaruniverse.kablamity.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import io.github.kynaruniverse.kablamity.R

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
        content = content,
    )
}

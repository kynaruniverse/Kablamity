package io.github.kynaruniverse.kablamity.debugtools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.R

private object FrameMetricsHudDimensions {
    val panelRadius = 8.dp
    val horizontalPadding = 12.dp
    val verticalPadding = 8.dp
    const val panelAlpha = 0.96f
}

@Composable
fun DebugToolsOverlay(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = FrameMetricsHudDimensions.panelAlpha),
                shape = RoundedCornerShape(FrameMetricsHudDimensions.panelRadius),
            )
            .padding(
                horizontal = FrameMetricsHudDimensions.horizontalPadding,
                vertical = FrameMetricsHudDimensions.verticalPadding,
            ),
    ) {
        Text(
            text = stringResource(R.string.frame_metrics_hud_title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.frame_metrics_hud_pending),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

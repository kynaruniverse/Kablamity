package io.github.kynaruniverse.kablamity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.debugtools.DebugToolsOverlay
import io.github.kynaruniverse.kablamity.ui.theme.KablamityTheme

private object Session0UiDimensions {
    val contentPadding = 24.dp
    val contentItemSpacing = 12.dp
    val hudEdgePadding = 12.dp
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KablamityTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(Session0UiDimensions.contentPadding),
                        verticalArrangement = Arrangement.spacedBy(Session0UiDimensions.contentItemSpacing),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.phase0_pipeline),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = stringResource(R.string.hello_world),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = stringResource(R.string.offline_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DebugToolsOverlay(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(Session0UiDimensions.hudEdgePadding),
                    )
                }
            }
        }
    }
}

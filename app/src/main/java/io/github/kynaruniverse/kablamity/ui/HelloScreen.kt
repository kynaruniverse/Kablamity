package io.github.kynaruniverse.kablamity.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.BuildConfig
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.debugtools.DebugToolsHost

@Composable
fun HelloScreen() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .align(Alignment.TopStart)
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())   // H20: reflow and scroll, never crash
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displaySmall)
                Text(
                    stringResource(R.string.hello_phase),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(stringResource(R.string.hello_body), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.hello_build, BuildConfig.BUILD_TYPE, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!BuildConfig.DEBUG_TOOLS) {
                    Text(
                        stringResource(R.string.hello_release_tools_off),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // debug + benchmark: HUD and R8 smoke. release: compiled-out no-op (2.3).
            DebugToolsHost()
        }
    }
}
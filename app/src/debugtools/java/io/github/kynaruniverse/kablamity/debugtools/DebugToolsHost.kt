package io.github.kynaruniverse.kablamity.debugtools

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.R

/** HUD overlay only (session 1). Smoke, memory and AGSL live inline in DebugDiagnostics. */
@Composable
fun DebugToolsHost() {
    var hudVisible by rememberSaveable { mutableStateOf(true) }
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .align(Alignment.TopEnd)
                .safeDrawingPadding()
                .padding(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            if (hudVisible) FrameHud()
            TextButton(onClick = { hudVisible = !hudVisible }) {
                Text(stringResource(if (hudVisible) R.string.hud_hide else R.string.hud_show))
            }
        }
    }
}
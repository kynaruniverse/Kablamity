package io.github.kynaruniverse.kablamity.debugtools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.ui.AppTokens

@Composable
fun DebugToolsHost() {
    val context = LocalContext.current
    // Session 0: HUD on by default so frame times are visible immediately.
    // The persisted DM-09 hudEnabled setting arrives with V1 settings.
    var hudVisible by rememberSaveable { mutableStateOf(true) }
    var smoke by remember { mutableStateOf<List<SmokeResult>>(emptyList()) }
    LaunchedEffect(Unit) { smoke = runR8Smoke(context.applicationContext) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .safeDrawingPadding()
                .padding(12.dp)
                .widthIn(max = 300.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (smoke.isNotEmpty()) {
                Text(
                    stringResource(R.string.smoke_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = AppTokens.TextMuted
                )
                smoke.forEach { SmokeRow(it) }
            }
            TextButton(onClick = { hudVisible = !hudVisible }) {
                Text(stringResource(if (hudVisible) R.string.hud_hide else R.string.hud_show))
            }
        }
        if (hudVisible) {
            FrameHud(
                Modifier
                    .align(Alignment.TopEnd)
                    .safeDrawingPadding()
                    .padding(8.dp)
            )
        }
    }
}

@Composable
private fun SmokeRow(result: SmokeResult) {
    val tint = when (result.status) {
        SmokeStatus.OK -> AppTokens.Ok
        SmokeStatus.FAIL -> AppTokens.Error
        SmokeStatus.RUNNING -> AppTokens.TextMuted
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (result.status != SmokeStatus.RUNNING) {
            Icon(
                imageVector = if (result.status == SmokeStatus.OK) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
                contentDescription = stringResource(
                    if (result.status == SmokeStatus.OK) R.string.cd_smoke_ok else R.string.cd_smoke_fail
                ),
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = when (result.status) {
                SmokeStatus.OK -> stringResource(R.string.smoke_ok_fmt, result.name)
                SmokeStatus.FAIL -> stringResource(R.string.smoke_fail_fmt, result.name, result.detail)
                SmokeStatus.RUNNING -> stringResource(R.string.smoke_running_fmt, result.name)
            },
            style = MaterialTheme.typography.bodySmall,
            color = tint
        )
    }
}
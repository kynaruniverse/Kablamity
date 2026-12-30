package io.github.kynaruniverse.kablamity.ui

import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.BuildConfig
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.data.StarterContent
import io.github.kynaruniverse.kablamity.debugtools.DebugDiagnostics
import io.github.kynaruniverse.kablamity.debugtools.DebugToolsHost
import io.github.kynaruniverse.kablamity.render.Phase0Card
import io.github.kynaruniverse.kablamity.tokens.Finishes
import io.github.kynaruniverse.kablamity.tokens.Tiers

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Phase0Screen() {
    val context = LocalContext.current
    var tierId by rememberSaveable { mutableStateOf(Tiers.Street.id) }
    var finishId by rememberSaveable { mutableStateOf(Finishes.MATTE) }
    var inputMode by rememberSaveable { mutableStateOf("touch") }
    var showCutout by rememberSaveable { mutableStateOf(true) }
    val tier = Tiers.byId(tierId)
    val sensorPresent = remember {
        context.getSystemService(SensorManager::class.java)
            ?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null
    }
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AppTokens.Accent,
        selectedLabelColor = AppTokens.InkBlack,   // 5.4: pink containers use ink labels
    )

    Surface(color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())   // H20
                    .safeDrawingPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.phase0_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                val cardCd = stringResource(R.string.cd_card, StarterContent.TITLE, stringResource(tier.nameRes))
                Box(
                    Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .aspectRatio(StarterContent.TRIM_W_MM / StarterContent.TRIM_H_MM)
                        .semantics { contentDescription = cardCd }
                ) {
                    Phase0Card(tier, showCutout, Modifier.fillMaxSize())
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Switch(checked = showCutout, onCheckedChange = { showCutout = it })
                    Text(stringResource(R.string.show_cutout), style = MaterialTheme.typography.bodyLarge)
                }

                Text(stringResource(R.string.panel_tier), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tiers.all.forEach { t ->
                        FilterChip(
                            selected = t.id == tierId,
                            onClick = { tierId = t.id },
                            label = { Text(stringResource(t.nameRes)) },
                            colors = chipColors
                        )
                    }
                }

                Text(stringResource(R.string.panel_finish), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = finishId == Finishes.MATTE,
                        onClick = { finishId = Finishes.MATTE },
                        label = { Text(stringResource(R.string.finish_matte)) },
                        colors = chipColors
                    )
                    FilterChip(
                        selected = finishId == Finishes.SUNSET_HOLO,
                        onClick = { finishId = Finishes.SUNSET_HOLO },
                        label = { Text(stringResource(R.string.finish_sunset_holo)) },
                        colors = chipColors
                    )
                }
                if (finishId == Finishes.SUNSET_HOLO) {
                    Text(stringResource(R.string.finish_note_s3), style = MaterialTheme.typography.bodyMedium, color = AppTokens.Warn)
                }

                Text(stringResource(R.string.panel_input), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "touch" to R.string.input_touch,
                        "sensor" to R.string.input_sensor,
                        "scripted" to R.string.input_scripted
                    ).forEach { (id, res) ->
                        FilterChip(
                            selected = inputMode == id,
                            onClick = { inputMode = id },
                            label = { Text(stringResource(res)) },
                            colors = chipColors
                        )
                    }
                }
                Text(
                    stringResource(R.string.sensor_line_fmt, stringResource(if (sensorPresent) R.string.sensor_present else R.string.sensor_absent)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    stringResource(R.string.input_note_s4),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DebugDiagnostics()

                Text(
                    stringResource(R.string.build_line, BuildConfig.BUILD_TYPE, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!BuildConfig.DEBUG_TOOLS) {
                    Text(
                        stringResource(R.string.release_tools_off),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            DebugToolsHost()
        }
    }
}
package io.github.kynaruniverse.kablamity.debugtools

import android.app.ActivityManager
import android.content.Context
import android.graphics.RuntimeShader
import android.os.Build
import android.os.Debug
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.ui.AppTokens
import androidx.compose.foundation.Image,
import androidx.compose.foundation.layout.width,
import androidx.compose.runtime.rememberCoroutineScope,
import androidx.compose.ui.graphics.asImageBitmap,
import androidx.compose.ui.res.painterResource,
import kotlinx.coroutines.launch,
import io.github.kynaruniverse.kablamity.export.OffscreenSpike,
import io.github.kynaruniverse.kablamity.export.SpikeResult

private const val TAG = "Kablamity"

private data class MemorySnapshot(
    val memoryClassMb: Int,
    val largeMemoryClassMb: Int,
    val lowRam: Boolean,
    val javaUsedMb: Float,
    val javaMaxMb: Float,
    val nativeAllocMb: Float,
    val nativeSizeMb: Float,
)

private fun readMemory(context: Context): MemorySnapshot {
    val am = context.getSystemService(ActivityManager::class.java)
    val rt = Runtime.getRuntime()
    val mb = 1024f * 1024f
    val snap = MemorySnapshot(
        am.memoryClass, am.largeMemoryClass, am.isLowRamDevice,
        (rt.totalMemory() - rt.freeMemory()) / mb, rt.maxMemory() / mb,
        Debug.getNativeHeapAllocatedSize() / mb, Debug.getNativeHeapSize() / mb
    )
    Log.i(
        TAG,
        "session1 memory: class=${snap.memoryClassMb}MB large=${snap.largeMemoryClassMb}MB " +
            "lowRam=${snap.lowRam} java=${snap.javaUsedMb}/${snap.javaMaxMb}MB " +
            "native=${snap.nativeAllocMb}/${snap.nativeSizeMb}MB device=${Build.MODEL} api=${Build.VERSION.SDK_INT}"
    )
    return snap
}

// AGSL has no half-literal suffix: half(0.8), never 0.8h (session-1 finding, D-032).
private const val AGSL_SOURCE =
    "half4 main(float2 coord) { return half4(half(coord.x / 200.0), half(coord.y / 100.0), half(0.8), half(1.0)); }"

/** Session 1: API 33 AGSL baseline probe. Returns (shader, error). */
private fun probeAgsl(): Pair<RuntimeShader?, String?> = try {
    val shader = RuntimeShader(AGSL_SOURCE)
    Log.i(TAG, "AGSL probe: compiled OK")
    shader to null
} catch (t: Throwable) {
    Log.e(TAG, "AGSL probe failed", t)
    null to (t.javaClass.simpleName + ": " + (t.message ?: ""))
}

@Composable
fun DebugDiagnostics() {
    val context = LocalContext.current
    var mem by remember { mutableStateOf(readMemory(context.applicationContext)) }
    var smoke by remember { mutableStateOf<List<SmokeResult>>(emptyList()) }
    val agsl = remember { probeAgsl() }
    LaunchedEffect(Unit) { smoke = runR8Smoke(context.applicationContext) }
    var spike by remember { mutableStateOf<List<SpikeResult>>(emptyList()) }
    var spikeRunning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val spikeBitmap = remember(spike) {
        spike.firstOrNull { it.ok }?.file?.let { f ->
            val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
            android.graphics.BitmapFactory.decodeFile(f.path, opts)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(R.string.diagnostics_title), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.device_line_fmt, Build.MODEL, Build.VERSION.SDK_INT),
            style = MaterialTheme.typography.bodySmall, color = AppTokens.TextMuted
        )
        Text(stringResource(R.string.memory_class_fmt, mem.memoryClassMb), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.large_memory_class_fmt, mem.largeMemoryClassMb), style = MaterialTheme.typography.bodySmall)
        Text(
            stringResource(R.string.low_ram_fmt, stringResource(if (mem.lowRam) R.string.low_ram_yes else R.string.low_ram_no)),
            style = MaterialTheme.typography.bodySmall
        )
        Text(stringResource(R.string.java_heap_fmt, mem.javaUsedMb, mem.javaMaxMb), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.native_heap_fmt, mem.nativeAllocMb, mem.nativeSizeMb), style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { mem = readMemory(context.applicationContext) }) {
            Text(stringResource(R.string.refresh))
        }

        Text(stringResource(R.string.agsl_label), style = MaterialTheme.typography.labelMedium, color = AppTokens.TextMuted)
        if (agsl.second == null) {
            Text(stringResource(R.string.agsl_ok), style = MaterialTheme.typography.bodySmall, color = AppTokens.Ok)
            val shader = agsl.first!!
            Canvas(Modifier.size(64.dp, 24.dp)) { drawRect(brush = ShaderBrush(shader)) }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_smoke_fail),
                    contentDescription = stringResource(R.string.cd_smoke_fail),
                    tint = AppTokens.Error,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    stringResource(R.string.agsl_fail_fmt, agsl.second!!),
                    style = MaterialTheme.typography.bodySmall, color = AppTokens.Error
                )
            }
        }
        
        Text(stringResource(R.string.spike_title), style = MaterialTheme.typography.labelMedium, color = AppTokens.TextMuted)
        TextButton(enabled = !spikeRunning, onClick = {
            spikeRunning = true
            spike = emptyList()
            scope.launch {
                spike = OffscreenSpike.runBoth(context.applicationContext)
                spikeRunning = false
            }
        }) { Text(stringResource(if (spikeRunning) R.string.spike_running else R.string.spike_run)) }
        spike.forEach { r ->
            if (r.ok) {
                Text(stringResource(R.string.spike_row_fmt, r.width, r.height, r.ms, r.kb), style = MaterialTheme.typography.bodySmall, color = AppTokens.Ok)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(painterResource(R.drawable.ic_smoke_fail), stringResource(R.string.cd_smoke_fail), tint = AppTokens.Error, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.spike_fail_fmt, r.width, r.height, r.error), style = MaterialTheme.typography.bodySmall, color = AppTokens.Error)
                }
            }
        }
        spikeBitmap?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = stringResource(R.string.cd_spike_image),
                modifier = Modifier.width(160.dp)
            )
        }

        Text(stringResource(R.string.smoke_title), style = MaterialTheme.typography.labelMedium, color = AppTokens.TextMuted)
        smoke.forEach { SmokeRow(it) }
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
                painter = painterResource(
                    if (result.status == SmokeStatus.OK) R.drawable.ic_smoke_ok else R.drawable.ic_smoke_fail
                ),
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
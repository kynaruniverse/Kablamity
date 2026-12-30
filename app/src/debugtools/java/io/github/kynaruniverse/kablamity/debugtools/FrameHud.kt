package io.github.kynaruniverse.kablamity.debugtools

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.os.PowerManager
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import io.github.kynaruniverse.kablamity.BuildConfig
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.ui.AppTokens

private const val WINDOW_FRAMES = 600        // S-18: rolling p95 over the last 600 frames
private const val SNAPSHOT_EVERY_MS = 500L   // HUD refresh; keeps recomposition cheap

private data class HudStats(
    val hz: Float,
    val deadlineMs: Double,
    val lastFrameMs: Double,
    val p95OverrunMs: Double,
    val dropped: Int,
    val frames: Int,
    val thermal: String,
)

// Technical diagnostic labels, not localisable copy (DECISIONS D-010).
private fun thermalLabel(status: Int): String = when (status) {
    PowerManager.THERMAL_STATUS_NONE -> "NONE"
    PowerManager.THERMAL_STATUS_LIGHT -> "LIGHT"
    PowerManager.THERMAL_STATUS_MODERATE -> "MODERATE"
    PowerManager.THERMAL_STATUS_SEVERE -> "SEVERE"
    PowerManager.THERMAL_STATUS_CRITICAL -> "CRITICAL"
    PowerManager.THERMAL_STATUS_EMERGENCY -> "EMERGENCY"
    PowerManager.THERMAL_STATUS_SHUTDOWN -> "SHUTDOWN"
    else -> "UNKNOWN"
}

@Composable
fun FrameHud(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var stats by remember { mutableStateOf<HudStats?>(null) }

    DisposableEffect(context) {
        val activity = context as? Activity ?: return@DisposableEffect onDispose {}
        val thread = HandlerThread("kablamity-hud").apply { start() }
        val handler = Handler(thread.looper)

        val power = activity.getSystemService(Context.POWER_SERVICE) as PowerManager
        var thermalName = thermalLabel(power.currentThermalStatus)
        val thermalListener = PowerManager.OnThermalStatusChangedListener { thermalName = thermalLabel(it) }
        power.addThermalStatusListener(ContextCompat.getMainExecutor(activity), thermalListener)

        val totalsNs = ArrayDeque<Long>()
        var lastSnapshotNs = 0L
        val listener = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            val totalNs = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
            synchronized(totalsNs) {
                totalsNs.addLast(totalNs)
                if (totalsNs.size > WINDOW_FRAMES) totalsNs.removeFirst()
            }
            val now = System.nanoTime()
            if (now - lastSnapshotNs >= SNAPSHOT_EVERY_MS * 1_000_000L) {
                lastSnapshotNs = now
                val hz = activity.display?.refreshRate ?: 60f
                val deadlineNs = 1e9 / hz
                val copy = synchronized(totalsNs) { totalsNs.toList() }
                val overruns = copy.map { (it - deadlineNs) / 1e6 }.sorted()
                stats = HudStats(
                    hz = hz,
                    deadlineMs = deadlineNs / 1e6,
                    lastFrameMs = totalNs / 1e6,
                    p95OverrunMs = overruns[((overruns.size - 1) * 0.95).toInt()],
                    dropped = overruns.count { it > 0.0 },
                    frames = copy.size,
                    thermal = thermalName
                )
            }
        }
        activity.window.addOnFrameMetricsAvailableListener(listener, handler)

        onDispose {
            activity.window.removeOnFrameMetricsAvailableListener(listener)
            power.removeThermalStatusListener(thermalListener)
            thread.quitSafely()
        }
    }

    Column(
        modifier
            .background(AppTokens.SurfaceRaised.copy(alpha = 0.88f))
            .padding(8.dp)
            .widthIn(min = 210.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            stringResource(R.string.hud_title, BuildConfig.BUILD_TYPE),
            style = MaterialTheme.typography.labelMedium,
            color = AppTokens.Focus
        )
        val s = stats
        if (s == null) {
            Text(stringResource(R.string.hud_waiting), style = MaterialTheme.typography.bodySmall, color = AppTokens.TextMuted)
        } else {
            val line = MaterialTheme.typography.bodySmall
            Text(stringResource(R.string.hud_line_hz, s.hz, s.deadlineMs), style = line, color = AppTokens.Text)
            Text(stringResource(R.string.hud_line_frame, s.lastFrameMs, s.lastFrameMs - s.deadlineMs), style = line, color = AppTokens.Text)
            Text(
                stringResource(R.string.hud_line_p95, s.p95OverrunMs, s.frames),
                style = line,
                color = if (s.p95OverrunMs <= 0.0) AppTokens.Ok else AppTokens.Warn
            )
            Text(stringResource(R.string.hud_line_drop, s.dropped, s.frames), style = line, color = AppTokens.Text)
            Text(stringResource(R.string.hud_line_thermal, s.thermal), style = line, color = AppTokens.Text)
        }
    }
}
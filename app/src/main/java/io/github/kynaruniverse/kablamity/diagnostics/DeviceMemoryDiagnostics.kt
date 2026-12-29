package io.github.kynaruniverse.kablamity.diagnostics

import android.app.ActivityManager
import android.content.Context
import android.util.Log

internal data class DeviceMemoryStats(
    val memoryClassMiB: Int,
    val maxHeapMiB: Long,
)

internal object DeviceMemoryDiagnostics {
    private const val LOG_TAG = "KablamityMemory"
    private const val BYTES_PER_MIB = 1024L * 1024L

    fun readAndLog(context: Context): DeviceMemoryStats {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val stats = DeviceMemoryStats(
            memoryClassMiB = activityManager.memoryClass,
            maxHeapMiB = Runtime.getRuntime().maxMemory() / BYTES_PER_MIB,
        )
        Log.i(
            LOG_TAG,
            "memoryClassMiB=${stats.memoryClassMiB}, maxHeapMiB=${stats.maxHeapMiB}",
        )
        return stats
    }
}

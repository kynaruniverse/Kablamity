package io.github.kynaruniverse.kablamity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import io.github.kynaruniverse.kablamity.diagnostics.DeviceMemoryDiagnostics
import io.github.kynaruniverse.kablamity.ui.frames.Session2FramesScreen
import io.github.kynaruniverse.kablamity.ui.setup.SetupViewModel
import io.github.kynaruniverse.kablamity.ui.theme.KablamityTheme

class MainActivity : ComponentActivity() {
    private lateinit var setupViewModel: SetupViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupViewModel = ViewModelProvider(this).get(SetupViewModel::class.java)
        val memoryStats = DeviceMemoryDiagnostics.readAndLog(applicationContext)
        setupViewModel.setMemoryStats(
            memoryClassMiB = memoryStats.memoryClassMiB,
            maxHeapMiB = memoryStats.maxHeapMiB,
        )

        setContent {
            KablamityTheme {
                Session2FramesScreen(viewModel = setupViewModel)
            }
        }
    }
}

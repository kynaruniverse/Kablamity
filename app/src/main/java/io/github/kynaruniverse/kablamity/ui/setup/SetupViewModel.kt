package io.github.kynaruniverse.kablamity.ui.setup

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import io.github.kynaruniverse.kablamity.config.SetupPanelConfig

internal data class SetupUiState(
    val selectedTierId: String = SetupPanelConfig.DEFAULT_TIER_ID,
    val selectedFinishId: String = SetupPanelConfig.DEFAULT_FINISH_ID,
    val selectedInputModeId: String = SetupPanelConfig.DEFAULT_INPUT_MODE_ID,
    val memoryClassMiB: Int? = null,
    val maxHeapMiB: Long? = null,
)

internal class SetupViewModel : ViewModel() {
    private val mutableUiState = mutableStateOf(SetupUiState())
    val uiState: State<SetupUiState> = mutableUiState

    fun selectTier(id: String) {
        if (SetupPanelConfig.tiers.any { it.id == id }) {
            mutableUiState.value = mutableUiState.value.copy(selectedTierId = id)
        }
    }

    fun selectFinish(id: String) {
        if (SetupPanelConfig.finishes.any { it.id == id }) {
            mutableUiState.value = mutableUiState.value.copy(selectedFinishId = id)
        }
    }

    fun selectInputMode(id: String) {
        if (SetupPanelConfig.inputModes.any { it.id == id }) {
            mutableUiState.value = mutableUiState.value.copy(selectedInputModeId = id)
        }
    }

    fun setMemoryStats(memoryClassMiB: Int, maxHeapMiB: Long) {
        mutableUiState.value = mutableUiState.value.copy(
            memoryClassMiB = memoryClassMiB,
            maxHeapMiB = maxHeapMiB,
        )
    }
}

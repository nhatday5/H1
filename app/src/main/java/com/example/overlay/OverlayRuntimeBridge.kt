package com.example.overlay

import com.example.model.DeviceExecutionMode
import com.example.model.EngineConfig
import com.example.model.NoRootToolkitConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OverlayRuntimeState(
    val isOverlayRunning: Boolean = false,
    val quickScopeArmed: Boolean = false,
    val rootAvailable: Boolean? = null,
    val accessibilityConnected: Boolean = false,
    val executionMode: DeviceExecutionMode = DeviceExecutionMode.ROOT,
    val noRootToolkit: NoRootToolkitConfig = NoRootToolkitConfig(),
    val detectedTouchDevice: String? = null,
    val triggerCount: Int = 0,
    val steadyClimbTriggerCount: Int = 0,
    val lastStatus: String = "Icon nổi chưa bật",
    val lastTouchDebug: String = "",
    val activeConfig: EngineConfig = EngineConfig()
)

/**
 * Process-local live state bridge keeping MainActivity/ViewModel, FloatingMacroService,
 * and TouchAssistAccessibilityService synchronized in real time.
 */
object OverlayRuntimeBridge {
    private val _state = MutableStateFlow(OverlayRuntimeState())
    val state: StateFlow<OverlayRuntimeState> = _state.asStateFlow()

    @Volatile
    var onConfigMutatedFromOverlay: ((EngineConfig) -> Unit)? = null

    fun syncConfigFromApp(config: EngineConfig) {
        _state.update {
            it.copy(
                activeConfig = config,
                quickScopeArmed = config.quickScope.quickScopeArmed
            )
        }
    }

    fun syncExecutionSettingsFromApp(
        mode: DeviceExecutionMode,
        noRootToolkit: NoRootToolkitConfig,
        accessibilityConnected: Boolean
    ) {
        _state.update {
            it.copy(
                executionMode = mode,
                noRootToolkit = noRootToolkit,
                accessibilityConnected = accessibilityConnected || TouchAssistAccessibilityService.isConnected()
            )
        }
    }

    fun updateFromOverlay(transform: (OverlayRuntimeState) -> OverlayRuntimeState) {
        _state.update(transform)
    }

    fun emitOverlayConfigMutation(updatedConfig: EngineConfig) {
        _state.update {
            it.copy(
                activeConfig = updatedConfig,
                quickScopeArmed = updatedConfig.quickScope.quickScopeArmed
            )
        }
        onConfigMutatedFromOverlay?.invoke(updatedConfig)
    }
}

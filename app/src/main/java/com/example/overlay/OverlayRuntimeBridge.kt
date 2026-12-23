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
    val executionMode: DeviceExecutionMode = DeviceExecutionMode.NO_ROOT,
    val noRootToolkit: NoRootToolkitConfig = NoRootToolkitConfig(),
    val detectedTouchDevice: String? = null,
    val triggerCount: Int = 0,
    val steadyClimbTriggerCount: Int = 0,
    val lastStatus: String = "Sẵn sàng",
    val lastTouchDebug: String = "",
    val activeConfig: EngineConfig = EngineConfig()
)

/**
 * Process-local runtime bridge for Root input helpers.
 */
object OverlayRuntimeBridge {
    private val _state = MutableStateFlow(OverlayRuntimeState())
    val state: StateFlow<OverlayRuntimeState> = _state.asStateFlow()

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
        rootAvailable: Boolean? = _state.value.rootAvailable
    ) {
        _state.update {
            it.copy(
                executionMode = mode,
                rootAvailable = rootAvailable
            )
        }
    }

    fun updateFromOverlay(transform: (OverlayRuntimeState) -> OverlayRuntimeState) {
        _state.update(transform)
    }
}

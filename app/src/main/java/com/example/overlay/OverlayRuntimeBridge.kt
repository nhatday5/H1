package com.example.overlay

import com.example.model.EngineConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OverlayRuntimeState(
    val isOverlayRunning: Boolean = false,
    val quickScopeArmed: Boolean = false,
    val rootAvailable: Boolean? = null,
    val detectedTouchDevice: String? = null,
    val triggerCount: Int = 0,
    val steadyClimbTriggerCount: Int = 0,
    val lastStatus: String = "Icon nổi chưa bật",
    val lastTouchDebug: String = "",
    val activeConfig: EngineConfig = EngineConfig()
)

/**
 * Process-local live state bridge keeping MainActivity/ViewModel and FloatingMacroService
 * 100% synchronized in real time when the user tweaks ms timings, pins 2X/Fire markers,
 * or toggles Quick-Scope in-game.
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

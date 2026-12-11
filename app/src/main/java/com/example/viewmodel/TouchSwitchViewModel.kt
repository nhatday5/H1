package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PersistedAppState
import com.example.data.TouchSwitchRepository
import com.example.engine.TouchCurveEngine
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle
import com.example.model.ConflictWarning
import com.example.model.CustomModuleId
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.MainTab
import com.example.model.SandboxPoint
import com.example.model.SandboxTelemetry
import com.example.model.SavedProfile
import com.example.model.SliderCatalog
import com.example.model.UiSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.round

data class TouchSwitchUiState(
    val isLoaded: Boolean = false,
    val selectedTab: MainTab = MainTab.TUNE,
    val config: EngineConfig = EngineConfig(),
    val maxCaps: Map<String, Float> = SliderCatalog.allSpecs.associate { it.key to it.defaultMax },
    val uiSettings: UiSettings = UiSettings(),
    val profiles: List<SavedProfile> = PersistedAppState.defaultProfiles(),
    val conflicts: List<ConflictWarning> = emptyList(),
    val sandbox: SandboxTelemetry = SandboxTelemetry(),
    val hudGuideUri: Uri? = null,
    val commandLogs: List<String> = listOf(
        "[14:30] TouchSwitch v4.0 (bynhatday05) sẵn sàng · mode=core",
        "[14:30] Dual Gate 0ms: Fire Zone (81.5%, 91.5%) + Gesture Gate bật"
    ),
    val showSettingsDialog: Boolean = false,
    val showModulePickerDialog: Boolean = false,
    val editingMaxCapKey: String? = null,
    val toastMessage: String? = null
)

class TouchSwitchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TouchSwitchRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(TouchSwitchUiState())
    val uiState: StateFlow<TouchSwitchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.persistedState.collect { persisted ->
                _uiState.update { current ->
                    current.copy(
                        isLoaded = true,
                        config = persisted.config,
                        maxCaps = persisted.maxCaps,
                        uiSettings = persisted.uiSettings,
                        profiles = persisted.profiles,
                        conflicts = TouchCurveEngine.evaluateConflicts(persisted.config)
                    )
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleEngineEnabled() {
        mutateConfig("Chuyển trạng thái engine") { it.copy(enabled = !it.enabled) }
    }

    fun selectMode(mode: EngineMode) {
        if (_uiState.value.config.mode == mode) return
        mutateConfig("Chuyển chế độ -> ${mode.label}") { it.copy(mode = mode) }
    }

    fun toggleStrafeMode(enabled: Boolean) {
        mutateConfig("Kéo Chéo Địch Chạy -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(strafeMode = enabled)
        }
    }

    fun updateSliderValue(key: String, rawValue: Float) {
        val spec = SliderCatalog.byKey(key) ?: return
        val maxCap = _uiState.value.maxCaps[key] ?: spec.defaultMax
        val stepped = round(rawValue / spec.step) * spec.step
        val clamped = stepped.coerceIn(spec.minValue, maxCap)
        mutateConfig(null) { it.withValue(key, clamped) }
    }

    fun stepSlider(key: String, deltaSteps: Int) {
        val spec = SliderCatalog.byKey(key) ?: return
        val current = _uiState.value.config.valueFor(key)
        updateSliderValue(key, current + deltaSteps * spec.step)
    }

    fun addCustomModule(moduleId: CustomModuleId) {
        mutateConfig("Thêm module ${moduleId.title}") {
            it.copy(
                mode = EngineMode.CUSTOM,
                activeModules = it.activeModules + moduleId
            )
        }
        _uiState.update { it.copy(showModulePickerDialog = false) }
    }

    fun removeCustomModule(moduleId: CustomModuleId) {
        mutateConfig("Xóa module ${moduleId.title} (sạch khóa)") {
            it.copy(activeModules = it.activeModules - moduleId)
        }
    }

    fun resetToDefaultBaseline() {
        val currentMode = _uiState.value.config.mode
        val resetConfig = EngineConfig(
            enabled = true,
            mode = currentMode,
            fireZone = _uiState.value.config.fireZone,
            gestureGate = _uiState.value.config.gestureGate
        )
        mutateConfig("Reset mặc định chuẩn 13:57") { resetConfig }
        showToast("Đã khôi phục thông số gốc 13:57")
    }

    fun updateFireZone(
        enabled: Boolean = _uiState.value.config.fireZone.enabled,
        centerX: Float = _uiState.value.config.fireZone.centerX,
        centerY: Float = _uiState.value.config.fireZone.centerY,
        radius: Float = _uiState.value.config.fireZone.radius,
        rotationDeg: Int = _uiState.value.config.fireZone.rotationDeg
    ) {
        mutateConfig(null) { cfg ->
            cfg.copy(
                fireZone = cfg.fireZone.copy(
                    enabled = enabled,
                    centerX = centerX.coerceIn(0.05f, 0.95f),
                    centerY = centerY.coerceIn(0.08f, 0.95f),
                    radius = radius.coerceIn(0.045f, 0.24f),
                    rotationDeg = rotationDeg
                )
            )
        }
    }

    fun applyFireZonePreset(presetName: String, cx: Float, cy: Float, r: Float) {
        updateFireZone(enabled = true, centerX = cx, centerY = cy, radius = r)
        appendLog("Áp dụng preset Vùng Bắn: $presetName (${TouchCurveEngine.fmt(cx * 100f, 1)}%, ${TouchCurveEngine.fmt(cy * 100f, 1)}%)")
        showToast("Đã đặt vùng nút bắn: $presetName")
    }

    fun setHudGuideUri(uri: Uri?) {
        _uiState.update { it.copy(hudGuideUri = uri) }
        if (uri != null) {
            appendLog("Đã tải ảnh HUD làm nền căn Vùng Nút Bắn")
            showToast("Kéo vòng sáng đè đúng lên nút bắn trong ảnh HUD")
        }
    }

    fun updateGestureGate(
        enabled: Boolean = _uiState.value.config.gestureGate.enabled,
        minVelocityPxS: Float = _uiState.value.config.gestureGate.minVelocityPxS,
        minTravelPx: Float = _uiState.value.config.gestureGate.minTravelPx,
        maxConeAngleDeg: Float = _uiState.value.config.gestureGate.maxConeAngleDeg,
        glooDownBypass: Boolean = _uiState.value.config.gestureGate.glooDownBypass
    ) {
        mutateConfig(null) { cfg ->
            cfg.copy(
                gestureGate = cfg.gestureGate.copy(
                    enabled = enabled,
                    minVelocityPxS = minVelocityPxS.coerceIn(80f, 600f),
                    minTravelPx = minTravelPx.coerceIn(6f, 60f),
                    maxConeAngleDeg = maxConeAngleDeg.coerceIn(20f, 75f),
                    glooDownBypass = glooDownBypass
                )
            )
        }
    }

    fun recordSandboxSwipe(
        startNormX: Float,
        startNormY: Float,
        points: List<SandboxPoint>,
        dxPx: Float,
        dyPx: Float,
        durationMs: Long,
        aspectRatio: Float
    ) {
        val cfg = _uiState.value.config
        val travelPx = hypot(dxPx, dyPx)
        val dtSec = (durationMs.coerceAtLeast(16L)) / 1000f
        val velocityPxS = (travelPx / dtSec).coerceIn(0f, 3500f)
        val upPx = -dyPx
        val angleDeg = if (travelPx > 1f) {
            Math.toDegrees(atan2(abs(dxPx).toDouble(), upPx.toDouble())).toFloat()
        } else {
            0f
        }

        val gateEval = TouchCurveEngine.evaluateDualGate(
            startNormX = startNormX,
            startNormY = startNormY,
            dxPx = dxPx,
            dyPx = dyPx,
            velocityPxS = velocityPxS,
            aspectRatio = aspectRatio,
            config = cfg
        )

        val gainSample = if (gateEval.dualGateActive) {
            TouchCurveEngine.sampleGainCurve(
                config = cfg,
                velocityPxS = velocityPxS,
                angleDeg = angleDeg,
                travelPx = travelPx,
                isDownwardGloo = false
            )
        } else if (gateEval.isGlooDownBypass) {
            TouchCurveEngine.sampleGainCurve(
                config = cfg,
                velocityPxS = velocityPxS,
                angleDeg = 0f,
                travelPx = travelPx,
                isDownwardGloo = true
            )
        } else {
            // Normal camera rotation outside Fire Zone or failed Gesture Gate
            val camGain = if (velocityPxS > 750f) cfg.camGainHigh else 1.0f
            com.example.model.GainSample(camGain, camGain, "Xoay cam thường")
        }

        _uiState.update {
            it.copy(
                sandbox = SandboxTelemetry(
                    hasData = true,
                    startX = startNormX,
                    startY = startNormY,
                    path = points,
                    velocityPxS = velocityPxS,
                    travelPx = travelPx,
                    angleDeg = angleDeg,
                    gateEval = gateEval,
                    gainSample = gainSample
                )
            )
        }
    }

    fun openSettings(open: Boolean) {
        _uiState.update { it.copy(showSettingsDialog = open) }
    }

    fun openModulePicker(open: Boolean) {
        _uiState.update { it.copy(showModulePickerDialog = open) }
    }

    fun openMaxCapEditor(key: String?) {
        _uiState.update { it.copy(editingMaxCapKey = key) }
    }

    fun updateMaxCap(key: String, newMax: Float) {
        val spec = SliderCatalog.byKey(key) ?: return
        val clampedMax = newMax.coerceIn(spec.defaultMax, spec.hardMax)
        val updatedCaps = _uiState.value.maxCaps.toMutableMap().apply {
            this[key] = clampedMax
        }
        val currentVal = _uiState.value.config.valueFor(key)
        val updatedConfig = if (currentVal > clampedMax) {
            _uiState.value.config.withValue(key, clampedMax)
        } else {
            _uiState.value.config
        }

        _uiState.update {
            it.copy(
                maxCaps = updatedCaps,
                config = updatedConfig,
                conflicts = TouchCurveEngine.evaluateConflicts(updatedConfig)
            )
        }
        appendLog("Đặt trần MAX $key = ${TouchCurveEngine.fmt(clampedMax, spec.decimals)}${spec.unit}")
        viewModelScope.launch {
            repository.saveMaxCaps(updatedCaps)
            repository.saveConfig(updatedConfig)
        }
    }

    fun resetAllMaxCaps() {
        val defaults = SliderCatalog.allSpecs.associate { it.key to it.defaultMax }
        var cfg = _uiState.value.config
        for (spec in SliderCatalog.allSpecs) {
            if (cfg.valueFor(spec.key) > spec.defaultMax) {
                cfg = cfg.withValue(spec.key, spec.defaultMax)
            }
        }
        _uiState.update {
            it.copy(
                maxCaps = defaults,
                config = cfg,
                conflicts = TouchCurveEngine.evaluateConflicts(cfg)
            )
        }
        appendLog("Đã khôi phục toàn bộ trần MAX về mặc định")
        showToast("Đã reset trần MAX mặc định")
        viewModelScope.launch {
            repository.saveMaxCaps(defaults)
            repository.saveConfig(cfg)
        }
    }

    fun updateUiSettings(transform: (UiSettings) -> UiSettings) {
        val updated = transform(_uiState.value.uiSettings)
        _uiState.update { it.copy(uiSettings = updated) }
        viewModelScope.launch { repository.saveUiSettings(updated) }
    }

    fun setAccentTheme(accent: AccentTheme) = updateUiSettings { it.copy(accentTheme = accent) }
    fun setBackgroundStyle(bg: BackgroundStyle) = updateUiSettings { it.copy(backgroundStyle = bg) }

    fun saveCurrentAsProfile(name: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val now = SimpleDateFormat("dd/MM HH:mm", Locale.US).format(Date())
        val profile = SavedProfile(
            id = "prof_${System.currentTimeMillis()}",
            name = cleanName,
            timestamp = now,
            config = _uiState.value.config
        )
        val updated = listOf(profile) + _uiState.value.profiles
        _uiState.update { it.copy(profiles = updated) }
        appendLog("Lưu profile mới: $cleanName")
        showToast("Đã lưu profile \"$cleanName\"")
        viewModelScope.launch { repository.saveProfiles(updated) }
    }

    fun loadProfile(profile: SavedProfile) {
        // Auto-expand max caps if profile values exceed current slider caps
        val caps = _uiState.value.maxCaps.toMutableMap()
        var capsChanged = false
        for (spec in SliderCatalog.allSpecs) {
            val v = profile.config.valueFor(spec.key)
            val cap = caps[spec.key] ?: spec.defaultMax
            if (v > cap) {
                caps[spec.key] = v.coerceAtMost(spec.hardMax)
                capsChanged = true
            }
        }
        _uiState.update {
            it.copy(
                config = profile.config,
                maxCaps = caps,
                conflicts = TouchCurveEngine.evaluateConflicts(profile.config)
            )
        }
        appendLog("Nạp profile: ${profile.name} (mode=${profile.config.mode.key})")
        showToast("Đã nạp \"${profile.name}\"")
        viewModelScope.launch {
            repository.saveConfig(profile.config)
            if (capsChanged) repository.saveMaxCaps(caps)
        }
    }

    fun deleteProfile(profileId: String) {
        val updated = _uiState.value.profiles.filterNot { it.id == profileId }
        _uiState.update { it.copy(profiles = updated) }
        showToast("Đã xóa profile")
        viewModelScope.launch { repository.saveProfiles(updated) }
    }

    fun logExportAction(action: String) {
        appendLog(action)
        showToast(action)
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun mutateConfig(logEntry: String?, transform: (EngineConfig) -> EngineConfig) {
        val updated = transform(_uiState.value.config)
        _uiState.update {
            it.copy(
                config = updated,
                conflicts = TouchCurveEngine.evaluateConflicts(updated)
            )
        }
        if (logEntry != null) appendLog(logEntry)
        viewModelScope.launch { repository.saveConfig(updated) }
    }

    private fun appendLog(message: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        _uiState.update { state ->
            state.copy(commandLogs = (listOf("[$time] $message") + state.commandLogs).take(14))
        }
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }
}

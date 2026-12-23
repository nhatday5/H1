package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PersistedAppState
import com.example.data.TouchSwitchRepository
import com.example.engine.LuGreBristleState
import com.example.engine.TouchCurveEngine
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle
import com.example.model.CalibrationTarget
import com.example.model.CloseRangeTier
import com.example.model.ConflictWarning
import com.example.model.CustomModuleId
import com.example.model.DaemonCombatPreset
import com.example.model.DaemonPresetFactory
import com.example.model.DeviceExecutionMode
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.F1BreakAlgo
import com.example.model.GainSample
import com.example.model.JumpPhase
import com.example.model.Kinematic3DState
import com.example.model.MainTab
import com.example.model.SandboxPoint
import com.example.model.SandboxTelemetry
import com.example.model.SavedProfile
import com.example.model.ScopeRangePreset
import com.example.model.SliderCatalog
import com.example.model.SteadySprayTier
import com.example.model.UiSettings
import com.example.model.UnifiedTuningMapper
import com.example.model.WeaponPreset
import com.example.overlay.DaemonRootStatus
import com.example.overlay.FloatingQuickScopeService
import com.example.overlay.OverlayRuntimeBridge
import com.example.overlay.OverlayRuntimeState
import com.example.overlay.RootDaemonSync
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
    val config: EngineConfig = DaemonPresetFactory.buildConfig(DaemonCombatPreset.MEDIUM_BALANCED),
    val maxCaps: Map<String, Float> = SliderCatalog.allSpecs.associate { it.key to it.defaultMax },
    val uiSettings: UiSettings = UiSettings(),
    val profiles: List<SavedProfile> = PersistedAppState.defaultProfiles(),
    val conflicts: List<ConflictWarning> = emptyList(),
    val sandbox: SandboxTelemetry = SandboxTelemetry(),
    val sandboxScopeActive: Boolean = false,
    val sandboxKinematic3D: Kinematic3DState = Kinematic3DState(),
    val hudGuideUri: Uri? = null,
    val showFullScreenCalibrator: Boolean = false,
    val calibrationTarget: CalibrationTarget = CalibrationTarget.FIRE_BUTTON,
    val commandLogs: List<String> = listOf(
        "[An Toàn] Tự hoàn nguyên độ nhạy & DPI gốc máy ngay khi gỡ app",
        "[Thống Nhất 3D] Bù nhảy 3D & Di chuyển (thả nút = đứng im) · 2X/4X độc lập 16.5x · DPI gốc"
    ),
    val showSettingsDialog: Boolean = false,
    val showModulePickerDialog: Boolean = false,
    val editingMaxCapKey: String? = null,
    val toastMessage: String? = null,
    val overlayRuntime: OverlayRuntimeState = OverlayRuntimeState(),
    val daemonRootStatus: DaemonRootStatus = DaemonRootStatus()
)

class TouchSwitchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TouchSwitchRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(TouchSwitchUiState())
    val uiState: StateFlow<TouchSwitchUiState> = _uiState.asStateFlow()

    private var rootAutoApplyJob: Job? = null
    private var handledV8Migration = false

    init {
        viewModelScope.launch {
            repository.persistedState.collect { persisted ->
                // Strict fail-closed Root gate: never expose ROOT mode unless real uid=0 is already verified
                val rootGranted = _uiState.value.daemonRootStatus.rootAvailable == true
                val safeMode = if (persisted.uiSettings.executionMode == DeviceExecutionMode.ROOT && !rootGranted) {
                    DeviceExecutionMode.NO_ROOT
                } else {
                    persisted.uiSettings.executionMode
                }
                val safeSettings = persisted.uiSettings.copy(executionMode = safeMode)

                OverlayRuntimeBridge.syncConfigFromApp(persisted.config)
                OverlayRuntimeBridge.syncExecutionSettingsFromApp(
                    mode = safeMode,
                    rootAvailable = _uiState.value.daemonRootStatus.rootAvailable
                )
                _uiState.update { current ->
                    current.copy(
                        isLoaded = true,
                        config = persisted.config,
                        maxCaps = persisted.maxCaps,
                        uiSettings = safeSettings,
                        profiles = persisted.profiles,
                        conflicts = TouchCurveEngine.evaluateConflicts(persisted.config)
                    )
                }
                if (persisted.wasAutoMigrated && !handledV8Migration) {
                    handledV8Migration = true
                    appendLog("[Cân Bằng v11] Đã hạ về Nhạy Trung Bình (2.40x) + DPI Gốc Máy · giữ nguyên tọa độ HUD!")
                    viewModelScope.launch {
                        repository.saveConfig(persisted.config)
                        repository.saveMaxCaps(persisted.maxCaps)
                    }
                    if (safeMode == DeviceExecutionMode.ROOT && persisted.config.daemon.autoApplyDaemonRoot) {
                        scheduleRootAutoApply(persisted.config, "Nhạy Trung Bình")
                    }
                }
            }
        }

        viewModelScope.launch {
            OverlayRuntimeBridge.state.collect { rt ->
                _uiState.update { it.copy(overlayRuntime = rt) }
            }
        }

        OverlayRuntimeBridge.onQuickScopeToggleFromOverlay = { armed ->
            mutateConfig("Nút tròn nổi -> ${if (armed) "XANH (BẬT Tự 2X Viên 1)" else "ĐỎ (TẮT Tự 2X)"}", triggerRootSync = false) {
                it.copy(quickScope = it.quickScope.copy(quickScopeArmed = armed))
            }
        }

        refreshDaemonRootStatus()
    }

    fun toggleCloseRangeEnabled(enabled: Boolean) {
        mutateConfig("Kéo Tầm Gần Vào Đầu (0% xung đột) -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(closeRange = it.closeRange.copy(enabled = enabled))
        }
        showToast(
            if (enabled) {
                "ĐÃ BẬT: Kéo Tầm Gần Vào Đầu (tách biệt 2X & Keo)"
            } else {
                "Đã tắt Kéo Tầm Gần Vào Đầu"
            }
        )
    }

    fun applyCloseRangeTier(tier: CloseRangeTier) {
        val updated = _uiState.value.config.let { cur ->
            cur.copy(
                closeRange = cur.closeRange.copy(
                    enabled = true,
                    boostMult = tier.boostMult,
                    f1JerkBoost = tier.f1JerkBoost,
                    snapKickPx = tier.snapKickPx,
                    punchPx = tier.punchPx,
                    velMinPxS = tier.velMinPxS,
                    settleDamp = tier.settleDamp,
                    scopeBypass = true
                )
            )
        }
        applyConfigWithAutoCaps(
            updated = updated,
            logEntry = "Bật Đầu Viên 1 -> ${tier.label} (Bứt ${TouchCurveEngine.fmt(tier.boostMult)}x · Giật F1 ${TouchCurveEngine.fmt(tier.f1JerkBoost)}x · +${tier.snapKickPx.toInt()}px)",
            toast = "Viên 1 Tầm Gần: ${tier.label} (${TouchCurveEngine.fmt(tier.boostMult)}x · F1 ${TouchCurveEngine.fmt(tier.f1JerkBoost)}x)",
            rootReason = "Viên 1 ${tier.label}"
        )
    }

    fun applyHyperSensitivityBoost() {
        val cur = _uiState.value.config
        val boosted = DaemonPresetFactory.applyHyperSensitivityBoost(cur, factor = 1.30f)
        applyConfigWithAutoCaps(
            updated = boosted,
            logEntry = "[Bơm Siêu Nhạy +30%] g_mid=${TouchCurveEngine.fmt(boosted.gMid)}x · sấy=${TouchCurveEngine.fmt(boosted.sustainUpGain)}x · keo=${TouchCurveEngine.fmt(boosted.downBoostMax)}x · 2X=${TouchCurveEngine.fmt(boosted.scopeConfig.baseGain)}x · macro=${boosted.steadyClimb.speedPxS}px/s",
            toast = "Đã bơm Siêu Nhạy +30% (g_mid ${TouchCurveEngine.fmt(boosted.gMid)}x · 2X ${TouchCurveEngine.fmt(boosted.scopeConfig.baseGain)}x)",
            rootReason = "Bơm Siêu Nhạy +30%"
        )
    }

    private fun applyConfigWithAutoCaps(
        updated: EngineConfig,
        logEntry: String,
        toast: String,
        rootReason: String
    ) {
        val caps = _uiState.value.maxCaps.toMutableMap()
        var capsChanged = false
        for (spec in SliderCatalog.allSpecs) {
            val v = updated.valueFor(spec.key)
            val cap = caps[spec.key] ?: spec.defaultMax
            if (v > cap) {
                caps[spec.key] = v.coerceAtMost(spec.hardMax)
                capsChanged = true
            }
        }
        OverlayRuntimeBridge.syncConfigFromApp(updated)
        _uiState.update {
            it.copy(
                config = updated,
                maxCaps = caps,
                conflicts = TouchCurveEngine.evaluateConflicts(updated)
            )
        }
        appendLog(logEntry)
        showToast(toast)
        viewModelScope.launch {
            repository.saveConfig(updated)
            if (capsChanged) repository.saveMaxCaps(caps)
        }
        if (_uiState.value.uiSettings.executionMode == DeviceExecutionMode.ROOT && updated.daemon.autoApplyDaemonRoot) {
            scheduleRootAutoApply(updated, rootReason)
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

    fun selectDaemonCombatPreset(preset: DaemonCombatPreset) {
        if (preset == DaemonCombatPreset.DEVICE_STOCK) {
            resetDeviceToStockSensitivity()
            return
        }
        val isRootGranted = _uiState.value.daemonRootStatus.rootAvailable == true
        val isRootMode = _uiState.value.uiSettings.executionMode == DeviceExecutionMode.ROOT && isRootGranted
        if (preset == DaemonCombatPreset.ROOT_HEADSHOT_APEX && !isRootMode) {
            showToast("Preset Root Kéo Đầu chỉ khả dụng khi máy đã cấp Root (uid=0) và đang ở Chế độ Root!")
            return
        }
        val cur = _uiState.value.config
        val targetDpi = if (preset == DaemonCombatPreset.MEDIUM_BALANCED || preset == DaemonCombatPreset.ROOT_HEADSHOT_APEX) {
            0
        } else {
            cur.daemon.targetDpi
        }
        val builtRaw = DaemonPresetFactory.buildConfig(
            preset = preset,
            preserveFireZone = cur.fireZone,
            preserveMoveZone = cur.moveZone,
            preserveJumpZone = cur.jumpZone,
            preserveKinematic3D = cur.kinematic3D,
            preserveScopeConfig = cur.scopeConfig,
            preserveGestureGate = cur.gestureGate,
            preserveCloseRange = cur.closeRange,
            preserveQuickScope = cur.quickScope,
            preserveSteadyClimb = cur.steadyClimb,
            preserveFormulaSelection = cur.formulaSelection,
            preserveHipfireStabilizer = cur.hipfireStabilizer,
            preserveRootHeadshotPro = cur.rootHeadshotPro,
            preserveAutoApplyRoot = cur.daemon.autoApplyDaemonRoot,
            preserveDpi = targetDpi,
            preserveFps120 = cur.daemon.fps120
        )
        val built = if (preset == DaemonCombatPreset.MEDIUM_BALANCED) {
            builtRaw.copy(
                scopeConfig = builtRaw.scopeConfig.copy(
                    enabled = cur.scopeConfig.enabled,
                    zoneCenterX = cur.scopeConfig.zoneCenterX,
                    zoneCenterY = cur.scopeConfig.zoneCenterY,
                    zoneRadius = cur.scopeConfig.zoneRadius,
                    zeroGateTrigger = cur.scopeConfig.zeroGateTrigger,
                    autoOffOnGloo = cur.scopeConfig.autoOffOnGloo
                )
            )
        } else {
            builtRaw
        }
        val caps = _uiState.value.maxCaps.toMutableMap()
        var capsChanged = false
        for (spec in SliderCatalog.allSpecs) {
            val v = built.valueFor(spec.key)
            val cap = caps[spec.key] ?: spec.defaultMax
            if (v > cap) {
                caps[spec.key] = v.coerceAtMost(spec.hardMax)
                capsChanged = true
            }
        }
        OverlayRuntimeBridge.syncConfigFromApp(built)
        _uiState.update {
            it.copy(
                config = built,
                maxCaps = caps,
                conflicts = TouchCurveEngine.evaluateConflicts(built)
            )
        }
        appendLog("Preset 59 khóa -> ${preset.label} (g_mid=${TouchCurveEngine.fmt(built.gMid)}, v_mid=${built.syncSpeed.toInt()}, sấy=${TouchCurveEngine.fmt(built.sustainUpGain)}, damp=${TouchCurveEngine.fmt(built.daemon.sustainDownDamp)})")
        showToast("Đã chọn ${preset.label}" + if (isRootMode && built.daemon.autoApplyDaemonRoot) " · Đang tự nạp Root..." else "")
        viewModelScope.launch {
            repository.saveConfig(built)
            if (capsChanged) repository.saveMaxCaps(caps)
        }
        if (isRootMode && built.daemon.autoApplyDaemonRoot) {
            scheduleRootAutoApply(built, preset.label)
        }
    }

    fun applySteadySprayTier(tier: SteadySprayTier) {
        val cur = _uiState.value.config
        val updated = DaemonPresetFactory.applySteadySprayTier(cur, tier)
        val caps = _uiState.value.maxCaps.toMutableMap()
        var capsChanged = false
        for (spec in SliderCatalog.allSpecs) {
            val v = updated.valueFor(spec.key)
            val cap = caps[spec.key] ?: spec.defaultMax
            if (v > cap) {
                caps[spec.key] = v.coerceAtMost(spec.hardMax)
                capsChanged = true
            }
        }
        OverlayRuntimeBridge.syncConfigFromApp(updated)
        _uiState.update {
            it.copy(
                config = updated,
                maxCaps = caps,
                conflicts = TouchCurveEngine.evaluateConflicts(updated)
            )
        }
        appendLog("Mức lực sấy đều -> ${tier.label} (g_mid=${TouchCurveEngine.fmt(updated.gMid)}, sấy=${TouchCurveEngine.fmt(updated.sustainUpGain)}, bù kéo ${updated.steadyClimb.speedPxS} px/s)")
        showToast("Mức sấy: ${tier.label}")
        viewModelScope.launch {
            repository.saveConfig(updated)
            if (capsChanged) repository.saveMaxCaps(caps)
        }
        if (_uiState.value.uiSettings.executionMode == DeviceExecutionMode.ROOT && updated.daemon.autoApplyDaemonRoot) {
            scheduleRootAutoApply(updated, "Mức ${tier.label}")
        }
    }

    fun toggleSteadyClimbEnabled(enabled: Boolean) {
        mutateConfig("Macro Bù Kéo Đều 100Hz -> ${if (enabled) "BẬT" else "TẮT"}", triggerRootSync = false) {
            it.copy(steadyClimb = it.steadyClimb.copy(enabled = enabled))
        }
        showToast(if (enabled) "ĐÃ BẬT: Bù kéo đều 100Hz khi tay kéo chậm lại" else "Đã tắt Bù kéo đều 100Hz")
    }

    fun toggleAutoApplyDaemonRoot(enabled: Boolean) {
        mutateConfig("Tự động nạp Root 98-auto-dpi.sh -> ${if (enabled) "BẬT" else "TẮT"}", triggerRootSync = enabled) {
            it.copy(daemon = it.daemon.copy(autoApplyDaemonRoot = enabled))
        }
        showToast(if (enabled) "Đã bật tự động nạp thẳng qua Root" else "Đã tắt tự nạp Root (chỉ xuất lệnh thủ công)")
    }

    /**
     * Strict fail-closed mode switcher:
     * - NO_ROOT is always allowed.
     * - ROOT can ONLY be entered if real `su -c id` verifies `uid=0`. If not yet verified, triggers live `su` check!
     */
    fun selectExecutionMode(mode: DeviceExecutionMode) {
        if (mode == DeviceExecutionMode.NO_ROOT) {
            updateUiSettings { it.copy(executionMode = DeviceExecutionMode.NO_ROOT, hasExplicitModeChoice = true) }
            appendLog("Chế độ thiết bị -> Không Root")
            showToast("Đã chuyển sang Chế độ Không Root")
            return
        }

        // Entering ROOT requires verified uid=0!
        if (_uiState.value.daemonRootStatus.rootAvailable == true) {
            updateUiSettings { it.copy(executionMode = DeviceExecutionMode.ROOT, hasExplicitModeChoice = true) }
            appendLog("Chế độ thiết bị -> Chế độ Root (uid=0)")
            showToast("Đã vào Chế độ Root Pro (uid=0)")
            refreshDaemonRootStatus()
        } else {
            requestRootAndEnterMode()
        }
    }

    fun requestRootAndEnterMode() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    daemonRootStatus = it.daemonRootStatus.copy(
                        isCheckingRoot = true,
                        statusSummary = "Đang xin & xác thực quyền Root (su / uid=0)..."
                    )
                )
            }
            val status = RootDaemonSync.queryDaemonStatus()
            _uiState.update { it.copy(daemonRootStatus = status) }
            appendLog("[Root Gate] ${status.statusSummary}")
            if (status.rootAvailable == true) {
                updateUiSettings { it.copy(executionMode = DeviceExecutionMode.ROOT, hasExplicitModeChoice = true) }
                showToast("Xác thực Root thành công (uid=0) · Đã mở khóa Chế độ Root Pro!")
            } else {
                updateUiSettings { it.copy(executionMode = DeviceExecutionMode.NO_ROOT) }
                showToast("App chưa được cấp quyền Root (su / uid=0) · Không thể vào Chế độ Root!")
            }
        }
    }

    fun toggleRootHeadshotPro(enabled: Boolean) {
        if (enabled && (_uiState.value.uiSettings.executionMode != DeviceExecutionMode.ROOT || _uiState.value.daemonRootStatus.rootAvailable != true)) {
            showToast("Bộ công thức Độc Quyền Root chỉ bật được khi app đã được cấp Root!")
            return
        }
        mutateConfig("Bộ Công Thức Độc Quyền ROOT -> ${if (enabled) "BẬT" else "TẮT"}") { cur ->
            cur.copy(
                rootHeadshotPro = cur.rootHeadshotPro.copy(enabled = enabled),
                hipfireStabilizer = if (enabled) cur.hipfireStabilizer.copy(enabled = false) else cur.hipfireStabilizer
            )
        }
        showToast(if (enabled) "ĐÃ BẬT: Bộ Công Thức Độc Quyền ROOT (Evdev 1px · Auto-Tilt · Pressure)" else "Đã tắt Bộ Công Thức Độc Quyền ROOT")
    }

    fun updateRootHeadPowerLevel(level: Float) {
        val clamped = (round(level.coerceIn(0.15f, 1.00f) * 20f) / 20f)
        mutateConfig("Sức mạnh Kéo Đầu Root Pro -> ${(clamped * 100f).toInt()}%") {
            it.copy(rootHeadshotPro = it.rootHeadshotPro.copy(enabled = true, headPowerLevel = clamped))
        }
    }

    fun toggleRootAutoTilt(enabled: Boolean) {
        mutateConfig("Root Auto-Tilt xoay trục tay -> ${if (enabled) "BẬT (6.5°)" else "TẮT"}") {
            it.copy(rootHeadshotPro = it.rootHeadshotPro.copy(enabled = true, autoTiltComp = enabled))
        }
    }

    fun toggleRootPressureBoost(enabled: Boolean) {
        mutateConfig("Root Pressure F1 lực nhấn -> ${if (enabled) "BẬT (0.55)" else "TẮT"}") {
            it.copy(rootHeadshotPro = it.rootHeadshotPro.copy(enabled = true, pressureBoost = enabled))
        }
    }

    fun toggleRootVerticalCorridor(enabled: Boolean) {
        mutateConfig("Root Hành Lang Đầu chống lệch X -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(rootHeadshotPro = it.rootHeadshotPro.copy(enabled = true, verticalCorridorLock = enabled))
        }
    }

    fun toggleRootEvdevZeroSlop(enabled: Boolean) {
        mutateConfig("Root Evdev 1px siêu phản hồi -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(rootHeadshotPro = it.rootHeadshotPro.copy(enabled = true, evdevZeroSlopPoll = enabled))
        }
    }

    fun toggleRootAntiChestDrop(enabled: Boolean) {
        mutateConfig("Root Khóa Tụt Ngực & Soft-Brake -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(rootHeadshotPro = it.rootHeadshotPro.copy(enabled = true, antiChestDropLock = enabled))
        }
    }

    fun updateMasterF1CloseHead(pct: Int) {
        applyUnifiedTransform("Bật Đầu Viên 1 & Tầm Gần -> $pct%") { UnifiedTuningMapper.applyMasterF1CloseHead(it, pct) }
    }

    fun updateMasterLiftAndSustain(pct: Int) {
        applyUnifiedTransform("Độ Nhạy Tổng & Sấy Viên 2–15 -> $pct%") { UnifiedTuningMapper.applyMasterLiftAndSustain(it, pct) }
    }

    fun updateMasterStrafe(pct: Int) {
        applyUnifiedTransform("Bám địch chạy chéo -> $pct%") { UnifiedTuningMapper.applyMasterStrafe(it, pct) }
    }

    fun updateMasterGlooReflex(pct: Int) {
        applyUnifiedTransform("Đặt keo & Phản xạ 2X -> $pct%") { UnifiedTuningMapper.applyMasterGlooReflex(it, pct) }
    }

    fun updateMasterScopeUltraLight(pct: Int) {
        applyUnifiedTransform("Ống Ngắm 2X/4X Siêu Nhạy Toàn Dải -> $pct%") {
            UnifiedTuningMapper.applyMasterScopeUltraLight(it, pct)
        }
    }

    fun toggleKinematic3DEnabled(enabled: Boolean) {
        mutateConfig("Công thức Bù Nhảy 3D & Di Chuyển (Hip-Fire) -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(kinematic3D = it.kinematic3D.copy(enabled = enabled))
        }
        showToast(if (enabled) "ĐÃ BẬT: Bù Nhảy 3D (Lên/Rơi/Chạm đất) & Di Chuyển (2X độc lập)" else "Đã tắt Bù Nhảy 3D & Di Chuyển")
    }

    fun updateKinematic3D(
        ascentDamp: Float = _uiState.value.config.kinematic3D.ascentDamp,
        descentLiftBoost: Float = _uiState.value.config.kinematic3D.descentLiftBoost,
        landingPrecisionScale: Float = _uiState.value.config.kinematic3D.landingPrecisionScale,
        strafeParallaxComp: Float = _uiState.value.config.kinematic3D.strafeParallaxComp,
        forwardBackComp: Float = _uiState.value.config.kinematic3D.forwardBackComp
    ) {
        mutateConfig(null) { cfg ->
            cfg.copy(
                kinematic3D = cfg.kinematic3D.copy(
                    enabled = true,
                    ascentDamp = (round(ascentDamp.coerceIn(0.55f, 1.00f) * 50f) / 50f),
                    descentLiftBoost = (round(descentLiftBoost.coerceIn(1.00f, 1.55f) * 50f) / 50f),
                    landingPrecisionScale = (round(landingPrecisionScale.coerceIn(0.80f, 1.15f) * 50f) / 50f),
                    strafeParallaxComp = (round(strafeParallaxComp.coerceIn(0f, 0.70f) * 50f) / 50f),
                    forwardBackComp = (round(forwardBackComp.coerceIn(0f, 0.35f) * 50f) / 50f)
                )
            )
        }
    }

    fun setSandboxJumpPhase(phase: JumpPhase) {
        _uiState.update { state ->
            val cur = state.sandboxKinematic3D
            val becomingAirborne = phase == JumpPhase.ASCENT || phase == JumpPhase.DESCENT
            val nextLatchedX = when {
                becomingAirborne && cur.isMoveHeld && (cur.moveDirX != 0f || cur.moveDirY != 0f) -> cur.moveDirX
                becomingAirborne -> cur.latchedJumpDirX
                else -> 0f
            }
            val nextLatchedY = when {
                becomingAirborne && cur.isMoveHeld && (cur.moveDirX != 0f || cur.moveDirY != 0f) -> cur.moveDirY
                becomingAirborne -> cur.latchedJumpDirY
                else -> 0f
            }
            state.copy(
                sandboxKinematic3D = cur.copy(
                    jumpPhase = phase,
                    latchedJumpDirX = nextLatchedX,
                    latchedJumpDirY = nextLatchedY
                )
            )
        }
    }

    fun setSandboxMoveVector(dirX: Float, dirY: Float) {
        val cleanX = if (abs(dirX) < 0.08f) 0f else dirX.coerceIn(-1f, 1f)
        val cleanY = if (abs(dirY) < 0.08f) 0f else dirY.coerceIn(-1f, 1f)
        val held = cleanX != 0f || cleanY != 0f
        _uiState.update { state ->
            val cur = state.sandboxKinematic3D
            val airborne = cur.jumpPhase == JumpPhase.ASCENT || cur.jumpPhase == JumpPhase.DESCENT
            val nextLatchedX = when {
                held -> cleanX
                airborne -> if (cur.latchedJumpDirX != 0f || cur.latchedJumpDirY != 0f) cur.latchedJumpDirX else cur.moveDirX
                else -> 0f
            }
            val nextLatchedY = when {
                held -> cleanY
                airborne -> if (cur.latchedJumpDirX != 0f || cur.latchedJumpDirY != 0f) cur.latchedJumpDirY else cur.moveDirY
                else -> 0f
            }
            state.copy(
                sandboxKinematic3D = cur.copy(
                    moveDirX = cleanX,
                    moveDirY = cleanY,
                    isMoveHeld = held,
                    latchedJumpDirX = nextLatchedX,
                    latchedJumpDirY = nextLatchedY
                )
            )
        }
    }

    fun toggleFloatingQuickScopeCircle(enabled: Boolean) {
        val ctx = getApplication<Application>().applicationContext
        if (enabled) {
            if (!Settings.canDrawOverlays(ctx)) {
                showToast("Hãy cấp quyền 'Hiển thị trên ứng dụng khác' rồi bấm bật lại Nút Tròn Đỏ/Xanh!")
                return
            }
            FloatingQuickScopeService.start(ctx)
            mutateConfig("Nút Tròn Nổi Đỏ/Xanh (2X Viên 1) -> BẬT", triggerRootSync = false) {
                it.copy(quickScope = it.quickScope.copy(floatingCircleEnabled = true))
            }
            showToast("Đã hiện Nút Tròn Nổi: Đỏ = Tắt · Xanh = Bật tự 2X viên 1!")
        } else {
            FloatingQuickScopeService.stop(ctx)
            mutateConfig("Nút Tròn Nổi Đỏ/Xanh -> TẮT", triggerRootSync = false) {
                it.copy(quickScope = it.quickScope.copy(floatingCircleEnabled = false, quickScopeArmed = false))
            }
            showToast("Đã tắt Nút Tròn Nổi Đỏ/Xanh")
        }
    }

    fun toggleHipfireStabilizer(enabled: Boolean) {
        mutateConfig("Ổn định Input Thuần 1.5s -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(hipfireStabilizer = it.hipfireStabilizer.copy(enabled = enabled))
        }
        showToast(
            if (enabled) {
                "ĐÃ BẬT Ổn định 1.5s (Chống nổ F1 · Mượt qua 1.5s · Giảm văng)"
            } else {
                "Đã tắt Ổn định 1.5s (Về đường cong v8 gốc)"
            }
        )
    }

    fun updateHipfireStabilizerScale(scale: Float) {
        val clamped = (kotlin.math.round(scale * 20f) / 20f).coerceIn(0.35f, 1.00f)
        mutateConfig(null) {
            it.copy(hipfireStabilizer = it.hipfireStabilizer.copy(enabled = true, firingGainScale = clamped))
        }
    }

    fun toggleSmoothFirstShotRamp(enabled: Boolean) {
        mutateConfig("Chống nổ viên đầu (F1 Ramp) -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(hipfireStabilizer = it.hipfireStabilizer.copy(smoothFirstShotRamp = enabled))
        }
    }

    fun toggleSmooth1500msTransition(enabled: Boolean) {
        mutateConfig("Chuyển mượt qua mốc 1.5s -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(hipfireStabilizer = it.hipfireStabilizer.copy(smooth1500msTransition = enabled))
        }
    }

    fun toggleLimitReversalWhileFiring(enabled: Boolean) {
        mutateConfig("Hạn chế văng đảo chiều khi giữ cò -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(hipfireStabilizer = it.hipfireStabilizer.copy(limitReversalWhileFiring = enabled))
        }
    }

    fun updateBurstTargetMs(targetMs: Int) {
        val clamped = ((targetMs + 25) / 50 * 50).coerceIn(250, 1200)
        mutateConfig(null) {
            it.copy(hipfireStabilizer = it.hipfireStabilizer.copy(burstTargetMs = clamped))
        }
    }

    fun toggleNonFiringCalibrationMode(enabled: Boolean) {
        mutateConfig("Chế độ Đo chuẩn KHÔNG bắn -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(hipfireStabilizer = it.hipfireStabilizer.copy(nonFiringCalibrationMode = enabled))
        }
        if (enabled) {
            _uiState.update { it.copy(sandboxScopeActive = false) }
            showToast("Đo chuẩn KHÔNG bắn: 0.4345°/đv · Deadzone 12px · FOV 60°")
        }
    }

    private fun applyUnifiedTransform(logEntry: String, transform: (EngineConfig) -> EngineConfig) {
        val updated = transform(_uiState.value.config)
        val caps = _uiState.value.maxCaps.toMutableMap()
        var capsChanged = false
        for (spec in SliderCatalog.allSpecs) {
            val v = updated.valueFor(spec.key)
            val cap = caps[spec.key] ?: spec.defaultMax
            if (v > cap) {
                caps[spec.key] = v.coerceAtMost(spec.hardMax)
                capsChanged = true
            }
        }
        OverlayRuntimeBridge.syncConfigFromApp(updated)
        _uiState.update {
            it.copy(
                config = updated,
                maxCaps = caps,
                conflicts = TouchCurveEngine.evaluateConflicts(updated)
            )
        }
        appendLog(logEntry)
        viewModelScope.launch {
            repository.saveConfig(updated)
            if (capsChanged) repository.saveMaxCaps(caps)
        }
        if (updated.daemon.autoApplyDaemonRoot && _uiState.value.uiSettings.executionMode == DeviceExecutionMode.ROOT) {
            scheduleRootAutoApply(updated, logEntry)
        }
    }

    fun refreshDaemonRootStatus() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(daemonRootStatus = it.daemonRootStatus.copy(isCheckingRoot = true, isApplying = true))
            }
            val status = RootDaemonSync.queryDaemonStatus()
            _uiState.update { it.copy(daemonRootStatus = status) }
            appendLog("[Root Status] ${status.statusSummary}")
            val curSettings = _uiState.value.uiSettings
            if (status.rootAvailable != true) {
                // STRICT ROOT GATE: Never stay in ROOT mode if uid=0 is not granted!
                if (curSettings.executionMode == DeviceExecutionMode.ROOT) {
                    updateUiSettings { it.copy(executionMode = DeviceExecutionMode.NO_ROOT) }
                } else {
                    OverlayRuntimeBridge.syncExecutionSettingsFromApp(
                        mode = DeviceExecutionMode.NO_ROOT,
                        rootAvailable = false
                    )
                }
            } else {
                // Root granted (uid=0): auto-enter ROOT if user hasn't explicitly chosen NO_ROOT
                if (!curSettings.hasExplicitModeChoice && curSettings.executionMode != DeviceExecutionMode.ROOT) {
                    updateUiSettings { it.copy(executionMode = DeviceExecutionMode.ROOT) }
                } else {
                    OverlayRuntimeBridge.syncExecutionSettingsFromApp(
                        mode = curSettings.executionMode,
                        rootAvailable = true
                    )
                }
            }
        }
    }

    fun applyMediumSensitivityMode() {
        selectDaemonCombatPreset(DaemonCombatPreset.MEDIUM_BALANCED)
    }

    /**
     * 1-tap full reset back to stock device sensitivity & stock DPI (0):
     * - Disables TouchSwitch acceleration (all gains -> 1.00x, DPI -> 0).
     * - If device has Root (uid=0), immediately runs `98-auto-dpi.sh accel off`,
     *   `wm density reset`, restores original `pointer_speed`, and cleans up the guard script.
     */
    fun resetDeviceToStockSensitivity() {
        rootAutoApplyJob?.cancel()
        val cur = _uiState.value.config
        val stockRaw = DaemonPresetFactory.buildConfig(
            preset = DaemonCombatPreset.DEVICE_STOCK,
            preserveFireZone = cur.fireZone,
            preserveMoveZone = cur.moveZone,
            preserveJumpZone = cur.jumpZone,
            preserveKinematic3D = cur.kinematic3D,
            preserveAutoApplyRoot = cur.daemon.autoApplyDaemonRoot,
            preserveDpi = 0,
            preserveFps120 = false
        )
        val stockConfig = stockRaw.copy(
            scopeConfig = stockRaw.scopeConfig.copy(
                zoneCenterX = cur.scopeConfig.zoneCenterX,
                zoneCenterY = cur.scopeConfig.zoneCenterY,
                zoneRadius = cur.scopeConfig.zoneRadius
            )
        )
        OverlayRuntimeBridge.syncConfigFromApp(stockConfig)
        _uiState.update {
            it.copy(
                config = stockConfig,
                conflicts = TouchCurveEngine.evaluateConflicts(stockConfig)
            )
        }
        appendLog("[Reset Gốc Máy] Đã tắt tăng nhạy (1.00x) & đặt DPI về gốc máy (0)")
        viewModelScope.launch {
            repository.saveConfig(stockConfig)
            val appPkg = getApplication<Application>().packageName
            val hasRoot = _uiState.value.daemonRootStatus.rootAvailable == true || RootDaemonSync.verifyRootGranted()
            if (hasRoot) {
                _uiState.update {
                    it.copy(
                        daemonRootStatus = it.daemonRootStatus.copy(
                            isApplying = true,
                            statusSummary = "Đang khôi phục độ nhạy & DPI gốc máy qua Root..."
                        )
                    )
                }
                val status = RootDaemonSync.resetDeviceToStockDefaults(appPkg)
                _uiState.update { it.copy(daemonRootStatus = status) }
                appendLog("[Root Reset] ${status.statusSummary}")
                showToast("Đã khôi phục 100% độ nhạy & DPI gốc của máy!")
            } else {
                showToast("Đã đưa về Độ Nhạy & DPI Gốc Máy (tắt tăng nhạy). Xem tab Xuất để chạy lệnh ADB nếu từng chỉnh DPI.")
            }
        }
    }

    fun applyCurrentConfigToRootNow() {
        if (_uiState.value.daemonRootStatus.rootAvailable != true) {
            showToast("Chưa cấp quyền Root (uid=0) · Không thể nạp 98-auto-dpi.sh!")
            requestRootAndEnterMode()
            return
        }
        val cfg = _uiState.value.config
        val appPkg = getApplication<Application>().packageName
        rootAutoApplyJob?.cancel()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    daemonRootStatus = it.daemonRootStatus.copy(
                        isApplying = true,
                        statusSummary = "Đang nạp cấu hình vào Kernel (kèm Guard tự hoàn nguyên khi gỡ app)..."
                    )
                )
            }
            val status = RootDaemonSync.applyConfigToDaemon(cfg, cfg.daemon.activePreset.label, appPkg)
            _uiState.update { it.copy(daemonRootStatus = status) }
            if (status.rootAvailable != true) {
                updateUiSettings { it.copy(executionMode = DeviceExecutionMode.NO_ROOT) }
            }
            appendLog("[Root Apply] ${status.statusSummary}")
            showToast(status.statusSummary)
        }
    }

    private fun scheduleRootAutoApply(cfg: EngineConfig, reason: String) {
        val appPkg = getApplication<Application>().packageName
        rootAutoApplyJob?.cancel()
        rootAutoApplyJob = viewModelScope.launch {
            delay(350L)
            _uiState.update {
                it.copy(
                    daemonRootStatus = it.daemonRootStatus.copy(
                        isApplying = true,
                        statusSummary = "Đang tự nạp Root ($reason)..."
                    )
                )
            }
            val status = RootDaemonSync.applyConfigToDaemon(cfg, reason, appPkg)
            _uiState.update { it.copy(daemonRootStatus = status) }
            appendLog("[Root Auto] ${status.statusSummary}")
        }
    }

    fun toggleQuickScopeArmed(armed: Boolean) {
        mutateConfig("Chế độ Lia bắn -> Bật ngắm nhanh: ${if (armed) "BẬT" else "TẮT"}") {
            it.copy(quickScope = it.quickScope.copy(quickScopeArmed = armed))
        }
        showToast(if (armed) "ĐÃ BẬT: Lia nút bắn sẽ tự bấm ngắm 2X (${_uiState.value.config.quickScope.triggerDelayMs}ms)" else "Đã tắt chế độ tự bật ngắm")
    }

    fun toggleQuickScopeAutoPreset(enabled: Boolean) {
        mutateConfig("Tự chuyển preset Ngắm khi bật icon nổi -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(quickScope = it.quickScope.copy(autoSwitchDaemonPreset = enabled))
        }
    }

    fun applyQuickScopeSpeedPreset(label: String, delayMs: Int, holdMs: Int, triggerPx: Int) {
        mutateConfig("Tốc độ bật ngắm -> $label (${delayMs}ms / giữ ${holdMs}ms / nhích ${triggerPx}px)") {
            it.copy(
                quickScope = it.quickScope.copy(
                    triggerDelayMs = delayMs,
                    tapHoldMs = holdMs,
                    triggerDragPx = triggerPx
                )
            )
        }
        showToast("Tốc độ bật ngắm: $label (${delayMs}ms)")
    }

    fun selectQuickScopeInjectionMode(mode: com.example.model.QuickScopeInjectionMode) {
        mutateConfig("Kênh bơm chạm Bật Ngắm -> ${mode.label}") {
            it.copy(quickScope = it.quickScope.copy(injectionMode = mode))
        }
        showToast("Kênh bơm chạm: ${mode.label}")
    }

    fun toggleQuickScopeTapFlash(enabled: Boolean) {
        mutateConfig("Tia nháy tím kiểm chứng 2X -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(quickScope = it.quickScope.copy(showTapFlash = enabled))
        }
    }

    fun setTargetDpi(dpi: Int) {
        val clamped = if (dpi <= 0) 0 else dpi.coerceIn(320, 640)
        val label = if (clamped == 0) "Giữ nguyên DPI gốc máy (wm density reset)" else "DPI com.garena.ffvn -> $clamped"
        mutateConfig(label) {
            it.copy(daemon = it.daemon.copy(targetDpi = clamped))
        }
    }

    fun toggleFps120(enabled: Boolean) {
        mutateConfig("Lệnh 98-auto-dpi.sh fps -> ${if (enabled) "120" else "normal"}") {
            it.copy(daemon = it.daemon.copy(fps120 = enabled))
        }
    }

    fun selectWeaponPreset(preset: WeaponPreset) {
        mutateConfig("Preset súng -> ${preset.label} (delay=${preset.shotDelayMs.toInt()}ms)") {
            it.copy(
                weaponPreset = preset,
                shotDelayMs = preset.shotDelayMs,
                headHoldMs = preset.headHoldMs,
                jdragValleyBoost = preset.jdragValleyBoost
            )
        }
        showToast("Đã canh nhịp ra đạn: ${preset.label} (${preset.shotDelayMs.toInt()}ms)")
    }

    fun toggleStrafeMode(enabled: Boolean) {
        mutateConfig("Kéo Chéo Địch Chạy -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(strafeMode = enabled)
        }
    }

    fun toggleScopeModeEnabled(enabled: Boolean) {
        mutateConfig("Chế độ Bắn Ống Ngắm -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(scopeConfig = it.scopeConfig.copy(enabled = enabled))
        }
        if (!enabled) {
            _uiState.update { it.copy(sandboxScopeActive = false) }
        }
    }

    fun toggleScopeAutoOffOnGloo(autoOff: Boolean) {
        mutateConfig("Tự tắt Ngắm khi kéo keo -> ${if (autoOff) "BẬT" else "TẮT"}") {
            it.copy(scopeConfig = it.scopeConfig.copy(autoOffOnGloo = autoOff))
        }
    }

    fun toggleScopeZeroGate(enabled: Boolean) {
        mutateConfig("Cổng Ngắm 0-Lag (1px) -> ${if (enabled) "BẬT" else "TẮT"}") {
            it.copy(scopeConfig = it.scopeConfig.copy(zeroGateTrigger = enabled))
        }
    }

    fun selectScopeRangePreset(preset: ScopeRangePreset) {
        mutateConfig("Tầm Ống Ngắm v6 -> ${preset.label} (Nền ${TouchCurveEngine.fmt(preset.baseGain)}x · F1 +${preset.stictionKickPx.toInt()}px · Bám X ${TouchCurveEngine.fmt(preset.movingTrackX)}x)") {
            it.copy(
                scopeConfig = it.scopeConfig.copy(
                    rangePreset = preset,
                    stictionKickPx = preset.stictionKickPx,
                    subLinearExp = preset.subLinearExp,
                    derivKick = preset.derivKick,
                    headBudgetPx = preset.headBudgetPx,
                    baseGain = preset.baseGain,
                    breakBoost = preset.breakBoost,
                    headBrake = preset.headBrake,
                    afterCap = preset.afterCap,
                    breakPx = preset.breakPx,
                    xRailDamp = preset.xRailDamp,
                    movingTrackX = preset.movingTrackX,
                    diagYComp = preset.diagYComp
                )
            )
        }
        showToast("Ống Ngắm ${preset.label}: Phá F1 +${preset.stictionKickPx.toInt()}px · Bám X ${TouchCurveEngine.fmt(preset.movingTrackX)}x · Ngân sách ${preset.headBudgetPx.toInt()}px")
    }

    fun toggleSandboxScopeActive() {
        if (!_uiState.value.config.scopeConfig.enabled) {
            showToast("Hãy bật Chế độ Bắn Ống Ngắm trước")
            return
        }
        val next = !_uiState.value.sandboxScopeActive
        _uiState.update { it.copy(sandboxScopeActive = next) }
        appendLog("Nút Ngắm 2X -> ${if (next) "BẬT ỐNG NGẮM (2 Nhịp)" else "TẮT (Về bắn thường)"}")
        showToast(if (next) "ỐNG NGẮM: ĐANG BẬT (Nhịp 1 Bung ngực → Nhịp 2 Khóa đầu)" else "ỐNG NGẮM: ĐÃ TẮT")
    }

    fun handleSandboxTap(normX: Float, normY: Float, aspectRatio: Float) {
        val sc = _uiState.value.config.scopeConfig
        if (sc.enabled && TouchCurveEngine.isPointInZone(normX, normY, sc.zoneCenterX, sc.zoneCenterY, sc.zoneRadius, aspectRatio)) {
            toggleSandboxScopeActive()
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
        val cur = _uiState.value.config
        val resetRaw = DaemonPresetFactory.buildConfig(
            preset = DaemonCombatPreset.MEDIUM_BALANCED,
            preserveFireZone = cur.fireZone,
            preserveMoveZone = cur.moveZone,
            preserveJumpZone = cur.jumpZone,
            preserveKinematic3D = cur.kinematic3D,
            preserveGestureGate = cur.gestureGate,
            preserveQuickScope = cur.quickScope,
            preserveFormulaSelection = cur.formulaSelection,
            preserveHipfireStabilizer = cur.hipfireStabilizer.copy(enabled = false),
            preserveAutoApplyRoot = cur.daemon.autoApplyDaemonRoot,
            preserveDpi = 0,
            preserveFps120 = false
        )
        val resetConfig = resetRaw.copy(
            scopeConfig = resetRaw.scopeConfig.copy(
                enabled = cur.scopeConfig.enabled,
                zoneCenterX = cur.scopeConfig.zoneCenterX,
                zoneCenterY = cur.scopeConfig.zoneCenterY,
                zoneRadius = cur.scopeConfig.zoneRadius
            )
        )
        mutateConfig("Khôi phục chuẩn Nhạy Trung Bình (2.40x · DPI gốc máy)") { resetConfig }
        showToast("Đã khôi phục chuẩn Nhạy Trung Bình · DPI gốc máy")
    }

    fun openFullScreenCalibrator(open: Boolean, target: CalibrationTarget = _uiState.value.calibrationTarget) {
        _uiState.update { it.copy(showFullScreenCalibrator = open, calibrationTarget = target) }
    }

    fun selectCalibrationTarget(target: CalibrationTarget) {
        _uiState.update { it.copy(calibrationTarget = target) }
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
                    centerX = centerX.coerceIn(0.04f, 0.96f),
                    centerY = centerY.coerceIn(0.06f, 0.96f),
                    radius = radius.coerceIn(0.045f, 0.24f),
                    rotationDeg = rotationDeg
                )
            )
        }
    }

    fun updateScopeZone(
        centerX: Float = _uiState.value.config.scopeConfig.zoneCenterX,
        centerY: Float = _uiState.value.config.scopeConfig.zoneCenterY,
        radius: Float = _uiState.value.config.scopeConfig.zoneRadius
    ) {
        mutateConfig(null) { cfg ->
            cfg.copy(
                scopeConfig = cfg.scopeConfig.copy(
                    zoneCenterX = centerX.coerceIn(0.04f, 0.96f),
                    zoneCenterY = centerY.coerceIn(0.06f, 0.96f),
                    zoneRadius = radius.coerceIn(0.05f, 0.24f)
                )
            )
        }
    }

    fun updateMoveZone(
        enabled: Boolean = _uiState.value.config.moveZone.enabled,
        centerX: Float = _uiState.value.config.moveZone.centerX,
        centerY: Float = _uiState.value.config.moveZone.centerY,
        radius: Float = _uiState.value.config.moveZone.radius
    ) {
        mutateConfig(null) { cfg ->
            cfg.copy(
                moveZone = cfg.moveZone.copy(
                    enabled = enabled,
                    centerX = centerX.coerceIn(0.04f, 0.96f),
                    centerY = centerY.coerceIn(0.06f, 0.96f),
                    radius = radius.coerceIn(0.05f, 0.28f)
                )
            )
        }
    }

    fun updateJumpZone(
        enabled: Boolean = _uiState.value.config.jumpZone.enabled,
        centerX: Float = _uiState.value.config.jumpZone.centerX,
        centerY: Float = _uiState.value.config.jumpZone.centerY,
        radius: Float = _uiState.value.config.jumpZone.radius
    ) {
        mutateConfig(null) { cfg ->
            cfg.copy(
                jumpZone = cfg.jumpZone.copy(
                    enabled = enabled,
                    centerX = centerX.coerceIn(0.04f, 0.96f),
                    centerY = centerY.coerceIn(0.06f, 0.96f),
                    radius = radius.coerceIn(0.045f, 0.24f)
                )
            )
        }
    }

    fun moveActiveCalibrationZone(nx: Float, ny: Float) {
        when (_uiState.value.calibrationTarget) {
            CalibrationTarget.FIRE_BUTTON -> updateFireZone(centerX = nx, centerY = ny)
            CalibrationTarget.SCOPE_BUTTON -> updateScopeZone(centerX = nx, centerY = ny)
            CalibrationTarget.MOVE_JOYSTICK -> updateMoveZone(centerX = nx, centerY = ny)
            CalibrationTarget.JUMP_BUTTON -> updateJumpZone(centerX = nx, centerY = ny)
        }
    }

    fun resizeActiveCalibrationZone(radius: Float) {
        when (_uiState.value.calibrationTarget) {
            CalibrationTarget.FIRE_BUTTON -> updateFireZone(radius = radius)
            CalibrationTarget.SCOPE_BUTTON -> updateScopeZone(radius = radius)
            CalibrationTarget.MOVE_JOYSTICK -> updateMoveZone(radius = radius)
            CalibrationTarget.JUMP_BUTTON -> updateJumpZone(radius = radius)
        }
    }

    fun nudgeActiveCalibrationZone(deltaX: Float, deltaY: Float) {
        when (_uiState.value.calibrationTarget) {
            CalibrationTarget.FIRE_BUTTON -> {
                val fz = _uiState.value.config.fireZone
                updateFireZone(centerX = fz.centerX + deltaX, centerY = fz.centerY + deltaY)
            }
            CalibrationTarget.SCOPE_BUTTON -> {
                val sc = _uiState.value.config.scopeConfig
                updateScopeZone(centerX = sc.zoneCenterX + deltaX, centerY = sc.zoneCenterY + deltaY)
            }
            CalibrationTarget.MOVE_JOYSTICK -> {
                val mz = _uiState.value.config.moveZone
                updateMoveZone(centerX = mz.centerX + deltaX, centerY = mz.centerY + deltaY)
            }
            CalibrationTarget.JUMP_BUTTON -> {
                val jz = _uiState.value.config.jumpZone
                updateJumpZone(centerX = jz.centerX + deltaX, centerY = jz.centerY + deltaY)
            }
        }
    }

    fun applyThreeTapCalibration(taps: List<Pair<Float, Float>>, aspectRatio: Float) {
        if (taps.isEmpty()) return
        val avgX = taps.map { it.first }.average().toFloat().coerceIn(0.04f, 0.96f)
        val avgY = taps.map { it.second }.average().toFloat().coerceIn(0.06f, 0.96f)
        val maxSpread = taps.maxOf { (tx, ty) ->
            hypot((tx - avgX) * aspectRatio, ty - avgY)
        }
        val autoRadius = (maxSpread + 0.088f).coerceIn(0.095f, 0.165f)
        val target = _uiState.value.calibrationTarget
        when (target) {
            CalibrationTarget.FIRE_BUTTON -> updateFireZone(enabled = true, centerX = avgX, centerY = avgY, radius = autoRadius)
            CalibrationTarget.SCOPE_BUTTON -> updateScopeZone(centerX = avgX, centerY = avgY, radius = autoRadius)
            CalibrationTarget.MOVE_JOYSTICK -> updateMoveZone(enabled = true, centerX = avgX, centerY = avgY, radius = autoRadius.coerceAtLeast(0.125f))
            CalibrationTarget.JUMP_BUTTON -> updateJumpZone(enabled = true, centerX = avgX, centerY = avgY, radius = autoRadius)
        }
        appendLog(
            "Tự học 3 chạm (${target.label}): (${TouchCurveEngine.fmt(avgX * 100f, 1)}%, ${TouchCurveEngine.fmt(avgY * 100f, 1)}%)"
        )
        showToast("Đã tự học vị trí ${target.label} từ 3 cú chạm!")
    }

    fun applyFireZonePreset(presetName: String, cx: Float, cy: Float, r: Float) {
        when (_uiState.value.calibrationTarget) {
            CalibrationTarget.FIRE_BUTTON -> updateFireZone(enabled = true, centerX = cx, centerY = cy, radius = r)
            CalibrationTarget.SCOPE_BUTTON -> updateScopeZone(centerX = cx, centerY = cy, radius = r)
            CalibrationTarget.MOVE_JOYSTICK -> updateMoveZone(enabled = true, centerX = cx, centerY = cy, radius = r)
            CalibrationTarget.JUMP_BUTTON -> updateJumpZone(enabled = true, centerX = cx, centerY = cy, radius = r)
        }
        appendLog("Preset ${presetName}: (${TouchCurveEngine.fmt(cx * 100f, 1)}%, ${TouchCurveEngine.fmt(cy * 100f, 1)}%)")
        showToast("Đã đặt vùng: $presetName")
    }

    fun setHudGuideUri(uri: Uri?) {
        _uiState.update { it.copy(hudGuideUri = uri) }
        if (uri != null) {
            appendLog("Đã nạp ảnh HUD tùy chỉnh làm nền căn")
            showToast("Đã đổi ảnh nền HUD")
        }
    }

    fun toggleShowDefaultHudBackground(show: Boolean) {
        updateUiSettings { it.copy(showDefaultHudBackground = show) }
    }

    fun updateGestureGate(
        enabled: Boolean = _uiState.value.config.gestureGate.enabled,
        minVelocityPxS: Float = _uiState.value.config.gestureGate.minVelocityPxS,
        minTravelPx: Float = _uiState.value.config.gestureGate.minTravelPx,
        maxConeAngleDeg: Float = _uiState.value.config.gestureGate.maxConeAngleDeg,
        glooDownBypass: Boolean = _uiState.value.config.gestureGate.glooDownBypass,
        glooReversalEnabled: Boolean = _uiState.value.config.gestureGate.glooReversalEnabled,
        glooReversalPx: Float = _uiState.value.config.gestureGate.glooReversalPx,
        glooReversalVelPxS: Float = _uiState.value.config.gestureGate.glooReversalVelPxS,
        glooReversalMult: Float = _uiState.value.config.gestureGate.glooReversalMult
    ) {
        mutateConfig(null) { cfg ->
            cfg.copy(
                gestureGate = cfg.gestureGate.copy(
                    enabled = enabled,
                    minVelocityPxS = minVelocityPxS.coerceIn(80f, 600f),
                    minTravelPx = minTravelPx.coerceIn(6f, 60f),
                    maxConeAngleDeg = maxConeAngleDeg.coerceIn(20f, 75f),
                    glooDownBypass = glooDownBypass,
                    glooReversalEnabled = glooReversalEnabled,
                    glooReversalPx = glooReversalPx.coerceIn(4f, 30f),
                    glooReversalVelPxS = glooReversalVelPxS.coerceIn(40f, 280f),
                    glooReversalMult = glooReversalMult.coerceIn(1.00f, 12.00f)
                )
            )
        }
    }

    /**
     * Full v5.0 real-combat Sandbox telemetry:
     * - Tracks highest peakY (UP -> DOWN Turbo Gloo Reversal)
     * - Tracks lowest valleyY (DOWN/DIAG -> UP Valley-Pivot J-Drag)
     * - Evaluates 2-Stage Scope Headshot Mode when Scope Zone is active
     * - Auto-exits Scope Mode on fast Gloo Reversal when autoOffOnGloo == true
     */
    fun recordSandboxSwipe(
        startNormX: Float,
        startNormY: Float,
        points: List<SandboxPoint>,
        canvasWidthPx: Float,
        canvasHeightPx: Float,
        dxPx: Float,
        dyPx: Float,
        durationMs: Long
    ) {
        val cfg = _uiState.value.config
        val scopeWasActive = _uiState.value.sandboxScopeActive
        val scaleX = canvasWidthPx.coerceAtLeast(1f)
        val scaleY = canvasHeightPx.coerceAtLeast(1f)
        val aspectRatio = (scaleX / scaleY).coerceAtLeast(1f)

        // Track highest point (min normY) AND lowest initial valley (max normY before hooking up)
        var peakIdx = -1
        var minNormY = startNormY
        var valleyIdx = -1
        var maxNormY = startNormY
        points.forEachIndexed { idx, pt ->
            if (pt.normY < minNormY) {
                minNormY = pt.normY
                peakIdx = idx
            }
            if (pt.normY > maxNormY && (peakIdx < 0 || (startNormY - minNormY) * scaleY < 20f)) {
                maxNormY = pt.normY
                valleyIdx = idx
            }
        }

        val latestPt = points.lastOrNull()
        val peakUpPx = ((startNormY - minNormY) * scaleY).coerceAtLeast(0f)
        val dropFromPeakPx = if (latestPt != null && peakIdx >= 0) {
            ((latestPt.normY - minNormY) * scaleY).coerceAtLeast(0f)
        } else 0f

        val valleyDownPx = ((maxNormY - startNormY) * scaleY).coerceAtLeast(0f)
        val valleyPt = if (valleyIdx in points.indices) points[valleyIdx] else null
        val hookDxPx = if (latestPt != null && valleyPt != null && valleyDownPx >= 6f) {
            (latestPt.normX - valleyPt.normX) * scaleX
        } else dxPx
        val hookUpPx = if (latestPt != null && valleyPt != null && valleyDownPx >= 6f) {
            (valleyPt.normY - latestPt.normY) * scaleY
        } else -dyPx

        val hookElapsedMs = if (latestPt != null && valleyPt != null && valleyDownPx >= 6f && hookUpPx >= 10f) {
            (latestPt.timestampMs - valleyPt.timestampMs).coerceAtLeast(16L)
        } else durationMs.coerceAtLeast(16L)

        // Instantaneous downward velocity after peak
        var instDownVelPxS = 0f
        if (latestPt != null && peakIdx >= 0 && points.size > peakIdx + 1) {
            val refIdx = (points.size - 3).coerceAtLeast(peakIdx)
            val refPt = points[refIdx]
            val segDownPx = (latestPt.normY - refPt.normY) * scaleY
            val segDtSec = ((latestPt.timestampMs - refPt.timestampMs).coerceAtLeast(10L)) / 1000f
            if (segDownPx > 0f) {
                instDownVelPxS = (segDownPx / segDtSec).coerceIn(0f, 5500f)
            }
        }

        // Natural thumb deceleration check for Head-Lock Brake Pro
        var isDecelerating = false
        if (points.size >= 5) {
            val pMid = points[points.size - 3]
            val pPrev = points[points.size - 5]
            val pLast = points.last()
            val v1 = hypot((pMid.normX - pPrev.normX) * scaleX, (pMid.normY - pPrev.normY) * scaleY) /
                ((pMid.timestampMs - pPrev.timestampMs).coerceAtLeast(8L) / 1000f)
            val v2 = hypot((pLast.normX - pMid.normX) * scaleX, (pLast.normY - pMid.normY) * scaleY) /
                ((pLast.timestampMs - pMid.timestampMs).coerceAtLeast(8L) / 1000f)
            isDecelerating = v2 < v1 * 0.72f
        }

        val travelPx = if (valleyDownPx >= 6f && hookUpPx >= 10f) {
            hypot(hookDxPx, hookUpPx)
        } else {
            hypot(dxPx, dyPx)
        }
        val dtSec = (hookElapsedMs.coerceAtLeast(16L)) / 1000f
        val velocityPxS = (travelPx / dtSec).coerceIn(0f, 4200f)

        val effAngleDeg = if (travelPx > 1f) {
            val ax = if (valleyDownPx >= 6f && hookUpPx >= 10f) hookDxPx else dxPx
            val ay = if (valleyDownPx >= 6f && hookUpPx >= 10f) hookUpPx else -dyPx
            Math.toDegrees(atan2(abs(ax).toDouble(), ay.toDouble())).toFloat()
        } else 0f

        val gateEval = TouchCurveEngine.evaluateDualGate(
            startNormX = startNormX,
            startNormY = startNormY,
            dxPx = dxPx,
            dyPx = dyPx,
            velocityPxS = velocityPxS,
            aspectRatio = aspectRatio,
            config = cfg,
            peakUpPx = peakUpPx,
            dropFromPeakPx = dropFromPeakPx,
            instDownVelPxS = instDownVelPxS,
            valleyDownPx = valleyDownPx,
            hookDxPx = hookDxPx,
            hookUpPx = hookUpPx,
            scopeActive = scopeWasActive
        )

        // Curvature / Arc turn rate (deg) for tracking moving/strafing targets in C-curve drags
        var turnRateDeg = 0f
        if (points.size >= 4) {
            val p0 = points[points.size - 4]
            val p1 = points[points.size - 2]
            val p2 = points.last()
            val a1 = Math.toDegrees(atan2(((p1.normX - p0.normX) * scaleX).toDouble(), ((p0.normY - p1.normY) * scaleY).toDouble())).toFloat()
            val a2 = Math.toDegrees(atan2(((p2.normX - p1.normX) * scaleX).toDouble(), ((p1.normY - p2.normY) * scaleY).toDouble())).toFloat()
            turnRateDeg = abs(a2 - a1).coerceAtMost(60f)
        }

        // Per-frame upward micro-deltas for Derivative Kick & integrated Head-Budget Cap
        val lastDeltaUpPx = if (points.size >= 2) {
            ((points[points.size - 2].normY - points.last().normY) * scaleY).coerceAtLeast(1.2f)
        } else (-dyPx).coerceAtLeast(1.2f)
        val prevDeltaUpPx = if (points.size >= 3) {
            ((points[points.size - 3].normY - points[points.size - 2].normY) * scaleY).coerceAtLeast(0f)
        } else 0f

        var integratedScopeOutPx = -1f
        if (gateEval.isScopeShotActive && points.size >= 2) {
            var acc = 0f
            var prevStep = 0f
            val startTime = points.first().timestampMs
            val lambdaPx = (cfg.scopeConfig.breakPx * 0.25f).coerceIn(10f, 18f)
            for (i in 1 until points.size) {
                val stepUp = ((points[i - 1].normY - points[i].normY) * scaleY).coerceAtLeast(0f)
                if (stepUp > 0f) {
                    val stepTravel = ((startNormY - points[i].normY) * scaleY).coerceAtLeast(stepUp)
                    val stepElapsed = (points[i].timestampMs - startTime).coerceAtLeast(8L)
                    val s = TouchCurveEngine.sampleGainCurve(
                        config = cfg,
                        velocityPxS = velocityPxS,
                        angleDeg = effAngleDeg,
                        travelPx = stepTravel,
                        elapsedMs = stepElapsed,
                        isJDragHook = gateEval.isJDragHook,
                        isScopeShot = true,
                        isDecelerating = isDecelerating,
                        deltaUpPx = stepUp,
                        prevDeltaUpPx = prevStep,
                        cumulativeOutUpPx = acc,
                        turnRateDeg = turnRateDeg
                    )
                    acc += stepUp * s.gainY + s.additiveKickPx * (stepUp / lambdaPx)
                    prevStep = stepUp
                }
            }
            integratedScopeOutPx = acc
        }

        // Compute stateful LuGre bristle deflection along real swipe path when B (LuGre) is selected
        var luGreZ = -1f
        if (cfg.formulaSelection.f1BreakAlgo == F1BreakAlgo.LUGRE_DYNAMIC && points.size >= 2) {
            val bristle = LuGreBristleState()
            for (i in 1 until points.size) {
                val segUp = ((points[i - 1].normY - points[i].normY) * scaleY).coerceAtLeast(0f)
                val segDt = ((points[i].timestampMs - points[i - 1].timestampMs).coerceAtLeast(6L)) / 1000f
                val segV = (segUp / segDt).coerceIn(0f, 3500f)
                bristle.step(segV, segDt)
            }
            luGreZ = bristle.z
        }

        val isCalibNonFiring = cfg.hipfireStabilizer.nonFiringCalibrationMode
        val effectiveDurationMs = durationMs.coerceAtLeast(16L)
        val refDecayT = TouchCurveEngine.referenceHipfireDecayT(effectiveDurationMs)
        val burstCoach = TouchCurveEngine.evaluateBurstCadence(
            durationMs = effectiveDurationMs,
            targetBurstMs = cfg.hipfireStabilizer.burstTargetMs
        )

        val gainSample = if (isCalibNonFiring) {
            val camGain = if (velocityPxS > cfg.daemon.camVMid) cfg.camGainHigh else cfg.daemon.camGainLow.coerceAtLeast(1.0f)
            val deadzoneOk = travelPx >= TouchCurveEngine.HIP_REF_DEADZONE_PX
            GainSample(
                gainY = camGain,
                gainX = camGain,
                phaseLabel = if (deadzoneOk) {
                    "Đo chuẩn KHÔNG bắn (sạch · vượt deadzone 12px)"
                } else {
                    "Đo chuẩn KHÔNG bắn (trong deadzone < 12px)"
                }
            )
        } else {
            when {
                gateEval.isContinuousGlooReversal -> TouchCurveEngine.sampleGainCurve(
                    config = cfg,
                    velocityPxS = instDownVelPxS.coerceAtLeast(velocityPxS),
                    travelPx = dropFromPeakPx,
                    elapsedMs = hookElapsedMs,
                    isDownwardGloo = true,
                    isContinuousReversal = true
                )
                gateEval.dualGateActive -> TouchCurveEngine.sampleGainCurve(
                    config = cfg,
                    velocityPxS = velocityPxS,
                    angleDeg = effAngleDeg,
                    travelPx = travelPx,
                    elapsedMs = hookElapsedMs,
                    isJDragHook = gateEval.isJDragHook,
                    isScopeShot = gateEval.isScopeShotActive,
                    isDecelerating = isDecelerating,
                    deltaUpPx = lastDeltaUpPx,
                    prevDeltaUpPx = prevDeltaUpPx,
                    cumulativeOutUpPx = integratedScopeOutPx,
                    turnRateDeg = turnRateDeg,
                    luGreBristleZ = luGreZ,
                    kinematic3D = _uiState.value.sandboxKinematic3D,
                    dragDirX = when {
                        dxPx > 3f -> 1f
                        dxPx < -3f -> -1f
                        else -> 0f
                    }
                )
                gateEval.isGlooDownBypass -> TouchCurveEngine.sampleGainCurve(
                    config = cfg,
                    velocityPxS = velocityPxS,
                    travelPx = travelPx,
                    elapsedMs = hookElapsedMs,
                    isDownwardGloo = true
                )
                else -> {
                    val camGain = if (velocityPxS > 750f) cfg.camGainHigh else 1.0f
                    GainSample(camGain, camGain, "Xoay cam thường")
                }
            }
        }

        val estTurnDeg = TouchCurveEngine.estimateNonFiringTurnDeg(
            travelPx = travelPx,
            effectiveGain = gainSample.gainX
        )

        // Auto-exit Scope Mode on fast Gloo Reversal (confirmed user rule)
        val nextScopeActive = if (scopeWasActive && gateEval.isGlooDownBypass && cfg.scopeConfig.autoOffOnGloo) {
            false
        } else {
            scopeWasActive
        }

        _uiState.update {
            it.copy(
                sandboxScopeActive = nextScopeActive,
                sandbox = SandboxTelemetry(
                    hasData = true,
                    startX = startNormX,
                    startY = startNormY,
                    path = points,
                    peakIndex = if (!isCalibNonFiring && gateEval.isContinuousGlooReversal) peakIdx else -1,
                    valleyIndex = if (!isCalibNonFiring && gateEval.isJDragHook) valleyIdx else -1,
                    velocityPxS = velocityPxS,
                    reversalVelPxS = instDownVelPxS,
                    dropFromPeakPx = dropFromPeakPx,
                    travelPx = travelPx,
                    angleDeg = effAngleDeg,
                    durationMs = effectiveDurationMs,
                    estimatedTurnDeg = estTurnDeg,
                    isNonFiringCalibration = isCalibNonFiring,
                    referenceDecayT = refDecayT,
                    burstCoachLabel = burstCoach,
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
        val raw = transform(_uiState.value.uiSettings)
        val rootGranted = _uiState.value.daemonRootStatus.rootAvailable == true
        val safeMode = if (raw.executionMode == DeviceExecutionMode.ROOT && !rootGranted) {
            DeviceExecutionMode.NO_ROOT
        } else {
            raw.executionMode
        }
        val updated = raw.copy(executionMode = safeMode)
        _uiState.update { it.copy(uiSettings = updated) }
        OverlayRuntimeBridge.syncExecutionSettingsFromApp(
            mode = updated.executionMode,
            rootAvailable = _uiState.value.daemonRootStatus.rootAvailable
        )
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
        OverlayRuntimeBridge.syncConfigFromApp(profile.config)
        viewModelScope.launch {
            repository.saveConfig(profile.config)
            if (capsChanged) repository.saveMaxCaps(caps)
        }
        if (_uiState.value.uiSettings.executionMode == DeviceExecutionMode.ROOT && profile.config.daemon.autoApplyDaemonRoot) {
            scheduleRootAutoApply(profile.config, profile.name)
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

    private fun mutateConfig(
        logEntry: String?,
        triggerRootSync: Boolean = true,
        transform: (EngineConfig) -> EngineConfig
    ) {
        val updated = transform(_uiState.value.config)
        OverlayRuntimeBridge.syncConfigFromApp(updated)
        _uiState.update {
            it.copy(
                config = updated,
                conflicts = TouchCurveEngine.evaluateConflicts(updated)
            )
        }
        if (logEntry != null) appendLog(logEntry)
        viewModelScope.launch { repository.saveConfig(updated) }
        if (triggerRootSync && updated.daemon.autoApplyDaemonRoot && _uiState.value.uiSettings.executionMode == DeviceExecutionMode.ROOT) {
            scheduleRootAutoApply(updated, logEntry ?: "Tinh chỉnh")
        }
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

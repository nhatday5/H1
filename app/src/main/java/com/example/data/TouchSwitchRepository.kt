package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle
import com.example.model.BaseCurveAlgo
import com.example.model.CloseRangeHeadConfig
import com.example.model.CustomModuleId
import com.example.model.DaemonCombatPreset
import com.example.model.DaemonPresetFactory
import com.example.model.DaemonSyncConfig
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.F1BreakAlgo
import com.example.model.FireZoneConfig
import com.example.model.FormulaSelectionConfig
import com.example.model.GestureGateConfig
import com.example.model.HipfireStabilizerConfig
import com.example.model.HudButtonZone
import com.example.model.Kinematic3DConfig
import com.example.model.QuickScopeMacroConfig
import com.example.model.SavedProfile
import com.example.model.ScopeModeConfig
import com.example.model.ScopeOpticalAlgo
import com.example.model.ScopeRangePreset
import com.example.model.SignalFilterAlgo
import com.example.model.SliderCatalog
import com.example.model.SteadyClimbMacroConfig
import com.example.model.SustainControlAlgo
import com.example.model.UiSettings
import com.example.model.WeaponPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.touchSwitchDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "touchswitch_v4_prefs"
)

data class PersistedAppState(
    val config: EngineConfig = DaemonPresetFactory.buildConfig(DaemonCombatPreset.MEDIUM_BALANCED),
    val maxCaps: Map<String, Float> = SliderCatalog.allSpecs.associate { it.key to it.defaultMax },
    val uiSettings: UiSettings = UiSettings(),
    val profiles: List<SavedProfile> = defaultProfiles(),
    val wasAutoMigrated: Boolean = false
) {
    companion object {
        fun defaultProfiles(): List<SavedProfile> = listOf(
            SavedProfile(
                id = "preset_medium_balanced",
                name = "Thống Nhất 3D · Vừa Nhẹ (Khuyên Dùng)",
                timestamp = "3.45x · 2X 16.5x · DPI gốc",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.MEDIUM_BALANCED)
            ),
            SavedProfile(
                id = "preset_device_stock",
                name = "Độ Nhạy & DPI Gốc Máy (Tắt Tăng Nhạy)",
                timestamp = "Khôi phục 100% gốc",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.DEVICE_STOCK)
            ),
            SavedProfile(
                id = "preset_root_headshot_apex",
                name = "Root Thống Nhất 3D · Apex (Độc Quyền Root)",
                timestamp = "4.6x · 2X 21x · 4 nút evdev",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.ROOT_HEADSHOT_APEX)
            ),
            SavedProfile(
                id = "preset_pure_stabilizer_1500ms",
                name = "Ổn Định Thực Chiến · Input Thuần 1.5s",
                timestamp = "Mượt · 0% nổ F1",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.PURE_STABILIZER)
            ),
            SavedProfile(
                id = "preset_daemon_smg_steady",
                name = "Tiểu Liên Mạnh v8 (MP40/UMP)",
                timestamp = "Nhạy cao · 59 khóa",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.SMG_STEADY_SPRAY)
            ),
            SavedProfile(
                id = "preset_daemon_scope_2x4x",
                name = "Ống Ngắm 2X/4X Nhẹ Toàn Dải",
                timestamp = "Nhẹ 2X/4X",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.SCOPE_2X_4X)
            ),
            SavedProfile(
                id = "preset_daemon_moving_allround",
                name = "Toàn Diện v8 · Bám Địch Chạy Chéo",
                timestamp = "59 khóa thật",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.MOVING_ALLROUND)
            ),
            SavedProfile(
                id = "preset_daemon_shotgun_jdrag",
                name = "Shotgun M1887 · Tầm Gần F1 & J-Drag",
                timestamp = "59 khóa thật",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.SHOTGUN_JDRAG)
            ),
            SavedProfile(
                id = "preset_1357_core",
                name = "Gốc 13:57 Đầm Tay + Keo Nhanh",
                timestamp = "Chuẩn an toàn",
                config = DaemonPresetFactory.buildConfig(DaemonCombatPreset.STOCK_1357)
            )
        )
    }
}

class TouchSwitchRepository(private val context: Context) {

    private object Keys {
        val ENGINE_CONFIG_JSON = stringPreferencesKey("engine_config_json")
        val MAX_CAPS_JSON = stringPreferencesKey("max_caps_json")
        val PROFILES_JSON = stringPreferencesKey("profiles_json")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val BG_STYLE = stringPreferencesKey("bg_style")
        val COMPACT_SLIDERS = booleanPreferencesKey("compact_sliders")
        val SHOW_COMMAND_LOG = booleanPreferencesKey("show_command_log")
        val SHOW_DEFAULT_HUD = booleanPreferencesKey("show_default_hud")
        val EXECUTION_MODE = stringPreferencesKey("execution_mode")
        val HAS_EXPLICIT_MODE_CHOICE = booleanPreferencesKey("has_explicit_mode_choice")
        val NOROOT_CROSSHAIR_ENABLED = booleanPreferencesKey("noroot_crosshair_enabled")
        val NOROOT_CROSSHAIR_STYLE = stringPreferencesKey("noroot_crosshair_style")
        val NOROOT_CROSSHAIR_SIZE = stringPreferencesKey("noroot_crosshair_size")
        val NOROOT_DRAG_GUIDE_ENABLED = booleanPreferencesKey("noroot_drag_guide_enabled")
    }

    val persistedState: Flow<PersistedAppState> = context.touchSwitchDataStore.data.map { prefs ->
        val defaultCaps = SliderCatalog.allSpecs.associate { it.key to it.defaultMax }
        val rawConfigJson = prefs[Keys.ENGINE_CONFIG_JSON]
        val (config, wasMigrated) = rawConfigJson?.let { decodeConfigWithMigrationFlag(it) }
            ?: (DaemonPresetFactory.buildConfig(DaemonCombatPreset.MEDIUM_BALANCED) to false)
        val maxCaps = if (wasMigrated) {
            defaultCaps
        } else {
            prefs[Keys.MAX_CAPS_JSON]?.let { decodeCaps(it, defaultCaps) } ?: defaultCaps
        }
        val profiles = prefs[Keys.PROFILES_JSON]?.let { decodeProfiles(it) }
            ?: PersistedAppState.defaultProfiles()

        val accent = AccentTheme.entries.find { it.key == prefs[Keys.ACCENT_THEME] }
            ?: AccentTheme.SKY
        val bg = BackgroundStyle.entries.find { it.key == prefs[Keys.BG_STYLE] }
            ?: BackgroundStyle.AMOLED
        val execMode = com.example.model.DeviceExecutionMode.entries.find { it.key == prefs[Keys.EXECUTION_MODE] }
            ?: com.example.model.DeviceExecutionMode.NO_ROOT
        val crosshairStyle = com.example.model.CrosshairStyle.entries.find { it.key == prefs[Keys.NOROOT_CROSSHAIR_STYLE] }
            ?: com.example.model.CrosshairStyle.RING_DOT
        val crosshairSize = prefs[Keys.NOROOT_CROSSHAIR_SIZE]?.toIntOrNull()?.coerceIn(10, 36) ?: 18

        val uiSettings = UiSettings(
            accentTheme = accent,
            backgroundStyle = bg,
            compactSliders = prefs[Keys.COMPACT_SLIDERS] ?: false,
            showCommandLog = prefs[Keys.SHOW_COMMAND_LOG] ?: false,
            showDefaultHudBackground = prefs[Keys.SHOW_DEFAULT_HUD] ?: true,
            executionMode = execMode,
            hasExplicitModeChoice = prefs[Keys.HAS_EXPLICIT_MODE_CHOICE] ?: false,
            noRootToolkit = com.example.model.NoRootToolkitConfig(
                crosshairEnabled = prefs[Keys.NOROOT_CROSSHAIR_ENABLED] ?: false,
                crosshairStyle = crosshairStyle,
                crosshairSizeDp = crosshairSize,
                dragGuideEnabled = prefs[Keys.NOROOT_DRAG_GUIDE_ENABLED] ?: false
            )
        )

        PersistedAppState(
            config = config,
            maxCaps = maxCaps,
            uiSettings = uiSettings,
            profiles = profiles,
            wasAutoMigrated = wasMigrated
        )
    }

    suspend fun saveConfig(config: EngineConfig) {
        context.touchSwitchDataStore.edit { prefs ->
            prefs[Keys.ENGINE_CONFIG_JSON] = encodeConfig(config).toString()
        }
    }

    suspend fun saveMaxCaps(caps: Map<String, Float>) {
        context.touchSwitchDataStore.edit { prefs ->
            val obj = JSONObject()
            caps.forEach { (k, v) -> obj.put(k, v.toDouble()) }
            prefs[Keys.MAX_CAPS_JSON] = obj.toString()
        }
    }

    suspend fun saveUiSettings(settings: UiSettings) {
        context.touchSwitchDataStore.edit { prefs ->
            prefs[Keys.ACCENT_THEME] = settings.accentTheme.key
            prefs[Keys.BG_STYLE] = settings.backgroundStyle.key
            prefs[Keys.COMPACT_SLIDERS] = settings.compactSliders
            prefs[Keys.SHOW_COMMAND_LOG] = settings.showCommandLog
            prefs[Keys.SHOW_DEFAULT_HUD] = settings.showDefaultHudBackground
            prefs[Keys.EXECUTION_MODE] = settings.executionMode.key
            prefs[Keys.HAS_EXPLICIT_MODE_CHOICE] = settings.hasExplicitModeChoice
            prefs[Keys.NOROOT_CROSSHAIR_ENABLED] = settings.noRootToolkit.crosshairEnabled
            prefs[Keys.NOROOT_CROSSHAIR_STYLE] = settings.noRootToolkit.crosshairStyle.key
            prefs[Keys.NOROOT_CROSSHAIR_SIZE] = settings.noRootToolkit.crosshairSizeDp.toString()
            prefs[Keys.NOROOT_DRAG_GUIDE_ENABLED] = settings.noRootToolkit.dragGuideEnabled
        }
    }

    suspend fun saveProfiles(profiles: List<SavedProfile>) {
        context.touchSwitchDataStore.edit { prefs ->
            val arr = JSONArray()
            profiles.forEach { p ->
                val obj = JSONObject()
                obj.put("id", p.id)
                obj.put("name", p.name)
                obj.put("timestamp", p.timestamp)
                obj.put("config", encodeConfig(p.config))
                arr.put(obj)
            }
            prefs[Keys.PROFILES_JSON] = arr.toString()
        }
    }

    private fun encodeConfig(c: EngineConfig): JSONObject = JSONObject().apply {
        put("daemonSyncVersion", 12)
        put("enabled", c.enabled)
        put("mode", c.mode.key)
        put("weaponPreset", c.weaponPreset.key)
        put("strafeMode", c.strafeMode)
        put("gMid", c.gMid.toDouble())
        put("breakBoost", c.breakBoost.toDouble())
        put("brakeGain", c.brakeGain.toDouble())
        put("sustainUpGain", c.sustainUpGain.toDouble())
        put("camGainHigh", c.camGainHigh.toDouble())
        put("downBoostMax", c.downBoostMax.toDouble())
        put("strafeXBoost", c.strafeXBoost.toDouble())
        put("syncSpeed", c.syncSpeed.toDouble())
        put("syncMotivity", c.syncMotivity.toDouble())
        put("syncSmooth", c.syncSmooth.toDouble())
        put("headLockStrength", c.headLockStrength.toDouble())
        put("headBandWidth", c.headBandWidth.toDouble())
        put("shotDelayMs", c.shotDelayMs.toDouble())
        put("headHoldMs", c.headHoldMs.toDouble())
        put("jdragValleyBoost", c.jdragValleyBoost.toDouble())
        put("driveCapMax", c.driveCapMax.toDouble())
        put("corridorXDamp", c.corridorXDamp.toDouble())
        put("euroMinCutoff", c.euroMinCutoff.toDouble())
        put("euroBeta", c.euroBeta.toDouble())
        val mods = JSONArray()
        c.activeModules.forEach { mods.put(it.key) }
        put("activeModules", mods)
        put("fireZone", JSONObject().apply {
            put("enabled", c.fireZone.enabled)
            put("centerX", c.fireZone.centerX.toDouble())
            put("centerY", c.fireZone.centerY.toDouble())
            put("radius", c.fireZone.radius.toDouble())
            put("rotationDeg", c.fireZone.rotationDeg)
        })
        put("moveZone", JSONObject().apply {
            put("enabled", c.moveZone.enabled)
            put("centerX", c.moveZone.centerX.toDouble())
            put("centerY", c.moveZone.centerY.toDouble())
            put("radius", c.moveZone.radius.toDouble())
        })
        put("jumpZone", JSONObject().apply {
            put("enabled", c.jumpZone.enabled)
            put("centerX", c.jumpZone.centerX.toDouble())
            put("centerY", c.jumpZone.centerY.toDouble())
            put("radius", c.jumpZone.radius.toDouble())
        })
        put("kinematic3D", JSONObject().apply {
            val k = c.kinematic3D
            put("enabled", k.enabled)
            put("ascentDamp", k.ascentDamp.toDouble())
            put("descentLiftBoost", k.descentLiftBoost.toDouble())
            put("landingPrecisionScale", k.landingPrecisionScale.toDouble())
            put("strafeParallaxComp", k.strafeParallaxComp.toDouble())
            put("forwardBackComp", k.forwardBackComp.toDouble())
            put("ascentWindowMs", k.ascentWindowMs)
            put("descentWindowMs", k.descentWindowMs)
            put("landingWindowMs", k.landingWindowMs)
        })
        put("scopeConfig", JSONObject().apply {
            put("scopeSchemaVersion", 7)
            put("enabled", c.scopeConfig.enabled)
            put("rangePreset", c.scopeConfig.rangePreset.key)
            put("zeroGateTrigger", c.scopeConfig.zeroGateTrigger)
            put("zoneCenterX", c.scopeConfig.zoneCenterX.toDouble())
            put("zoneCenterY", c.scopeConfig.zoneCenterY.toDouble())
            put("zoneRadius", c.scopeConfig.zoneRadius.toDouble())
            put("autoOffOnGloo", c.scopeConfig.autoOffOnGloo)
            put("stictionKickPx", c.scopeConfig.stictionKickPx.toDouble())
            put("subLinearExp", c.scopeConfig.subLinearExp.toDouble())
            put("derivKick", c.scopeConfig.derivKick.toDouble())
            put("headBudgetPx", c.scopeConfig.headBudgetPx.toDouble())
            put("baseGain", c.scopeConfig.baseGain.toDouble())
            put("breakBoost", c.scopeConfig.breakBoost.toDouble())
            put("headBrake", c.scopeConfig.headBrake.toDouble())
            put("afterCap", c.scopeConfig.afterCap.toDouble())
            put("breakPx", c.scopeConfig.breakPx.toDouble())
            put("xRailDamp", c.scopeConfig.xRailDamp.toDouble())
            put("movingTrackX", c.scopeConfig.movingTrackX.toDouble())
            put("diagYComp", c.scopeConfig.diagYComp.toDouble())
        })
        put("gestureGate", JSONObject().apply {
            put("enabled", c.gestureGate.enabled)
            put("minVelocityPxS", c.gestureGate.minVelocityPxS.toDouble())
            put("minTravelPx", c.gestureGate.minTravelPx.toDouble())
            put("maxConeAngleDeg", c.gestureGate.maxConeAngleDeg.toDouble())
            put("glooDownBypass", c.gestureGate.glooDownBypass)
            put("glooReversalEnabled", c.gestureGate.glooReversalEnabled)
            put("glooReversalPx", c.gestureGate.glooReversalPx.toDouble())
            put("glooReversalVelPxS", c.gestureGate.glooReversalVelPxS.toDouble())
            put("glooReversalMult", c.gestureGate.glooReversalMult.toDouble())
        })
        put("closeRange", JSONObject().apply {
            put("enabled", c.closeRange.enabled)
            put("boostMult", c.closeRange.boostMult.toDouble())
            put("f1JerkBoost", c.closeRange.f1JerkBoost.toDouble())
            put("snapKickPx", c.closeRange.snapKickPx.toDouble())
            put("punchPx", c.closeRange.punchPx.toDouble())
            put("velMinPxS", c.closeRange.velMinPxS.toDouble())
            put("settleDamp", c.closeRange.settleDamp.toDouble())
            put("scopeBypass", c.closeRange.scopeBypass)
        })
        put("daemon", JSONObject().apply {
            val d = c.daemon
            put("activePreset", d.activePreset.key)
            put("autoApplyDaemonRoot", d.autoApplyDaemonRoot)
            put("zoneXMin", d.zoneXMin.toDouble())
            put("gainX", d.gainX.toDouble())
            put("gainYDown", d.gainYDown.toDouble())
            put("optDriveCap", d.optDriveCap)
            put("optSoftBrake", d.optSoftBrake)
            put("optVelCorridor", d.optVelCorridor)
            put("tiltDeg", d.tiltDeg.toDouble())
            put("autoTilt", d.autoTilt)
            put("kSlope", d.kSlope.toDouble())
            put("leadGain", d.leadGain.toDouble())
            put("leadMax", d.leadMax.toDouble())
            put("breakPx", d.breakPx.toDouble())
            put("jUnhookPx", d.jUnhookPx.toDouble())
            put("jSpanPx", d.jSpanPx.toDouble())
            put("pressureGain", d.pressureGain.toDouble())
            put("cushionPxFar", d.cushionPxFar.toDouble())
            put("cushionPxClose", d.cushionPxClose.toDouble())
            put("cushionGain", d.cushionGain.toDouble())
            put("headPxFar", d.headPxFar.toDouble())
            put("headPxClose", d.headPxClose.toDouble())
            put("brakeRatio", d.brakeRatio.toDouble())
            put("brakeMinOutPx", d.brakeMinOutPx.toDouble())
            put("conePower", d.conePower.toDouble())
            put("sustainDelayS", d.sustainDelayS.toDouble())
            put("sustainUpClamp", d.sustainUpClamp.toDouble())
            put("sustainDownDamp", d.sustainDownDamp.toDouble())
            put("sustainXMicro", d.sustainXMicro.toDouble())
            put("sustainXGain", d.sustainXGain.toDouble())
            put("sustainEscapePx", d.sustainEscapePx.toDouble())
            put("camGainLow", d.camGainLow.toDouble())
            put("camYLow", d.camYLow.toDouble())
            put("camVMid", d.camVMid.toDouble())
            put("camEuroCutoff", d.camEuroCutoff.toDouble())
            put("camEuroBeta", d.camEuroBeta.toDouble())
            put("gainYBase", d.gainYBase.toDouble())
            put("gainYMax", d.gainYMax.toDouble())
            put("velLowPx", d.velLowPx.toDouble())
            put("velHighPx", d.velHighPx.toDouble())
            put("targetDpi", d.targetDpi)
            put("fps120", d.fps120)
        })
        put("quickScope", JSONObject().apply {
            val qs = c.quickScope
            put("qsSchemaVersion", 3)
            put("floatingCircleEnabled", qs.floatingCircleEnabled)
            put("quickScopeArmed", qs.quickScopeArmed)
            put("triggerDelayMs", qs.triggerDelayMs)
            put("tapHoldMs", qs.tapHoldMs)
            put("triggerDragPx", qs.triggerDragPx)
            put("cooldownMs", qs.cooldownMs)
            put("autoSwitchDaemonPreset", qs.autoSwitchDaemonPreset)
            put("injectionMode", qs.injectionMode.key)
            put("showTapFlash", qs.showTapFlash)
        })
        put("steadyClimb", JSONObject().apply {
            val sc = c.steadyClimb
            put("enabled", sc.enabled)
            put("speedPxS", sc.speedPxS)
            put("durationMs", sc.durationMs)
            put("delayMs", sc.delayMs)
            put("decelTriggerPxS", sc.decelTriggerPxS)
        })
        put("formulaSelection", JSONObject().apply {
            val fs = c.formulaSelection
            put("baseCurveAlgo", fs.baseCurveAlgo.key)
            put("f1BreakAlgo", fs.f1BreakAlgo.key)
            put("scopeAlgo", fs.scopeAlgo.key)
            put("sustainAlgo", fs.sustainAlgo.key)
            put("filterAlgo", fs.filterAlgo.key)
        })
        put("hipfireStabilizer", JSONObject().apply {
            val hs = c.hipfireStabilizer
            put("enabled", hs.enabled)
            put("firingGainScale", hs.firingGainScale.toDouble())
            put("smoothFirstShotRamp", hs.smoothFirstShotRamp)
            put("smooth1500msTransition", hs.smooth1500msTransition)
            put("limitReversalWhileFiring", hs.limitReversalWhileFiring)
            put("burstTargetMs", hs.burstTargetMs)
            put("nonFiringCalibrationMode", hs.nonFiringCalibrationMode)
        })
        put("rootHeadshotPro", JSONObject().apply {
            val rp = c.rootHeadshotPro
            put("enabled", rp.enabled)
            put("headPowerLevel", rp.headPowerLevel.toDouble())
            put("autoTiltComp", rp.autoTiltComp)
            put("tiltCompDeg", rp.tiltCompDeg.toDouble())
            put("pressureBoost", rp.pressureBoost)
            put("pressureGainLevel", rp.pressureGainLevel.toDouble())
            put("verticalCorridorLock", rp.verticalCorridorLock)
            put("evdevZeroSlopPoll", rp.evdevZeroSlopPoll)
            put("antiChestDropLock", rp.antiChestDropLock)
            put("boostPointerSpeed", rp.boostPointerSpeed)
        })
    }

    private fun decodeConfigWithMigrationFlag(jsonStr: String): Pair<EngineConfig, Boolean> = try {
        val obj = JSONObject(jsonStr)
        val ver = obj.optInt("daemonSyncVersion", 1)
        decodeConfigObj(obj) to (ver < 12)
    } catch (_: Exception) {
        DaemonPresetFactory.buildConfig(DaemonCombatPreset.MEDIUM_BALANCED) to false
    }

    private fun decodeConfigObj(obj: JSONObject): EngineConfig {
        val modeKey = obj.optString("mode", "custom")
        val mode = EngineMode.entries.find { it.key == modeKey } ?: EngineMode.CUSTOM
        val weaponKey = obj.optString("weaponPreset", "smg")
        val weapon = WeaponPreset.entries.find { it.key == weaponKey } ?: WeaponPreset.SMG

        val mods = mutableSetOf<CustomModuleId>()
        val modArr = obj.optJSONArray("activeModules")
        if (modArr != null) {
            for (i in 0 until modArr.length()) {
                val key = modArr.optString(i)
                CustomModuleId.fromLegacyKey(key)?.let { mods += it }
            }
        }
        val fzObj = obj.optJSONObject("fireZone")
        val fireZone = if (fzObj != null) {
            FireZoneConfig(
                enabled = fzObj.optBoolean("enabled", true),
                centerX = fzObj.optDouble("centerX", 0.815).toFloat(),
                centerY = fzObj.optDouble("centerY", 0.915).toFloat(),
                radius = fzObj.optDouble("radius", 0.115).toFloat(),
                rotationDeg = fzObj.optInt("rotationDeg", 90)
            )
        } else FireZoneConfig()

        val mzObj = obj.optJSONObject("moveZone")
        val moveZone = if (mzObj != null) {
            HudButtonZone(
                enabled = mzObj.optBoolean("enabled", true),
                centerX = mzObj.optDouble("centerX", 0.155).toFloat().coerceIn(0.04f, 0.96f),
                centerY = mzObj.optDouble("centerY", 0.725).toFloat().coerceIn(0.06f, 0.96f),
                radius = mzObj.optDouble("radius", 0.145).toFloat().coerceIn(0.05f, 0.28f)
            )
        } else HudButtonZone(enabled = true, centerX = 0.155f, centerY = 0.725f, radius = 0.145f)

        val jzObj = obj.optJSONObject("jumpZone")
        val jumpZone = if (jzObj != null) {
            HudButtonZone(
                enabled = jzObj.optBoolean("enabled", true),
                centerX = jzObj.optDouble("centerX", 0.085).toFloat().coerceIn(0.04f, 0.96f),
                centerY = jzObj.optDouble("centerY", 0.165).toFloat().coerceIn(0.06f, 0.96f),
                radius = jzObj.optDouble("radius", 0.115).toFloat().coerceIn(0.045f, 0.24f)
            )
        } else HudButtonZone(enabled = true, centerX = 0.085f, centerY = 0.165f, radius = 0.115f)

        val k3dObj = obj.optJSONObject("kinematic3D")
        val kinematic3D = if (k3dObj != null) {
            Kinematic3DConfig(
                enabled = k3dObj.optBoolean("enabled", true),
                ascentDamp = k3dObj.optDouble("ascentDamp", 0.80).toFloat().coerceIn(0.55f, 1.00f),
                descentLiftBoost = k3dObj.optDouble("descentLiftBoost", 1.24).toFloat().coerceIn(1.00f, 1.55f),
                landingPrecisionScale = k3dObj.optDouble("landingPrecisionScale", 0.94).toFloat().coerceIn(0.80f, 1.15f),
                strafeParallaxComp = k3dObj.optDouble("strafeParallaxComp", 0.35).toFloat().coerceIn(0f, 0.70f),
                forwardBackComp = k3dObj.optDouble("forwardBackComp", 0.16).toFloat().coerceIn(0f, 0.35f),
                ascentWindowMs = k3dObj.optInt("ascentWindowMs", 260).coerceIn(140, 420),
                descentWindowMs = k3dObj.optInt("descentWindowMs", 540).coerceIn(320, 760),
                landingWindowMs = k3dObj.optInt("landingWindowMs", 720).coerceIn(500, 1000)
            )
        } else Kinematic3DConfig()

        val scObj = obj.optJSONObject("scopeConfig")
        val scopeConfig = if (scObj != null) {
            val rangeKey = scObj.optString("rangePreset", "mid")
            val rangePreset = ScopeRangePreset.entries.find { it.key == rangeKey } ?: ScopeRangePreset.MID
            val schemaVer = scObj.optInt("scopeSchemaVersion", 1)
            val preservedX = scObj.optDouble("zoneCenterX", 0.245).toFloat()
            val preservedY = scObj.optDouble("zoneCenterY", 0.165).toFloat()
            val preservedR = scObj.optDouble("zoneRadius", 0.135).toFloat()
            val preservedEnabled = scObj.optBoolean("enabled", true)
            val preservedZeroGate = scObj.optBoolean("zeroGateTrigger", true)
            val preservedAutoOff = scObj.optBoolean("autoOffOnGloo", true)

            if (schemaVer < 7) {
                // Auto-upgrade legacy scope params (< v10) to Ultra-Light Full-Range Scope 2X/4X!
                ScopeModeConfig(
                    enabled = preservedEnabled,
                    rangePreset = rangePreset,
                    zeroGateTrigger = preservedZeroGate,
                    zoneCenterX = preservedX,
                    zoneCenterY = preservedY,
                    zoneRadius = preservedR,
                    autoOffOnGloo = preservedAutoOff,
                    stictionKickPx = rangePreset.stictionKickPx,
                    subLinearExp = rangePreset.subLinearExp,
                    derivKick = rangePreset.derivKick,
                    headBudgetPx = rangePreset.headBudgetPx,
                    baseGain = rangePreset.baseGain,
                    breakBoost = rangePreset.breakBoost,
                    headBrake = rangePreset.headBrake,
                    afterCap = rangePreset.afterCap,
                    breakPx = rangePreset.breakPx,
                    xRailDamp = rangePreset.xRailDamp,
                    movingTrackX = rangePreset.movingTrackX,
                    diagYComp = rangePreset.diagYComp
                )
            } else {
                ScopeModeConfig(
                    enabled = preservedEnabled,
                    rangePreset = rangePreset,
                    zeroGateTrigger = preservedZeroGate,
                    zoneCenterX = preservedX,
                    zoneCenterY = preservedY,
                    zoneRadius = preservedR,
                    autoOffOnGloo = preservedAutoOff,
                    stictionKickPx = scObj.optDouble("stictionKickPx", rangePreset.stictionKickPx.toDouble()).toFloat(),
                    subLinearExp = scObj.optDouble("subLinearExp", rangePreset.subLinearExp.toDouble()).toFloat(),
                    derivKick = scObj.optDouble("derivKick", rangePreset.derivKick.toDouble()).toFloat(),
                    headBudgetPx = scObj.optDouble("headBudgetPx", rangePreset.headBudgetPx.toDouble()).toFloat(),
                    baseGain = scObj.optDouble("baseGain", rangePreset.baseGain.toDouble()).toFloat(),
                    breakBoost = scObj.optDouble("breakBoost", rangePreset.breakBoost.toDouble()).toFloat(),
                    headBrake = scObj.optDouble("headBrake", rangePreset.headBrake.toDouble()).toFloat(),
                    afterCap = scObj.optDouble("afterCap", rangePreset.afterCap.toDouble()).toFloat(),
                    breakPx = scObj.optDouble("breakPx", rangePreset.breakPx.toDouble()).toFloat(),
                    xRailDamp = scObj.optDouble("xRailDamp", rangePreset.xRailDamp.toDouble()).toFloat(),
                    movingTrackX = scObj.optDouble("movingTrackX", rangePreset.movingTrackX.toDouble()).toFloat(),
                    diagYComp = scObj.optDouble("diagYComp", rangePreset.diagYComp.toDouble()).toFloat()
                )
            }
        } else ScopeModeConfig()

        val ggObj = obj.optJSONObject("gestureGate")
        val gestureGate = if (ggObj != null) {
            GestureGateConfig(
                enabled = ggObj.optBoolean("enabled", true),
                minVelocityPxS = ggObj.optDouble("minVelocityPxS", 155.0).toFloat(),
                minTravelPx = ggObj.optDouble("minTravelPx", 11.0).toFloat(),
                maxConeAngleDeg = ggObj.optDouble("maxConeAngleDeg", 60.0).toFloat(),
                glooDownBypass = ggObj.optBoolean("glooDownBypass", true),
                glooReversalEnabled = ggObj.optBoolean("glooReversalEnabled", true),
                glooReversalPx = ggObj.optDouble("glooReversalPx", 5.0).toFloat(),
                glooReversalVelPxS = ggObj.optDouble("glooReversalVelPxS", 60.0).toFloat(),
                glooReversalMult = ggObj.optDouble("glooReversalMult", 4.20).toFloat()
            )
        } else GestureGateConfig()

        val crObj = obj.optJSONObject("closeRange")
        val closeRange = if (crObj != null) {
            CloseRangeHeadConfig(
                enabled = crObj.optBoolean("enabled", true),
                boostMult = crObj.optDouble("boostMult", 2.25).toFloat().coerceIn(1.00f, 8.00f),
                f1JerkBoost = crObj.optDouble("f1JerkBoost", 1.58).toFloat().coerceIn(1.00f, 6.50f),
                snapKickPx = crObj.optDouble("snapKickPx", 44.0).toFloat().coerceIn(0f, 240f),
                punchPx = crObj.optDouble("punchPx", 68.0).toFloat().coerceIn(24f, 200f),
                velMinPxS = crObj.optDouble("velMinPxS", 240.0).toFloat().coerceIn(80f, 1400f),
                settleDamp = crObj.optDouble("settleDamp", 0.90).toFloat().coerceIn(0.50f, 1.35f),
                scopeBypass = crObj.optBoolean("scopeBypass", true)
            )
        } else CloseRangeHeadConfig()

        val qsObj = obj.optJSONObject("quickScope")
        val quickScope = if (qsObj != null) {
            val qsVer = qsObj.optInt("qsSchemaVersion", 1)
            val savedHold = qsObj.optInt("tapHoldMs", 26)
            val effectiveHold = if (qsVer < 2 && savedHold < 22) 26 else savedHold.coerceIn(8, 100)
            val savedDelay = qsObj.optInt("triggerDelayMs", 18)
            val effectiveDelay = if (qsVer < 3 && savedDelay < 10) 18 else savedDelay.coerceIn(0, 120)
            val savedDrag = qsObj.optInt("triggerDragPx", 10)
            val effectiveDrag = if (qsVer < 3 && savedDrag < 6) 10 else savedDrag.coerceIn(0, 48)
            QuickScopeMacroConfig(
                floatingCircleEnabled = qsObj.optBoolean("floatingCircleEnabled", false),
                quickScopeArmed = qsObj.optBoolean("quickScopeArmed", false),
                triggerDelayMs = effectiveDelay,
                tapHoldMs = effectiveHold,
                triggerDragPx = effectiveDrag,
                cooldownMs = qsObj.optInt("cooldownMs", 220).coerceIn(80, 800),
                autoSwitchDaemonPreset = qsObj.optBoolean("autoSwitchDaemonPreset", true),
                injectionMode = com.example.model.QuickScopeInjectionMode.fromKey(qsObj.optString("injectionMode", "auto")),
                showTapFlash = qsObj.optBoolean("showTapFlash", true)
            )
        } else QuickScopeMacroConfig()

        val scClimbObj = obj.optJSONObject("steadyClimb")
        val steadyClimb = if (scClimbObj != null) {
            SteadyClimbMacroConfig(
                enabled = scClimbObj.optBoolean("enabled", true),
                speedPxS = scClimbObj.optInt("speedPxS", 1350).coerceIn(80, 7200),
                durationMs = scClimbObj.optInt("durationMs", 1200).coerceIn(150, 3000),
                delayMs = scClimbObj.optInt("delayMs", 28).coerceIn(15, 400),
                decelTriggerPxS = scClimbObj.optInt("decelTriggerPxS", 0).coerceIn(0, 1600)
            )
        } else SteadyClimbMacroConfig()

        val fsObj = obj.optJSONObject("formulaSelection")
        val formulaSelection = if (fsObj != null) {
            FormulaSelectionConfig(
                baseCurveAlgo = BaseCurveAlgo.fromKey(fsObj.optString("baseCurveAlgo", null)),
                f1BreakAlgo = F1BreakAlgo.fromKey(fsObj.optString("f1BreakAlgo", null)),
                scopeAlgo = ScopeOpticalAlgo.fromKey(fsObj.optString("scopeAlgo", null)),
                sustainAlgo = SustainControlAlgo.fromKey(fsObj.optString("sustainAlgo", null)),
                filterAlgo = SignalFilterAlgo.fromKey(fsObj.optString("filterAlgo", null))
            )
        } else FormulaSelectionConfig()

        val hsObj = obj.optJSONObject("hipfireStabilizer")
        val hipfireStabilizer = if (hsObj != null) {
            HipfireStabilizerConfig(
                enabled = hsObj.optBoolean("enabled", false),
                firingGainScale = hsObj.optDouble("firingGainScale", 0.72).toFloat().coerceIn(0.35f, 1.00f),
                smoothFirstShotRamp = hsObj.optBoolean("smoothFirstShotRamp", true),
                smooth1500msTransition = hsObj.optBoolean("smooth1500msTransition", true),
                limitReversalWhileFiring = hsObj.optBoolean("limitReversalWhileFiring", true),
                burstTargetMs = hsObj.optInt("burstTargetMs", 450).coerceIn(250, 1200),
                nonFiringCalibrationMode = hsObj.optBoolean("nonFiringCalibrationMode", false)
            )
        } else HipfireStabilizerConfig()

        val rpObj = obj.optJSONObject("rootHeadshotPro")
        val rootHeadshotPro = if (rpObj != null) {
            com.example.model.RootHeadshotProConfig(
                enabled = rpObj.optBoolean("enabled", false),
                headPowerLevel = rpObj.optDouble("headPowerLevel", 0.55).toFloat().coerceIn(0.15f, 1.00f),
                autoTiltComp = rpObj.optBoolean("autoTiltComp", true),
                tiltCompDeg = rpObj.optDouble("tiltCompDeg", 5.0).toFloat().coerceIn(0f, 14f),
                pressureBoost = rpObj.optBoolean("pressureBoost", true),
                pressureGainLevel = rpObj.optDouble("pressureGainLevel", 0.35).toFloat().coerceIn(0f, 1.20f),
                verticalCorridorLock = rpObj.optBoolean("verticalCorridorLock", true),
                evdevZeroSlopPoll = rpObj.optBoolean("evdevZeroSlopPoll", true),
                antiChestDropLock = rpObj.optBoolean("antiChestDropLock", true),
                boostPointerSpeed = rpObj.optBoolean("boostPointerSpeed", false)
            )
        } else com.example.model.RootHeadshotProConfig()

        val dObj = obj.optJSONObject("daemon")
        val rawDpi = dObj?.optInt("targetDpi", 0) ?: 0
        val savedDpi = if (rawDpi == 0) 0 else rawDpi.coerceIn(320, 640)
        val savedFps120 = dObj?.optBoolean("fps120", false) ?: false

        val daemonSyncVer = obj.optInt("daemonSyncVersion", 1)
        if (daemonSyncVer < 12) {
            // Auto-migrate to Unified 3D Master Formula + slightly lifted sensitivity (3.45x / 2X 16.5x) + Stock DPI (0),
            // preserving user's calibrated 4 HUD button coordinates!
            val unifiedBase = DaemonPresetFactory.buildConfig(
                preset = DaemonCombatPreset.MEDIUM_BALANCED,
                preserveFireZone = fireZone,
                preserveMoveZone = moveZone,
                preserveJumpZone = jumpZone,
                preserveKinematic3D = kinematic3D,
                preserveGestureGate = GestureGateConfig(),
                preserveQuickScope = quickScope,
                preserveSteadyClimb = SteadyClimbMacroConfig(enabled = false),
                preserveFormulaSelection = FormulaSelectionConfig(),
                preserveHipfireStabilizer = hipfireStabilizer,
                preserveRootHeadshotPro = rootHeadshotPro.copy(
                    headPowerLevel = rootHeadshotPro.headPowerLevel.coerceAtMost(0.60f),
                    boostPointerSpeed = false
                ),
                preserveAutoApplyRoot = true,
                preserveDpi = 0,
                preserveFps120 = false
            )
            return unifiedBase.copy(
                scopeConfig = unifiedBase.scopeConfig.copy(
                    enabled = scopeConfig.enabled,
                    zoneCenterX = scopeConfig.zoneCenterX,
                    zoneCenterY = scopeConfig.zoneCenterY,
                    zoneRadius = scopeConfig.zoneRadius,
                    zeroGateTrigger = scopeConfig.zeroGateTrigger,
                    autoOffOnGloo = scopeConfig.autoOffOnGloo
                )
            )
        }

        val daemon = if (dObj != null) {
            val presetKey = dObj.optString("activePreset", DaemonCombatPreset.MEDIUM_BALANCED.key)
            val activePreset = DaemonCombatPreset.entries.find { it.key == presetKey }
                ?: DaemonCombatPreset.MEDIUM_BALANCED
            val def = DaemonSyncConfig()
            DaemonSyncConfig(
                activePreset = activePreset,
                autoApplyDaemonRoot = dObj.optBoolean("autoApplyDaemonRoot", def.autoApplyDaemonRoot),
                zoneXMin = dObj.optDouble("zoneXMin", def.zoneXMin.toDouble()).toFloat(),
                gainX = dObj.optDouble("gainX", def.gainX.toDouble()).toFloat(),
                gainYDown = dObj.optDouble("gainYDown", def.gainYDown.toDouble()).toFloat(),
                optDriveCap = dObj.optBoolean("optDriveCap", def.optDriveCap),
                optSoftBrake = dObj.optBoolean("optSoftBrake", def.optSoftBrake),
                optVelCorridor = dObj.optBoolean("optVelCorridor", def.optVelCorridor),
                tiltDeg = dObj.optDouble("tiltDeg", def.tiltDeg.toDouble()).toFloat(),
                autoTilt = dObj.optBoolean("autoTilt", def.autoTilt),
                kSlope = dObj.optDouble("kSlope", def.kSlope.toDouble()).toFloat(),
                leadGain = dObj.optDouble("leadGain", def.leadGain.toDouble()).toFloat(),
                leadMax = dObj.optDouble("leadMax", def.leadMax.toDouble()).toFloat(),
                breakPx = dObj.optDouble("breakPx", def.breakPx.toDouble()).toFloat(),
                jUnhookPx = dObj.optDouble("jUnhookPx", def.jUnhookPx.toDouble()).toFloat(),
                jSpanPx = dObj.optDouble("jSpanPx", def.jSpanPx.toDouble()).toFloat(),
                pressureGain = dObj.optDouble("pressureGain", def.pressureGain.toDouble()).toFloat(),
                cushionPxFar = dObj.optDouble("cushionPxFar", def.cushionPxFar.toDouble()).toFloat(),
                cushionPxClose = dObj.optDouble("cushionPxClose", def.cushionPxClose.toDouble()).toFloat(),
                cushionGain = dObj.optDouble("cushionGain", def.cushionGain.toDouble()).toFloat(),
                headPxFar = dObj.optDouble("headPxFar", def.headPxFar.toDouble()).toFloat(),
                headPxClose = dObj.optDouble("headPxClose", def.headPxClose.toDouble()).toFloat(),
                brakeRatio = dObj.optDouble("brakeRatio", def.brakeRatio.toDouble()).toFloat(),
                brakeMinOutPx = dObj.optDouble("brakeMinOutPx", def.brakeMinOutPx.toDouble()).toFloat(),
                conePower = dObj.optDouble("conePower", def.conePower.toDouble()).toFloat(),
                sustainDelayS = dObj.optDouble("sustainDelayS", def.sustainDelayS.toDouble()).toFloat(),
                sustainUpClamp = dObj.optDouble("sustainUpClamp", def.sustainUpClamp.toDouble()).toFloat(),
                sustainDownDamp = dObj.optDouble("sustainDownDamp", def.sustainDownDamp.toDouble()).toFloat(),
                sustainXMicro = dObj.optDouble("sustainXMicro", def.sustainXMicro.toDouble()).toFloat(),
                sustainXGain = dObj.optDouble("sustainXGain", def.sustainXGain.toDouble()).toFloat(),
                sustainEscapePx = dObj.optDouble("sustainEscapePx", def.sustainEscapePx.toDouble()).toFloat(),
                camGainLow = dObj.optDouble("camGainLow", def.camGainLow.toDouble()).toFloat(),
                camYLow = dObj.optDouble("camYLow", def.camYLow.toDouble()).toFloat(),
                camVMid = dObj.optDouble("camVMid", def.camVMid.toDouble()).toFloat(),
                camEuroCutoff = dObj.optDouble("camEuroCutoff", def.camEuroCutoff.toDouble()).toFloat(),
                camEuroBeta = dObj.optDouble("camEuroBeta", def.camEuroBeta.toDouble()).toFloat(),
                gainYBase = dObj.optDouble("gainYBase", def.gainYBase.toDouble()).toFloat(),
                gainYMax = dObj.optDouble("gainYMax", def.gainYMax.toDouble()).toFloat(),
                velLowPx = dObj.optDouble("velLowPx", def.velLowPx.toDouble()).toFloat(),
                velHighPx = dObj.optDouble("velHighPx", def.velHighPx.toDouble()).toFloat(),
                targetDpi = savedDpi,
                fps120 = savedFps120
            )
        } else DaemonSyncConfig()

        return EngineConfig(
            enabled = obj.optBoolean("enabled", true),
            mode = mode,
            weaponPreset = weapon,
            strafeMode = obj.optBoolean("strafeMode", true),
            gMid = obj.optDouble("gMid", 9.60).toFloat(),
            breakBoost = obj.optDouble("breakBoost", 1.85).toFloat(),
            brakeGain = obj.optDouble("brakeGain", 17.50).toFloat(),
            sustainUpGain = obj.optDouble("sustainUpGain", 26.00).toFloat(),
            camGainHigh = obj.optDouble("camGainHigh", 2.60).toFloat(),
            downBoostMax = obj.optDouble("downBoostMax", 24.00).toFloat(),
            strafeXBoost = obj.optDouble("strafeXBoost", 3.80).toFloat(),
            activeModules = mods,
            syncSpeed = obj.optDouble("syncSpeed", 65.0).toFloat(),
            syncMotivity = obj.optDouble("syncMotivity", 2.40).toFloat(),
            syncSmooth = obj.optDouble("syncSmooth", 0.28).toFloat(),
            headLockStrength = obj.optDouble("headLockStrength", 0.10).toFloat(),
            headBandWidth = obj.optDouble("headBandWidth", 960.0).toFloat(),
            shotDelayMs = obj.optDouble("shotDelayMs", weapon.shotDelayMs.toDouble()).toFloat(),
            headHoldMs = obj.optDouble("headHoldMs", weapon.headHoldMs.toDouble()).toFloat(),
            jdragValleyBoost = obj.optDouble("jdragValleyBoost", 1.65).toFloat(),
            driveCapMax = obj.optDouble("driveCapMax", 52.00).toFloat(),
            corridorXDamp = obj.optDouble("corridorXDamp", 0.85).toFloat(),
            euroMinCutoff = obj.optDouble("euroMinCutoff", 11.0).toFloat(),
            euroBeta = obj.optDouble("euroBeta", 0.45).toFloat(),
            fireZone = fireZone,
            moveZone = moveZone,
            jumpZone = jumpZone,
            kinematic3D = kinematic3D,
            scopeConfig = scopeConfig,
            gestureGate = gestureGate,
            closeRange = closeRange,
            daemon = daemon,
            quickScope = quickScope,
            steadyClimb = steadyClimb,
            formulaSelection = formulaSelection,
            hipfireStabilizer = hipfireStabilizer,
            rootHeadshotPro = rootHeadshotPro
        )
    }

    private fun decodeCaps(jsonStr: String, defaults: Map<String, Float>): Map<String, Float> {
        val result = defaults.toMutableMap()
        try {
            val obj = JSONObject(jsonStr)
            for (spec in SliderCatalog.allSpecs) {
                if (obj.has(spec.key)) {
                    val v = obj.optDouble(spec.key, spec.defaultMax.toDouble()).toFloat()
                    result[spec.key] = v.coerceIn(spec.defaultMax, spec.hardMax)
                }
            }
        } catch (_: Exception) {
            // Keep defaults
        }
        return result
    }

    private fun decodeProfiles(jsonStr: String): List<SavedProfile> {
        return try {
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<SavedProfile>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val cfgObj = obj.getJSONObject("config")
                list += SavedProfile(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    timestamp = obj.optString("timestamp", ""),
                    config = decodeConfigObj(cfgObj)
                )
            }
            list
        } catch (_: Exception) {
            PersistedAppState.defaultProfiles()
        }
    }
}

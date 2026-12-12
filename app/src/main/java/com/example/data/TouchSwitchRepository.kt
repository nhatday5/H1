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
import com.example.model.CustomModuleId
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.FireZoneConfig
import com.example.model.GestureGateConfig
import com.example.model.SavedProfile
import com.example.model.ScopeModeConfig
import com.example.model.ScopeRangePreset
import com.example.model.SliderCatalog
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
    val config: EngineConfig = EngineConfig(),
    val maxCaps: Map<String, Float> = SliderCatalog.allSpecs.associate { it.key to it.defaultMax },
    val uiSettings: UiSettings = UiSettings(),
    val profiles: List<SavedProfile> = defaultProfiles()
) {
    companion object {
        fun defaultProfiles(): List<SavedProfile> = listOf(
            SavedProfile(
                id = "preset_1357_core",
                name = "Bản Chính 13:57 + Keo Siêu Tốc",
                timestamp = "Mặc định v5.0",
                config = EngineConfig()
            ),
            SavedProfile(
                id = "preset_v5_pro_all",
                name = "v5.0 Pro · Sync tanh + Ống Ngắm + J-Drag",
                timestamp = "Đề xuất v5.0",
                config = EngineConfig(
                    mode = EngineMode.CUSTOM,
                    weaponPreset = WeaponPreset.AR,
                    activeModules = setOf(
                        CustomModuleId.SYNC_TANH,
                        CustomModuleId.HEAD_BRAKE_PRO,
                        CustomModuleId.JDRAG_BULLET_SYNC
                    ),
                    downBoostMax = 2.35f,
                    gestureGate = GestureGateConfig(
                        glooReversalEnabled = true,
                        glooReversalPx = 8f,
                        glooReversalVelPxS = 85f,
                        glooReversalMult = 2.00f
                    ),
                    scopeConfig = ScopeModeConfig(
                        enabled = true,
                        baseGain = 3.35f,
                        breakBoost = 2.20f,
                        stictionKickPx = 74f,
                        headBudgetPx = 320f,
                        headBrake = 0.64f,
                        afterCap = 2.15f,
                        xRailDamp = 0.46f,
                        movingTrackX = 1.15f,
                        diagYComp = 0.48f
                    )
                )
            ),
            SavedProfile(
                id = "preset_shotgun_jdrag",
                name = "Shotgun M1887 · J-Drag One-Tap",
                timestamp = "Gợi ý",
                config = EngineConfig(
                    mode = EngineMode.CUSTOM,
                    weaponPreset = WeaponPreset.SHOTGUN,
                    shotDelayMs = WeaponPreset.SHOTGUN.shotDelayMs,
                    headHoldMs = WeaponPreset.SHOTGUN.headHoldMs,
                    jdragValleyBoost = WeaponPreset.SHOTGUN.jdragValleyBoost,
                    activeModules = setOf(
                        CustomModuleId.SYNC_TANH,
                        CustomModuleId.JDRAG_BULLET_SYNC
                    ),
                    breakBoost = 0.50f,
                    downBoostMax = 2.40f
                )
            ),
            SavedProfile(
                id = "preset_strafe_mp40",
                name = "SMG MP40 · Địch Chạy Strafe",
                timestamp = "Gợi ý",
                config = EngineConfig(
                    mode = EngineMode.CORE,
                    weaponPreset = WeaponPreset.SMG,
                    shotDelayMs = WeaponPreset.SMG.shotDelayMs,
                    headHoldMs = WeaponPreset.SMG.headHoldMs,
                    jdragValleyBoost = WeaponPreset.SMG.jdragValleyBoost,
                    strafeMode = true,
                    strafeXBoost = 1.44f,
                    breakBoost = 0.46f
                )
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
    }

    val persistedState: Flow<PersistedAppState> = context.touchSwitchDataStore.data.map { prefs ->
        val defaultCaps = SliderCatalog.allSpecs.associate { it.key to it.defaultMax }
        val config = prefs[Keys.ENGINE_CONFIG_JSON]?.let { decodeConfig(it) } ?: EngineConfig()
        val maxCaps = prefs[Keys.MAX_CAPS_JSON]?.let { decodeCaps(it, defaultCaps) } ?: defaultCaps
        val profiles = prefs[Keys.PROFILES_JSON]?.let { decodeProfiles(it) }
            ?: PersistedAppState.defaultProfiles()

        val accent = AccentTheme.entries.find { it.key == prefs[Keys.ACCENT_THEME] }
            ?: AccentTheme.AMBER
        val bg = BackgroundStyle.entries.find { it.key == prefs[Keys.BG_STYLE] }
            ?: BackgroundStyle.NAVY
        val uiSettings = UiSettings(
            accentTheme = accent,
            backgroundStyle = bg,
            compactSliders = prefs[Keys.COMPACT_SLIDERS] ?: false,
            showCommandLog = prefs[Keys.SHOW_COMMAND_LOG] ?: true,
            showDefaultHudBackground = prefs[Keys.SHOW_DEFAULT_HUD] ?: true
        )

        PersistedAppState(
            config = config,
            maxCaps = maxCaps,
            uiSettings = uiSettings,
            profiles = profiles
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
        put("scopeConfig", JSONObject().apply {
            put("scopeSchemaVersion", 3)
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
    }

    private fun decodeConfig(jsonStr: String): EngineConfig = try {
        decodeConfigObj(JSONObject(jsonStr))
    } catch (_: Exception) {
        EngineConfig()
    }

    private fun decodeConfigObj(obj: JSONObject): EngineConfig {
        val modeKey = obj.optString("mode", "core")
        val mode = EngineMode.entries.find { it.key == modeKey } ?: EngineMode.CORE
        val weaponKey = obj.optString("weaponPreset", "ar")
        val weapon = WeaponPreset.entries.find { it.key == weaponKey } ?: WeaponPreset.AR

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

            if (schemaVer < 3) {
                // Auto-upgrade legacy scope params (< v6) to Stribeck-Ballistic F1 + Moving-Target Vector Tracking!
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
                minVelocityPxS = ggObj.optDouble("minVelocityPxS", 210.0).toFloat(),
                minTravelPx = ggObj.optDouble("minTravelPx", 16.0).toFloat(),
                maxConeAngleDeg = ggObj.optDouble("maxConeAngleDeg", 52.0).toFloat(),
                glooDownBypass = ggObj.optBoolean("glooDownBypass", true),
                glooReversalEnabled = ggObj.optBoolean("glooReversalEnabled", true),
                glooReversalPx = ggObj.optDouble("glooReversalPx", 8.0).toFloat(),
                glooReversalVelPxS = ggObj.optDouble("glooReversalVelPxS", 90.0).toFloat(),
                glooReversalMult = ggObj.optDouble("glooReversalMult", 1.85).toFloat()
            )
        } else GestureGateConfig()

        return EngineConfig(
            enabled = obj.optBoolean("enabled", true),
            mode = mode,
            weaponPreset = weapon,
            strafeMode = obj.optBoolean("strafeMode", false),
            gMid = obj.optDouble("gMid", 1.10).toFloat(),
            breakBoost = obj.optDouble("breakBoost", 0.42).toFloat(),
            brakeGain = obj.optDouble("brakeGain", 0.84).toFloat(),
            sustainUpGain = obj.optDouble("sustainUpGain", 1.56).toFloat(),
            camGainHigh = obj.optDouble("camGainHigh", 1.28).toFloat(),
            downBoostMax = obj.optDouble("downBoostMax", 2.15).toFloat(),
            strafeXBoost = obj.optDouble("strafeXBoost", 1.38).toFloat(),
            activeModules = mods,
            syncSpeed = obj.optDouble("syncSpeed", 760.0).toFloat(),
            syncMotivity = obj.optDouble("syncMotivity", 1.48).toFloat(),
            syncSmooth = obj.optDouble("syncSmooth", 0.50).toFloat(),
            headLockStrength = obj.optDouble("headLockStrength", 0.28).toFloat(),
            headBandWidth = obj.optDouble("headBandWidth", 195.0).toFloat(),
            shotDelayMs = obj.optDouble("shotDelayMs", weapon.shotDelayMs.toDouble()).toFloat(),
            headHoldMs = obj.optDouble("headHoldMs", weapon.headHoldMs.toDouble()).toFloat(),
            jdragValleyBoost = obj.optDouble("jdragValleyBoost", weapon.jdragValleyBoost.toDouble()).toFloat(),
            driveCapMax = obj.optDouble("driveCapMax", 3.20).toFloat(),
            corridorXDamp = obj.optDouble("corridorXDamp", 0.58).toFloat(),
            euroMinCutoff = obj.optDouble("euroMinCutoff", 5.5).toFloat(),
            euroBeta = obj.optDouble("euroBeta", 0.24).toFloat(),
            fireZone = fireZone,
            scopeConfig = scopeConfig,
            gestureGate = gestureGate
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

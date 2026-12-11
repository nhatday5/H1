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
import com.example.model.SliderCatalog
import com.example.model.UiSettings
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
                name = "Bản Chính 13:57 (Gốc)",
                timestamp = "Mặc định",
                config = EngineConfig()
            ),
            SavedProfile(
                id = "preset_sync_tanh_gloo",
                name = "Tự Build · RawAccel tanh + Keo Nhanh",
                timestamp = "v4.5 Đề xuất",
                config = EngineConfig(
                    mode = EngineMode.CUSTOM,
                    activeModules = setOf(
                        CustomModuleId.V8_SYNC_TANH,
                        CustomModuleId.V8_DECEL_BRAKE
                    ),
                    syncSpeed = 760f,
                    syncMotivity = 1.50f,
                    syncSmooth = 0.50f,
                    decelBrakeStrength = 0.22f,
                    downBoostMax = 1.72f,
                    gestureGate = GestureGateConfig(
                        enabled = true,
                        glooReversalEnabled = true,
                        glooReversalPx = 11f,
                        glooReversalVelPxS = 130f,
                        glooReversalMult = 1.45f
                    )
                )
            ),
            SavedProfile(
                id = "preset_strafe_mp40",
                name = "Địch Chạy MP40 · Strafe",
                timestamp = "Gợi ý",
                config = EngineConfig(
                    mode = EngineMode.CORE,
                    strafeMode = true,
                    strafeXBoost = 1.44f,
                    breakBoost = 0.46f,
                    gestureGate = GestureGateConfig(
                        enabled = true,
                        minVelocityPxS = 200f,
                        minTravelPx = 16f,
                        maxConeAngleDeg = 56f,
                        glooDownBypass = true,
                        glooReversalEnabled = true,
                        glooReversalPx = 12f,
                        glooReversalVelPxS = 140f,
                        glooReversalMult = 1.38f
                    )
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
            showCommandLog = prefs[Keys.SHOW_COMMAND_LOG] ?: true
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
        put("decelBrakeStrength", c.decelBrakeStrength.toDouble())
        put("viscousHeadDamp", c.viscousHeadDamp.toDouble())
        put("euroMinCutoff", c.euroMinCutoff.toDouble())
        put("euroBeta", c.euroBeta.toDouble())
        put("driveCapMax", c.driveCapMax.toDouble())
        put("leadGain", c.leadGain.toDouble())
        put("headPxClose", c.headPxClose.toDouble())
        put("sustainDelayS", c.sustainDelayS.toDouble())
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
        val mods = mutableSetOf<CustomModuleId>()
        val modArr = obj.optJSONArray("activeModules")
        if (modArr != null) {
            for (i in 0 until modArr.length()) {
                val key = modArr.optString(i)
                CustomModuleId.entries.find { it.key == key }?.let { mods += it }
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

        val ggObj = obj.optJSONObject("gestureGate")
        val gestureGate = if (ggObj != null) {
            GestureGateConfig(
                enabled = ggObj.optBoolean("enabled", true),
                minVelocityPxS = ggObj.optDouble("minVelocityPxS", 220.0).toFloat(),
                minTravelPx = ggObj.optDouble("minTravelPx", 18.0).toFloat(),
                maxConeAngleDeg = ggObj.optDouble("maxConeAngleDeg", 48.0).toFloat(),
                glooDownBypass = ggObj.optBoolean("glooDownBypass", true),
                glooReversalEnabled = ggObj.optBoolean("glooReversalEnabled", true),
                glooReversalPx = ggObj.optDouble("glooReversalPx", 12.0).toFloat(),
                glooReversalVelPxS = ggObj.optDouble("glooReversalVelPxS", 140.0).toFloat(),
                glooReversalMult = ggObj.optDouble("glooReversalMult", 1.35).toFloat()
            )
        } else GestureGateConfig()

        return EngineConfig(
            enabled = obj.optBoolean("enabled", true),
            mode = mode,
            strafeMode = obj.optBoolean("strafeMode", false),
            gMid = obj.optDouble("gMid", 1.10).toFloat(),
            breakBoost = obj.optDouble("breakBoost", 0.42).toFloat(),
            brakeGain = obj.optDouble("brakeGain", 0.84).toFloat(),
            sustainUpGain = obj.optDouble("sustainUpGain", 1.56).toFloat(),
            camGainHigh = obj.optDouble("camGainHigh", 1.28).toFloat(),
            downBoostMax = obj.optDouble("downBoostMax", 1.60).toFloat(),
            strafeXBoost = obj.optDouble("strafeXBoost", 1.38).toFloat(),
            activeModules = mods,
            syncSpeed = obj.optDouble("syncSpeed", 760.0).toFloat(),
            syncMotivity = obj.optDouble("syncMotivity", 1.48).toFloat(),
            syncSmooth = obj.optDouble("syncSmooth", 0.50).toFloat(),
            decelBrakeStrength = obj.optDouble("decelBrakeStrength", 0.22).toFloat(),
            viscousHeadDamp = obj.optDouble("viscousHeadDamp", 0.18).toFloat(),
            euroMinCutoff = obj.optDouble("euroMinCutoff", 5.5).toFloat(),
            euroBeta = obj.optDouble("euroBeta", 0.24).toFloat(),
            driveCapMax = obj.optDouble("driveCapMax", 3.20).toFloat(),
            leadGain = obj.optDouble("leadGain", 0.45).toFloat(),
            headPxClose = obj.optDouble("headPxClose", 195.0).toFloat(),
            sustainDelayS = obj.optDouble("sustainDelayS", 0.19).toFloat(),
            fireZone = fireZone,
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

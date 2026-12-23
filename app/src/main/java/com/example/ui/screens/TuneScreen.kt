package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TouchCurveEngine
import com.example.model.CloseRangeTier
import com.example.model.CustomModuleId
import com.example.model.DaemonCombatPreset
import com.example.model.DeviceExecutionMode
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.FormulaDuelId
import com.example.model.QuickScopeInjectionMode
import com.example.model.ScopeRangePreset
import com.example.model.SteadySprayTier
import com.example.model.TuneSubTab
import com.example.model.WeaponPreset
import com.example.ui.components.ConflictGuardBanner
import com.example.ui.components.CreatorBylinePill
import com.example.ui.components.GamingGlassCard
import com.example.ui.components.ScopeAccentPurple
import com.example.ui.theme.CockpitActiveTile
import com.example.ui.theme.CockpitPillSurface
import com.example.ui.theme.CockpitWellSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextPrimaryDark
import com.example.viewmodel.TouchSwitchUiState

/**
 * Esports Tactical Cockpit TuneScreen (Pure OLED Black + Razor-Sharp 1dp Technical Borders):
 * - Studio Top Bar ("TouchSwitch" + "by @nhatday05" + 48dp Power & Settings buttons).
 * - Pro Cockpit Hero Deck with LIVE dual-channel curve sparkline (Hipfire v8 Cyan + Scope 2X Violet),
 *   4-column monospace telemetry strip (NỀN V8 · SẤY 2+ · 2X NGẮM · F1 GẦN), and Root/No-Root track.
 * - 4-segment sub-tab bar (48dp touch height): Cơ bản | Đấu A/B | Chi tiết | Giải thích.
 */
@Composable
fun TuneScreen(
    uiState: TouchSwitchUiState,
    onToggleEnabled: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectExecutionMode: (DeviceExecutionMode) -> Unit,
    onRequestRootAndEnterMode: () -> Unit,
    onSelectMode: (EngineMode) -> Unit,
    onSelectDaemonPreset: (DaemonCombatPreset) -> Unit,
    onApplySteadySprayTier: (SteadySprayTier) -> Unit,
    onApplyMediumMode: () -> Unit,
    onResetDeviceToStock: () -> Unit,
    onApplyHyperBoost: () -> Unit,
    onToggleCloseRange: (Boolean) -> Unit,
    onApplyCloseRangeTier: (CloseRangeTier) -> Unit,
    onUpdateMasterF1CloseHead: (Int) -> Unit,
    onUpdateMasterLiftAndSustain: (Int) -> Unit,
    onUpdateMasterScopeUltraLight: (Int) -> Unit,
    onUpdateMasterStrafe: (Int) -> Unit,
    onUpdateMasterGlooReflex: (Int) -> Unit,
    onToggleRootHeadshotPro: (Boolean) -> Unit,
    onUpdateRootHeadPowerLevel: (Float) -> Unit,
    onToggleRootAutoTilt: (Boolean) -> Unit,
    onToggleRootPressureBoost: (Boolean) -> Unit,
    onToggleRootVerticalCorridor: (Boolean) -> Unit,
    onToggleRootEvdevZeroSlop: (Boolean) -> Unit,
    onToggleRootAntiChestDrop: (Boolean) -> Unit,
    onToggleHipfireStabilizer: (Boolean) -> Unit,
    onUpdateHipfireStabilizerScale: (Float) -> Unit,
    onToggleSmoothFirstShotRamp: (Boolean) -> Unit,
    onToggleSmooth1500msTransition: (Boolean) -> Unit,
    onToggleLimitReversalWhileFiring: (Boolean) -> Unit,
    onUpdateBurstTargetMs: (Int) -> Unit,
    onSelectFormulaDuelOption: (FormulaDuelId, Boolean) -> Unit,
    onToggleAutoApplyRoot: (Boolean) -> Unit,
    onApplyRootNow: () -> Unit,
    onRefreshRootStatus: () -> Unit,
    onToggleSteadyClimb: (Boolean) -> Unit,
    onToggleQuickScopeArmed: (Boolean) -> Unit,
    onToggleQuickScopeAutoPreset: (Boolean) -> Unit,
    onApplyQuickScopeSpeed: (String, Int, Int, Int) -> Unit,
    onSelectQuickScopeMode: (QuickScopeInjectionMode) -> Unit,
    onToggleQuickScopeFlash: (Boolean) -> Unit,
    onSelectWeaponPreset: (WeaponPreset) -> Unit,
    onToggleStrafe: (Boolean) -> Unit,
    onToggleScopeMode: (Boolean) -> Unit,
    onSelectScopeRange: (ScopeRangePreset) -> Unit,
    onToggleScopeZeroGate: (Boolean) -> Unit,
    onToggleScopeAutoOffGloo: (Boolean) -> Unit,
    onSliderChange: (String, Float) -> Unit,
    onStepSlider: (String, Int) -> Unit,
    onOpenMaxCap: (String) -> Unit,
    onOpenModulePicker: () -> Unit,
    onRemoveModule: (CustomModuleId) -> Unit,
    onResetBaseline: () -> Unit,
    onJumpToZoneTab: () -> Unit,
    onJumpToCalibrateScope: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by rememberSaveable { mutableStateOf(TuneSubTab.BASIC) }
    var expandedDetailGroupId by rememberSaveable { mutableStateOf<String?>("f1_close_head") }
    var expandedGuideId by rememberSaveable { mutableStateOf<String?>("f1_close_head") }

    val openGuideFor: (String?) -> Unit = { guideId ->
        if (guideId != null) expandedGuideId = guideId
        selectedSubTab = TuneSubTab.GUIDE
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Esports Cockpit Top Bar (48dp touch targets)
        item(key = "precision_top_bar") {
            PrecisionStudioTopBar(
                enabled = uiState.config.enabled,
                onToggleEnabled = onToggleEnabled,
                onOpenSettings = onOpenSettings
            )
        }

        // 2. Dual-Channel Live Telemetry Hero Deck (on Cơ bản)
        if (selectedSubTab == TuneSubTab.BASIC) {
            item(key = "precision_hero_deck") {
                PrecisionHeroDeckCard(
                    config = uiState.config,
                    executionMode = uiState.uiSettings.executionMode,
                    rootAvailable = uiState.daemonRootStatus.rootAvailable,
                    isCheckingRoot = uiState.daemonRootStatus.isCheckingRoot,
                    onToggleEnabled = onToggleEnabled,
                    onSelectExecutionMode = onSelectExecutionMode
                )
            }
        } else {
            item(key = "compact_mode_pill") {
                ExecutionModeSegmentedTrack(
                    executionMode = uiState.uiSettings.executionMode,
                    rootAvailable = uiState.daemonRootStatus.rootAvailable,
                    isCheckingRoot = uiState.daemonRootStatus.isCheckingRoot,
                    onSelectExecutionMode = onSelectExecutionMode
                )
            }
        }

        // 3. Sharp 4-Segment Cockpit Sub-Tab Switcher (48dp height)
        item(key = "tune_sub_tab_bar") {
            TuneSubTabBar(
                selected = selectedSubTab,
                onSelect = { selectedSubTab = it }
            )
        }

        // 4. Conflict Guard
        if (uiState.conflicts.isNotEmpty() && selectedSubTab != TuneSubTab.GUIDE) {
            item(key = "conflict_guard") {
                ConflictGuardBanner(conflicts = uiState.conflicts)
            }
        }

        // 5. Active Sub-Tab Content (exhaustive 4-tab when)
        when (selectedSubTab) {
            TuneSubTab.BASIC -> tuneBasicSection(
                uiState = uiState,
                onRequestRootAndEnterMode = onRequestRootAndEnterMode,
                onSelectDaemonPreset = onSelectDaemonPreset,
                onApplySteadySprayTier = onApplySteadySprayTier,
                onApplyMediumMode = onApplyMediumMode,
                onResetDeviceToStock = onResetDeviceToStock,
                onApplyHyperBoost = onApplyHyperBoost,
                onToggleCloseRange = onToggleCloseRange,
                onApplyCloseRangeTier = onApplyCloseRangeTier,
                onToggleScopeMode = onToggleScopeMode,
                onSelectScopeRange = onSelectScopeRange,
                onUpdateMasterF1CloseHead = onUpdateMasterF1CloseHead,
                onUpdateMasterLiftAndSustain = onUpdateMasterLiftAndSustain,
                onUpdateMasterScopeUltraLight = onUpdateMasterScopeUltraLight,
                onUpdateMasterStrafe = onUpdateMasterStrafe,
                onUpdateMasterGlooReflex = onUpdateMasterGlooReflex,
                onToggleRootHeadshotPro = onToggleRootHeadshotPro,
                onUpdateRootHeadPowerLevel = onUpdateRootHeadPowerLevel,
                onToggleRootAutoTilt = onToggleRootAutoTilt,
                onToggleRootPressureBoost = onToggleRootPressureBoost,
                onToggleRootVerticalCorridor = onToggleRootVerticalCorridor,
                onToggleRootEvdevZeroSlop = onToggleRootEvdevZeroSlop,
                onToggleRootAntiChestDrop = onToggleRootAntiChestDrop,
                onToggleHipfireStabilizer = onToggleHipfireStabilizer,
                onUpdateHipfireStabilizerScale = onUpdateHipfireStabilizerScale,
                onToggleSmoothFirstShotRamp = onToggleSmoothFirstShotRamp,
                onToggleSmooth1500msTransition = onToggleSmooth1500msTransition,
                onToggleLimitReversalWhileFiring = onToggleLimitReversalWhileFiring,
                onUpdateBurstTargetMs = onUpdateBurstTargetMs,
                onToggleQuickScopeArmed = onToggleQuickScopeArmed,
                onToggleSteadyClimb = onToggleSteadyClimb,
                onToggleAutoApplyRoot = onToggleAutoApplyRoot,
                onApplyRootNow = onApplyRootNow,
                onRefreshRootStatus = onRefreshRootStatus,
                onJumpToZoneTab = onJumpToZoneTab,
                onSwitchToDuel = { selectedSubTab = TuneSubTab.DUEL },
                onSwitchToDetail = { selectedSubTab = TuneSubTab.DETAIL },
                onSwitchToGuide = openGuideFor
            )

            TuneSubTab.DUEL -> tuneDuelSection(
                uiState = uiState,
                onSelectDuelOption = onSelectFormulaDuelOption
            )

            TuneSubTab.DETAIL -> tuneDetailSection(
                uiState = uiState,
                expandedGroupId = expandedDetailGroupId,
                onToggleGroup = { id ->
                    expandedDetailGroupId = if (expandedDetailGroupId == id) null else id
                },
                onSelectMode = onSelectMode,
                onSelectWeaponPreset = onSelectWeaponPreset,
                onToggleStrafe = onToggleStrafe,
                onToggleScopeMode = onToggleScopeMode,
                onSelectScopeRange = onSelectScopeRange,
                onToggleScopeZeroGate = onToggleScopeZeroGate,
                onToggleScopeAutoOffGloo = onToggleScopeAutoOffGloo,
                onToggleQuickScopeArmed = onToggleQuickScopeArmed,
                onToggleQuickScopeAutoPreset = onToggleQuickScopeAutoPreset,
                onApplyQuickScopeSpeed = onApplyQuickScopeSpeed,
                onSelectQuickScopeMode = onSelectQuickScopeMode,
                onToggleQuickScopeFlash = onToggleQuickScopeFlash,
                onToggleSteadyClimb = onToggleSteadyClimb,
                onToggleCloseRange = onToggleCloseRange,
                onApplyCloseRangeTier = onApplyCloseRangeTier,
                onSliderChange = onSliderChange,
                onStepSlider = onStepSlider,
                onOpenMaxCap = onOpenMaxCap,
                onOpenModulePicker = onOpenModulePicker,
                onRemoveModule = onRemoveModule,
                onResetBaseline = onResetBaseline,
                onJumpToCalibrateScope = onJumpToCalibrateScope,
                onOpenFormulaGuide = { openGuideFor(it) }
            )

            TuneSubTab.GUIDE -> tuneGuideSection(
                uiState = uiState,
                expandedGuideId = expandedGuideId,
                onToggleGuide = { id ->
                    expandedGuideId = if (expandedGuideId == id) null else id
                }
            )
        }

        // 6. Clean Esports Cockpit Footer Signature
        item(key = "creator_footer_signature") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CreatorBylinePill(showAvatar = false, compact = true)
                Text(
                    text = "TouchSwitch · Cockpit Pro V11 (Root Apex + Nền v8 + 2X Max)",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
                )
            }
        }
    }
}

@Composable
private fun PrecisionStudioTopBar(
    enabled: Boolean,
    onToggleEnabled: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val statusColor = if (enabled) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "TouchSwitch",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 23.sp,
                        letterSpacing = (-0.4).sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                CreatorBylinePill(showAvatar = false, compact = true)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Text(
                    text = if (enabled) "COCKPIT PRO · NỀN V8 + 2X MAX" else "ENGINE STANDBY",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                    color = if (enabled) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleEnabled,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (enabled) StatusPassGreen.copy(alpha = 0.14f) else CockpitPillSurface)
                    .border(
                        width = 1.dp,
                        color = if (enabled) StatusPassGreen.copy(alpha = 0.55f) else GlassBorderLight,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .testTag("power_icon_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = "Bật hoặc tắt công thức",
                    tint = if (enabled) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CockpitPillSurface)
                    .border(1.dp, GlassBorderLight, RoundedCornerShape(10.dp))
                    .testTag("open_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Cài đặt giao diện",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Esports Cockpit Dual-Channel Hero Deck:
 * - LIVE Dual-Channel Sparkline Canvas (Hipfire v8 Electric Cyan solid + Scope 2X Hyper Violet dashed)
 *   with dynamic Y-axis scaling (Bug #3 fix — no 45f clamp!).
 * - 4-column monospace telemetry strip: NỀN V8 · SẤY 2+ · 2X NGẮM · F1 GẦN.
 * - Tactile Power Toggle + Root / No-Root Segmented Switch.
 */
@Composable
private fun PrecisionHeroDeckCard(
    config: EngineConfig,
    executionMode: DeviceExecutionMode,
    rootAvailable: Boolean?,
    isCheckingRoot: Boolean,
    onToggleEnabled: () -> Unit,
    onSelectExecutionMode: (DeviceExecutionMode) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val powerBg by animateColorAsState(
        targetValue = if (config.enabled) primary else CockpitActiveTile,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "power_bg"
    )

    val hipSamples = remember(config) {
        val speeds = listOf(180f, 400f, 750f, 1200f, 1800f, 2500f, 3400f, 4500f, 5800f, 7200f)
        speeds.mapIndexed { idx, spd ->
            TouchCurveEngine.sampleGainCurve(
                config = config,
                velocityPxS = spd,
                travelPx = 8f + idx * 14f,
                elapsedMs = 12L + idx * 14L,
                deltaUpPx = 3.5f,
                prevDeltaUpPx = 1.0f
            ).gainY.coerceAtLeast(0.5f)
        }
    }
    val scopeSamples = remember(config) {
        val travels = listOf(4f, 12f, 22f, 34f, 48f, 62f, 74f, 84f, 92f, 100f)
        travels.map { px ->
            TouchCurveEngine.sampleGainCurve(
                config = config,
                velocityPxS = 900f,
                travelPx = px,
                angleDeg = 0f,
                isScopeShot = true,
                deltaUpPx = 4.0f,
                prevDeltaUpPx = 1.5f
            ).gainY.coerceAtLeast(0.5f)
        }
    }

    val hipPeak = remember(hipSamples) { hipSamples.maxOrNull() ?: 12f }
    val scopePeak = remember(scopeSamples) { scopeSamples.maxOrNull() ?: 24f }
    val dynamicMax = maxOf(hipPeak, scopePeak, 18f) * 1.12f

    GamingGlassCard(
        modifier = Modifier.testTag("esports_hero_card"),
        cornerRadius = 14.dp,
        accentBorder = if (config.enabled) primary else null,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "PROFILE ĐANG CHẠY",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = config.daemon.activePreset.label,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleEnabled)
                    .testTag("engine_power_toggle"),
                shape = RoundedCornerShape(10.dp),
                color = powerBg,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (config.enabled) Color.White.copy(alpha = 0.28f) else GlassBorderLight
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Bật hoặc tắt công thức",
                        tint = if (config.enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (config.enabled) "Đang Bật" else "Đang Tắt",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (config.enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Live Dual-Channel Telemetry Sparkline (Hipfire v8 Cyan + Scope 2X Violet)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CockpitWellSurface)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val gridColor = Color.White.copy(alpha = 0.06f)
                for (i in 1..2) {
                    val gy = h * (i / 3f)
                    drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                }

                fun buildSmoothPath(samples: List<Float>, withFill: Boolean): Pair<Path, Path> {
                    val line = Path()
                    val fill = Path()
                    samples.forEachIndexed { idx, value ->
                        val x = w * (idx.toFloat() / (samples.size - 1).coerceAtLeast(1))
                        val norm = (value / dynamicMax).coerceIn(0.04f, 0.96f)
                        val y = h - norm * h
                        if (idx == 0) {
                            line.moveTo(x, y)
                            if (withFill) {
                                fill.moveTo(x, h)
                                fill.lineTo(x, y)
                            }
                        } else {
                            val prevX = w * ((idx - 1).toFloat() / (samples.size - 1).coerceAtLeast(1))
                            val prevNorm = (samples[idx - 1] / dynamicMax).coerceIn(0.04f, 0.96f)
                            val prevY = h - prevNorm * h
                            val midX = (prevX + x) / 2f
                            line.cubicTo(midX, prevY, midX, y, x, y)
                            if (withFill) fill.cubicTo(midX, prevY, midX, y, x, y)
                        }
                    }
                    if (withFill) {
                        fill.lineTo(w, h)
                        fill.close()
                    }
                    return line to fill
                }

                // Channel 2: Scope 2X/4X Ultra-Light (Hyper Violet dashed)
                if (config.scopeConfig.enabled) {
                    val (scopeLine, scopeFill) = buildSmoothPath(scopeSamples, withFill = true)
                    drawPath(
                        path = scopeFill,
                        brush = Brush.verticalGradient(
                            listOf(ScopeAccentPurple.copy(alpha = 0.16f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = scopeLine,
                        color = if (config.enabled) ScopeAccentPurple else Color(0xFF64748B),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                        )
                    )
                }

                // Channel 1: Hipfire v8 (Electric Cyan solid)
                val (hipLine, hipFill) = buildSmoothPath(hipSamples, withFill = true)
                val hipColor = if (config.enabled) ElectricCyan else Color(0xFF64748B)
                drawPath(
                    path = hipFill,
                    brush = Brush.verticalGradient(
                        listOf(hipColor.copy(alpha = 0.22f), Color.Transparent)
                    )
                )
                drawPath(
                    path = hipLine,
                    color = hipColor,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LIVE · THƯỜNG ${TouchCurveEngine.fmt(hipPeak, 0)}x",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan
                )
                Text(
                    text = if (config.scopeConfig.enabled) "2X/4X ${TouchCurveEngine.fmt(scopePeak, 0)}x" else "2X OFF",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    fontWeight = FontWeight.Bold,
                    color = if (config.scopeConfig.enabled) ScopeAccentPurple else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Hairline-divided 4-Column Cockpit Telemetry Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CockpitWellSurface)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroMetricCell(
                label = "NỀN V8",
                value = "${TouchCurveEngine.fmt(config.gMid, 1)}x",
                valueColor = TextPrimaryDark,
                modifier = Modifier.weight(1f)
            )
            MetricDivider()
            HeroMetricCell(
                label = "SẤY 2+",
                value = "${TouchCurveEngine.fmt(config.sustainUpGain, 0)}x",
                valueColor = StatusPassGreen,
                modifier = Modifier.weight(1f)
            )
            MetricDivider()
            HeroMetricCell(
                label = "2X NGẮM",
                value = if (config.scopeConfig.enabled) "${TouchCurveEngine.fmt(config.scopeConfig.baseGain, 0)}x" else "OFF",
                valueColor = if (config.scopeConfig.enabled) ScopeAccentPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            MetricDivider()
            HeroMetricCell(
                label = "F1 GẦN",
                value = if (config.closeRange.enabled) "${TouchCurveEngine.fmt(config.closeRange.boostMult, 2)}x" else "OFF",
                valueColor = if (config.closeRange.enabled) TelemetryCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }

        // Embedded Root / No-Root Segmented Track (strictly locked until uid=0 verified)
        ExecutionModeSegmentedTrack(
            executionMode = executionMode,
            rootAvailable = rootAvailable,
            isCheckingRoot = isCheckingRoot,
            onSelectExecutionMode = onSelectExecutionMode
        )
    }
}

@Composable
private fun MetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    )
}

@Composable
private fun HeroMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun ExecutionModeSegmentedTrack(
    executionMode: DeviceExecutionMode,
    rootAvailable: Boolean?,
    isCheckingRoot: Boolean,
    onSelectExecutionMode: (DeviceExecutionMode) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CockpitWellSurface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(3.dp)
            .testTag("execution_mode_switcher")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DeviceExecutionMode.entries.forEach { mode ->
                val selected = executionMode == mode
                val isRootLocked = mode == DeviceExecutionMode.ROOT && rootAvailable != true
                val accent = when {
                    isRootLocked -> StatusWarnAmber
                    mode == DeviceExecutionMode.ROOT -> StatusPassGreen
                    else -> TelemetryCyan
                }
                val icon = when {
                    mode == DeviceExecutionMode.ROOT && isRootLocked -> Icons.Rounded.Lock
                    mode == DeviceExecutionMode.ROOT -> Icons.Rounded.Terminal
                    else -> Icons.Rounded.Smartphone
                }
                val labelText = when {
                    mode == DeviceExecutionMode.ROOT && isCheckingRoot -> "Đang kiểm tra..."
                    mode == DeviceExecutionMode.ROOT && isRootLocked -> "Root (Khóa)"
                    else -> mode.label
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CockpitActiveTile else Color.Transparent)
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) accent.copy(alpha = 0.60f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectExecutionMode(mode) }
                        .testTag("exec_mode_${mode.key}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected || isRootLocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                selected -> TextPrimaryDark
                                isRootLocked -> StatusWarnAmber.copy(alpha = 0.88f)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TuneSubTabBar(
    selected: TuneSubTab,
    onSelect: (TuneSubTab) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CockpitWellSurface)
            .border(1.dp, GlassBorderLight, RoundedCornerShape(12.dp))
            .padding(4.dp)
            .testTag("tune_subtab_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            TuneSubTab.entries.forEach { tab ->
                val isSel = tab == selected
                val tabAccent = if (tab == TuneSubTab.DUEL) ScopeAccentPurple else primary
                val icon = when (tab) {
                    TuneSubTab.BASIC -> Icons.Rounded.AutoAwesome
                    TuneSubTab.DUEL -> Icons.Rounded.CompareArrows
                    TuneSubTab.DETAIL -> Icons.Rounded.Tune
                    TuneSubTab.GUIDE -> Icons.Rounded.MenuBook
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) CockpitActiveTile else Color.Transparent)
                        .border(
                            width = if (isSel) 1.dp else 0.dp,
                            color = if (isSel) tabAccent.copy(alpha = 0.65f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelect(tab) }
                        .testTag("tune_subtab_${tab.key}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSel) tabAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSel) TextPrimaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

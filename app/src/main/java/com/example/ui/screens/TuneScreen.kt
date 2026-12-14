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
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TouchCurveEngine
import com.example.model.CloseRangeTier
import com.example.model.CrosshairStyle
import com.example.model.CustomModuleId
import com.example.model.DaemonCombatPreset
import com.example.model.DeviceExecutionMode
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.QuickScopeInjectionMode
import com.example.model.ScopeRangePreset
import com.example.model.SteadySprayTier
import com.example.model.TuneSubTab
import com.example.model.WeaponPreset
import com.example.ui.components.ConflictGuardBanner
import com.example.ui.components.CreatorBylinePill
import com.example.ui.components.GamingGlassCard
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RecessedWellSurface
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.TelemetryCyan
import com.example.viewmodel.TouchSwitchUiState

/**
 * Minimalist Carbon Precision Bento TuneScreen (Zero Decorative Images):
 * - Clean architectural studio top bar ("TouchSwitch" + "by @nhatday05" + tactile Settings button).
 * - Pro Hardware Bento Hero Deck featuring a LIVE real-time acceleration curve sparkline Canvas,
 *   3-column hairline-divided monospace telemetry strip, tactile power toggle, and Root/No-Root pill.
 * - Sleek iOS/Linear recessed 3-segment sub-tab switcher: Cơ bản | Chi tiết | Giải thích.
 */
@Composable
fun TuneScreen(
    uiState: TouchSwitchUiState,
    onToggleEnabled: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectExecutionMode: (DeviceExecutionMode) -> Unit,
    onSelectMode: (EngineMode) -> Unit,
    onSelectDaemonPreset: (DaemonCombatPreset) -> Unit,
    onApplySteadySprayTier: (SteadySprayTier) -> Unit,
    onApplyHyperBoost: () -> Unit,
    onToggleCloseRange: (Boolean) -> Unit,
    onApplyCloseRangeTier: (CloseRangeTier) -> Unit,
    onUpdateMasterF1CloseHead: (Int) -> Unit,
    onUpdateMasterLiftAndSustain: (Int) -> Unit,
    onUpdateMasterStrafe: (Int) -> Unit,
    onUpdateMasterGlooReflex: (Int) -> Unit,
    onToggleAutoApplyRoot: (Boolean) -> Unit,
    onApplyRootNow: () -> Unit,
    onRefreshRootStatus: () -> Unit,
    onToggleSteadyClimb: (Boolean) -> Unit,
    onToggleNoRootCrosshair: (Boolean) -> Unit,
    onSelectCrosshairStyle: (CrosshairStyle) -> Unit,
    onToggleNoRootDragGuide: (Boolean) -> Unit,
    onRefreshAccessibility: () -> Unit,
    onToggleFloatingOverlay: () -> Unit,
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Minimalist Precision Studio Top Bar (Zero Cartoon Avatars)
        item(key = "precision_top_bar") {
            PrecisionStudioTopBar(
                enabled = uiState.config.enabled,
                onToggleEnabled = onToggleEnabled,
                onOpenSettings = onOpenSettings
            )
        }

        // 2. Live Telemetry & Response Curve Hero Deck (expanded on Cơ bản)
        if (selectedSubTab == TuneSubTab.BASIC) {
            item(key = "precision_hero_deck") {
                PrecisionHeroDeckCard(
                    config = uiState.config,
                    executionMode = uiState.uiSettings.executionMode,
                    onToggleEnabled = onToggleEnabled,
                    onSelectExecutionMode = onSelectExecutionMode
                )
            }
        } else {
            item(key = "compact_mode_pill") {
                ExecutionModeSegmentedTrack(
                    executionMode = uiState.uiSettings.executionMode,
                    onSelectExecutionMode = onSelectExecutionMode
                )
            }
        }

        // 3. Recessed Tactile 3-Segment Sub-Tab Switcher
        item(key = "tune_sub_tab_bar") {
            TuneSubTabBar(
                selected = selectedSubTab,
                onSelect = { selectedSubTab = it }
            )
        }

        // 4. Conflict Guard (only shown if there is an actual warning)
        if (uiState.conflicts.isNotEmpty() && selectedSubTab != TuneSubTab.GUIDE) {
            item(key = "conflict_guard") {
                ConflictGuardBanner(conflicts = uiState.conflicts)
            }
        }

        // 5. Active Sub-Tab Content
        when (selectedSubTab) {
            TuneSubTab.BASIC -> tuneBasicSection(
                uiState = uiState,
                onSelectDaemonPreset = onSelectDaemonPreset,
                onApplySteadySprayTier = onApplySteadySprayTier,
                onApplyHyperBoost = onApplyHyperBoost,
                onToggleCloseRange = onToggleCloseRange,
                onApplyCloseRangeTier = onApplyCloseRangeTier,
                onUpdateMasterF1CloseHead = onUpdateMasterF1CloseHead,
                onUpdateMasterLiftAndSustain = onUpdateMasterLiftAndSustain,
                onUpdateMasterStrafe = onUpdateMasterStrafe,
                onUpdateMasterGlooReflex = onUpdateMasterGlooReflex,
                onToggleFloatingOverlay = onToggleFloatingOverlay,
                onToggleQuickScopeArmed = onToggleQuickScopeArmed,
                onToggleSteadyClimb = onToggleSteadyClimb,
                onToggleAutoApplyRoot = onToggleAutoApplyRoot,
                onApplyRootNow = onApplyRootNow,
                onRefreshRootStatus = onRefreshRootStatus,
                onToggleNoRootCrosshair = onToggleNoRootCrosshair,
                onSelectCrosshairStyle = onSelectCrosshairStyle,
                onToggleNoRootDragGuide = onToggleNoRootDragGuide,
                onRefreshAccessibility = onRefreshAccessibility,
                onJumpToZoneTab = onJumpToZoneTab,
                onSwitchToDetail = { selectedSubTab = TuneSubTab.DETAIL },
                onSwitchToGuide = openGuideFor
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

        // 6. Clean Minimalist Footer Signature
        item(key = "creator_footer_signature") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CreatorBylinePill(showAvatar = false, compact = true)
                Text(
                    text = "TouchSwitch · Stribeck-Jerk F1 & Hyper v8",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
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
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "TouchSwitch",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 23.sp,
                        letterSpacing = (-0.5).sp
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
                    text = if (enabled) "ENGINE LIVE · HYPER V8" else "ENGINE STANDBY",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = if (enabled) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact tactile quick power button (preserves power_icon_button tag)
            IconButton(
                onClick = onToggleEnabled,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (enabled) StatusPassGreen.copy(alpha = 0.14f) else Color(0xFF141722))
                    .border(
                        width = 0.85.dp,
                        color = if (enabled) StatusPassGreen.copy(alpha = 0.45f) else GlassBorderLight,
                        shape = CircleShape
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

            // Minimalist circular Settings button
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF141722))
                    .border(0.85.dp, GlassBorderLight, CircleShape)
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
 * Pro Hardware Bento Hero Deck:
 * Replaces raster images with a crisp LIVE real-time sensitivity curve sparkline,
 * hairline-divided monospace telemetry counters, tactile power pill, and Root/No-Root track.
 */
@Composable
private fun PrecisionHeroDeckCard(
    config: EngineConfig,
    executionMode: DeviceExecutionMode,
    onToggleEnabled: () -> Unit,
    onSelectExecutionMode: (DeviceExecutionMode) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val powerBg by animateColorAsState(
        targetValue = if (config.enabled) primary else Color(0xFF1E2230),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "power_bg"
    )
    val curveSamples = remember(config) {
        val speeds = listOf(180f, 400f, 750f, 1200f, 1800f, 2500f, 3400f, 4500f, 5800f, 7200f)
        speeds.mapIndexed { idx, spd ->
            val travel = 8f + idx * 14f
            val elapsed = 12L + idx * 14L
            TouchCurveEngine.sampleGainCurve(
                config = config,
                velocityPxS = spd,
                travelPx = travel,
                elapsedMs = elapsed,
                deltaUpPx = 3.5f,
                prevDeltaUpPx = 1.0f
            ).gainY.coerceIn(0.8f, 45f)
        }
    }

    GamingGlassCard(
        modifier = Modifier.testTag("esports_hero_card"),
        cornerRadius = 22.dp,
        accentBorder = if (config.enabled) primary else null,
        contentPadding = 16.dp
    ) {
        // Header row: Active Preset Name + Tactile Power Pill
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
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Crisp tactile power pill (preserves engine_power_toggle tag)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onToggleEnabled)
                    .testTag("engine_power_toggle"),
                shape = RoundedCornerShape(999.dp),
                color = powerBg,
                border = BorderStroke(
                    width = 0.85.dp,
                    color = if (config.enabled) Color.White.copy(alpha = 0.24f) else GlassBorderLight
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Bật hoặc tắt công thức",
                        tint = if (config.enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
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

        // Live Precision Response Curve Sparkline Panel (Zero Raster Art!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(RecessedWellSurface)
                .border(0.85.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val maxVal = (curveSamples.maxOrNull() ?: 12f).coerceAtLeast(10f)
                val minVal = 0.5f

                // Subtle horizontal reference hairlines
                val gridColor = Color.White.copy(alpha = 0.055f)
                for (i in 1..2) {
                    val gy = h * (i / 3f)
                    drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 0.8.dp.toPx())
                }

                // Plot live acceleration curve
                val linePath = Path()
                val fillPath = Path()
                var peakPt = Offset.Zero
                var peakVal = -1f

                curveSamples.forEachIndexed { idx, value ->
                    val x = w * (idx.toFloat() / (curveSamples.size - 1).coerceAtLeast(1))
                    val norm = ((value - minVal) / (maxVal - minVal)).coerceIn(0.05f, 0.96f)
                    val y = h - norm * h
                    if (value > peakVal) {
                        peakVal = value
                        peakPt = Offset(x, y)
                    }
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, h)
                        fillPath.lineTo(x, y)
                    } else {
                        val prevX = w * ((idx - 1).toFloat() / (curveSamples.size - 1).coerceAtLeast(1))
                        val prevNorm = ((curveSamples[idx - 1] - minVal) / (maxVal - minVal)).coerceIn(0.05f, 0.96f)
                        val prevY = h - prevNorm * h
                        val midX = (prevX + x) / 2f
                        linePath.cubicTo(midX, prevY, midX, y, x, y)
                        fillPath.cubicTo(midX, prevY, midX, y, x, y)
                    }
                }
                fillPath.lineTo(w, h)
                fillPath.close()

                val curveAccent = if (config.enabled) TelemetryCyan else Color(0xFF64748B)
                val curveStart = if (config.enabled) primary else Color(0xFF475569)

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            curveAccent.copy(alpha = 0.22f),
                            Color.Transparent
                        )
                    )
                )
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(curveStart, curveAccent)),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Peak response pinpoint dot
                drawCircle(
                    color = curveAccent.copy(alpha = 0.28f),
                    radius = 7.dp.toPx(),
                    center = peakPt
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.6.dp.toPx(),
                    center = peakPt
                )
            }

            // Corner micro-labels
            Text(
                text = "ĐƯỜNG CONG PHẢN HỒI LIVE",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.align(Alignment.TopStart)
            )
            Text(
                text = if (config.closeRange.enabled) "F1 +${config.closeRange.snapKickPx.toInt()}px" else "F1 OFF",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.Bold,
                color = if (config.closeRange.enabled) TelemetryCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }

        // Hairline-divided 3-Column Telemetry Bento Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF151824))
                .border(0.85.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                .padding(vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroMetricCell(
                label = "NỀN G_MID",
                value = "${TouchCurveEngine.fmt(config.gMid)}x",
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(Color.White.copy(alpha = 0.08f))
            )
            HeroMetricCell(
                label = "SẤY VIÊN 2+",
                value = "${TouchCurveEngine.fmt(config.sustainUpGain)}x",
                valueColor = StatusPassGreen,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(Color.White.copy(alpha = 0.08f))
            )
            HeroMetricCell(
                label = "GIẬT F1 GẦN",
                value = if (config.closeRange.enabled) "${TouchCurveEngine.fmt(config.closeRange.f1JerkBoost)}x" else "OFF",
                valueColor = if (config.closeRange.enabled) TelemetryCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }

        // Embedded Root / No-Root Segmented Track
        ExecutionModeSegmentedTrack(
            executionMode = executionMode,
            onSelectExecutionMode = onSelectExecutionMode
        )
    }
}

@Composable
private fun HeroMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, letterSpacing = 0.7.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
private fun ExecutionModeSegmentedTrack(
    executionMode: DeviceExecutionMode,
    onSelectExecutionMode: (DeviceExecutionMode) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(RecessedWellSurface)
            .border(0.85.dp, GlassBorderSubtle, RoundedCornerShape(13.dp))
            .padding(4.dp)
            .testTag("execution_mode_switcher")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DeviceExecutionMode.entries.forEach { mode ->
                val selected = executionMode == mode
                val accent = if (mode == DeviceExecutionMode.ROOT) StatusPassGreen else TelemetryCyan
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Color(0xFF1A1E2B) else Color.Transparent)
                        .border(
                            width = if (selected) 0.85.dp else 0.dp,
                            color = if (selected) accent.copy(alpha = 0.45f) else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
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
                            imageVector = if (mode == DeviceExecutionMode.ROOT) Icons.Rounded.Terminal else Icons.Rounded.Smartphone,
                            contentDescription = null,
                            tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onSurfaceVariant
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
            .clip(RoundedCornerShape(15.dp))
            .background(RecessedWellSurface)
            .border(0.85.dp, GlassBorderLight, RoundedCornerShape(15.dp))
            .padding(4.dp)
            .testTag("tune_subtab_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TuneSubTab.entries.forEach { tab ->
                val isSel = tab == selected
                val icon = when (tab) {
                    TuneSubTab.BASIC -> Icons.Rounded.AutoAwesome
                    TuneSubTab.DETAIL -> Icons.Rounded.Tune
                    TuneSubTab.GUIDE -> Icons.Rounded.MenuBook
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (isSel) Color(0xFF1B1F2E) else Color.Transparent)
                        .border(
                            width = if (isSel) 0.85.dp else 0.dp,
                            brush = if (isSel) {
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.04f))
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                            shape = RoundedCornerShape(11.dp)
                        )
                        .clickable { onSelect(tab) }
                        .testTag("tune_subtab_${tab.key}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSel) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSel) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

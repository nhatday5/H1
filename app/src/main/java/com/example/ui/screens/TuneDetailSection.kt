package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.TouchCurveEngine
import com.example.model.CustomModuleId
import com.example.model.DeviceExecutionMode
import com.example.model.EngineMode
import com.example.model.QuickScopeInjectionMode
import com.example.model.ScopeRangePreset
import com.example.model.SliderCatalog
import com.example.model.SliderSpec
import com.example.model.WeaponPreset
import com.example.ui.components.ModeSegmentBar
import com.example.ui.components.ScopeAccentPurple
import com.example.ui.components.TuningSliderCard
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan
import com.example.viewmodel.TouchSwitchUiState

/**
 * Clean, zero-clutter "Chi tiết" (Per-Formula Detailed Tuning) view:
 * All 35+ sliders are grouped into 6 logical formula accordions (collapsed by default).
 * Every accordion includes a 1-tap "Xem ví dụ" jump straight into the corresponding Guide card.
 */
fun LazyListScope.tuneDetailSection(
    uiState: TouchSwitchUiState,
    expandedGroupId: String?,
    onToggleGroup: (String) -> Unit,
    onSelectMode: (EngineMode) -> Unit,
    onSelectWeaponPreset: (WeaponPreset) -> Unit,
    onToggleStrafe: (Boolean) -> Unit,
    onToggleScopeMode: (Boolean) -> Unit,
    onSelectScopeRange: (ScopeRangePreset) -> Unit,
    onToggleScopeZeroGate: (Boolean) -> Unit,
    onToggleScopeAutoOffGloo: (Boolean) -> Unit,
    onToggleQuickScopeArmed: (Boolean) -> Unit,
    onToggleQuickScopeAutoPreset: (Boolean) -> Unit,
    onApplyQuickScopeSpeed: (String, Int, Int, Int) -> Unit,
    onSelectQuickScopeMode: (QuickScopeInjectionMode) -> Unit,
    onToggleQuickScopeFlash: (Boolean) -> Unit,
    onToggleSteadyClimb: (Boolean) -> Unit,
    onSliderChange: (String, Float) -> Unit,
    onStepSlider: (String, Int) -> Unit,
    onOpenMaxCap: (String) -> Unit,
    onOpenModulePicker: () -> Unit,
    onRemoveModule: (CustomModuleId) -> Unit,
    onResetBaseline: () -> Unit,
    onJumpToCalibrateScope: () -> Unit,
    onOpenFormulaGuide: (String) -> Unit
) {
    val cfg = uiState.config
    val d = cfg.daemon
    val compact = uiState.uiSettings.compactSliders
    val isRootMode = uiState.uiSettings.executionMode == DeviceExecutionMode.ROOT

    item(key = "detail_intro_bar") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chỉnh chi tiết từng công thức",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Chạm nhóm muốn chỉnh · Bấm ô giá trị để mở trần MAX",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onResetBaseline,
                modifier = Modifier
                    .height(44.dp)
                    .testTag("reset_baseline_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset", style = MaterialTheme.typography.labelMedium)
            }
        }
    }

    // 01: Base Curve & RawAccel Tanh
    item(key = "detail_group_rawaccel") {
        FormulaAccordionCard(
            numberTag = "01",
            title = "Đường cong nền & RawAccel Tanh",
            liveSummary = "g_mid ${TouchCurveEngine.fmt(cfg.gMid)}x · v_mid ${cfg.syncSpeed.toInt()} · motivity ${TouchCurveEngine.fmt(cfg.syncMotivity)}",
            quickHint = "Điều chỉnh lực kéo lên cơ bản, ngưỡng tốc độ giữa và độ bật phá ngực đầu tiên.",
            accent = MaterialTheme.colorScheme.primary,
            expanded = expandedGroupId == "rawaccel_curve",
            testTag = "detail_accordion_rawaccel",
            onToggle = { onToggleGroup("rawaccel_curve") },
            onOpenGuide = { onOpenFormulaGuide("rawaccel_curve") }
        ) {
            SliderListBlock(
                specs = listOf(
                    SliderCatalog.coreSpecs[0], // g_mid
                    SliderCatalog.syncSpeedSpec,
                    SliderCatalog.syncMotivitySpec,
                    SliderCatalog.syncSmoothSpec,
                    SliderCatalog.coreSpecs[1], // break_boost
                    SliderCatalog.daemonBreakPxSpec,
                    SliderCatalog.daemonLeadGainSpec
                ),
                uiState = uiState,
                compact = compact,
                onSliderChange = onSliderChange,
                onStepSlider = onStepSlider,
                onOpenMaxCap = onOpenMaxCap
            )
        }
    }

    // 02: Anti-Decay Sustain & Chest-Drop Lock (Bullets #2-#15)
    item(key = "detail_group_sustain") {
        FormulaAccordionCard(
            numberTag = "02",
            title = "Chống tụt ngực & Sấy liên hoàn (Viên 2–15)",
            liveSummary = "trễ ${(d.sustainDelayS * 1000).toInt()}ms · sấy ${TouchCurveEngine.fmt(d.sustainUpClamp)}x · khóa tụt ${TouchCurveEngine.fmt(d.sustainDownDamp)}",
            quickHint = "Giữ lực kéo phẳng đều khi ngón cái kéo chậm lại giữa băng đạn MP40/UMP/MP5.",
            accent = StatusPassGreen,
            expanded = expandedGroupId == "anti_decay_sustain",
            testTag = "detail_accordion_sustain",
            onToggle = { onToggleGroup("anti_decay_sustain") },
            onOpenGuide = { onOpenFormulaGuide("anti_decay_sustain") }
        ) {
            SliderListBlock(
                specs = listOf(
                    SliderCatalog.daemonSustainDelaySpec,
                    SliderCatalog.coreSpecs[3], // sustain_up_gain
                    SliderCatalog.daemonSustainUpClampSpec,
                    SliderCatalog.daemonSustainDownDampSpec,
                    SliderCatalog.daemonCushionGainSpec,
                    SliderCatalog.coreSpecs[2], // brake_gain
                    SliderCatalog.daemonGainYMaxSpec,
                    SliderCatalog.driveCapSpec
                ),
                uiState = uiState,
                compact = compact,
                onSliderChange = onSliderChange,
                onStepSlider = onStepSlider,
                onOpenMaxCap = onOpenMaxCap
            )
        }
    }

    // 03: Scope 2X / 4X Headshot v6
    item(key = "detail_group_scope") {
        val sc = cfg.scopeConfig
        FormulaAccordionCard(
            numberTag = "03",
            title = "Bắn Ống Ngắm 2X / 4X (Phá ngực F1)",
            liveSummary = "${if (sc.enabled) "BẬT" else "TẮT"} · ${sc.rangePreset.label} · Nền ${TouchCurveEngine.fmt(sc.baseGain)}x · Giữ ${TouchCurveEngine.fmt(sc.afterCap)}x",
            quickHint = "Bù nặng khi mở 2X/4X: Nhịp 1 bung ngực tức thì → Nhịp 2 hãm mượt đúng tầm đầu.",
            accent = ScopeAccentPurple,
            expanded = expandedGroupId == "scope_stribeck",
            testTag = "detail_accordion_scope",
            onToggle = { onToggleGroup("scope_stribeck") },
            onOpenGuide = { onOpenFormulaGuide("scope_stribeck") }
        ) {
            DetailToggleRow(
                label = "Kích hoạt công thức Ống Ngắm 2X/4X",
                checked = sc.enabled,
                accent = ScopeAccentPurple,
                testTag = "scope_mode_switch",
                onCheckedChange = onToggleScopeMode
            )
            if (sc.enabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScopeRangePreset.entries.forEach { rangePreset ->
                        val selected = sc.rangePreset == rangePreset
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectScopeRange(rangePreset) },
                            label = { Text(rangePreset.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scope_range_${rangePreset.key}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ScopeAccentPurple.copy(alpha = 0.22f),
                                selectedLabelColor = ScopeAccentPurple
                            )
                        )
                    }
                }
                DetailToggleRow(
                    label = "Cổng Ngắm 0-Lag (bung ngay từ 1.5px)",
                    checked = sc.zeroGateTrigger,
                    accent = ScopeAccentPurple,
                    testTag = "scope_zero_gate_switch",
                    onCheckedChange = onToggleScopeZeroGate
                )
                DetailToggleRow(
                    label = "Tự tắt Ngắm khi vuốt xuống đặt keo",
                    checked = sc.autoOffOnGloo,
                    accent = ScopeAccentPurple,
                    testTag = "scope_auto_off_gloo_switch",
                    onCheckedChange = onToggleScopeAutoOffGloo
                )
                OutlinedButton(
                    onClick = onJumpToCalibrateScope,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ScopeAccentPurple.copy(alpha = 0.6f))
                ) {
                    Text("Căn vị trí nút 2X trên màn hình", color = ScopeAccentPurple)
                }
                SliderListBlock(
                    specs = SliderCatalog.scopeSpecs,
                    uiState = uiState,
                    compact = compact,
                    onSliderChange = onSliderChange,
                    onStepSlider = onStepSlider,
                    onOpenMaxCap = onOpenMaxCap
                )
            }
        }
    }

    // 04: Strafe Lead, Diagonal Aim & J-Drag Bullet Sync
    item(key = "detail_group_strafe") {
        FormulaAccordionCard(
            numberTag = "04",
            title = "Kéo chéo địch chạy & Móc chữ J",
            liveSummary = "${cfg.weaponPreset.label} · Strafe ${TouchCurveEngine.fmt(cfg.strafeXBoost)}x · cone ${TouchCurveEngine.fmt(d.conePower)}",
            quickHint = "Giữ nguyên lực kéo lên khi vuốt chéo theo địch chạy và căn đúng tick ra đạn từng dòng súng.",
            accent = TelemetryCyan,
            expanded = expandedGroupId == "strafe_jdrag",
            testTag = "detail_accordion_strafe",
            onToggle = { onToggleGroup("strafe_jdrag") },
            onOpenGuide = { onOpenFormulaGuide("strafe_jdrag") }
        ) {
            DetailToggleRow(
                label = "Bật Kéo Chéo Địch Chạy (Strafe Lead)",
                checked = cfg.strafeMode,
                accent = TelemetryCyan,
                testTag = "strafe_mode_switch",
                onCheckedChange = onToggleStrafe
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(items = WeaponPreset.entries, key = { it.key }) { wp ->
                    val selected = cfg.weaponPreset == wp
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectWeaponPreset(wp) },
                        label = { Text(wp.label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("weapon_preset_${wp.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TelemetryCyan.copy(alpha = 0.22f),
                            selectedLabelColor = TelemetryCyan
                        )
                    )
                }
            }
            SliderListBlock(
                specs = listOf(
                    SliderCatalog.strafeSpec,
                    SliderCatalog.daemonSustainXGainSpec,
                    SliderCatalog.daemonConePowerSpec,
                    SliderCatalog.corridorXDampSpec,
                    SliderCatalog.shotDelayMsSpec,
                    SliderCatalog.jdragValleyBoostSpec,
                    SliderCatalog.daemonJUnhookPxSpec
                ),
                uiState = uiState,
                compact = compact,
                onSliderChange = onSliderChange,
                onStepSlider = onStepSlider,
                onOpenMaxCap = onOpenMaxCap
            )
        }
    }

    // 05: Floating Macro (Quick-Scope 2X + 100Hz Steady-Climb)
    item(key = "detail_group_macro") {
        val qs = cfg.quickScope
        val scClimb = cfg.steadyClimb
        FormulaAccordionCard(
            numberTag = "05",
            title = "Macro Icon Nổi · Bật Ngắm & Bù Kéo Đều",
            liveSummary = "2X ${qs.triggerDelayMs}ms/${qs.tapHoldMs}ms · Kéo đều ${scClimb.speedPxS} px/s",
            quickHint = if (isRootMode) {
                "Tinh chỉnh độ trễ bật ngắm 2X, kênh bơm chạm Root và tốc độ Bù Kéo Đều 100Hz."
            } else {
                "Tinh chỉnh tốc độ giữ chạm 2X và tốc độ vuốt Bù Kéo Đều cho dịch vụ Trợ năng Không Root."
            },
            accent = MaterialTheme.colorScheme.primary,
            expanded = expandedGroupId == "macro_overlay",
            testTag = "detail_accordion_macro",
            onToggle = { onToggleGroup("macro_overlay") },
            onOpenGuide = { onOpenFormulaGuide("macro_overlay") }
        ) {
            DetailToggleRow(
                label = "Bật Ngắm 2X nhanh",
                checked = qs.quickScopeArmed,
                accent = ScopeAccentPurple,
                testTag = "detail_qs_arm_switch",
                onCheckedChange = onToggleQuickScopeArmed
            )
            DetailToggleRow(
                label = "Macro Bù Kéo Đều 100Hz (Viên 2–15)",
                checked = scClimb.enabled,
                accent = StatusPassGreen,
                testTag = "steady_climb_switch",
                onCheckedChange = onToggleSteadyClimb
            )

            // Quick timing chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val speeds = listOf(
                    Triple("Siêu tốc 0ms", 0, 24) to 2,
                    Triple("Chuẩn Đầu 4ms", 4, 28) to 3,
                    Triple("Chắc Nhịp 10ms", 10, 32) to 4,
                    Triple("Chạm Là Ngắm", 4, 28) to 0
                )
                items(items = speeds, key = { it.first.first }) { (spec, dragPx) ->
                    val (label, delayMs, holdMs) = spec
                    val selected = qs.triggerDelayMs == delayMs && qs.triggerDragPx == dragPx
                    FilterChip(
                        selected = selected,
                        onClick = { onApplyQuickScopeSpeed(label, delayMs, holdMs, dragPx) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ScopeAccentPurple.copy(alpha = 0.22f),
                            selectedLabelColor = ScopeAccentPurple
                        )
                    )
                }
            }

            if (isRootMode) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items = QuickScopeInjectionMode.entries, key = { it.key }) { mode ->
                        val selected = qs.injectionMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectQuickScopeMode(mode) },
                            label = { Text(mode.shortLabel, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StatusPassGreen.copy(alpha = 0.22f),
                                selectedLabelColor = StatusPassGreen
                            )
                        )
                    }
                }
                DetailToggleRow(
                    label = "Tự chuyển preset 2X/4X khi chạm icon nổi",
                    checked = qs.autoSwitchDaemonPreset,
                    accent = ScopeAccentPurple,
                    testTag = "qs_auto_preset_switch",
                    onCheckedChange = onToggleQuickScopeAutoPreset
                )
            }

            DetailToggleRow(
                label = "Nháy vòng kiểm chứng vị trí chạm 2X",
                checked = qs.showTapFlash,
                accent = TelemetryCyan,
                testTag = "qs_tap_flash_switch",
                onCheckedChange = onToggleQuickScopeFlash
            )

            SliderListBlock(
                specs = SliderCatalog.quickScopeSpecs + SliderCatalog.steadyClimbSpecs,
                uiState = uiState,
                compact = compact,
                onSliderChange = onSliderChange,
                onStepSlider = onStepSlider,
                onOpenMaxCap = onOpenMaxCap
            )
        }
    }

    // 06: Gloo Wall Reversal, Head Brake & 1€ Anti-Jitter Filter
    item(key = "detail_group_gloo_euro") {
        FormulaAccordionCard(
            numberTag = "06",
            title = "Đặt keo ngược & Lọc rung tay 1€",
            liveSummary = "Keo ${TouchCurveEngine.fmt(cfg.downBoostMax)}x · 1€ ${TouchCurveEngine.fmt(cfg.euroMinCutoff, 1)}Hz · Cam ${TouchCurveEngine.fmt(cfg.camGainHigh)}x",
            quickHint = "Tăng tốc vuốt xuống đặt bom keo siêu nhanh và làm mượt đường vuốt chống run tay.",
            accent = StatusWarnAmber,
            expanded = expandedGroupId == "gloo_euro",
            testTag = "detail_accordion_gloo",
            onToggle = { onToggleGroup("gloo_euro") },
            onOpenGuide = { onOpenFormulaGuide("gloo_euro") }
        ) {
            SliderListBlock(
                specs = listOf(
                    SliderCatalog.daemonGainYDownSpec,
                    SliderCatalog.coreSpecs[5], // down_boost_max
                    SliderCatalog.coreSpecs[6], // gloo_reversal_mult
                    SliderCatalog.coreSpecs[4], // cam_gain_high
                    SliderCatalog.headLockStrengthSpec,
                    SliderCatalog.headBandWidthSpec,
                    SliderCatalog.euroMinCutoffSpec,
                    SliderCatalog.euroBetaSpec
                ),
                uiState = uiState,
                compact = compact,
                onSliderChange = onSliderChange,
                onStepSlider = onStepSlider,
                onOpenMaxCap = onOpenMaxCap
            )
        }
    }

    // Compact Engine Mode + Custom Module Picker at bottom of Detail tab
    item(key = "detail_engine_mode_card") {
        val primary = MaterialTheme.colorScheme.primary
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Kiến trúc Engine & Module Tự Build",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                ModeSegmentBar(selectedMode = cfg.mode, onSelectMode = onSelectMode)

                if (cfg.mode == EngineMode.CUSTOM) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Đang bật ${cfg.activeModules.size}/${CustomModuleId.entries.size} module",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onOpenModulePicker,
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("add_module_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primary)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Thêm module", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (cfg.activeModules.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(
                                items = cfg.activeModules.toList().sortedBy { it.ordinal },
                                key = { it.key }
                            ) { mod ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = primary.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, primary.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = mod.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = primary
                                        )
                                        IconButton(
                                            onClick = { onRemoveModule(mod) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Gỡ ${mod.title}",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Optional command log (hidden by default for clean UI, can be turned on in Settings)
    if (uiState.uiSettings.showCommandLog) {
        item(key = "detail_command_log") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("Nhật ký lệnh", style = MaterialTheme.typography.titleSmall)
                    }
                    uiState.commandLogs.take(5).forEach { line ->
                        Text(
                            text = line,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaAccordionCard(
    numberTag: String,
    title: String,
    liveSummary: String,
    quickHint: String,
    accent: Color,
    expanded: Boolean,
    testTag: String,
    onToggle: () -> Unit,
    onOpenGuide: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (expanded) 1.3.dp else 1.dp,
            color = if (expanded) accent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = if (expanded) 0.22f else 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = numberTag,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = liveSummary,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Thu gọn" else "Mở rộng",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick hint + 1-tap "Xem ví dụ" jump to Guide tab
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = quickHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenGuide),
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Ví dụ",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }
                            }
                        }
                    }

                    content()
                }
            }
        }
    }
}

@Composable
private fun DetailToggleRow(
    label: String,
    checked: Boolean,
    accent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = accent
            )
        )
    }
}

@Composable
private fun SliderListBlock(
    specs: List<SliderSpec>,
    uiState: TouchSwitchUiState,
    compact: Boolean,
    onSliderChange: (String, Float) -> Unit,
    onStepSlider: (String, Int) -> Unit,
    onOpenMaxCap: (String) -> Unit
) {
    val cfg = uiState.config
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        specs.forEach { spec ->
            TuningSliderCard(
                spec = spec,
                value = cfg.valueFor(spec.key),
                maxCap = uiState.maxCaps[spec.key] ?: spec.defaultMax,
                compact = compact,
                onValueChange = { onSliderChange(spec.key, it) },
                onStepDelta = { onStepSlider(spec.key, it) },
                onOpenMaxCap = { onOpenMaxCap(spec.key) }
            )
        }
    }
}

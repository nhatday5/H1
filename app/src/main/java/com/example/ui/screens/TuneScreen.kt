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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.TouchCurveEngine
import com.example.model.CustomModuleId
import com.example.model.DaemonCombatPreset
import com.example.model.EngineMode
import com.example.model.ScopeRangePreset
import com.example.model.SliderCatalog
import com.example.model.SteadySprayTier
import com.example.model.WeaponPreset
import com.example.ui.components.ConflictGuardBanner
import com.example.ui.components.ModeSegmentBar
import com.example.ui.components.ScopeAccentPurple
import com.example.ui.components.TacticalHeroHeader
import com.example.ui.components.TuningSliderCard
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.TelemetryCyan
import com.example.viewmodel.TouchSwitchUiState

@Composable
fun TuneScreen(
    uiState: TouchSwitchUiState,
    onToggleEnabled: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMode: (EngineMode) -> Unit,
    onSelectDaemonPreset: (DaemonCombatPreset) -> Unit,
    onApplySteadySprayTier: (SteadySprayTier) -> Unit,
    onToggleAutoApplyRoot: (Boolean) -> Unit,
    onApplyRootNow: () -> Unit,
    onRefreshRootStatus: () -> Unit,
    onToggleSteadyClimb: (Boolean) -> Unit,
    onToggleFloatingOverlay: () -> Unit,
    onToggleQuickScopeArmed: (Boolean) -> Unit,
    onToggleQuickScopeAutoPreset: (Boolean) -> Unit,
    onApplyQuickScopeSpeed: (String, Int, Int, Int) -> Unit,
    onSelectQuickScopeMode: (com.example.model.QuickScopeInjectionMode) -> Unit,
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
    val cfg = uiState.config
    val primary = MaterialTheme.colorScheme.primary
    val compact = uiState.uiSettings.compactSliders
    var scopeExpanded by remember { mutableStateOf(false) }
    var daemonKeysExpanded by remember { mutableStateOf(false) }
    var quickScopeSlidersExpanded by remember { mutableStateOf(false) }
    var steadyClimbSlidersExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "hero") {
            TacticalHeroHeader(
                enabled = cfg.enabled,
                mode = cfg.mode,
                onToggleEnabled = onToggleEnabled,
                onOpenSettings = onOpenSettings
            )
        }

        item(key = "mode_bar") {
            ModeSegmentBar(
                selectedMode = cfg.mode,
                onSelectMode = onSelectMode
            )
        }

        // Direct KernelSU Root Auto-Apply Card for /data/adb/service.d/98-auto-dpi.sh
        item(key = "root_daemon_sync_card") {
            val rootSt = uiState.daemonRootStatus
            val rootColor = when {
                rootSt.rootAvailable == false -> MaterialTheme.colorScheme.error
                rootSt.lastApplySuccess == true || rootSt.daemonEnabled == true -> StatusPassGreen
                else -> TelemetryCyan
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("root_daemon_sync_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.3.dp, rootColor.copy(alpha = 0.72f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(rootColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Terminal,
                                    contentDescription = null,
                                    tint = rootColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Tự Nạp Root → 98-auto-dpi.sh",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = rootColor
                                )
                                Text(
                                    text = buildString {
                                        append(rootSt.statusSummary)
                                        if (rootSt.lastAppliedAt.isNotBlank()) {
                                            append(" · ${rootSt.lastAppliedAt}")
                                        }
                                    },
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = cfg.daemon.autoApplyDaemonRoot,
                            onCheckedChange = onToggleAutoApplyRoot,
                            modifier = Modifier.testTag("auto_apply_root_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = StatusPassGreen
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onApplyRootNow,
                            enabled = !rootSt.isApplying,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("apply_root_now_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusPassGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = Color(0xFF070B14),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (rootSt.isApplying) "Đang nạp Root..." else "Nạp ngay 59 khóa (Root)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF070B14)
                            )
                        }

                        OutlinedButton(
                            onClick = onRefreshRootStatus,
                            enabled = !rootSt.isApplying,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("check_root_daemon_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, rootColor.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Kiểm tra trạng thái daemon",
                                tint = rootColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Kiểm tra",
                                style = MaterialTheme.typography.labelLarge,
                                color = rootColor
                            )
                        }
                    }
                }
            }
        }

        // Floating Macro Icon + Ultra-Fast Quick-Scope Auto-Trigger Card
        item(key = "floating_quickscope_card") {
            val qs = cfg.quickScope
            val rt = uiState.overlayRuntime
            val isRunning = rt.isOverlayRunning
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("floating_quickscope_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.4.dp,
                    if (isRunning && qs.quickScopeArmed) ScopeAccentPurple else TelemetryCyan.copy(alpha = 0.7f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        (if (qs.quickScopeArmed) ScopeAccentPurple else TelemetryCyan).copy(alpha = 0.20f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = if (qs.quickScopeArmed) ScopeAccentPurple else TelemetryCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Icon Nổi Màn Hình · Bật Ngắm Siêu Tốc",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (qs.quickScopeArmed) ScopeAccentPurple else TelemetryCyan
                                )
                                Text(
                                    text = if (isRunning) {
                                        val dbg = if (rt.lastTouchDebug.isNotBlank()) "\n${rt.lastTouchDebug}" else ""
                                        "${rt.lastStatus} · #${rt.triggerCount}$dbg"
                                    } else {
                                        "Lia nút bắn → tự bấm nút 2X sau ${qs.triggerDelayMs}ms (giữ ${qs.tapHoldMs}ms)"
                                    },
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isRunning && rt.rootAvailable == true) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Primary button to launch/stop the floating HUD bubble over games
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onToggleFloatingOverlay,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("toggle_floating_overlay_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRunning) MaterialTheme.colorScheme.error else TelemetryCyan
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = null,
                                tint = if (isRunning) MaterialTheme.colorScheme.onError else Color(0xFF070B14),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isRunning) "Tắt Icon Nổi" else "Bật Icon Nổi Màn Hình",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isRunning) MaterialTheme.colorScheme.onError else Color(0xFF070B14)
                            )
                        }

                        OutlinedButton(
                            onClick = { onToggleQuickScopeArmed(!qs.quickScopeArmed) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("quickscope_arm_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.2.dp,
                                if (qs.quickScopeArmed) ScopeAccentPurple else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Text(
                                text = if (qs.quickScopeArmed) "2X⚡ BẬT" else "2X TẮT",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (qs.quickScopeArmed) ScopeAccentPurple else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Synced Vùng bắn 100% coordinate indicator
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, ScopeAccentPurple.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "Nguồn tọa độ 100% từ Vùng bắn · Bắn(${(cfg.fireZone.centerX * 100).toInt()}%, ${(cfg.fireZone.centerY * 100).toInt()}%) · 2X(${(cfg.scopeConfig.zoneCenterX * 100).toInt()}%, ${(cfg.scopeConfig.zoneCenterY * 100).toInt()}%)",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Root Injection Engine Selector chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(
                            items = com.example.model.QuickScopeInjectionMode.entries,
                            key = { it.key }
                        ) { mode ->
                            val selected = qs.injectionMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectQuickScopeMode(mode) },
                                label = { Text(mode.shortLabel, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("qs_mode_${mode.key}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StatusPassGreen.copy(alpha = 0.22f),
                                    selectedLabelColor = StatusPassGreen
                                )
                            )
                        }
                    }

                    // Ultra-fast 1-tap timing speed chips (24-32ms hold for 100% 60fps Free Fire hit)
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
                                modifier = Modifier.testTag("qs_speed_${delayMs}_${dragPx}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ScopeAccentPurple.copy(alpha = 0.24f),
                                    selectedLabelColor = ScopeAccentPurple
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tự nạp preset Ống Ngắm 2X/4X khi chạm icon nổi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tự chạy 98-auto-dpi.sh chuyển nhẹ tâm ngắm ↔ địch chạy",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = qs.autoSwitchDaemonPreset,
                            onCheckedChange = onToggleQuickScopeAutoPreset,
                            modifier = Modifier.testTag("qs_auto_preset_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = ScopeAccentPurple
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Nháy vòng tím 200ms kiểm chứng điểm bấm 2X",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Hiển thị điểm chạm không cản tay để đối chiếu với nút 2X",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = qs.showTapFlash,
                            onCheckedChange = onToggleQuickScopeFlash,
                            modifier = Modifier.testTag("qs_tap_flash_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = TelemetryCyan
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { quickScopeSlidersExpanded = !quickScopeSlidersExpanded },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("toggle_qs_sliders_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = if (quickScopeSlidersExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = TelemetryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (quickScopeSlidersExpanded) "Thu gọn ms" else "Chỉnh tốc độ (ms)",
                                style = MaterialTheme.typography.labelLarge,
                                color = TelemetryCyan
                            )
                        }

                        OutlinedButton(
                            onClick = onJumpToCalibrateScope,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("qs_calibrate_2x_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ScopeAccentPurple.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "Căn nút 2X",
                                style = MaterialTheme.typography.labelLarge,
                                color = ScopeAccentPurple
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = quickScopeSlidersExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SliderCatalog.quickScopeSpecs.forEach { spec ->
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

                    // Active 100Hz Steady-Climb Macro Section (Bullets #2-#15 Anti-Chest-Drop)
                    val scClimb = cfg.steadyClimb
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("steady_climb_section"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.1.dp,
                            if (scClimb.enabled) StatusPassGreen.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Macro Bù Kéo Đều 100Hz (Viên 2–15)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (scClimb.enabled) StatusPassGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${scClimb.speedPxS} px/s · sau ${scClimb.delayMs}ms · ngưỡng chậm ${scClimb.decelTriggerPxS} px/s · ngắt keo <1ms",
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = scClimb.enabled,
                                    onCheckedChange = onToggleSteadyClimb,
                                    modifier = Modifier.testTag("steady_climb_switch"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = StatusPassGreen
                                    )
                                )
                            }

                            OutlinedButton(
                                onClick = { steadyClimbSlidersExpanded = !steadyClimbSlidersExpanded },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("toggle_steady_climb_sliders_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StatusPassGreen.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    imageVector = if (steadyClimbSlidersExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = StatusPassGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (steadyClimbSlidersExpanded) "Thu gọn Bù Kéo Đều" else "Tinh chỉnh tốc độ Bù Kéo Đều 100Hz",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StatusPassGreen
                                )
                            }

                            AnimatedVisibility(
                                visible = steadyClimbSlidersExpanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SliderCatalog.steadyClimbSpecs.forEach { spec ->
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
                        }
                    }
                }
            }
        }

        // 1-Tap Real 59-Key Daemon Presets (/data/adb/auto_touch_accel & 98-auto-dpi.sh)
        item(key = "daemon_59key_preset_card") {
            val d = cfg.daemon
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daemon_59key_preset_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.3.dp, primary.copy(alpha = 0.72f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(primary.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Preset 59 Khóa Thật · auto_touch_accel",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = primary
                                )
                                Text(
                                    text = "Khớp 100% 98-auto-dpi.sh · ${d.activePreset.badge}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusPassGreen
                                )
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = DaemonCombatPreset.entries, key = { it.key }) { preset ->
                            val selected = d.activePreset == preset
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectDaemonPreset(preset) },
                                label = {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("daemon_preset_${preset.key}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = primary.copy(alpha = 0.24f),
                                    selectedLabelColor = primary
                                )
                            )
                        }
                    }

                    Text(
                        text = d.activePreset.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // 3-Tier Steady-Spray Strength Selector (Đầm Tay / Cân Bằng / Siêu Kéo Đầu)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Mức lực sấy đều (chỉnh 1 chạm theo cảm giác tay):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SteadySprayTier.entries.forEach { tier ->
                                val isMatch = when (tier) {
                                    SteadySprayTier.DAM -> cfg.gMid in 2.75f..3.15f
                                    SteadySprayTier.CAN_BANG -> cfg.gMid in 3.20f..3.70f
                                    SteadySprayTier.SIEU_MANH -> cfg.gMid >= 3.80f
                                }
                                FilterChip(
                                    selected = isMatch,
                                    onClick = { onApplySteadySprayTier(tier) },
                                    label = {
                                        Text(
                                            text = tier.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isMatch) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("steady_tier_${tier.key}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = StatusPassGreen.copy(alpha = 0.22f),
                                        selectedLabelColor = StatusPassGreen
                                    )
                                )
                            }
                        }
                    }

                    // Live readout of the Anti-Decay Flat-Torque Plateau keys
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GateMiniBadge(
                            text = "v_mid ${cfg.syncSpeed.toInt()}",
                            active = cfg.syncSpeed <= 240f
                        )
                        GateMiniBadge(
                            text = "sấy ${TouchCurveEngine.fmt(d.sustainUpClamp)}x",
                            active = d.sustainUpClamp >= 3.50f,
                            accentColor = TelemetryCyan
                        )
                        GateMiniBadge(
                            text = "trễ ${(d.sustainDelayS * 1000).toInt()}ms",
                            active = d.sustainDelayS <= 0.10f,
                            accentColor = primary
                        )
                        GateMiniBadge(
                            text = "khóa tụt ${TouchCurveEngine.fmt(d.sustainDownDamp)}",
                            active = d.sustainDownDamp <= 0.35f
                        )
                    }

                    OutlinedButton(
                        onClick = { daemonKeysExpanded = !daemonKeysExpanded },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("toggle_daemon_10_keys_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = if (daemonKeysExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (daemonKeysExpanded) {
                                "Thu gọn 11 khóa lõi chống tụt lực"
                            } else {
                                "Tinh chỉnh 11 khóa lõi chống tụt ngực & bám chéo"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = primary
                        )
                    }

                    AnimatedVisibility(
                        visible = daemonKeysExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SliderCatalog.daemonCriticalSpecs.forEach { spec ->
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
                }
            }
        }

        // 1-tap Weapon Bullet-Timing Presets (AR / SMG / Shotgun / Tap)
        item(key = "weapon_preset_bar") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = TelemetryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Nhịp ra đạn theo súng (Bullet Timing)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${cfg.shotDelayMs.toInt()}ms · J ${TouchCurveEngine.fmt(cfg.jdragValleyBoost)}x",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = TelemetryCyan
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = WeaponPreset.entries, key = { it.key }) { preset ->
                            val selected = cfg.weaponPreset == preset
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectWeaponPreset(preset) },
                                label = {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag("weapon_preset_${preset.key}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TelemetryCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = TelemetryCyan
                                )
                            )
                        }
                    }

                    Text(
                        text = cfg.weaponPreset.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Dual Condition Safe Gate + Turbo Gloo summary banner
        item(key = "dual_gate_summary") {
            val peakGloo = (cfg.downBoostMax * cfg.gestureGate.glooReversalMult).coerceAtMost(8.0f)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onJumpToZoneTab)
                    .testTag("dual_gate_summary_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, StatusPassGreen.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StatusPassGreen.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = StatusPassGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.dual_gate_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GateMiniBadge(
                                text = "Bắn (${(cfg.fireZone.centerX * 100).toInt()}%, ${(cfg.fireZone.centerY * 100).toInt()}%)",
                                active = cfg.fireZone.enabled
                            )
                            GateMiniBadge(
                                text = "Turbo Keo ${TouchCurveEngine.fmt(peakGloo)}x",
                                active = cfg.gestureGate.glooReversalEnabled,
                                accentColor = TelemetryCyan
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Mở căn chỉnh vùng bắn và ống ngắm",
                        tint = primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Dedicated Scope Headshot Mode (2-Stage: Chest-Break -> Head-Clamp)
        item(key = "scope_headshot_card") {
            val sc = cfg.scopeConfig
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.2.dp,
                    if (sc.enabled) ScopeAccentPurple.copy(alpha = 0.72f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ScopeAccentPurple.copy(alpha = if (sc.enabled) 0.22f else 0.10f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CenterFocusStrong,
                                    contentDescription = null,
                                    tint = ScopeAccentPurple,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Bắn Ống Ngắm v6 · Phá Ngực F1 & Bám Địch Chạy",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sc.enabled) ScopeAccentPurple else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "F1 +${sc.stictionKickPx.toInt()}px · Nền ${TouchCurveEngine.fmt(sc.baseGain)}x · Bám X ${TouchCurveEngine.fmt(sc.baseGain * sc.movingTrackX)}x · Giữ ${TouchCurveEngine.fmt(sc.afterCap)}x",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = sc.enabled,
                            onCheckedChange = onToggleScopeMode,
                            modifier = Modifier.testTag("scope_mode_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = ScopeAccentPurple
                            )
                        )
                    }

                    AnimatedVisibility(
                        visible = sc.enabled,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // 3-Range Scope Presets (Gần / Trung / Xa)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ScopeRangePreset.entries.forEach { rangePreset ->
                                    val selected = sc.rangePreset == rangePreset
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectScopeRange(rangePreset) },
                                        label = {
                                            Text(
                                                text = rangePreset.label,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("scope_range_${rangePreset.key}"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ScopeAccentPurple.copy(alpha = 0.24f),
                                            selectedLabelColor = ScopeAccentPurple
                                        )
                                    )
                                }
                            }

                            Text(
                                text = sc.rangePreset.shortDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Cổng Ngắm 0-Lag (Bung ngay từ 1.5px)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Bỏ ngưỡng chờ 16px & tạm tắt lọc 1€ 35ms đầu cho viên 1",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = sc.zeroGateTrigger,
                                    onCheckedChange = onToggleScopeZeroGate,
                                    modifier = Modifier.testTag("scope_zero_gate_switch"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = ScopeAccentPurple
                                    )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Tự tắt Ngắm khi kéo keo nhanh",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(
                                    checked = sc.autoOffOnGloo,
                                    onCheckedChange = onToggleScopeAutoOffGloo,
                                    modifier = Modifier.testTag("scope_auto_off_gloo_switch"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = ScopeAccentPurple
                                    )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onJumpToCalibrateScope,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("jump_calibrate_scope_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ScopeAccentPurple.copy(alpha = 0.65f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CenterFocusStrong,
                                        contentDescription = null,
                                        tint = ScopeAccentPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Căn nút 2X",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ScopeAccentPurple
                                    )
                                }

                                OutlinedButton(
                                    onClick = { scopeExpanded = !scopeExpanded },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("toggle_scope_sliders_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Icon(
                                        imageVector = if (scopeExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (scopeExpanded) "Thu gọn lực" else "Chỉnh lực ngắm",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = scopeExpanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SliderCatalog.scopeSpecs.forEach { spec ->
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
                        }
                    }
                }
            }
        }

        // 1-tap Strafe Lead toggle card
        item(key = "strafe_lead_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (cfg.strafeMode) primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(primary.copy(alpha = if (cfg.strafeMode) 0.22f else 0.10f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(R.string.strafe_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.strafe_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = cfg.strafeMode,
                            onCheckedChange = onToggleStrafe,
                            modifier = Modifier.testTag("strafe_mode_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = primary
                            )
                        )
                    }

                    AnimatedVisibility(
                        visible = cfg.strafeMode,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        TuningSliderCard(
                            spec = SliderCatalog.strafeSpec,
                            value = cfg.strafeXBoost,
                            maxCap = uiState.maxCaps[SliderCatalog.strafeSpec.key] ?: SliderCatalog.strafeSpec.defaultMax,
                            compact = compact,
                            onValueChange = { onSliderChange(SliderCatalog.strafeSpec.key, it) },
                            onStepDelta = { onStepSlider(SliderCatalog.strafeSpec.key, it) },
                            onOpenMaxCap = { onOpenMaxCap(SliderCatalog.strafeSpec.key) }
                        )
                    }
                }
            }
        }

        // Conflict Guard live warnings
        if (uiState.conflicts.isNotEmpty()) {
            item(key = "conflict_guard") {
                ConflictGuardBanner(conflicts = uiState.conflicts)
            }
        }

        // Custom build module bar when in Tự Build mode (5 Consolidated Zero-Overlap Modules)
        if (cfg.mode == EngineMode.CUSTOM) {
            item(key = "custom_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Module Tự Build (${cfg.activeModules.size}/${CustomModuleId.entries.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "5 module gọn không trùng · RawAccel tanh, J-Drag & Brake Pro",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onOpenModulePicker,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_module_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Thêm", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (cfg.activeModules.isEmpty()) {
                item(key = "custom_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Chưa lắp module phụ nào — đang chạy y hệt Bản Chính. Bấm \"+ Thêm\" để chọn trong 5 module cốt lõi v5.0.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(
                    items = cfg.activeModules.toList().sortedBy { it.ordinal },
                    key = { "mod_${it.key}" }
                ) { mod ->
                    ActiveCustomModuleCard(
                        module = mod,
                        uiState = uiState,
                        onRemove = { onRemoveModule(mod) },
                        onSliderChange = onSliderChange,
                        onStepSlider = onStepSlider,
                        onOpenMaxCap = onOpenMaxCap
                    )
                }
            }
        }

        // Core Sliders section header
        item(key = "core_sliders_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Thông số cốt lõi · Chuẩn 13:57",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Bấm vào ô giá trị để mở trần MAX cho từng thanh",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onResetBaseline,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("reset_baseline_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Reset", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        items(items = SliderCatalog.coreSpecs, key = { it.key }) { spec ->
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

        // Optional live command log
        if (uiState.uiSettings.showCommandLog) {
            item(key = "command_log") {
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
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Nhật ký trạng thái",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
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

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GateMiniBadge(
    text: String,
    active: Boolean,
    accentColor: Color = StatusPassGreen
) {
    val color = if (active) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ActiveCustomModuleCard(
    module: CustomModuleId,
    uiState: TouchSwitchUiState,
    onRemove: () -> Unit,
    onSliderChange: (String, Float) -> Unit,
    onStepSlider: (String, Int) -> Unit,
    onOpenMaxCap: (String) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val cfg = uiState.config
    val compact = uiState.uiSettings.compactSliders

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_module_${module.key}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, primary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                    Text(
                        text = module.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("remove_module_${module.key}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_remove_module),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            when (module) {
                CustomModuleId.SYNC_TANH -> {
                    Text(
                        text = "Công thức: g_mid × motivity^tanh(γ · ln(v / sync_speed))",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    listOf(
                        SliderCatalog.syncSpeedSpec,
                        SliderCatalog.syncMotivitySpec,
                        SliderCatalog.syncSmoothSpec
                    ).forEach { spec ->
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
                CustomModuleId.HEAD_BRAKE_PRO -> {
                    Text(
                        text = "Gộp Soft Brake + Phanh giảm tốc (dv/dt<0) + Dải nhớt Gaussian",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    listOf(
                        SliderCatalog.headLockStrengthSpec,
                        SliderCatalog.headBandWidthSpec
                    ).forEach { spec ->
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
                CustomModuleId.JDRAG_BULLET_SYNC -> {
                    Text(
                        text = "Dời mốc kéo về đáy chữ J & đồng bộ cửa sổ viên đạn đầu",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    listOf(
                        SliderCatalog.shotDelayMsSpec,
                        SliderCatalog.jdragValleyBoostSpec
                    ).forEach { spec ->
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
                CustomModuleId.CAP_CORRIDOR -> {
                    Text(
                        text = "Khống chế trần lực + giữ trục thẳng X (tự nới khi Strafe bật)",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    listOf(
                        SliderCatalog.driveCapSpec,
                        SliderCatalog.corridorXDampSpec
                    ).forEach { spec ->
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
                CustomModuleId.EURO_FILTER -> {
                    listOf(
                        SliderCatalog.euroMinCutoffSpec,
                        SliderCatalog.euroBetaSpec
                    ).forEach { spec ->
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
        }
    }
}

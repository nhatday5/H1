package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.TouchCurveEngine
import com.example.model.CrosshairStyle
import com.example.model.DaemonCombatPreset
import com.example.model.DeviceExecutionMode
import com.example.model.NoRootSensitivityAdvisor
import com.example.model.SteadySprayTier
import com.example.model.UnifiedTuningMapper
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan
import com.example.viewmodel.TouchSwitchUiState
import kotlin.math.roundToInt

/**
 * Clean, uncluttered "Cơ bản" (Basic / Unified Master Controls) view following UI/UX Pro Max:
 * - Zero visual noise, crisp Bento cards, tabular monospace telemetry, 48dp+ touch targets.
 * - Adapts cleanly between ROOT and NO_ROOT device modes.
 */
fun LazyListScope.tuneBasicSection(
    uiState: TouchSwitchUiState,
    onSelectDaemonPreset: (DaemonCombatPreset) -> Unit,
    onApplySteadySprayTier: (SteadySprayTier) -> Unit,
    onUpdateMasterLift: (Int) -> Unit,
    onUpdateMasterSteady: (Int) -> Unit,
    onUpdateMasterStrafe: (Int) -> Unit,
    onUpdateMasterGlooReflex: (Int) -> Unit,
    onToggleFloatingOverlay: () -> Unit,
    onToggleQuickScopeArmed: (Boolean) -> Unit,
    onToggleSteadyClimb: (Boolean) -> Unit,
    onToggleAutoApplyRoot: (Boolean) -> Unit,
    onApplyRootNow: () -> Unit,
    onRefreshRootStatus: () -> Unit,
    onToggleNoRootCrosshair: (Boolean) -> Unit,
    onSelectCrosshairStyle: (CrosshairStyle) -> Unit,
    onToggleNoRootDragGuide: (Boolean) -> Unit,
    onRefreshAccessibility: () -> Unit,
    onJumpToZoneTab: () -> Unit,
    onSwitchToDetail: () -> Unit,
    onSwitchToGuide: (String?) -> Unit
) {
    val cfg = uiState.config
    val isRootMode = uiState.uiSettings.executionMode == DeviceExecutionMode.ROOT
    val master = UnifiedTuningMapper.snapshot(cfg)

    // 1. Compact Status + Floating Overlay Quick Launch Bento
    item(key = "basic_status_bento") {
        val context = LocalContext.current
        val primary = MaterialTheme.colorScheme.primary
        val rt = uiState.overlayRuntime
        val isOverlayRunning = rt.isOverlayRunning
        val modeAccent = if (isRootMode) StatusPassGreen else TelemetryCyan

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("basic_status_bento"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, modeAccent.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isRootMode) {
                    val rootSt = uiState.daemonRootStatus
                    val statusColor = when {
                        rootSt.rootAvailable == false -> StatusWarnAmber
                        rootSt.lastApplySuccess == true || rootSt.daemonEnabled == true -> StatusPassGreen
                        else -> TelemetryCyan
                    }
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
                                    .background(statusColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Terminal,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Đồng bộ Root · 98-auto-dpi.sh",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = buildString {
                                        append(rootSt.statusSummary)
                                        if (rootSt.lastAppliedAt.isNotBlank()) append(" · ${rootSt.lastAppliedAt}")
                                    },
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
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
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = Color(0xFF070B14),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (rootSt.isApplying) "Đang nạp..." else "Nạp 59 khóa",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF070B14)
                            )
                        }

                        OutlinedButton(
                            onClick = onToggleFloatingOverlay,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("toggle_floating_overlay_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.2.dp,
                                if (isOverlayRunning) MaterialTheme.colorScheme.error else primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = if (isOverlayRunning) MaterialTheme.colorScheme.error else primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isOverlayRunning) "Tắt Icon Nổi" else "Bật Icon Nổi",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isOverlayRunning) MaterialTheme.colorScheme.error else primary
                            )
                        }

                        IconButton(
                            onClick = onRefreshRootStatus,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("check_root_daemon_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Kiểm tra Root",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Compact 2-chip toggle strip for Root Macro features
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickTogglePill(
                            label = "Bật ngắm 2X (${cfg.quickScope.triggerDelayMs}ms)",
                            active = cfg.quickScope.quickScopeArmed,
                            accent = primary,
                            onClick = { onToggleQuickScopeArmed(!cfg.quickScope.quickScopeArmed) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quickscope_arm_button")
                        )
                        QuickTogglePill(
                            label = "Bù kéo đều 100Hz",
                            active = cfg.steadyClimb.enabled,
                            accent = StatusPassGreen,
                            onClick = { onToggleSteadyClimb(!cfg.steadyClimb.enabled) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("steady_climb_quick_pill")
                        )
                    }
                } else {
                    // NO-ROOT MODE STATUS & MAXIMUM CAPABILITIES BENTO
                    val a11yReady = rt.accessibilityConnected
                    val a11yColor = if (a11yReady) StatusPassGreen else StatusWarnAmber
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
                                    .background(a11yColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (a11yReady) Icons.Rounded.CheckCircle else Icons.Rounded.AccessibilityNew,
                                    contentDescription = null,
                                    tint = a11yColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Chế độ Không Root · Trợ năng & HUD",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (a11yReady) {
                                        "Trợ năng đã bật · Nút nổi 2X & Kéo đều sẵn sàng"
                                    } else {
                                        "Bật Trợ năng để dùng nút nổi bấm 2X & kéo đều không cần Root"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = a11yColor
                                )
                            }
                        }
                        IconButton(
                            onClick = onRefreshAccessibility,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Kiểm tra Trợ năng",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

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
                                containerColor = if (isOverlayRunning) MaterialTheme.colorScheme.error else TelemetryCyan
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = if (isOverlayRunning) MaterialTheme.colorScheme.onError else Color(0xFF070B14),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isOverlayRunning) "Tắt Icon Nổi" else "Bật Icon & Tâm Nổi",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isOverlayRunning) MaterialTheme.colorScheme.onError else Color(0xFF070B14)
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                }
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_accessibility_settings_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, a11yColor)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessibilityNew,
                                contentDescription = null,
                                tint = a11yColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (a11yReady) "Trợ năng OK" else "Bật Trợ năng",
                                style = MaterialTheme.typography.labelLarge,
                                color = a11yColor
                            )
                        }
                    }

                    // No-Root Visual Overlay Helpers (Crosshair + Drag Guide)
                    val nr = uiState.uiSettings.noRootToolkit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickTogglePill(
                            label = "Tâm ngắm nổi",
                            active = nr.crosshairEnabled,
                            accent = TelemetryCyan,
                            onClick = { onToggleNoRootCrosshair(!nr.crosshairEnabled) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("noroot_crosshair_toggle")
                        )
                        QuickTogglePill(
                            label = "Vạch dẫn kéo đầu",
                            active = nr.dragGuideEnabled,
                            accent = StatusPassGreen,
                            onClick = { onToggleNoRootDragGuide(!nr.dragGuideEnabled) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("noroot_drag_guide_toggle")
                        )
                    }

                    if (nr.crosshairEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CrosshairStyle.entries.forEach { style ->
                                val selected = nr.crosshairStyle == style
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectCrosshairStyle(style) },
                                    label = {
                                        Text(style.label, style = MaterialTheme.typography.labelSmall)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TelemetryCyan.copy(alpha = 0.22f),
                                        selectedLabelColor = TelemetryCyan
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 2. Preset & Strength Selector (1-Tap Combat Style)
    item(key = "basic_preset_card") {
        val primary = MaterialTheme.colorScheme.primary
        val d = cfg.daemon
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daemon_59key_preset_card"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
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
                    Text(
                        text = "Chọn nhanh lối bắn",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = primary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = d.activePreset.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                selectedContainerColor = primary.copy(alpha = 0.22f),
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

                // Clean 3-tier segmented bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SteadySprayTier.entries.forEach { tier ->
                        val isMatch = when (tier) {
                            SteadySprayTier.DAM -> cfg.gMid in 2.65f..3.15f
                            SteadySprayTier.CAN_BANG -> cfg.gMid in 3.16f..3.74f
                            SteadySprayTier.SIEU_MANH -> cfg.gMid >= 3.75f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isMatch) primary else Color.Transparent)
                                .clickable { onApplySteadySprayTier(tier) }
                                .testTag("steady_tier_${tier.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tier.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isMatch) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // 3. 4 Consolidated Master Unified Sliders (All Formulas Harmonized!)
    item(key = "basic_master_sliders_card") {
        val primary = MaterialTheme.colorScheme.primary
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("master_unified_controls_card"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tinh chỉnh cơ bản tổng hợp",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "4 thanh gộp điều khiển đồng bộ toàn bộ 6 công thức bên dưới",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onSwitchToDetail)
                            .testTag("jump_to_detail_chip"),
                        shape = RoundedCornerShape(8.dp),
                        color = primary.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Chỉnh sâu",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = primary
                            )
                        }
                    }
                }

                MasterUnifiedSliderRow(
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    title = "1. Lực kéo lên đầu tổng",
                    summary = "g_mid ${TouchCurveEngine.fmt(cfg.gMid)}x · Đệm ngực ${TouchCurveEngine.fmt(cfg.daemon.cushionGain)}x · 2X ${TouchCurveEngine.fmt(cfg.scopeConfig.baseGain)}x",
                    tip = "Tăng khi kéo nặng tay, tâm kẹt ở cổ. Giảm nếu tâm bay quá đầu.",
                    percent = master.liftPowerPct,
                    accent = primary,
                    testTag = "master_slider_lift",
                    onPercentChange = onUpdateMasterLift,
                    onExplainClick = { onSwitchToGuide("rawaccel_curve") }
                )

                MasterUnifiedSliderRow(
                    icon = Icons.Rounded.CenterFocusStrong,
                    title = "2. Độ đều & Chống tụt ngực (Viên 2–15)",
                    summary = "v_mid ${cfg.syncSpeed.toInt()} · Giữ sấy ${TouchCurveEngine.fmt(cfg.daemon.sustainUpClamp)}x · Khóa tụt ${TouchCurveEngine.fmt(cfg.daemon.sustainDownDamp)}",
                    tip = "Tăng khi viên đầu vào đầu nhưng các viên sấy sau bị rớt xuống ngực.",
                    percent = master.steadyAntiDropPct,
                    accent = StatusPassGreen,
                    testTag = "master_slider_steady",
                    onPercentChange = onUpdateMasterSteady,
                    onExplainClick = { onSwitchToGuide("anti_decay_sustain") }
                )

                MasterUnifiedSliderRow(
                    icon = Icons.Rounded.MyLocation,
                    title = "3. Bám địch chạy ngang & kéo chéo",
                    summary = "Bám X ${TouchCurveEngine.fmt(cfg.strafeXBoost)}x · Hao góc ${TouchCurveEngine.fmt(cfg.daemon.conePower)}",
                    tip = "Tăng khi địch chạy cắt ngang mà tâm kéo chéo không đuổi kịp.",
                    percent = master.strafeTrackPct,
                    accent = TelemetryCyan,
                    testTag = "master_slider_strafe",
                    onPercentChange = onUpdateMasterStrafe,
                    onExplainClick = { onSwitchToGuide("strafe_jdrag") }
                )

                MasterUnifiedSliderRow(
                    icon = Icons.Rounded.Shield,
                    title = "4. Đặt keo ngược & Phản xạ bật ngắm",
                    summary = "Keo xuống ${TouchCurveEngine.fmt(cfg.downBoostMax)}x · Trễ ngắm ${cfg.quickScope.triggerDelayMs}ms",
                    tip = "Tăng để vuốt ngược đặt bom keo nhanh hơn và mở 2X nhạy hơn.",
                    percent = master.glooReflexPct,
                    accent = StatusWarnAmber,
                    testTag = "master_slider_gloo",
                    onPercentChange = onUpdateMasterGlooReflex,
                    onExplainClick = { onSwitchToGuide("gloo_euro") }
                )
            }
        }
    }

    // 4. Mode-specific Action Card (No-Root Sensitivity Table OR Root Zone Quick Link)
    if (!isRootMode) {
        item(key = "noroot_sensitivity_advisor_card") {
            val context = LocalContext.current
            val rec = remember(cfg) { NoRootSensitivityAdvisor.compute(cfg) }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("noroot_sensitivity_card"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Thông số quy đổi cho máy Không Root",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tự tính từ công thức hiện tại — nhập trực tiếp vào Cài đặt Độ nhạy Free Fire & DPI máy:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SensitivityMetricTile("Nhìn quanh", "${rec.general}", TelemetryCyan, Modifier.weight(1f))
                        SensitivityMetricTile("Red Dot", "${rec.redDot}", StatusPassGreen, Modifier.weight(1f))
                        SensitivityMetricTile("Ống 2X", "${rec.scope2x}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SensitivityMetricTile("Ống 4X", "${rec.scope4x}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        SensitivityMetricTile("Nút bắn", "${rec.fireButtonPct}%", StatusWarnAmber, Modifier.weight(1f))
                        SensitivityMetricTile("DPI máy", "${rec.recommendedSmallestWidthDp}dp", TelemetryCyan, Modifier.weight(1f))
                    }

                    Text(
                        text = rec.playStyleTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                                }.onFailure {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_dev_options_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.65f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeveloperMode,
                                contentDescription = null,
                                tint = TelemetryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Đổi DPI máy", style = MaterialTheme.typography.labelLarge, color = TelemetryCyan)
                        }

                        OutlinedButton(
                            onClick = onJumpToZoneTab,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text("Căn nút & Tập kéo", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    } else {
        item(key = "root_zone_shortcut") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onJumpToZoneTab)
                    .testTag("dual_gate_summary_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Vùng nút Bắn & Ngắm 2X đã căn",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Bắn (${(cfg.fireZone.centerX * 100).toInt()}%, ${(cfg.fireZone.centerY * 100).toInt()}%) · 2X (${(cfg.scopeConfig.zoneCenterX * 100).toInt()}%, ${(cfg.scopeConfig.zoneCenterY * 100).toInt()}%)",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Mở căn nút",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickTogglePill(
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (active) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MasterUnifiedSliderRow(
    icon: ImageVector,
    title: String,
    summary: String,
    tip: String,
    percent: Int,
    accent: Color,
    testTag: String,
    onPercentChange: (Int) -> Unit,
    onExplainClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$percent%",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onExplainClick),
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = "Ví dụ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Slider(
            value = percent.toFloat(),
            onValueChange = { onPercentChange(it.roundToInt()) },
            valueRange = 0f..100f,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.surface
            )
        )

        Text(
            text = summary,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = accent.copy(alpha = 0.9f)
        )
        Text(
            text = tip,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SensitivityMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = accent
            )
        }
    }
}

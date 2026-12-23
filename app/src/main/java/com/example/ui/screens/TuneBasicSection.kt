package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.sp
import com.example.engine.TouchCurveEngine
import com.example.model.CloseRangeTier
import com.example.model.DaemonCombatPreset
import com.example.model.DeviceExecutionMode
import com.example.model.NoRootSensitivityAdvisor
import com.example.model.ParameterExplainCatalog
import com.example.model.ScopeRangePreset
import com.example.model.SteadySprayTier
import com.example.model.UnifiedTuningMapper
import com.example.ui.components.DeepExplanationPanel
import com.example.ui.components.GamingGlassCard
import com.example.ui.components.ScopeAccentPurple
import com.example.ui.theme.CockpitActiveTile
import com.example.ui.theme.CockpitPillSurface
import com.example.ui.theme.CockpitWellSurface
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextOnAccentDark
import com.example.ui.theme.TextPrimaryDark
import com.example.viewmodel.TouchSwitchUiState
import kotlin.math.roundToInt

/**
 * Esports Tactical Cockpit "Cơ bản" (Basic / 5 Orthogonal Smart Master Sliders):
 * - Restores proven v8 Hipfire thresholds (Đầm < 8.40 | Cân bằng 8.40..12.50 | Siêu mạnh > 12.50).
 * - Introduces Master Slider #3: Ống Ngắm 2X/4X Siêu Nhạy Toàn Dải (100% independent of Hipfire!).
 * - Every Master Slider displays an always-visible 1-line Vietnamese summary + tap-to-expand 4-block DeepExplanationPanel.
 * - Strict 48dp+ touch targets across every button, switch, chip, and segment.
 */
fun LazyListScope.tuneBasicSection(
    uiState: TouchSwitchUiState,
    onRequestRootAndEnterMode: () -> Unit,
    onSelectDaemonPreset: (DaemonCombatPreset) -> Unit,
    onApplySteadySprayTier: (SteadySprayTier) -> Unit,
    onApplyMediumMode: () -> Unit,
    onResetDeviceToStock: () -> Unit,
    onApplyHyperBoost: () -> Unit,
    onToggleCloseRange: (Boolean) -> Unit,
    onApplyCloseRangeTier: (CloseRangeTier) -> Unit,
    onToggleScopeMode: (Boolean) -> Unit,
    onSelectScopeRange: (ScopeRangePreset) -> Unit,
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
    onToggleAdaptiveDistanceCurve: (Boolean) -> Unit,
    onTogglePhaseLead33ms: (Boolean) -> Unit,
    onToggleCloseOvershootGuard: (Boolean) -> Unit,
    onUpdateBurstTargetMs: (Int) -> Unit,
    onToggleQuickScopeArmed: (Boolean) -> Unit,
    onToggleSteadyClimb: (Boolean) -> Unit,
    onToggleAutoApplyRoot: (Boolean) -> Unit,
    onApplyRootNow: () -> Unit,
    onRefreshRootStatus: () -> Unit,
    onToggleFloatingCircle: (Boolean) -> Unit,
    onJumpToZoneTab: () -> Unit,
    onSwitchToDetail: () -> Unit,
    onSwitchToGuide: (String?) -> Unit
) {
    val cfg = uiState.config
    val rootSt = uiState.daemonRootStatus
    val isRootVerified = rootSt.rootAvailable == true
    val isRootMode = uiState.uiSettings.executionMode == DeviceExecutionMode.ROOT && isRootVerified
    val master = UnifiedTuningMapper.snapshot(cfg)

    // 1. Strict Root Kernel Gate / Non-Root Safe Status Card (ZERO Accessibility / ZERO Floating Icon!)
    item(key = "basic_status_bento") {
        val modeAccent = if (isRootMode) StatusPassGreen else TelemetryCyan

        GamingGlassCard(
            modifier = Modifier.testTag("basic_status_bento"),
            accentBorder = modeAccent,
            contentPadding = 14.dp
        ) {
            if (isRootMode) {
                val statusColor = when {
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
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Root OK (uid=0) · ${rootSt.rootProviderLabel} · 98-auto-dpi.sh",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                            checkedThumbColor = TextOnAccentDark,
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
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusPassGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = TextOnAccentDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (rootSt.isApplying) "Đang nạp vào Kernel..." else "Nạp 59 Khóa + Root Pro",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextOnAccentDark
                        )
                    }

                    IconButton(
                        onClick = onRefreshRootStatus,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("check_root_daemon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Kiểm tra lại quyền Root",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickTogglePill(
                        label = "Tự ngắm 2X Evdev (${cfg.quickScope.triggerDelayMs}ms)",
                        active = cfg.quickScope.quickScopeArmed,
                        accent = ScopeAccentPurple,
                        onClick = { onToggleQuickScopeArmed(!cfg.quickScope.quickScopeArmed) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quickscope_arm_button")
                    )
                    QuickTogglePill(
                        label = "Bù kéo nền 100Hz",
                        active = cfg.steadyClimb.enabled,
                        accent = StatusPassGreen,
                        onClick = { onToggleSteadyClimb(!cfg.steadyClimb.enabled) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("steady_climb_quick_pill")
                    )
                }
            } else {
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
                                .background(StatusWarnAmber.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = StatusWarnAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Chế độ Không Root · An Toàn (Đã Bỏ Trợ Năng)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (rootSt.isCheckingRoot) {
                                    "Đang xác thực quyền su (uid=0)..."
                                } else {
                                    "Chế độ Root đang KHÓA · Chỉ mở khi app được cấp quyền su (uid=0)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusWarnAmber
                            )
                        }
                    }
                    IconButton(
                        onClick = onRefreshRootStatus,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("check_root_daemon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Kiểm tra quyền Root",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Button(
                    onClick = onRequestRootAndEnterMode,
                    enabled = !rootSt.isCheckingRoot,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("request_root_unlock_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusPassGreen)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = null,
                        tint = TextOnAccentDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (rootSt.isCheckingRoot) "Đang xin quyền su..." else "Xin & Mở Khóa Chế Độ Root (uid=0)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextOnAccentDark
                    )
                }
            }

            // Safety status line: app-scoped uninstall rollback + stock DPI indicator
            val dpiLabel = if (cfg.daemon.targetDpi == 0) "DPI Gốc máy" else "DPI ${cfg.daemon.targetDpi}"
            Text(
                text = if (isRootMode) {
                    "Chỉ áp dụng khi cài app (tự hoàn nguyên khi gỡ) · $dpiLabel"
                } else {
                    "An toàn không can thiệp sâu hệ thống · $dpiLabel"
                },
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = if (cfg.daemon.targetDpi == 0) StatusPassGreen else StatusWarnAmber
            )

            // 1-Tap Safety Bar: Medium Sensitivity Mode + Full Reset to Stock Device Sensitivity & DPI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val isMediumActive = cfg.enabled && cfg.daemon.activePreset == DaemonCombatPreset.MEDIUM_BALANCED
                OutlinedButton(
                    onClick = onApplyMediumMode,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("apply_medium_mode_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        width = if (isMediumActive) 1.5.dp else 1.dp,
                        color = if (isMediumActive) StatusPassGreen else TelemetryCyan.copy(alpha = 0.7f)
                    )
                ) {
                    Text(
                        text = "Nhạy Trung Bình",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isMediumActive) StatusPassGreen else TelemetryCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onResetDeviceToStock,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("reset_device_stock_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, StatusWarnAmber.copy(alpha = 0.85f))
                ) {
                    Text(
                        text = "Reset Gốc Máy",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = StatusWarnAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    // 2. Esports Preset Selector + v8 3-Tier Bar + +30% Booster + 1-Tap Jump to Đấu A/B
    item(key = "basic_preset_card") {
        val primary = MaterialTheme.colorScheme.primary
        val d = cfg.daemon
        GamingGlassCard(
            modifier = Modifier.testTag("daemon_59key_preset_card"),
            contentPadding = 14.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Công thức thống nhất (1 Viên & Sấy + 2X)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = d.activePreset.badge,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = TelemetryCyan
                    )
                }
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onJumpToZoneTab)
                        .testTag("jump_to_2zone_chip"),
                    shape = RoundedCornerShape(8.dp),
                    color = TelemetryCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.50f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = TelemetryCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Căn 2 Nút",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TelemetryCyan
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = DaemonCombatPreset.entries, key = { it.key }) { preset ->
                    val selected = d.activePreset == preset
                    val isLockedPreset = preset == DaemonCombatPreset.ROOT_HEADSHOT_APEX && !isRootMode
                    val presetIcon = when (preset) {
                        DaemonCombatPreset.MEDIUM_BALANCED -> Icons.Rounded.VerifiedUser
                        DaemonCombatPreset.DEVICE_STOCK -> Icons.Rounded.Refresh
                        DaemonCombatPreset.ROOT_HEADSHOT_APEX -> if (isLockedPreset) Icons.Rounded.Lock else Icons.Rounded.AutoAwesome
                        DaemonCombatPreset.SMG_STEADY_SPRAY -> Icons.Rounded.Bolt
                        DaemonCombatPreset.SCOPE_2X_4X -> Icons.Rounded.ZoomIn
                        DaemonCombatPreset.MOVING_ALLROUND -> Icons.Rounded.Speed
                        DaemonCombatPreset.SHOTGUN_JDRAG -> Icons.Rounded.FlashOn
                        DaemonCombatPreset.STOCK_1357 -> Icons.Rounded.Tune
                        DaemonCombatPreset.PURE_STABILIZER -> Icons.Rounded.Shield
                    }
                    val cardAccent = when (preset) {
                        DaemonCombatPreset.MEDIUM_BALANCED -> StatusPassGreen
                        DaemonCombatPreset.DEVICE_STOCK -> StatusWarnAmber
                        DaemonCombatPreset.ROOT_HEADSHOT_APEX -> if (isLockedPreset) StatusWarnAmber else StatusPassGreen
                        DaemonCombatPreset.SMG_STEADY_SPRAY -> primary
                        DaemonCombatPreset.SCOPE_2X_4X -> ScopeAccentPurple
                        DaemonCombatPreset.MOVING_ALLROUND -> StatusPassGreen
                        DaemonCombatPreset.SHOTGUN_JDRAG -> StatusWarnAmber
                        DaemonCombatPreset.STOCK_1357 -> MaterialTheme.colorScheme.onSurfaceVariant
                        DaemonCombatPreset.PURE_STABILIZER -> TelemetryCyan
                    }
                    val cardShape = RoundedCornerShape(12.dp)
                    Column(
                        modifier = Modifier
                            .width(160.dp)
                            .clip(cardShape)
                            .background(if (selected) CockpitActiveTile else CockpitWellSurface)
                            .border(
                                width = if (selected) 1.2.dp else 1.dp,
                                color = if (selected) cardAccent.copy(alpha = 0.78f) else GlassBorderSubtle,
                                shape = cardShape
                            )
                            .clickable { onSelectDaemonPreset(preset) }
                            .padding(11.dp)
                            .testTag("daemon_preset_${preset.key}"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cardAccent.copy(alpha = if (selected) 0.18f else 0.10f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = presetIcon,
                                    contentDescription = null,
                                    tint = if (selected) cardAccent else cardAccent.copy(alpha = 0.78f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(cardAccent)
                                )
                            } else if (isLockedPreset) {
                                Text(
                                    text = "ROOT",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = StatusWarnAmber
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) TextPrimaryDark else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = preset.badge.substringAfter("· ").ifBlank { preset.badge },
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (selected) cardAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Text(
                text = d.activePreset.shortDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 4-tier sensitivity bar (Trung bình <= 3.4 | Đầm 3.4..5.9 | Cân bằng 5.9..9.8 | Mạnh > 9.8) — 48dp touch height!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CockpitWellSurface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SteadySprayTier.entries.forEach { tier ->
                    val isMatch = when (tier) {
                        SteadySprayTier.TRUNG_BINH -> cfg.gMid <= 4.20f
                        SteadySprayTier.DAM -> cfg.gMid > 4.20f && cfg.gMid <= 7.20f
                        SteadySprayTier.CAN_BANG -> cfg.gMid > 7.20f && cfg.gMid <= 10.50f
                        SteadySprayTier.SIEU_MANH -> cfg.gMid > 10.50f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isMatch) CockpitActiveTile else Color.Transparent)
                            .border(
                                width = if (isMatch) 1.dp else 0.dp,
                                color = if (isMatch) primary.copy(alpha = 0.65f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onApplySteadySprayTier(tier) }
                            .testTag("steady_tier_${tier.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tier.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isMatch) FontWeight.Bold else FontWeight.Medium,
                            color = if (isMatch) TextPrimaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Clean 1-tap Hyper-Sensitivity +30% booster (restored v8 multiplier)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onApplyHyperBoost)
                    .testTag("hyper_boost_all_button"),
                shape = RoundedCornerShape(10.dp),
                color = StatusWarnAmber.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, StatusWarnAmber.copy(alpha = 0.50f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = StatusWarnAmber,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bơm Siêu Nhạy +30% (Nền ${TouchCurveEngine.fmt(cfg.gMid, 1)}x · 2X ${TouchCurveEngine.fmt(cfg.scopeConfig.baseGain, 0)}x)",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = StatusWarnAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    // 2.0 Automatic Velocity-Adaptive 0.275m Head-Angle Curve & 1-Tick 33ms Rotation Phase-Lead (Zero Manual Buttons · Zero Stutter)
    item(key = "basic_adaptive_0275_card") {
        val hf = cfg.hipfireStabilizer
        val allActive = hf.adaptiveDistanceCurve && hf.phaseLead33msEnabled && hf.closeOvershootGuardEnabled
        val anyActive = hf.adaptiveDistanceCurve || hf.phaseLead33msEnabled || hf.closeOvershootGuardEnabled

        GamingGlassCard(
            modifier = Modifier.testTag("basic_adaptive_0275_card"),
            accentBorder = when {
                allActive -> StatusPassGreen
                anyActive -> TelemetryCyan
                else -> null
            },
            contentPadding = 14.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (anyActive) StatusPassGreen.copy(alpha = 0.14f)
                            else CockpitPillSurface
                        )
                        .border(
                            1.dp,
                            if (anyActive) StatusPassGreen.copy(alpha = 0.55f) else GlassBorderSubtle,
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Cân cự ly tự động 0.275m",
                        tint = if (anyActive) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tự Thích Nghi Cự Ly 0.275m & Bù Trễ 33ms",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Địch xa gần tự biến đổi theo tốc độ vuốt · 0 nút bấm · Tách 2X",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Switch 1: Automatic 0.275m head-angle adaptation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CockpitWellSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Cân Cự Ly Tự Động 0.275m",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hf.adaptiveDistanceCurve) StatusPassGreen else TextPrimaryDark
                    )
                    Text(
                        text = "Vuốt nhẹ giữ êm tầm xa · Vuốt nhanh bật mạnh tầm 5–10m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = hf.adaptiveDistanceCurve,
                    onCheckedChange = onToggleAdaptiveDistanceCurve,
                    modifier = Modifier.testTag("adaptive_distance_0275_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextOnAccentDark,
                        checkedTrackColor = StatusPassGreen
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Switch 2: 1-tick 33ms rotation phase-lead
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CockpitWellSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Bù Trễ Xoay 1 Nhịp 33ms",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hf.phaseLead33msEnabled) TelemetryCyan else TextPrimaryDark
                    )
                    Text(
                        text = "Đẩy nhẹ pha xoay & mở băng thông 1€ khi flick gắt",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = hf.phaseLead33msEnabled,
                    onCheckedChange = onTogglePhaseLead33ms,
                    modifier = Modifier.testTag("phase_lead_33ms_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextOnAccentDark,
                        checkedTrackColor = TelemetryCyan
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Switch 3: Close-Range Bullet #1 Anti-Overshoot Soft Ceiling + Post-Overpull Follow-Up Assist
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CockpitWellSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Chống Vụt Đầu Tầm Gần & Bù Viên Sau",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hf.closeOvershootGuardEnabled) StatusWarnAmber else TextPrimaryDark
                    )
                    Text(
                        text = "Khóa trần mềm F1 khi kéo gắt + trợ lực giữ đầu nếu hụt tay sau",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = hf.closeOvershootGuardEnabled,
                    onCheckedChange = onToggleCloseOvershootGuard,
                    modifier = Modifier.testTag("close_overshoot_guard_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextOnAccentDark,
                        checkedTrackColor = StatusWarnAmber
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Read-only 3-zone geometric angle visual bar (0 manual switching needed)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple("Xa ~25m", "0.63° · Êm · Nhanh", TelemetryCyan),
                    Triple("Trung ~10m", "1.58° · Chuẩn", StatusPassGreen),
                    Triple("Gần ~5m", "3.15° · Khóa trần", StatusWarnAmber)
                ).forEach { (zoneTitle, angleText, zoneColor) ->
                    val alpha = if (hf.adaptiveDistanceCurve || hf.closeOvershootGuardEnabled) 1f else 0.42f
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(zoneColor.copy(alpha = 0.10f * alpha))
                            .border(
                                1.dp,
                                zoneColor.copy(alpha = 0.35f * alpha),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = zoneTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = zoneColor.copy(alpha = alpha),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = angleText,
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimaryDark.copy(alpha = 0.85f * alpha),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // 2.1 Independent Scope 2X/4X & Simple Red/Green Floating Circle (Drag-Before-Scope Bullet #1 Headshot)
    item(key = "basic_floating_circle_2x_card") {
        val qs = cfg.quickScope
        val context = LocalContext.current
        val circleShown = qs.floatingCircleEnabled
        val armed = qs.quickScopeArmed
        val dotColor = if (armed) Color(0xFF22C55E) else Color(0xFFEF4444)

        GamingGlassCard(
            modifier = Modifier.testTag("basic_floating_circle_2x_card"),
            accentBorder = if (circleShown) ScopeAccentPurple else null,
            contentPadding = 14.dp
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
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.9f))
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Nút Tròn Nổi Đỏ/Xanh · 2X Viên 1 Vào Đầu",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                !circleShown -> "ĐỎ = Tắt · XANH = Bật (chỉ bật khi cần bắn ngắm)"
                                armed -> "ĐANG XANH (BẬT) · Kéo nút bắn ≥${qs.triggerDragPx}px → Root tự bật 2X (${qs.triggerDelayMs}ms)"
                                else -> "ĐANG ĐỎ (TẮT) · Chạm nút tròn nổi để đổi Xanh/Đỏ"
                            },
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (armed) StatusPassGreen else ScopeAccentPurple,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = circleShown,
                    onCheckedChange = { checked ->
                        if (checked && !Settings.canDrawOverlays(context)) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        } else {
                            onToggleFloatingCircle(checked)
                        }
                    },
                    modifier = Modifier.testTag("floating_circle_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextOnAccentDark,
                        checkedTrackColor = ScopeAccentPurple
                    )
                )
            }

            Text(
                text = "Kéo nút bắn trước → Root tự bật 2X thật nhanh để viên đầu không gim ngực mà vút thẳng đầu (2X tách riêng, không tính nút di chuyển/nhảy).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // 2a. Root-Exclusive Kernel Super-Headshot Formula Card (Interactive in Root mode, Locked preview in No-Root)
    item(key = "basic_root_headshot_pro_card") {
        val rp = cfg.rootHeadshotPro
        var explainExpanded by remember { mutableStateOf(false) }
        val richExp = ParameterExplainCatalog.forMaster("master_root_pro")
        val accent = if (isRootMode && rp.enabled) StatusPassGreen else StatusWarnAmber

        GamingGlassCard(
            modifier = Modifier.testTag("root_headshot_pro_card"),
            accentBorder = if (isRootMode && rp.enabled) StatusPassGreen else StatusWarnAmber.copy(alpha = 0.65f),
            contentPadding = 14.dp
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
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isRootMode) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Công Thức Độc Quyền ROOT · Siêu Kéo Đầu",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                !isRootMode -> "ĐANG KHÓA · Cần quyền Root (su / uid=0) để chạy tầng evdev"
                                rp.enabled -> "ĐANG BẬT · Sức kéo ${(rp.headPowerLevel * 100f).roundToInt()}% · Evdev 1px · Auto-Tilt ${TouchCurveEngine.fmt(rp.tiltCompDeg, 1)}°"
                                else -> "TẮT · Bật để mở 5 công thức chỉ Root làm được"
                            },
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (isRootMode) {
                    Switch(
                        checked = rp.enabled,
                        onCheckedChange = onToggleRootHeadshotPro,
                        modifier = Modifier.testTag("root_headshot_pro_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextOnAccentDark,
                            checkedTrackColor = StatusPassGreen
                        )
                    )
                }
            }

            Text(
                text = richExp.oneLiner,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isRootMode) {
                if (rp.enabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cường độ công thức Root Siêu Kéo Đầu",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(rp.headPowerLevel * 100f).roundToInt()}%",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = StatusPassGreen
                            )
                        }
                        Slider(
                            value = rp.headPowerLevel,
                            onValueChange = onUpdateRootHeadPowerLevel,
                            valueRange = 0.15f..1.00f,
                            steps = 16,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("root_head_power_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = StatusPassGreen,
                                activeTrackColor = StatusPassGreen
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickTogglePill(
                            label = "Auto-Tilt ${TouchCurveEngine.fmt(rp.tiltCompDeg, 1)}°",
                            active = rp.autoTiltComp,
                            accent = StatusPassGreen,
                            onClick = { onToggleRootAutoTilt(!rp.autoTiltComp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("root_auto_tilt_pill")
                        )
                        QuickTogglePill(
                            label = "Áp Lực F1",
                            active = rp.pressureBoost,
                            accent = TelemetryCyan,
                            onClick = { onToggleRootPressureBoost(!rp.pressureBoost) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("root_pressure_pill")
                        )
                        QuickTogglePill(
                            label = "Hành Lang Đầu",
                            active = rp.verticalCorridorLock,
                            accent = ScopeAccentPurple,
                            onClick = { onToggleRootVerticalCorridor(!rp.verticalCorridorLock) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("root_corridor_pill")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickTogglePill(
                            label = "Evdev 1px 0-Độ Trễ",
                            active = rp.evdevZeroSlopPoll,
                            accent = StatusPassGreen,
                            onClick = { onToggleRootEvdevZeroSlop(!rp.evdevZeroSlopPoll) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("root_evdev_zero_slop_pill")
                        )
                        QuickTogglePill(
                            label = "Khóa Tụt Ngực + Phanh Đầu",
                            active = rp.antiChestDropLock,
                            accent = StatusWarnAmber,
                            onClick = { onToggleRootAntiChestDrop(!rp.antiChestDropLock) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("root_anti_chest_drop_pill")
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CockpitWellSurface)
                        .border(1.dp, StatusWarnAmber.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "5 tính năng tầng Kernel chỉ mở khi có Root (uid=0):",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = StatusWarnAmber
                    )
                    Text(
                        text = "• Auto-Tilt xoay trục cung ngón cái tự nhiên thành đường kéo thẳng\n• Đọc áp lực chạm thô evdev (ABS_MT_PRESSURE) hỗ trợ lên đầu êm\n• Giữ nguyên DPI gốc máy & tốc độ con trỏ gốc (không ép quá nhạy)\n• Tự hoàn nguyên toàn bộ hệ thống về gốc ngay khi gỡ cài đặt app",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onRequestRootAndEnterMode,
                    enabled = !rootSt.isCheckingRoot,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("root_pro_unlock_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, StatusWarnAmber)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = StatusWarnAmber,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cấp Quyền Root Để Mở Bộ Công Thức Này",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = StatusWarnAmber
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { explainExpanded = !explainExpanded }
                    .testTag("root_pro_explain_toggle"),
                shape = RoundedCornerShape(10.dp),
                color = CockpitWellSurface,
                border = BorderStroke(1.dp, GlassBorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (explainExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = TelemetryCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (explainExpanded) "Thu gọn giải thích công thức Root" else "Xem giải thích 5 công thức độc quyền Root",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TelemetryCyan
                    )
                }
            }

            DeepExplanationPanel(
                explanation = richExp,
                expanded = explainExpanded,
                accent = accent
            )
        }
    }

    // 2b. Pure-Input 1.5s Hip-Fire Stabilizer Cockpit Card (strictly isolated from Scope 2X/4X)
    item(key = "basic_hipfire_stabilizer_card") {
        val hs = cfg.hipfireStabilizer
        val accent = if (hs.enabled) StatusPassGreen else TelemetryCyan
        var explainExpanded by remember { mutableStateOf(false) }
        val richExp = ParameterExplainCatalog.forMaster("master_stabilizer_1500")

        GamingGlassCard(
            modifier = Modifier.testTag("hipfire_stabilizer_card"),
            accentBorder = if (hs.enabled) StatusPassGreen else null,
            contentPadding = 14.dp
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Bộ Ổn Định Input Thuần (Nhịp 1.5s)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (hs.enabled) {
                                "Giữ cò ${(hs.firingGainScale * 100).roundToInt()}% · Burst ${hs.burstTargetMs}ms · Tách 2X"
                            } else {
                                "TẮT · Đang chạy đường cong gốc (Bật để mượt qua mốc 1.5s)"
                            },
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = hs.enabled,
                    onCheckedChange = onToggleHipfireStabilizer,
                    modifier = Modifier.testTag("hipfire_stabilizer_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextOnAccentDark,
                        checkedTrackColor = StatusPassGreen
                    )
                )
            }

            // Always-visible 1-line plain-Vietnamese summary
            Text(
                text = richExp.oneLiner,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (hs.enabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickTogglePill(
                        label = "Chống nổ F1",
                        active = hs.smoothFirstShotRamp,
                        accent = StatusPassGreen,
                        onClick = { onToggleSmoothFirstShotRamp(!hs.smoothFirstShotRamp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stabilizer_smooth_f1_pill")
                    )
                    QuickTogglePill(
                        label = "Mượt 1.5s",
                        active = hs.smooth1500msTransition,
                        accent = TelemetryCyan,
                        onClick = { onToggleSmooth1500msTransition(!hs.smooth1500msTransition) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stabilizer_smooth_1500_pill")
                    )
                    QuickTogglePill(
                        label = "Giảm văng",
                        active = hs.limitReversalWhileFiring,
                        accent = StatusWarnAmber,
                        onClick = { onToggleLimitReversalWhileFiring(!hs.limitReversalWhileFiring) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stabilizer_limit_reversal_pill")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hệ số giữ cò (tách khỏi xoay cam không bắn)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(hs.firingGainScale * 100).roundToInt()}%",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = StatusPassGreen
                        )
                    }
                    Slider(
                        value = hs.firingGainScale,
                        onValueChange = onUpdateHipfireStabilizerScale,
                        valueRange = 0.35f..1.00f,
                        steps = 12,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stabilizer_firing_scale_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = StatusPassGreen,
                            activeTrackColor = StatusPassGreen
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Nhịp bắn nhấp / Burst gợi ý (reset trước mốc 1.5s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CockpitWellSurface)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(350, 450, 650, 900).forEach { target ->
                            val selected = hs.burstTargetMs == target
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) StatusPassGreen.copy(alpha = 0.20f) else Color.Transparent)
                                    .border(
                                        width = if (selected) 1.dp else 0.dp,
                                        color = if (selected) StatusPassGreen.copy(alpha = 0.65f) else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onUpdateBurstTargetMs(target) }
                                    .testTag("burst_target_${target}ms"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${target}ms",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { explainExpanded = !explainExpanded }
                        .testTag("stabilizer_explain_toggle"),
                    shape = RoundedCornerShape(10.dp),
                    color = CockpitWellSurface,
                    border = BorderStroke(1.dp, GlassBorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (explainExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = TelemetryCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (explainExpanded) "Thu gọn" else "Giải thích sâu",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TelemetryCyan
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onJumpToZoneTab)
                        .testTag("stabilizer_jump_calib_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = CockpitWellSurface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Đo KHÔNG bắn",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                    }
                }
            }

            DeepExplanationPanel(
                explanation = richExp,
                expanded = explainExpanded,
                accent = accent
            )
        }
    }

    // 3. 5 Strictly Orthogonal Smart Master Sliders (with inline deep explanations!)
    item(key = "basic_master_sliders_card") {
        val primary = MaterialTheme.colorScheme.primary
        val cr = cfg.closeRange
        val sc = cfg.scopeConfig
        GamingGlassCard(
            modifier = Modifier.testTag("master_unified_controls_card"),
            accentBorder = primary,
            contentPadding = 14.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "5 Thanh Chính Độc Lập 100%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tách riêng Bắn thường v8 & Ống ngắm 2X/4X · Bấm mở giải thích sâu ngay trên từng thanh",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSwitchToDetail)
                        .testTag("jump_to_detail_chip"),
                    shape = RoundedCornerShape(8.dp),
                    color = primary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(15.dp)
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

            // Master #1: Bật Đầu Viên 1 & Tầm Gần (Stribeck-Jerk / LuGre)
            MasterUnifiedSliderRow(
                explainKey = "master_f1",
                icon = Icons.Rounded.CenterFocusStrong,
                title = "1. Bật Đầu Viên 1 & Tầm Gần",
                summary = if (cr.enabled) {
                    "Tự tính: Bứt ${TouchCurveEngine.fmt(cr.boostMult)}x · Giật F1 ${TouchCurveEngine.fmt(cr.f1JerkBoost)}x · +${cr.snapKickPx.toInt()}px · Phá ngực ${TouchCurveEngine.fmt(cfg.breakBoost)}"
                } else {
                    "Đang tắt · Bật hoặc kéo thanh để kích hoạt phá ngực Viên 1 tầm gần (0% đụng 2X)"
                },
                percent = master.f1CloseHeadPct,
                accent = TelemetryCyan,
                testTag = "master_slider_f1_close",
                onPercentChange = onUpdateMasterF1CloseHead,
                onOpenGuideClick = { onSwitchToGuide("f1_close_head") },
                headerTrailingExtra = {
                    Switch(
                        checked = cr.enabled,
                        onCheckedChange = onToggleCloseRange,
                        modifier = Modifier.testTag("close_range_enabled_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextOnAccentDark,
                            checkedTrackColor = TelemetryCyan
                        )
                    )
                },
                inlineContent = if (cr.enabled) {
                    {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(CockpitWellSurface)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CloseRangeTier.entries.forEach { tier ->
                                val isSelected = when (tier) {
                                    CloseRangeTier.VUA_TAY -> cr.boostMult < 1.95f
                                    CloseRangeTier.MANH -> cr.boostMult in 1.95f..2.75f
                                    CloseRangeTier.CUC_DAI -> cr.boostMult > 2.75f
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (isSelected) TelemetryCyan else Color.Transparent)
                                        .clickable { onApplyCloseRangeTier(tier) }
                                        .testTag("close_range_tier_${tier.key}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tier.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) TextOnAccentDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else null
            )

            // Master #2: Độ Nhạy Tổng & Sấy Viên 2–15 (Nền v8 — 0% chạm 2X!)
            MasterUnifiedSliderRow(
                explainKey = "master_lift_sustain",
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                title = "2. Độ Nhạy Bắn Thường v8 & Sấy 2–15",
                summary = "Nền v8 ${TouchCurveEngine.fmt(cfg.gMid)}x · Sấy ${TouchCurveEngine.fmt(cfg.sustainUpGain)}x · Đệm ${TouchCurveEngine.fmt(cfg.daemon.cushionGain)}x · Macro ${cfg.steadyClimb.speedPxS}px/s",
                percent = master.liftAndSustainPct,
                accent = StatusPassGreen,
                testTag = "master_slider_lift_sustain",
                onPercentChange = onUpdateMasterLiftAndSustain,
                onOpenGuideClick = { onSwitchToGuide("lift_sustain") }
            )

            // Master #3: NEW DEDICATED ULTRA-LIGHT FULL-RANGE SCOPE 2X / 4X SLIDER!
            MasterUnifiedSliderRow(
                explainKey = "master_scope_ultra",
                icon = Icons.Rounded.ZoomIn,
                title = "3. Ống Ngắm 2X/4X Siêu Nhạy Toàn Dải",
                summary = if (sc.enabled) {
                    "Nền 2X ${TouchCurveEngine.fmt(sc.baseGain, 1)}x · Xung F1 +${sc.stictionKickPx.toInt()}px · Trần sấy ${TouchCurveEngine.fmt(sc.afterCap, 0)}x · Đuổi X ${TouchCurveEngine.fmt(sc.movingTrackX, 1)}x"
                } else {
                    "Đang tắt 2X/4X · Bật công tắc hoặc kéo thanh để kích hoạt chế độ siêu nhẹ toàn dải"
                },
                percent = master.scopeUltraLightPct,
                accent = ScopeAccentPurple,
                testTag = "master_slider_scope_ultra",
                onPercentChange = onUpdateMasterScopeUltraLight,
                onOpenGuideClick = { onSwitchToGuide("scope_stribeck") },
                headerTrailingExtra = {
                    Switch(
                        checked = sc.enabled,
                        onCheckedChange = onToggleScopeMode,
                        modifier = Modifier.testTag("basic_scope_enabled_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextOnAccentDark,
                            checkedTrackColor = ScopeAccentPurple
                        )
                    )
                },
                inlineContent = if (sc.enabled) {
                    {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(CockpitWellSurface)
                                .border(1.dp, ScopeAccentPurple.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ScopeRangePreset.entries.forEach { preset ->
                                val isSelected = sc.rangePreset == preset
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (isSelected) ScopeAccentPurple else Color.Transparent)
                                        .clickable { onSelectScopeRange(preset) }
                                        .testTag("basic_scope_range_${preset.key}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) TextOnAccentDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else null
            )

            // Master #4: Bám Địch Chạy Ngang & Kéo Chéo
            MasterUnifiedSliderRow(
                explainKey = "master_strafe",
                icon = Icons.Rounded.MyLocation,
                title = "4. Bám Địch Chạy Ngang & Móc Chữ J",
                summary = "Bám X ${TouchCurveEngine.fmt(cfg.strafeXBoost)}x · Sấy X ${TouchCurveEngine.fmt(cfg.daemon.sustainXGain)}x · Hao góc ${TouchCurveEngine.fmt(cfg.daemon.conePower)} · Móc J ${TouchCurveEngine.fmt(cfg.jdragValleyBoost)}x",
                percent = master.strafeTrackPct,
                accent = primary,
                testTag = "master_slider_strafe",
                onPercentChange = onUpdateMasterStrafe,
                onOpenGuideClick = { onSwitchToGuide("strafe_jdrag") }
            )

            // Master #5: Đặt Keo Ngược & Phản Xạ Chạm
            MasterUnifiedSliderRow(
                explainKey = "master_gloo",
                icon = Icons.Rounded.Shield,
                title = "5. Đặt Keo Ngược & Phản Xạ Chạm",
                summary = "Keo ${TouchCurveEngine.fmt(cfg.downBoostMax)}x · Thoát ${cfg.daemon.sustainEscapePx.toInt()}px · Trễ 2X ${cfg.quickScope.triggerDelayMs}ms · Lọc ${TouchCurveEngine.fmt(cfg.euroMinCutoff, 1)}Hz",
                percent = master.glooReflexPct,
                accent = StatusWarnAmber,
                testTag = "master_slider_gloo",
                onPercentChange = onUpdateMasterGlooReflex,
                onOpenGuideClick = { onSwitchToGuide("gloo_euro") }
            )
        }
    }

    // 4. Mode-specific Action Card (No-Root Sensitivity Table OR Root Zone Quick Link)
    if (!isRootMode) {
        item(key = "noroot_sensitivity_advisor_card") {
            val context = LocalContext.current
            val rec = remember(cfg) { NoRootSensitivityAdvisor.compute(cfg) }
            GamingGlassCard(
                modifier = Modifier.testTag("noroot_sensitivity_card"),
                accentBorder = TelemetryCyan,
                contentPadding = 14.dp
            ) {
                Text(
                    text = "Thông số quy đổi cho máy Không Root",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tự tính từ công thức hiện tại (2X/4X nối thẳng Thanh 3) — nhập trực tiếp vào Free Fire & DPI:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SensitivityMetricTile("Nhìn quanh", "${rec.general}", TelemetryCyan, Modifier.weight(1f))
                    SensitivityMetricTile("Red Dot", "${rec.redDot}", StatusPassGreen, Modifier.weight(1f))
                    SensitivityMetricTile("Ống 2X", "${rec.scope2x}", ScopeAccentPurple, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SensitivityMetricTile("Ống 4X", "${rec.scope4x}", ScopeAccentPurple, Modifier.weight(1f))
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
                        shape = RoundedCornerShape(10.dp),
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
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Căn nút & Tập kéo", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    } else {
        item(key = "root_zone_shortcut") {
            GamingGlassCard(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onJumpToZoneTab)
                    .testTag("dual_gate_summary_card"),
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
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
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (active) accent.copy(alpha = 0.16f) else CockpitPillSurface,
        border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.70f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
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
    explainKey: String,
    icon: ImageVector,
    title: String,
    summary: String,
    percent: Int,
    accent: Color,
    testTag: String,
    onPercentChange: (Int) -> Unit,
    onOpenGuideClick: () -> Unit,
    headerTrailingExtra: (@Composable () -> Unit)? = null,
    inlineContent: (@Composable () -> Unit)? = null
) {
    val richExplain = remember(explainKey) { ParameterExplainCatalog.forMaster(explainKey) }
    var deepExpanded by remember(explainKey) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CockpitWellSurface)
            .border(
                width = 1.dp,
                color = if (deepExpanded) accent.copy(alpha = 0.60f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.70f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 13.dp, vertical = 11.dp),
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
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.40f))
                ) {
                    Text(
                        text = "$percent%",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (headerTrailingExtra != null) {
                    headerTrailingExtra()
                }
            }
        }

        // Always-visible 1-line plain-Vietnamese explanation
        Text(
            text = richExplain.oneLiner,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (inlineContent != null) {
            inlineContent()
        }

        Slider(
            value = percent.toFloat(),
            onValueChange = { onPercentChange(it.roundToInt()) },
            valueRange = 0f..100f,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = TextPrimaryDark,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.10f)
            )
        )

        Text(
            text = summary,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = accent.copy(alpha = 0.92f)
        )

        // Accessible 48dp row: Expand inline Deep Explanation + Jump to full handbook
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (deepExpanded) accent.copy(alpha = 0.14f) else CockpitPillSurface)
                    .border(
                        1.dp,
                        if (deepExpanded) accent.copy(alpha = 0.50f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { deepExpanded = !deepExpanded }
                    .padding(horizontal = 10.dp)
                    .testTag("master_explain_toggle_$explainKey"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = if (deepExpanded) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (deepExpanded) "Ẩn giải thích sâu" else "Bấm mở giải thích sâu & công thức",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (deepExpanded) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (deepExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (deepExpanded) "Thu gọn" else "Mở giải thích sâu",
                    tint = if (deepExpanded) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenGuideClick)
                    .testTag("master_guide_jump_$explainKey"),
                shape = RoundedCornerShape(8.dp),
                color = CockpitPillSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sổ tay",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }
        }

        DeepExplanationPanel(
            explanation = richExplain,
            accent = accent,
            expanded = deepExpanded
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
        color = CockpitWellSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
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

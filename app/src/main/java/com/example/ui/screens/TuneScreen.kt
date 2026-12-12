package com.example.ui.screens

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CrosshairStyle
import com.example.model.CustomModuleId
import com.example.model.DaemonCombatPreset
import com.example.model.DeviceExecutionMode
import com.example.model.EngineMode
import com.example.model.QuickScopeInjectionMode
import com.example.model.ScopeRangePreset
import com.example.model.SteadySprayTier
import com.example.model.TuneSubTab
import com.example.model.WeaponPreset
import com.example.ui.components.ConflictGuardBanner
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.TelemetryCyan
import com.example.viewmodel.TouchSwitchUiState

/**
 * Redesigned TuneScreen following UI/UX Pro Max principles:
 * - Compact, crisp top bar with 1-tap Root / Không Root mode switcher.
 * - Clean 3-tab progressive disclosure: Cơ bản (Unified Master Controls) | Chi tiết (6 Accordions) | Giải thích (Plain Examples).
 * - Zero cluttered card walls, zero emoji navigation, >=48dp touch targets.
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
    onUpdateMasterLift: (Int) -> Unit,
    onUpdateMasterSteady: (Int) -> Unit,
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
    var expandedDetailGroupId by rememberSaveable { mutableStateOf<String?>("anti_decay_sustain") }
    var expandedGuideId by rememberSaveable { mutableStateOf<String?>("anti_decay_sustain") }

    val openGuideFor: (String?) -> Unit = { guideId ->
        if (guideId != null) expandedGuideId = guideId
        selectedSubTab = TuneSubTab.GUIDE
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Sleek Compact Pro-Max Top Header
        item(key = "compact_pro_header") {
            CompactProHeader(
                enabled = uiState.config.enabled,
                executionMode = uiState.uiSettings.executionMode,
                onSelectExecutionMode = onSelectExecutionMode,
                onToggleEnabled = onToggleEnabled,
                onOpenSettings = onOpenSettings
            )
        }

        // 2. Clean 3-Segment Sub-Tab Pill (Cơ bản | Chi tiết | Giải thích)
        item(key = "tune_sub_tab_bar") {
            TuneSubTabBar(
                selected = selectedSubTab,
                onSelect = { selectedSubTab = it }
            )
        }

        // 3. Conflict Guard (only shown if there is an actual warning)
        if (uiState.conflicts.isNotEmpty() && selectedSubTab != TuneSubTab.GUIDE) {
            item(key = "conflict_guard") {
                ConflictGuardBanner(conflicts = uiState.conflicts)
            }
        }

        // 4. Active Sub-Tab Content
        when (selectedSubTab) {
            TuneSubTab.BASIC -> tuneBasicSection(
                uiState = uiState,
                onSelectDaemonPreset = onSelectDaemonPreset,
                onApplySteadySprayTier = onApplySteadySprayTier,
                onUpdateMasterLift = onUpdateMasterLift,
                onUpdateMasterSteady = onUpdateMasterSteady,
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

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CompactProHeader(
    enabled: Boolean,
    executionMode: DeviceExecutionMode,
    onSelectExecutionMode: (DeviceExecutionMode) -> Unit,
    onToggleEnabled: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Row 1: Brand + Live status dot + Power & Settings icons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "TouchSwitch",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                val statusColor = if (enabled) StatusPassGreen else MaterialTheme.colorScheme.error
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleEnabled)
                        .testTag("engine_power_toggle"),
                    shape = RoundedCornerShape(999.dp),
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Text(
                            text = if (enabled) "BẬT" else "TẠM DỪNG",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onToggleEnabled,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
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
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .testTag("open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Cài đặt giao diện",
                        tint = primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Row 2: Crisp Root / Không Root Mode Switcher Pill
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("execution_mode_switcher"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DeviceExecutionMode.entries.forEach { mode ->
                    val selected = executionMode == mode
                    val accent = if (mode == DeviceExecutionMode.ROOT) StatusPassGreen else TelemetryCyan
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) accent.copy(alpha = 0.18f) else Color.Transparent)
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
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tune_subtab_bar"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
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
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) primary else Color.Transparent)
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
                            tint = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

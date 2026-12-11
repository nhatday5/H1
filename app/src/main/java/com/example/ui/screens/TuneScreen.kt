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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.TouchCurveEngine
import com.example.model.CustomModuleId
import com.example.model.EngineMode
import com.example.model.MainTab
import com.example.model.SliderCatalog
import com.example.ui.components.ConflictGuardBanner
import com.example.ui.components.ModeSegmentBar
import com.example.ui.components.TacticalHeroHeader
import com.example.ui.components.TuningSliderCard
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.viewmodel.TouchSwitchUiState

@Composable
fun TuneScreen(
    uiState: TouchSwitchUiState,
    onToggleEnabled: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMode: (EngineMode) -> Unit,
    onToggleStrafe: (Boolean) -> Unit,
    onSliderChange: (String, Float) -> Unit,
    onStepSlider: (String, Int) -> Unit,
    onOpenMaxCap: (String) -> Unit,
    onOpenModulePicker: () -> Unit,
    onRemoveModule: (CustomModuleId) -> Unit,
    onResetBaseline: () -> Unit,
    onJumpToZoneTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = uiState.config
    val primary = MaterialTheme.colorScheme.primary
    val compact = uiState.uiSettings.compactSliders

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

        // Dual Condition Safe Gate summary banner
        item(key = "dual_gate_summary") {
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
                                text = if (cfg.fireZone.enabled) {
                                    "1. Vùng bắn (${(cfg.fireZone.centerX * 100).toInt()}%, ${(cfg.fireZone.centerY * 100).toInt()}%)"
                                } else {
                                    "1. Vùng bắn: Tắt"
                                },
                                active = cfg.fireZone.enabled
                            )
                            GateMiniBadge(
                                text = if (cfg.gestureGate.glooReversalEnabled) {
                                    "Keo liên hoàn ${cfg.gestureGate.glooReversalPx.toInt()}px·${TouchCurveEngine.fmt(cfg.gestureGate.glooReversalMult)}x"
                                } else if (cfg.gestureGate.enabled) {
                                    "2. Cử chỉ ≥${cfg.gestureGate.minVelocityPxS.toInt()}px/s"
                                } else {
                                    "2. Cử chỉ: Tắt"
                                },
                                active = cfg.gestureGate.enabled || cfg.gestureGate.glooReversalEnabled
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Mở căn chỉnh vùng bắn",
                        tint = primary,
                        modifier = Modifier.size(20.dp)
                    )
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
                                    imageVector = Icons.Default.TrendingUp,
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

        // Custom build module bar when in Tự Build mode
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
                            text = "Gồm RawAccel Synchronous tanh & cơ chế ghìm đầu",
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
                                text = "Chưa lắp module phụ nào — đang chạy y hệt Bản Chính. Bấm \"+ Thêm\" để ghép các cơ chế từ bộ Tự Build.",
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
private fun GateMiniBadge(text: String, active: Boolean) {
    val color = if (active) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant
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
                CustomModuleId.V8_SYNC_TANH -> {
                    Text(
                        text = "Công thức: g_mid × motivity^tanh(γ · ln(v / sync_speed))",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    TuningSliderCard(
                        spec = SliderCatalog.syncSpeedSpec,
                        value = cfg.syncSpeed,
                        maxCap = uiState.maxCaps[SliderCatalog.syncSpeedSpec.key] ?: SliderCatalog.syncSpeedSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.syncSpeedSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.syncSpeedSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.syncSpeedSpec.key) }
                    )
                    TuningSliderCard(
                        spec = SliderCatalog.syncMotivitySpec,
                        value = cfg.syncMotivity,
                        maxCap = uiState.maxCaps[SliderCatalog.syncMotivitySpec.key] ?: SliderCatalog.syncMotivitySpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.syncMotivitySpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.syncMotivitySpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.syncMotivitySpec.key) }
                    )
                    TuningSliderCard(
                        spec = SliderCatalog.syncSmoothSpec,
                        value = cfg.syncSmooth,
                        maxCap = uiState.maxCaps[SliderCatalog.syncSmoothSpec.key] ?: SliderCatalog.syncSmoothSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.syncSmoothSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.syncSmoothSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.syncSmoothSpec.key) }
                    )
                }
                CustomModuleId.V8_DECEL_BRAKE -> {
                    TuningSliderCard(
                        spec = SliderCatalog.decelBrakeSpec,
                        value = cfg.decelBrakeStrength,
                        maxCap = uiState.maxCaps[SliderCatalog.decelBrakeSpec.key] ?: SliderCatalog.decelBrakeSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.decelBrakeSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.decelBrakeSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.decelBrakeSpec.key) }
                    )
                }
                CustomModuleId.V8_HEAD_VISCOUS -> {
                    TuningSliderCard(
                        spec = SliderCatalog.headViscousSpec,
                        value = cfg.viscousHeadDamp,
                        maxCap = uiState.maxCaps[SliderCatalog.headViscousSpec.key] ?: SliderCatalog.headViscousSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.headViscousSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.headViscousSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.headViscousSpec.key) }
                    )
                }
                CustomModuleId.V8_EURO_FILTER -> {
                    TuningSliderCard(
                        spec = SliderCatalog.euroMinCutoffSpec,
                        value = cfg.euroMinCutoff,
                        maxCap = uiState.maxCaps[SliderCatalog.euroMinCutoffSpec.key] ?: SliderCatalog.euroMinCutoffSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.euroMinCutoffSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.euroMinCutoffSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.euroMinCutoffSpec.key) }
                    )
                    TuningSliderCard(
                        spec = SliderCatalog.euroBetaSpec,
                        value = cfg.euroBeta,
                        maxCap = uiState.maxCaps[SliderCatalog.euroBetaSpec.key] ?: SliderCatalog.euroBetaSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.euroBetaSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.euroBetaSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.euroBetaSpec.key) }
                    )
                }
                CustomModuleId.V8_DRIVE_CAP -> {
                    TuningSliderCard(
                        spec = SliderCatalog.driveCapSpec,
                        value = cfg.driveCapMax,
                        maxCap = uiState.maxCaps[SliderCatalog.driveCapSpec.key] ?: SliderCatalog.driveCapSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.driveCapSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.driveCapSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.driveCapSpec.key) }
                    )
                }
                CustomModuleId.V8_LEAD_BOOST -> {
                    TuningSliderCard(
                        spec = SliderCatalog.leadGainSpec,
                        value = cfg.leadGain,
                        maxCap = uiState.maxCaps[SliderCatalog.leadGainSpec.key] ?: SliderCatalog.leadGainSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.leadGainSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.leadGainSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.leadGainSpec.key) }
                    )
                }
                CustomModuleId.V8_P3_TUNE -> {
                    TuningSliderCard(
                        spec = SliderCatalog.headPxCloseSpec,
                        value = cfg.headPxClose,
                        maxCap = uiState.maxCaps[SliderCatalog.headPxCloseSpec.key] ?: SliderCatalog.headPxCloseSpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.headPxCloseSpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.headPxCloseSpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.headPxCloseSpec.key) }
                    )
                    TuningSliderCard(
                        spec = SliderCatalog.sustainDelaySpec,
                        value = cfg.sustainDelayS,
                        maxCap = uiState.maxCaps[SliderCatalog.sustainDelaySpec.key] ?: SliderCatalog.sustainDelaySpec.defaultMax,
                        compact = compact,
                        onValueChange = { onSliderChange(SliderCatalog.sustainDelaySpec.key, it) },
                        onStepDelta = { onStepSlider(SliderCatalog.sustainDelaySpec.key, it) },
                        onOpenMaxCap = { onOpenMaxCap(SliderCatalog.sustainDelaySpec.key) }
                    )
                }
                else -> {
                    Text(
                        text = "Khóa xuất: ${module.key}=1",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

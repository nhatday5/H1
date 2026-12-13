package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Speed
import com.example.model.ArmlessSkeletonFrame
import com.example.model.CrosshairZoomMode
import com.example.model.FoveaRoiCalculator
import com.example.model.HeadSwipeFormulaEngine
import com.example.model.HeadSwipeFormulaResult
import com.example.model.InstalledAppEntry
import com.example.model.NormalizedRoiRect
import com.example.model.PoseOverlayConfig
import com.example.model.PosePerfProfile
import com.example.model.PosePoint
import com.example.model.SelfExclusionRect
import com.example.viewmodel.TouchSwitchUiState
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val HeadGold = Color(0xFFF59E0B)
private val TorsoCyan = Color(0xFF38BDF8)
private val LegEmerald = Color(0xFF10B981)
private val ExcludeRose = Color(0xFFFB7185)

@Composable
fun PoseOverlayScreen(
    uiState: TouchSwitchUiState,
    onTogglePoseScan: () -> Unit,
    onSelectTargetApp: (String?, String) -> Unit,
    onRefreshInstalledApps: () -> Unit,
    onUpdatePoseConfig: ((PoseOverlayConfig) -> PoseOverlayConfig) -> Unit,
    onApplySelfPreset: (String, SelfExclusionRect) -> Unit,
    onApplyMeasuredFormula: (HeadSwipeFormulaResult) -> Unit
) {
    val poseRt = uiState.poseRuntime
    val poseCfg = poseRt.config
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val surfaceVar = MaterialTheme.colorScheme.surfaceVariant

    var showAppPickerDialog by remember { mutableStateOf(false) }
    var previewScale by remember { mutableFloatStateOf(0.32f) }
    var previewTiltDeg by remember { mutableFloatStateOf(0f) }
    var previewCrouching by remember { mutableStateOf(false) }

    // Use LIVE skeleton & formula when scanner is detecting, otherwise interactive calibrated preview
    val activeFrame: ArmlessSkeletonFrame = poseRt.latestFrame
        ?: remember(previewScale, previewTiltDeg, previewCrouching) {
            HeadSwipeFormulaEngine.buildPreviewSkeleton(
                bodyScaleRatio = previewScale,
                tiltDeg = previewTiltDeg,
                crouching = previewCrouching
            )
        }
    val activeFormula: HeadSwipeFormulaResult = poseRt.latestFormula
        ?: remember(activeFrame, uiState.config, poseCfg.comfortDragPx) {
            HeadSwipeFormulaEngine.computeHeadSwipeFormula(
                frame = activeFrame,
                config = uiState.config,
                comfortDragPx = poseCfg.comfortDragPx
            )
        }
    val isLiveTelemetry = poseRt.latestFrame != null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pose_overlay_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Live Screen Scanner Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (poseRt.isRunning) TorsoCyan.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    (if (poseRt.isRunning) TorsoCyan else primary).copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TorsoCyan.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccessibilityNew,
                                    contentDescription = "Quét khung xương",
                                    tint = TorsoCyan
                                )
                            }
                            Column {
                                Text(
                                    text = "Quét Xương Màn Hình Live",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Zoom ${poseCfg.zoomMode.label} · ${poseCfg.perfProfile.label} · 0% can thiệp game",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val isSleeping = poseRt.isRunning && poseRt.isSleepThrottled
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = when {
                                isSleeping -> TorsoCyan.copy(alpha = 0.20f)
                                poseRt.isRunning -> LegEmerald.copy(alpha = 0.20f)
                                else -> surfaceVar
                            }
                        ) {
                            Text(
                                text = when {
                                    isSleeping -> "NGỦ 4 FPS"
                                    poseRt.isRunning -> String.format(Locale.US, "LIVE %.0f FPS", poseRt.fps)
                                    else -> "CHỜ BẬT"
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isSleeping -> TorsoCyan
                                    poseRt.isRunning -> LegEmerald
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    Text(
                        text = poseRt.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (poseRt.isRunning) TorsoCyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onTogglePoseScan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pose_toggle_scan_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (poseRt.isRunning) Color(0xFFE11D48) else primary,
                            contentColor = if (poseRt.isRunning) Color.White else MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = if (poseRt.isRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (poseRt.isRunning) {
                                "Dừng Quét Khung Xương"
                            } else {
                                "Bật Quét Khung Xương Đè Màn Hình"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 1b. Head-Only & Skeleton Opacity / Stealth Mode Card (Reads & Computes Sensitivity at 100% even at 0% Visual!)
        item {
            val isStealthAllOff = poseCfg.headVisualAlpha <= 0.02f && (poseCfg.headOnlyVisualMode || poseCfg.skeletonVisualAlpha <= 0.02f)
            val isHeadOnlyCrisp = poseCfg.headOnlyVisualMode && poseCfg.headVisualAlpha > 0.45f
            val isHeadOnlyDim = poseCfg.headOnlyVisualMode && poseCfg.headVisualAlpha in 0.03f..0.45f
            val isSkeletonShown = !poseCfg.headOnlyVisualMode && poseCfg.skeletonVisualAlpha > 0.02f

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = surface,
                border = BorderStroke(1.dp, HeadGold.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = HeadGold)
                        Column {
                            Text(
                                text = "Hiển Thị Đầu Địch · Nhạt / Tắt Xương (Giữ 100% Độ Nhạy)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Chỉ hiện mỗi đầu địch hoặc tắt hẳn hình xương, máy vẫn đọc khung xương & tính độ nhạy bình thường",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 4 Quick Presets
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = isHeadOnlyCrisp,
                            onClick = {
                                onUpdatePoseConfig {
                                    it.copy(headOnlyVisualMode = true, skeletonVisualAlpha = 0.0f, headVisualAlpha = 0.85f)
                                }
                            },
                            modifier = Modifier.testTag("pose_visual_head_only"),
                            label = { Text("Chỉ Đầu Địch", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = if (isHeadOnlyCrisp) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HeadGold.copy(alpha = 0.22f),
                                selectedLabelColor = HeadGold
                            )
                        )
                        FilterChip(
                            selected = isHeadOnlyDim,
                            onClick = {
                                onUpdatePoseConfig {
                                    it.copy(headOnlyVisualMode = true, skeletonVisualAlpha = 0.0f, headVisualAlpha = 0.28f)
                                }
                            },
                            modifier = Modifier.testTag("pose_visual_head_dim"),
                            label = { Text("Đầu Nhạt 28%", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = if (isHeadOnlyDim) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TorsoCyan.copy(alpha = 0.22f),
                                selectedLabelColor = TorsoCyan
                            )
                        )
                        FilterChip(
                            selected = isStealthAllOff,
                            onClick = {
                                onUpdatePoseConfig {
                                    it.copy(headOnlyVisualMode = true, skeletonVisualAlpha = 0.0f, headVisualAlpha = 0.0f)
                                }
                            },
                            modifier = Modifier.testTag("pose_visual_stealth_off"),
                            label = { Text("Tắt Hết Hình (Đọc 100%)", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = if (isStealthAllOff) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LegEmerald.copy(alpha = 0.22f),
                                selectedLabelColor = LegEmerald
                            )
                        )
                        FilterChip(
                            selected = isSkeletonShown,
                            onClick = {
                                onUpdatePoseConfig {
                                    it.copy(headOnlyVisualMode = false, skeletonVisualAlpha = 0.35f, headVisualAlpha = 0.85f)
                                }
                            },
                            modifier = Modifier.testTag("pose_visual_skeleton_dim"),
                            label = { Text("Xương Mờ 35%", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = if (isSkeletonShown) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }

                    // Head Opacity Slider
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Độ rõ khung Đầu địch (0% = Ẩn hoàn toàn)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (poseCfg.headVisualAlpha <= 0.02f) "TẮT HÌNH · VẪN ĐỌC" else "${(poseCfg.headVisualAlpha * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = HeadGold
                            )
                        }
                        Slider(
                            value = poseCfg.headVisualAlpha,
                            onValueChange = { v ->
                                onUpdatePoseConfig { it.copy(headVisualAlpha = v) }
                            },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(thumbColor = HeadGold, activeTrackColor = HeadGold)
                        )
                    }

                    // Body Skeleton Opacity Slider (0% = Head-Only / No Body Skeleton!)
                    val effectiveSkAlpha = if (poseCfg.headOnlyVisualMode) 0f else poseCfg.skeletonVisualAlpha
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Độ rõ xương thân & chân (0% = Chỉ hiện Đầu)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (effectiveSkAlpha <= 0.02f) "ĐÃ TẮT XƯƠNG" else "${(effectiveSkAlpha * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TorsoCyan
                            )
                        }
                        Slider(
                            value = effectiveSkAlpha,
                            onValueChange = { v ->
                                onUpdatePoseConfig {
                                    it.copy(
                                        headOnlyVisualMode = v <= 0.02f,
                                        skeletonVisualAlpha = if (v <= 0.02f) 0f else v
                                    )
                                }
                            },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(thumbColor = TorsoCyan, activeTrackColor = TorsoCyan)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tự duy trì & đồng bộ độ nhạy sống khi đọc",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Tự cập nhật công thức đầu theo thời gian thực kể cả khi bạn tắt/làm mờ hết khung xương",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = poseCfg.autoSyncFormulaLive,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(autoSyncFormulaLive = checked) }
                            },
                            modifier = Modifier.testTag("pose_auto_sync_live_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LegEmerald)
                        )
                    }
                }
            }
        }

        // 2. Target App Picker Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Apps, contentDescription = null, tint = primary)
                            Text(
                                text = "Ứng dụng phủ khung xương",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = {
                                onRefreshInstalledApps()
                                showAppPickerDialog = true
                            },
                            modifier = Modifier.testTag("pose_open_app_picker_button")
                        ) {
                            Text("Chọn app khác")
                        }
                    }

                    // Quick Chips: Toàn màn hình + top 4 detected apps (Free Fire prioritized)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val allSelected = poseCfg.targetPackageName == null
                        FilterChip(
                            selected = allSelected,
                            onClick = { onSelectTargetApp(null, "Toàn màn hình (Mọi ứng dụng)") },
                            modifier = Modifier.testTag("pose_app_chip_all"),
                            label = { Text("Toàn màn hình") },
                            leadingIcon = if (allSelected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.22f),
                                selectedLabelColor = primary
                            )
                        )
                        uiState.installedApps.take(5).forEach { app ->
                            val selected = poseCfg.targetPackageName == app.packageName
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTargetApp(app.packageName, app.label) },
                                label = {
                                    Text(
                                        text = app.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = if (selected) {
                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TorsoCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = TorsoCyan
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
                                text = "Tự mở ứng dụng đã chọn khi bấm Bật",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Đang chọn: ${poseCfg.targetAppLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(
                            checked = poseCfg.autoLaunchTargetApp,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(autoLaunchTargetApp = checked) }
                            },
                            modifier = Modifier.testTag("pose_auto_launch_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = primary)
                        )
                    }
                }
            }
        }

        // 2b. Foveated Crosshair-Zoom 256x256 & Low-End Zero-GC Performance Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = surface,
                border = BorderStroke(1.dp, TorsoCyan.copy(alpha = 0.50f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CenterFocusStrong, contentDescription = null, tint = TorsoCyan)
                        Column {
                            Text(
                                text = "Zoom Quanh Tâm 256×256 & Siêu Nhẹ Máy Yếu",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Phóng đại địch nhỏ tầm xa mà giữ nguyên tải nhẹ · Không tụt FPS game",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Crosshair Zoom Mode selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Độ phóng đại vùng quanh tâm (bắt rõ địch xa)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TorsoCyan
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CrosshairZoomMode.entries.forEach { mode ->
                                val selected = poseCfg.zoomMode == mode
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdatePoseConfig { it.copy(zoomMode = mode) } },
                                    modifier = Modifier.testTag("pose_zoom_chip_${mode.name.lowercase(Locale.US)}"),
                                    label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TorsoCyan.copy(alpha = 0.22f),
                                        selectedLabelColor = TorsoCyan
                                    )
                                )
                            }
                        }
                    }

                    // Hardware Performance Profile selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Speed,
                                contentDescription = null,
                                tint = LegEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Chế độ phần cứng (ưu tiên nhẹ, Zero-GC không giật)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = LegEmerald
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PosePerfProfile.entries.forEach { profile ->
                                val selected = poseCfg.perfProfile == profile
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdatePoseConfig { it.copy(perfProfile = profile) } },
                                    modifier = Modifier.testTag("pose_perf_chip_${profile.name.lowercase(Locale.US)}"),
                                    label = { Text(profile.label, style = MaterialTheme.typography.labelSmall) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LegEmerald.copy(alpha = 0.22f),
                                        selectedLabelColor = LegEmerald
                                    )
                                )
                            }
                        }
                    }

                    // Low-end & Reticle toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hiện khung 4 góc Zoom quanh tâm",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Khung mảnh cyan cho biết vùng 256×256 đang phóng đại",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = poseCfg.showZoomReticle,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(showZoomReticle = checked) }
                            },
                            modifier = Modifier.testTag("pose_zoom_reticle_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = TorsoCyan)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ngủ đông 4 FPS khi màn hình tĩnh",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Tự hạ tải khi ở sảnh/menu, bật tốc độ ngay khi có giao tranh",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = poseCfg.motionSleepEnabled,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(motionSleepEnabled = checked) }
                            },
                            modifier = Modifier.testTag("pose_motion_sleep_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LegEmerald)
                        )
                    }
                }
            }
        }

        // 3. Main Character (Self-Player) Exclusion Card — Calibrated from user's Free Fire screenshots!
        item {
            val ex = poseCfg.selfExclusion.normalized()
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = surface,
                border = BorderStroke(
                    1.dp,
                    if (poseCfg.excludeSelfPlayer) ExcludeRose.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PersonOff, contentDescription = null, tint = ExcludeRose)
                            Column {
                                Text(
                                    text = "Loại trừ Nhân vật chính (Bỏ đo mình)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Che nhân vật góc nhìn thứ 3 trước khi quét để chỉ đo mục tiêu",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = poseCfg.excludeSelfPlayer,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(excludeSelfPlayer = checked) }
                            },
                            modifier = Modifier.testTag("pose_exclude_self_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ExcludeRose
                            )
                        )
                    }

                    if (poseCfg.excludeSelfPlayer) {
                        // Quick Free Fire exclusion zone presets matching the user's screenshots
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onApplySelfPreset(
                                        "Chuẩn FF (32%–47%)",
                                        SelfExclusionRect(left = 0.32f, top = 0.39f, right = 0.472f, bottom = 1.00f)
                                    )
                                },
                                modifier = Modifier.testTag("pose_self_preset_standard"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Chuẩn FF (32–47%)", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    onApplySelfPreset(
                                        "Camera gần (28%–48%)",
                                        SelfExclusionRect(left = 0.28f, top = 0.36f, right = 0.480f, bottom = 1.00f)
                                    )
                                },
                                modifier = Modifier.testTag("pose_self_preset_close"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Camera gần (28–48%)", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    onApplySelfPreset(
                                        "Gọn hẹp (37%–47%)",
                                        SelfExclusionRect(left = 0.37f, top = 0.41f, right = 0.470f, bottom = 1.00f)
                                    )
                                },
                                modifier = Modifier.testTag("pose_self_preset_tight"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Gọn hẹp (37–47%)", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        // Fine-tune Exclusion Left / Right / Top edges
                        ExclusionEdgeSlider(
                            label = "Mép trái vùng bỏ NV chính",
                            valuePct = (ex.left * 100f).roundToInt(),
                            value = ex.left,
                            valueRange = 0.15f..0.42f,
                            onChange = { newL ->
                                onUpdatePoseConfig { cfg ->
                                    cfg.copy(selfExclusion = cfg.selfExclusion.copy(left = newL).normalized())
                                }
                            }
                        )
                        ExclusionEdgeSlider(
                            label = "Mép phải vùng bỏ (tránh đè tâm 50%)",
                            valuePct = (ex.right * 100f).roundToInt(),
                            value = ex.right,
                            valueRange = 0.40f..0.54f,
                            onChange = { newR ->
                                onUpdatePoseConfig { cfg ->
                                    cfg.copy(selfExclusion = cfg.selfExclusion.copy(right = newR).normalized())
                                }
                            }
                        )
                        ExclusionEdgeSlider(
                            label = "Đỉnh trên đầu NV chính",
                            valuePct = (ex.top * 100f).roundToInt(),
                            value = ex.top,
                            valueRange = 0.28f..0.58f,
                            onChange = { newT ->
                                onUpdatePoseConfig { cfg ->
                                    cfg.copy(selfExclusion = cfg.selfExclusion.copy(top = newT).normalized())
                                }
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Hiện khung đỏ nét đứt vùng loại trừ trên màn hình",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = poseCfg.showSelfExclusionBox,
                                onCheckedChange = { checked ->
                                    onUpdatePoseConfig { it.copy(showSelfExclusionBox = checked) }
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ExcludeRose)
                            )
                        }
                    }
                }
            }
        }

        // 3b. No-Root 2D Head-Lock Corridor & Fire-Button Vector Guide Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = surface,
                border = BorderStroke(1.dp, LegEmerald.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, tint = LegEmerald)
                        Column {
                            Text(
                                text = "Khóa Vùng Đầu 2D & Dẫn Hướng Nút Bắn (Không Root)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tự xoay theo đầu chéo khi địch chạy/ngồi · Giữ đúng vùng đầu không ghim thân, không bung đầu",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = LegEmerald.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, LegEmerald.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = "Cơ chế Không Root an toàn nhất trên Android: vẽ trực tiếp Vạch Dẫn Hướng 2D ngay tại nút Bắn (xoay đúng góc chéo đầu địch khi chạy/ngồi). Kéo qua đoạn Xanh Dương (thoát ghim thân) và dừng trong dải Xanh Lá (khung đầu) trước vạch Đỏ (trần chống bung).",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.5.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vạch dẫn hướng 2D ngay tại Nút Bắn",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Tự co giãn theo tầm Gần/Trung/Xa và nghiêng theo đầu chéo",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = poseCfg.showFireSwipeGuide,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(showFireSwipeGuide = checked) }
                            },
                            modifier = Modifier.testTag("pose_fire_guide_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LegEmerald)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Khung ngoặc khóa đầu 2D + đón chạy chéo",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Hiển thị khung [ ] bám vùng đầu có dự đoán tốc độ di chuyển",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = poseCfg.showHeadLockCorridor,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(showHeadLockCorridor = checked) }
                            },
                            modifier = Modifier.testTag("pose_head_corridor_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LegEmerald)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Độ đón đầu khi địch chạy ngang / ngồi đột ngột",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${poseCfg.leadPredictionMs} ms",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = LegEmerald
                            )
                        }
                        Slider(
                            value = poseCfg.leadPredictionMs.toFloat(),
                            onValueChange = { v ->
                                onUpdatePoseConfig { it.copy(leadPredictionMs = v.roundToInt()) }
                            },
                            valueRange = 0f..90f,
                            colors = SliderDefaults.colors(
                                thumbColor = LegEmerald,
                                activeTrackColor = LegEmerald
                            )
                        )
                    }
                }
            }
        }

        // 4. Interactive Arm-Free Skeleton + Self-Exclusion + 2D Fire-Button Vector Preview Canvas
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Straighten, contentDescription = null, tint = HeadGold)
                            Text(
                                text = if (isLiveTelemetry) "Khung xương & Vùng Đầu LIVE" else "Mô phỏng Khung Đầu 2D & Nút Bắn",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HeadGold.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${activeFormula.targetRangeLabel} · ${activeFormula.postureLabel}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = HeadGold
                            )
                        }
                    }

                    ArmlessSkeletonPreviewCanvas(
                        frame = activeFrame,
                        formula = activeFormula,
                        poseConfig = poseCfg,
                        activeRoiRect = poseRt.activeRoiRect,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, TorsoCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    )

                    if (!isLiveTelemetry) {
                        // Omni-angle combat posture quick simulation chips (standing, crouch, diagonal, steep flanks!)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = !previewCrouching && previewTiltDeg == 0f,
                                onClick = { previewCrouching = false; previewTiltDeg = 0f },
                                modifier = Modifier.testTag("pose_sim_standing"),
                                label = { Text("Đứng 0°", style = MaterialTheme.typography.labelSmall) }
                            )
                            FilterChip(
                                selected = previewCrouching,
                                onClick = { previewCrouching = true; previewTiltDeg = 16f },
                                modifier = Modifier.testTag("pose_sim_crouching"),
                                label = { Text("Ngồi +16°", style = MaterialTheme.typography.labelSmall) }
                            )
                            FilterChip(
                                selected = !previewCrouching && previewTiltDeg in -32f..-10f,
                                onClick = { previewCrouching = false; previewTiltDeg = -24f },
                                modifier = Modifier.testTag("pose_sim_strafe_left"),
                                label = { Text("Chéo Trái -24°", style = MaterialTheme.typography.labelSmall) }
                            )
                            FilterChip(
                                selected = !previewCrouching && previewTiltDeg in 10f..32f,
                                onClick = { previewCrouching = false; previewTiltDeg = 24f },
                                modifier = Modifier.testTag("pose_sim_strafe_right"),
                                label = { Text("Chéo Phải +24°", style = MaterialTheme.typography.labelSmall) }
                            )
                            FilterChip(
                                selected = !previewCrouching && previewTiltDeg <= -40f,
                                onClick = { previewCrouching = false; previewTiltDeg = -52f },
                                modifier = Modifier.testTag("pose_sim_steep_left"),
                                label = { Text("Đảo Gắt -52°", style = MaterialTheme.typography.labelSmall) }
                            )
                            FilterChip(
                                selected = !previewCrouching && previewTiltDeg >= 40f,
                                onClick = { previewCrouching = false; previewTiltDeg = 52f },
                                modifier = Modifier.testTag("pose_sim_steep_right"),
                                label = { Text("Đảo Gắt +52°", style = MaterialTheme.typography.labelSmall) }
                            )
                        }

                        // Continuous Omni-Angle Tilt Slider (-62° .. +62°)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Thử mọi góc di chuyển địch (Đa góc -62° → +62°)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = String.format(Locale.US, "%+.0f° (%s)", previewTiltDeg, activeFormula.postureLabel),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TorsoCyan
                                )
                            }
                            Slider(
                                value = previewTiltDeg,
                                onValueChange = { previewTiltDeg = it.roundToInt().toFloat() },
                                valueRange = -62f..62f,
                                colors = SliderDefaults.colors(
                                    thumbColor = TorsoCyan,
                                    activeTrackColor = TorsoCyan
                                )
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Thử khoảng cách mục tiêu (Gần / Trung / Xa)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${(previewScale * 100).roundToInt()}% (${activeFormula.targetRangeLabel})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HeadGold
                                )
                            }
                            Slider(
                                value = previewScale,
                                onValueChange = { previewScale = it },
                                valueRange = 0.15f..0.56f,
                                colors = SliderDefaults.colors(
                                    thumbColor = HeadGold,
                                    activeTrackColor = HeadGold
                                )
                            )
                        }
                    }

                    // Legend strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LegendDot(HeadGold, "Đầu: ${activeFormula.headLengthPx.roundToInt()}px")
                        LegendDot(LegEmerald, "Cửa đầu: ${activeFormula.minThumbSwipePx.roundToInt()}–${activeFormula.maxThumbSwipePx.roundToInt()}px")
                        LegendDot(ExcludeRose, String.format(Locale.US, "Chéo %+.0f°", activeFormula.headTiltAngleDeg))
                    }
                }
            }
        }

        // 5. Dual-Phase (1-Tap + SMG Spray) Optimal Formula & 1-Tap Auto-Calibration Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = surface,
                border = BorderStroke(1.dp, HeadGold.copy(alpha = 0.50f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = null, tint = HeadGold)
                        Column {
                            Text(
                                text = "Công Thức Kép: Kéo 1 Viên (1-Tap) & Sấy Tiểu Liên",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Lọc thích ứng One-Euro 1€ · Bù góc chéo D = 1/cos(θ) · Không ghim thân & bung đầu",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 3-Zone Head-Lock Corridor Tiles (Anti-Body-Stick -> Center Head -> Anti-Overshoot)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile(
                            title = "Thoát thân ≥",
                            value = "${activeFormula.minThumbSwipePx.roundToInt()}px",
                            accent = TorsoCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            title = "Giữa đầu ★",
                            value = "${activeFormula.requiredThumbSwipePx.roundToInt()}px",
                            accent = LegEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            title = "Trần bung ≤",
                            value = "${activeFormula.maxThumbSwipePx.roundToInt()}px",
                            accent = ExcludeRose,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Dual-Phase Side-by-Side Breakdown: Phase 1 (1-Tap) vs Phase 2 (SMG Bullet #2+ Spray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Phase 1: 1-Tap Ballistic Snap
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = LegEmerald.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, LegEmerald.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "PHA 1 · KÉO 1 VIÊN",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LegEmerald
                                )
                                Text(
                                    text = "Giật ${activeFormula.oneTapSpeedPxS.roundToInt()} px/s",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Phá ghim ${String.format(Locale.US, "%.2f", activeFormula.recommendedBreakBoost)}x · Phanh ${String.format(Locale.US, "%.2f", activeFormula.recommendedBrakeRatio)}x",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Phase 2: Continuous SMG Spray Bullet #2+
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = HeadGold.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, HeadGold.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "PHA 2 · SẤY VIÊN 2+",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = HeadGold
                                )
                                Text(
                                    text = "Giữ +${activeFormula.sprayHoldSpeedPxS.roundToInt()} px/s",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Sustain ${String.format(Locale.US, "%.2f", activeFormula.recommendedSustainGain)}x · Ổn định ${activeFormula.sprayStabilityScore}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Formula math box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0B1220),
                        border = BorderStroke(1.dp, TorsoCyan.copy(alpha = 0.30f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = activeFormula.formulaExpression,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = HeadGold
                            )
                            Text(
                                text = "1) Tư thế: ${activeFormula.postureLabel} · Góc nghiêng ${String.format(Locale.US, "%+.0f°", activeFormula.headTiltAngleDeg)} (Lệch X ${String.format(Locale.US, "%+.0f", activeFormula.chestToHeadDxPx)}px)\n" +
                                    "2) Khung đầu an toàn: ${activeFormula.headWindowBandPx.roundToInt()} px · Cắt Zoom ${poseCfg.zoomMode.label} (256×256 Zero-GC)\n" +
                                    "3) Nghiên cứu tối ưu máy yếu: Cắt trực tiếp vùng quanh tâm 256×256 giúp bắt địch xa nét hơn 2.2–3× và giảm ~65% băng thông ảnh, kết hợp bộ lọc One-Euro (1€) chống rung tâm xa nhưng không trễ khi địch chạy chéo.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 17.sp),
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }

                    // Recommended TouchSwitch Parameters Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile(
                            title = "g_mid chuẩn",
                            value = "${String.format(Locale.US, "%.2f", activeFormula.recommendedGMid)}x",
                            accent = TorsoCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            title = "Phá ghim",
                            value = "${String.format(Locale.US, "%.2f", activeFormula.recommendedBreakBoost)}x",
                            accent = HeadGold,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            title = "Trần đầu",
                            value = "${activeFormula.recommendedHeadBudgetPx.roundToInt()}px",
                            accent = LegEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Comfort thumb drag distance slider
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Quãng vuốt quen tay của bạn (S_tay)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${poseCfg.comfortDragPx.roundToInt()} px",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = TorsoCyan
                            )
                        }
                        Slider(
                            value = poseCfg.comfortDragPx,
                            onValueChange = { v ->
                                onUpdatePoseConfig { it.copy(comfortDragPx = v.roundToInt().toFloat()) }
                            },
                            valueRange = 26f..90f,
                            colors = SliderDefaults.colors(
                                thumbColor = TorsoCyan,
                                activeTrackColor = TorsoCyan
                            )
                        )
                    }

                    // Visual toggles for overlay
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hiện trục thước đo Đầu & Thân", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = poseCfg.showRulerAxis,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(showRulerAxis = checked) }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hiện bảng công thức nổi góc trên", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = poseCfg.showFormulaHud,
                            onCheckedChange = { checked ->
                                onUpdatePoseConfig { it.copy(showFormulaHud = checked) }
                            }
                        )
                    }

                    Button(
                        onClick = { onApplyMeasuredFormula(activeFormula) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pose_apply_formula_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HeadGold,
                            contentColor = Color(0xFF0B1120)
                        )
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Tự Cân & Áp Dụng Công Thức Kép (1-Tap + Sấy)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showAppPickerDialog) {
        TargetAppPickerDialog(
            apps = uiState.installedApps,
            selectedPkg = poseCfg.targetPackageName,
            onSelect = { pkg, label ->
                onSelectTargetApp(pkg, label)
                showAppPickerDialog = false
            },
            onDismiss = { showAppPickerDialog = false }
        )
    }
}

@Composable
private fun ExclusionEdgeSlider(
    label: String,
    valuePct: Int,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$valuePct%",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = ExcludeRose
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = ExcludeRose,
                activeTrackColor = ExcludeRose
            )
        )
    }
}

@Composable
private fun ArmlessSkeletonPreviewCanvas(
    frame: ArmlessSkeletonFrame,
    formula: HeadSwipeFormulaResult,
    poseConfig: PoseOverlayConfig,
    activeRoiRect: NormalizedRoiRect?,
    modifier: Modifier = Modifier
) {
    val displayRoi = activeRoiRect ?: remember(poseConfig.zoomMode, poseConfig.excludeSelfPlayer, poseConfig.selfExclusion) {
        FoveaRoiCalculator.computeRoi(
            zoomMode = poseConfig.zoomMode,
            isLandscape = true,
            selfExclusion = if (poseConfig.excludeSelfPlayer) poseConfig.selfExclusion else null
        )
    }

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(Color(0xFF0A101F), Color(0xFF121C30)))
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val sx = w / frame.screenWidthPx.coerceAtLeast(1).toFloat()
            val sy = h / frame.screenHeightPx.coerceAtLeast(1).toFloat()
            fun pt(p: PosePoint): Offset = Offset(p.x * sx, p.y * sy)

            // Subtle horizon line + center crosshair (Free Fire 3rd-person reference)
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(0f, h * 0.50f),
                end = Offset(w, h * 0.50f),
                strokeWidth = 1.5f
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = 5f,
                center = Offset(w * 0.50f, h * 0.50f),
                style = Stroke(width = 1.5f)
            )

            // Foveated Crosshair-Zoom 256x256 Reticle (4 subtle cyan corner ticks)
            if (poseConfig.showZoomReticle && !displayRoi.isWideFallback) {
                val rl = displayRoi.left * w
                val rt = displayRoi.top * h
                val rr = displayRoi.right * w
                val rb = displayRoi.bottom * h
                val arm = min(rr - rl, rb - rt) * 0.16f
                val reticleColor = TorsoCyan.copy(alpha = 0.72f)
                drawRect(
                    color = TorsoCyan.copy(alpha = 0.06f),
                    topLeft = Offset(rl, rt),
                    size = Size(rr - rl, rb - rt)
                )
                drawLine(reticleColor, Offset(rl, rt), Offset(rl + arm, rt), strokeWidth = 2.5f)
                drawLine(reticleColor, Offset(rl, rt), Offset(rl, rt + arm), strokeWidth = 2.5f)
                drawLine(reticleColor, Offset(rr, rt), Offset(rr - arm, rt), strokeWidth = 2.5f)
                drawLine(reticleColor, Offset(rr, rt), Offset(rr, rt + arm), strokeWidth = 2.5f)
                drawLine(reticleColor, Offset(rl, rb), Offset(rl + arm, rb), strokeWidth = 2.5f)
                drawLine(reticleColor, Offset(rl, rb), Offset(rl, rb - arm), strokeWidth = 2.5f)
                drawLine(reticleColor, Offset(rr, rb), Offset(rr - arm, rb), strokeWidth = 2.5f)
                drawLine(reticleColor, Offset(rr, rb), Offset(rr, rb - arm), strokeWidth = 2.5f)
            }

            // Self-player exclusion zone on left-center foreground
            if (poseConfig.excludeSelfPlayer) {
                val ex = poseConfig.selfExclusion.normalized()
                val l = ex.left * w
                val t = ex.top * h
                val rw = (ex.right - ex.left) * w
                val rh = (ex.bottom - ex.top) * h
                drawRoundRect(
                    color = ExcludeRose.copy(alpha = 0.16f),
                    topLeft = Offset(l, t),
                    size = Size(rw, rh),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = ExcludeRose.copy(alpha = 0.72f),
                    topLeft = Offset(l, t),
                    size = Size(rw, rh),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(
                        width = 2.2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
                    )
                )
                val gx = l + rw * 0.52f
                val gy = t + rh * 0.22f
                drawCircle(
                    color = ExcludeRose.copy(alpha = 0.35f),
                    radius = (rw * 0.18f).coerceAtLeast(8f),
                    center = Offset(gx, gy)
                )
                drawLine(
                    color = ExcludeRose.copy(alpha = 0.55f),
                    start = Offset(l + 8f, t + 8f),
                    end = Offset(l + rw - 8f, t + rh - 8f),
                    strokeWidth = 2f
                )
                drawLine(
                    color = ExcludeRose.copy(alpha = 0.55f),
                    start = Offset(l + rw - 8f, t + 8f),
                    end = Offset(l + 8f, t + rh - 8f),
                    strokeWidth = 2f
                )
            }

            val skAlpha = if (poseConfig.headOnlyVisualMode) 0f else poseConfig.skeletonVisualAlpha.coerceIn(0f, 1f)
            val headAlpha = poseConfig.headVisualAlpha.coerceIn(0f, 1f)

            // Target Body Skeleton — hidden when Head-Only or faded smoothly via skAlpha
            fun bone(a: PosePoint?, b: PosePoint?, color: Color, width: Float) {
                if (a == null || b == null) return
                drawLine(color = color.copy(alpha = skAlpha), start = pt(a), end = pt(b), strokeWidth = width, cap = StrokeCap.Round)
            }

            if (skAlpha > 0.02f) {
                bone(frame.leftHip, frame.leftKnee, LegEmerald, 5f)
                bone(frame.leftKnee, frame.leftAnkle, LegEmerald, 5f)
                bone(frame.rightHip, frame.rightKnee, LegEmerald, 5f)
                bone(frame.rightKnee, frame.rightAnkle, LegEmerald, 5f)

                bone(frame.leftShoulder, frame.rightShoulder, TorsoCyan, 5f)
                bone(frame.leftHip, frame.rightHip, TorsoCyan, 5f)
                bone(frame.leftShoulder, frame.leftHip, TorsoCyan, 4.5f)
                bone(frame.rightShoulder, frame.rightHip, TorsoCyan, 4.5f)
                bone(frame.chin, frame.neckMid, TorsoCyan, 4f)
                bone(frame.neckMid, frame.hipMid, Color(0xFF22D3EE), 4f)
            }

            // Head oval + Predicted 2D Head-Lock Brackets (scaled by headAlpha)
            val headTop = pt(frame.headTop)
            val chin = pt(frame.chin)
            val headCenter = pt(frame.headCenter)
            val predHead = pt(frame.predictedHeadCenter)
            if (headAlpha > 0.02f) {
                val halfW = (frame.headRadiusPx * sx * 0.85f).coerceAtLeast(9f)
                drawOval(
                    color = HeadGold.copy(alpha = 0.24f * headAlpha),
                    topLeft = Offset(headCenter.x - halfW, headTop.y),
                    size = Size(halfW * 2f, (chin.y - headTop.y).coerceAtLeast(10f))
                )
                drawOval(
                    color = HeadGold.copy(alpha = headAlpha),
                    topLeft = Offset(headCenter.x - halfW, headTop.y),
                    size = Size(halfW * 2f, (chin.y - headTop.y).coerceAtLeast(10f)),
                    style = Stroke(width = 3.5f)
                )

                if (poseConfig.showHeadLockCorridor) {
                    val bw = (frame.headBoxWidthPx * sx * 0.62f).coerceAtLeast(12f)
                    val bh = (frame.headBoxHeightPx * sy * 0.60f).coerceAtLeast(12f)
                    val arm = min(bw, bh) * 0.55f
                    val l = predHead.x - bw
                    val r = predHead.x + bw
                    val t = predHead.y - bh
                    val b = predHead.y + bh
                    val bracketCol = LegEmerald.copy(alpha = headAlpha)
                    drawLine(bracketCol, Offset(l, t), Offset(l + arm, t), strokeWidth = 3f)
                    drawLine(bracketCol, Offset(l, t), Offset(l, t + arm), strokeWidth = 3f)
                    drawLine(bracketCol, Offset(r, t), Offset(r - arm, t), strokeWidth = 3f)
                    drawLine(bracketCol, Offset(r, t), Offset(r, t + arm), strokeWidth = 3f)
                    drawLine(bracketCol, Offset(l, b), Offset(l + arm, b), strokeWidth = 3f)
                    drawLine(bracketCol, Offset(l, b), Offset(l, b - arm), strokeWidth = 3f)
                    drawLine(bracketCol, Offset(r, b), Offset(r - arm, b), strokeWidth = 3f)
                    drawLine(bracketCol, Offset(r, b), Offset(r, b - arm), strokeWidth = 3f)
                }
            }

            // 2D Diagonal Chest -> Predicted Head dashed vector (only when body skeleton is shown)
            if (skAlpha > 0.02f) {
                val chest = pt(frame.chestAnchor)
                drawLine(
                    color = ExcludeRose.copy(alpha = skAlpha),
                    start = chest,
                    end = predHead,
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
            }

            // Head & Body Rulers on right side of target (only when body skeleton is shown)
            if (poseConfig.showRulerAxis && skAlpha > 0.04f) {
                val maxX = listOfNotNull(
                    frame.headCenter.x + frame.headRadiusPx,
                    frame.rightShoulder?.x,
                    frame.rightHip?.x,
                    frame.rightAnkle?.x
                ).maxOrNull()?.times(sx) ?: (headCenter.x + 24f)
                val headRulerX = (maxX + 14f).coerceAtMost(w * 0.78f)
                val bodyRulerX = (headRulerX + 12f).coerceAtMost(w * 0.81f)
                val bottomY = (headTop.y + frame.bodyLengthPx * sy).coerceAtMost(h - 8f)

                drawLine(HeadGold, Offset(headRulerX, headTop.y), Offset(headRulerX, chin.y), strokeWidth = 3f)
                drawLine(HeadGold, Offset(headRulerX - 4f, headTop.y), Offset(headRulerX + 4f, headTop.y), strokeWidth = 2.2f)
                drawLine(HeadGold, Offset(headRulerX - 4f, chin.y), Offset(headRulerX + 4f, chin.y), strokeWidth = 2.2f)

                drawLine(LegEmerald, Offset(bodyRulerX, headTop.y), Offset(bodyRulerX, bottomY), strokeWidth = 3f)
                drawLine(LegEmerald, Offset(bodyRulerX - 4f, headTop.y), Offset(bodyRulerX + 4f, headTop.y), strokeWidth = 2.2f)
                drawLine(LegEmerald, Offset(bodyRulerX - 4f, bottomY), Offset(bodyRulerX + 4f, bottomY), strokeWidth = 2.2f)
            }

            // Live Fire-Button 2D Head-Window Vector Guide Preview (supports full +/-72 deg omni-angles!)
            if (poseConfig.showFireSwipeGuide) {
                val fx = w * 0.87f
                val fy = h * 0.84f
                drawCircle(
                    color = TorsoCyan.copy(alpha = 0.22f),
                    radius = 18f,
                    center = Offset(fx, fy)
                )
                drawCircle(
                    color = TorsoCyan.copy(alpha = 0.70f),
                    radius = 18f,
                    center = Offset(fx, fy),
                    style = Stroke(width = 2f)
                )
                val rad = Math.toRadians(formula.headTiltAngleDeg.coerceIn(-72f, 72f).toDouble())
                val dx = sin(rad).toFloat()
                val dy = -cos(rad).toFloat()
                val px = -dy
                val py = dx
                val maxSpan = h * 0.56f
                val minD = (formula.minThumbSwipePx * 1.4f).coerceIn(18f, maxSpan * 0.58f)
                val optD = (formula.requiredThumbSwipePx * 1.4f).coerceIn(minD + 10f, maxSpan * 0.82f)
                val maxD = (formula.maxThumbSwipePx * 1.4f).coerceIn(optD + 10f, maxSpan)
                val pMin = Offset(fx + dx * minD, fy + dy * minD)
                val pOpt = Offset(fx + dx * optD, fy + dy * optD)
                val pMax = Offset(fx + dx * maxD, fy + dy * maxD)

                // Body-break cyan stem -> Glowing green Head Window -> Amber SMG Spray Hold Ring -> Red anti-overshoot bar
                drawLine(TorsoCyan, Offset(fx, fy), pMin, strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(LegEmerald, pMin, pMax, strokeWidth = 10f, cap = StrokeCap.Round)
                drawCircle(
                    color = HeadGold.copy(alpha = 0.90f),
                    radius = 10f,
                    center = pOpt,
                    style = Stroke(width = 2.4f)
                )
                drawCircle(HeadGold, radius = 4.5f, center = pOpt)
                drawLine(
                    ExcludeRose,
                    Offset(pMax.x - px * 11f, pMax.y - py * 11f),
                    Offset(pMax.x + px * 11f, pMax.y + py * 11f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }

            // Joints (only when body skeleton is shown)
            if (skAlpha > 0.02f) {
                listOfNotNull(
                    frame.leftShoulder, frame.rightShoulder,
                    frame.chestAnchor, frame.hipMid,
                    frame.leftHip, frame.rightHip,
                    frame.leftKnee, frame.rightKnee,
                    frame.leftAnkle, frame.rightAnkle
                ).forEach { j ->
                    drawCircle(Color.White.copy(alpha = skAlpha), radius = 4.5f, center = pt(j))
                }
            }
        }

        // Compact corner tags over preview
        val stealthActive = poseConfig.headVisualAlpha <= 0.02f &&
            (poseConfig.headOnlyVisualMode || poseConfig.skeletonVisualAlpha <= 0.02f)
        if (stealthActive) {
            Text(
                text = "TÀNG HÌNH · VẪN ĐỌC & TÍNH ĐỘ NHẠY 100%",
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xCC0B1220))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelSmall,
                color = LegEmerald,
                fontWeight = FontWeight.Bold
            )
        }
        if (poseConfig.showZoomReticle) {
            Text(
                text = "ZOOM ${poseConfig.zoomMode.label}",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(TorsoCyan.copy(alpha = 0.22f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = TorsoCyan,
                fontWeight = FontWeight.Bold
            )
        }
        if (poseConfig.excludeSelfPlayer) {
            Text(
                text = "Bỏ NV chính",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ExcludeRose.copy(alpha = 0.25f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = ExcludeRose,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "Mục tiêu · 1-Tap + Sấy",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(LegEmerald.copy(alpha = 0.22f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = LegEmerald,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TargetAppPickerDialog(
    apps: List<InstalledAppEntry>,
    selectedPkg: String?,
    onSelect: (String?, String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        val q = query.trim().lowercase(Locale.US)
        if (q.isEmpty()) apps
        else apps.filter {
            it.label.lowercase(Locale.US).contains(q) ||
                it.packageName.lowercase(Locale.US).contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Chọn ứng dụng phủ khung xương", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pose_app_search_input"),
                    placeholder = { Text("Tìm game / ứng dụng...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Xóa tìm kiếm")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        AppPickerRow(
                            title = "Toàn màn hình (Mọi ứng dụng)",
                            subtitle = "Giữ khung xương hoạt động trên mọi app bạn mở",
                            selected = selectedPkg == null,
                            onClick = { onSelect(null, "Toàn màn hình (Mọi ứng dụng)") }
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    }
                    items(filtered, key = { it.packageName }) { app ->
                        AppPickerRow(
                            title = app.label,
                            subtitle = app.packageName,
                            selected = selectedPkg == app.packageName,
                            onClick = { onSelect(app.packageName, app.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}

@Composable
private fun AppPickerRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Đã chọn",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

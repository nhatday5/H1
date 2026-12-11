package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.TouchCurveEngine
import com.example.model.CustomModuleId
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.SandboxPoint
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusFailRed
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan
import com.example.viewmodel.TouchSwitchUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

private enum class PadMode(val label: String) {
    CALIBRATE("Căn Vùng Bắn"),
    SANDBOX("Vuốt Test (2 ĐK)")
}

@Composable
fun FireZoneScreen(
    uiState: TouchSwitchUiState,
    onUpdateFireZone: (enabled: Boolean, cx: Float, cy: Float, r: Float, rot: Int) -> Unit,
    onApplyPreset: (name: String, cx: Float, cy: Float, r: Float) -> Unit,
    onSetHudGuideUri: (Uri?) -> Unit,
    onUpdateGestureGate: (enabled: Boolean, minVel: Float, minTravel: Float, maxCone: Float, glooBypass: Boolean) -> Unit,
    onRecordSandboxSwipe: (
        startNormX: Float,
        startNormY: Float,
        points: List<SandboxPoint>,
        dxPx: Float,
        dyPx: Float,
        durationMs: Long,
        aspectRatio: Float
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = uiState.config
    val fz = cfg.fireZone
    val gg = cfg.gestureGate
    val primary = MaterialTheme.colorScheme.primary
    val context = LocalContext.current

    var padMode by remember { mutableStateOf(PadMode.CALIBRATE) }

    // Zero-permission Android Photo Picker for static HUD alignment guide
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSetHudGuideUri(uri)
        }
    }

    val hudGuideBitmap by produceState<ImageBitmap?>(initialValue = null, uiState.hudGuideUri) {
        val uri = uiState.hudGuideUri
        if (uri == null) {
            value = null
        } else {
            value = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                        BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Title & Dual-Condition Pad Mode Switcher
        item(key = "zone_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Vùng Nút Bắn & Lọc Cử Chỉ",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Kích hoạt nhẹ tâm 0ms khi thỏa đồng thời ĐK1 + ĐK2",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Mode toggle between Calibrate and Live Test Sandbox
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PadMode.entries.forEach { mode ->
                            val selected = padMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) primary else Color.Transparent)
                                    .clickable { padMode = mode }
                                    .testTag("pad_mode_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (mode == PadMode.CALIBRATE) Icons.Default.MyLocation else Icons.Default.TouchApp,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Landscape Viewport Canvas (Calibrator OR Live Swipe Sandbox)
        item(key = "interactive_viewport") {
            InteractiveLandscapeViewport(
                padMode = padMode,
                uiState = uiState,
                hudGuideBitmap = hudGuideBitmap,
                onMoveFireZone = { nx, ny ->
                    onUpdateFireZone(fz.enabled, nx, ny, fz.radius, fz.rotationDeg)
                },
                onRecordSwipe = onRecordSandboxSwipe
            )
        }

        // Live Dual-Gate Status Telemetry Strip (always visible for instant feedback)
        item(key = "sandbox_telemetry") {
            val sb = uiState.sandbox
            val eval = sb.gateEval
            val bannerColor = when {
                !sb.hasData -> MaterialTheme.colorScheme.outline
                eval.dualGateActive -> StatusPassGreen
                eval.isGlooDownBypass -> TelemetryCyan
                else -> StatusWarnAmber
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dual_gate_telemetry_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConditionStatusChip(
                            title = "ĐK1 · Vùng Bắn",
                            passed = sb.hasData && eval.condition1FireZone,
                            waiting = !sb.hasData,
                            modifier = Modifier.weight(1f)
                        )
                        ConditionStatusChip(
                            title = "ĐK2 · Cử Chỉ Vuốt",
                            passed = sb.hasData && eval.condition2GestureGate,
                            waiting = !sb.hasData,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = eval.statusLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (sb.hasData) bannerColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MetricBox(
                            label = "Vận tốc",
                            value = "${sb.velocityPxS.toInt()} px/s",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = "Góc vuốt",
                            value = "${sb.angleDeg.toInt()}°",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = "Gain Y",
                            value = "${TouchCurveEngine.fmt(sb.gainSample.gainY)}x",
                            accent = primary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = "Gain X",
                            value = "${TouchCurveEngine.fmt(sb.gainSample.gainX)}x",
                            accent = TelemetryCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Fire Zone Controls & Presets (Condition 1)
        item(key = "fire_zone_controls") {
            val pxX = (fz.centerX * TouchCurveEngine.REF_LANDSCAPE_W).toInt()
            val pxY = (fz.centerY * TouchCurveEngine.REF_LANDSCAPE_H).toInt()
            val pxR = (fz.radius * TouchCurveEngine.REF_LANDSCAPE_H).toInt()

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Điều kiện 1 · Vùng Nút Bắn",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "nx=${TouchCurveEngine.fmt(fz.centerX, 3)}  ny=${TouchCurveEngine.fmt(fz.centerY, 3)}  r=${TouchCurveEngine.fmt(fz.radius, 3)} ($pxX, $pxY · R=${pxR}px)",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = primary
                            )
                        }
                        Switch(
                            checked = fz.enabled,
                            onCheckedChange = {
                                onUpdateFireZone(it, fz.centerX, fz.centerY, fz.radius, fz.rotationDeg)
                            },
                            modifier = Modifier.testTag("fire_zone_enabled_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = primary
                            )
                        )
                    }

                    // Quick HUD presets + HUD screenshot alignment guide
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = fz.centerX in 0.80f..0.83f && fz.centerY in 0.89f..0.94f,
                            onClick = { onApplyPreset("HUD góc dưới phải", 0.815f, 0.915f, 0.115f) },
                            label = { Text("HUD dưới phải", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("preset_hud_bottom_right"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.2f),
                                selectedLabelColor = primary
                            )
                        )
                        FilterChip(
                            selected = fz.centerX in 0.82f..0.86f && fz.centerY in 0.71f..0.77f,
                            onClick = { onApplyPreset("HUD phải tiêu chuẩn", 0.840f, 0.740f, 0.110f) },
                            label = { Text("Chuẩn phải", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("preset_hud_standard"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.2f),
                                selectedLabelColor = primary
                            )
                        )
                        FilterChip(
                            selected = fz.centerX in 0.31f..0.37f && fz.centerY in 0.84f..0.92f,
                            onClick = { onApplyPreset("Nút bắn phụ trái", 0.340f, 0.880f, 0.100f) },
                            label = { Text("Nút phụ trái", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("preset_hud_left"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.2f),
                                selectedLabelColor = primary
                            )
                        )
                    }

                    // Load HUD screenshot button (zero-permission Photo Picker)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_hud_screenshot_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.hudGuideUri == null) "Tải ảnh HUD để căn chuẩn" else "Đổi ảnh HUD mẫu",
                                style = MaterialTheme.typography.labelLarge,
                                color = primary
                            )
                        }
                        if (uiState.hudGuideUri != null) {
                            IconButton(
                                onClick = { onSetHudGuideUri(null) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .testTag("clear_hud_guide_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Gỡ ảnh HUD mẫu",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Radius slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Bán kính vùng nút bắn",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${TouchCurveEngine.fmt(fz.radius * 100f, 1)}% (${pxR}px)",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = primary
                            )
                        }
                        Slider(
                            value = fz.radius,
                            onValueChange = { onUpdateFireZone(fz.enabled, fz.centerX, fz.centerY, it, fz.rotationDeg) },
                            valueRange = 0.05f..0.22f,
                            modifier = Modifier.testTag("slider_fire_zone_radius"),
                            colors = SliderDefaults.colors(
                                thumbColor = primary,
                                activeTrackColor = primary
                            )
                        )
                    }

                    // Landscape Rotation chips (rot=90 vs rot=270)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Chiều xoay màn hình ngang",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(90, 270).forEach { rot ->
                                FilterChip(
                                    selected = fz.rotationDeg == rot,
                                    onClick = { onUpdateFireZone(fz.enabled, fz.centerX, fz.centerY, fz.radius, rot) },
                                    label = { Text("rot=$rot°", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = primary.copy(alpha = 0.2f),
                                        selectedLabelColor = primary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Gesture Gate Controls (Condition 2)
        item(key = "gesture_gate_controls") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gesture,
                                contentDescription = null,
                                tint = TelemetryCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Điều kiện 2 · Lọc Cử Chỉ Vuốt",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Chỉ kích hoạt khi vuốt lên/chéo đủ lực, lọc chạm giữ & đặt keo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = gg.enabled,
                            onCheckedChange = {
                                onUpdateGestureGate(it, gg.minVelocityPxS, gg.minTravelPx, gg.maxConeAngleDeg, gg.glooDownBypass)
                            },
                            modifier = Modifier.testTag("gesture_gate_enabled_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = TelemetryCyan
                            )
                        )
                    }

                    GateSliderRow(
                        label = "Vận tốc vuốt tối thiểu (gate_min_vel)",
                        valueText = "${gg.minVelocityPxS.toInt()} px/s",
                        value = gg.minVelocityPxS,
                        range = 80f..550f,
                        accent = TelemetryCyan,
                        tag = "slider_gate_min_vel",
                        onChange = { onUpdateGestureGate(gg.enabled, it, gg.minTravelPx, gg.maxConeAngleDeg, gg.glooDownBypass) }
                    )

                    GateSliderRow(
                        label = "Quãng vuốt khởi động (gate_min_travel)",
                        valueText = "${gg.minTravelPx.toInt()} px",
                        value = gg.minTravelPx,
                        range = 6f..55f,
                        accent = TelemetryCyan,
                        tag = "slider_gate_min_travel",
                        onChange = { onUpdateGestureGate(gg.enabled, gg.minVelocityPxS, it, gg.maxConeAngleDeg, gg.glooDownBypass) }
                    )

                    GateSliderRow(
                        label = if (cfg.strafeMode) {
                            "Góc hình nón (tự nới ≥58° do Strafe Lead)"
                        } else {
                            "Góc hình nón cho phép (gate_max_cone_deg)"
                        },
                        valueText = "±${gg.maxConeAngleDeg.toInt()}°",
                        value = gg.maxConeAngleDeg,
                        range = 20f..75f,
                        accent = TelemetryCyan,
                        tag = "slider_gate_max_cone",
                        onChange = { onUpdateGestureGate(gg.enabled, gg.minVelocityPxS, gg.minTravelPx, it, gg.glooDownBypass) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bảo vệ kéo xuống đặt keo (Gloo Bypass)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Kéo ngược xuống ≥ 180 px/s luôn giữ sạch đường cong đặt keo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = gg.glooDownBypass,
                            onCheckedChange = {
                                onUpdateGestureGate(gg.enabled, gg.minVelocityPxS, gg.minTravelPx, gg.maxConeAngleDeg, it)
                            },
                            modifier = Modifier.testTag("gloo_bypass_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = StatusPassGreen
                            )
                        )
                    }
                }
            }
        }

        // Real-time Velocity -> Gain Curve Chart
        item(key = "curve_chart") {
            TouchCurveGraphCard(config = cfg)
        }

        item(key = "bottom_spacer_zone") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InteractiveLandscapeViewport(
    padMode: PadMode,
    uiState: TouchSwitchUiState,
    hudGuideBitmap: ImageBitmap?,
    onMoveFireZone: (Float, Float) -> Unit,
    onRecordSwipe: (
        startNormX: Float,
        startNormY: Float,
        points: List<SandboxPoint>,
        dxPx: Float,
        dyPx: Float,
        durationMs: Long,
        aspectRatio: Float
    ) -> Unit
) {
    val cfg = uiState.config
    val fz = cfg.fireZone
    val primary = MaterialTheme.colorScheme.primary
    val aspectRatio = 2.05f // ~20:9 Redmi Turbo 3 landscape

    val livePoints = remember { mutableStateListOf<SandboxPoint>() }
    var dragStartOffset by remember { mutableStateOf(Offset.Zero) }
    var dragCurrentOffset by remember { mutableStateOf(Offset.Zero) }
    var dragStartTime by remember { mutableStateOf(0L) }
    var isSwipingNow by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF070B14),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (padMode == PadMode.SANDBOX) TelemetryCyan.copy(alpha = 0.7f) else primary.copy(alpha = 0.7f)
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .testTag("landscape_viewport_canvas")
                    .pointerInput(padMode, fz.enabled) {
                        if (padMode == PadMode.CALIBRATE) {
                            detectTapGestures { pos ->
                                val nx = (pos.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                                val ny = (pos.y / size.height.toFloat()).coerceIn(0.08f, 0.95f)
                                onMoveFireZone(nx, ny)
                            }
                        }
                    }
                    .pointerInput(padMode, cfg) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (padMode == PadMode.CALIBRATE) {
                                    val nx = (offset.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                                    val ny = (offset.y / size.height.toFloat()).coerceIn(0.08f, 0.95f)
                                    onMoveFireZone(nx, ny)
                                } else {
                                    isSwipingNow = true
                                    dragStartOffset = offset
                                    dragCurrentOffset = offset
                                    dragStartTime = System.currentTimeMillis()
                                    livePoints.clear()
                                    livePoints.add(
                                        SandboxPoint(
                                            (offset.x / size.width.toFloat()).coerceIn(0f, 1f),
                                            (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                                        )
                                    )
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (padMode == PadMode.CALIBRATE) {
                                    val nx = (change.position.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                                    val ny = (change.position.y / size.height.toFloat()).coerceIn(0.08f, 0.95f)
                                    onMoveFireZone(nx, ny)
                                } else {
                                    dragCurrentOffset += dragAmount
                                    val nx = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    val ny = (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                                    livePoints.add(SandboxPoint(nx, ny))
                                    val dx = dragCurrentOffset.x - dragStartOffset.x
                                    val dy = dragCurrentOffset.y - dragStartOffset.y
                                    val dt = (System.currentTimeMillis() - dragStartTime).coerceAtLeast(16L)
                                    onRecordSwipe(
                                        (dragStartOffset.x / size.width.toFloat()).coerceIn(0f, 1f),
                                        (dragStartOffset.y / size.height.toFloat()).coerceIn(0f, 1f),
                                        livePoints.toList(),
                                        dx,
                                        dy,
                                        dt,
                                        size.width.toFloat() / size.height.toFloat().coerceAtLeast(1f)
                                    )
                                }
                            },
                            onDragEnd = {
                                isSwipingNow = false
                            },
                            onDragCancel = {
                                isSwipingNow = false
                            }
                        )
                    }
            ) {
                if (hudGuideBitmap != null) {
                    Image(
                        bitmap = hudGuideBitmap,
                        contentDescription = "Ảnh nền HUD mẫu để căn vùng nút bắn",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.48f
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Technical coordinate grid
                    val gridColor = Color.White.copy(alpha = 0.08f)
                    for (i in 1..7) {
                        val gx = w * i / 8f
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                    }
                    for (j in 1..3) {
                        val gy = h * j / 4f
                        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                    }

                    // Center screen reference crosshair (purely static visual reference)
                    val cxCenter = w * 0.5f
                    val cyCenter = h * 0.5f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.22f),
                        radius = 12f,
                        center = Offset(cxCenter, cyCenter),
                        style = Stroke(width = 1.5f)
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.25f),
                        start = Offset(cxCenter - 18f, cyCenter),
                        end = Offset(cxCenter + 18f, cyCenter),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.25f),
                        start = Offset(cxCenter, cyCenter - 18f),
                        end = Offset(cxCenter, cyCenter + 18f),
                        strokeWidth = 1f
                    )

                    // Fire Zone Circle & Upward Gesture Cone
                    val fzCenter = Offset(fz.centerX * w, fz.centerY * h)
                    val fzRadiusPx = fz.radius * h

                    if (cfg.gestureGate.enabled) {
                        val coneDeg = if (cfg.strafeMode) {
                            maxOf(cfg.gestureGate.maxConeAngleDeg, 58f)
                        } else {
                            cfg.gestureGate.maxConeAngleDeg
                        }
                        val coneLen = h * 0.44f
                        val leftRad = Math.toRadians((-90.0 - coneDeg))
                        val rightRad = Math.toRadians((-90.0 + coneDeg))
                        val leftTip = Offset(
                            fzCenter.x + (cos(leftRad) * coneLen).toFloat(),
                            fzCenter.y + (sin(leftRad) * coneLen).toFloat()
                        )
                        val rightTip = Offset(
                            fzCenter.x + (cos(rightRad) * coneLen).toFloat(),
                            fzCenter.y + (sin(rightRad) * coneLen).toFloat()
                        )
                        val conePath = Path().apply {
                            moveTo(fzCenter.x, fzCenter.y)
                            lineTo(leftTip.x, leftTip.y)
                            lineTo(rightTip.x, rightTip.y)
                            close()
                        }
                        drawPath(conePath, color = TelemetryCyan.copy(alpha = 0.09f))
                        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        drawLine(TelemetryCyan.copy(alpha = 0.55f), fzCenter, leftTip, strokeWidth = 2f, pathEffect = dash)
                        drawLine(TelemetryCyan.copy(alpha = 0.55f), fzCenter, rightTip, strokeWidth = 2f, pathEffect = dash)
                    }

                    val zoneColor = if (fz.enabled) primary else Color.Gray
                    drawCircle(
                        color = zoneColor.copy(alpha = 0.20f),
                        radius = fzRadiusPx,
                        center = fzCenter
                    )
                    drawCircle(
                        color = zoneColor,
                        radius = fzRadiusPx,
                        center = fzCenter,
                        style = Stroke(width = 3f)
                    )
                    // Inner crosshair dot inside Fire Zone
                    drawCircle(
                        color = zoneColor,
                        radius = 5f,
                        center = fzCenter
                    )

                    // Draw swipe trajectory in Sandbox mode (or last recorded swipe)
                    val pathToDraw = if (isSwipingNow && livePoints.size >= 2) {
                        livePoints.toList()
                    } else {
                        uiState.sandbox.path
                    }
                    if (pathToDraw.size >= 2) {
                        val trailColor = when {
                            uiState.sandbox.gateEval.dualGateActive -> StatusPassGreen
                            uiState.sandbox.gateEval.isGlooDownBypass -> TelemetryCyan
                            else -> StatusWarnAmber
                        }
                        val trailPath = Path().apply {
                            moveTo(pathToDraw.first().normX * w, pathToDraw.first().normY * h)
                            for (i in 1 until pathToDraw.size) {
                                lineTo(pathToDraw[i].normX * w, pathToDraw[i].normY * h)
                            }
                        }
                        drawPath(
                            path = trailPath,
                            color = trailColor,
                            style = Stroke(
                                width = 6f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                        drawCircle(
                            color = trailColor,
                            radius = 9f,
                            center = Offset(pathToDraw.first().normX * w, pathToDraw.first().normY * h)
                        )
                    }
                }

                // Top-left instructional chip inside viewport
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = if (padMode == PadMode.CALIBRATE) {
                            "Kéo vòng tròn để đặt đúng Nút Bắn"
                        } else {
                            "Vuốt từ Vùng Bắn lên để test 2 điều kiện"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Top-right landscape aspect tag
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "2712×1220 · rot=${fz.rotationDeg}°",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = TelemetryCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConditionStatusChip(
    title: String,
    passed: Boolean,
    waiting: Boolean,
    modifier: Modifier = Modifier
) {
    val color = when {
        waiting -> MaterialTheme.colorScheme.onSurfaceVariant
        passed -> StatusPassGreen
        else -> StatusFailRed
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (passed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when {
                        waiting -> "CHỜ TEST"
                        passed -> "ĐẠT"
                        else -> "CHƯA ĐẠT"
                    },
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    color = color
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
    }
}

@Composable
private fun GateSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    tag: String,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.testTag(tag),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
    }
}

@Composable
private fun TouchCurveGraphCard(config: EngineConfig) {
    val primary = MaterialTheme.colorScheme.primary
    val straightPts = remember(config) { TouchCurveEngine.generateCurvePoints(config, angleDeg = 0f) }
    val diagPts = remember(config) { TouchCurveEngine.generateCurvePoints(config, angleDeg = 35f) }
    val hasDriveCap = config.mode == EngineMode.CUSTOM && CustomModuleId.V8_DRIVE_CAP in config.activeModules

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Đồ thị đường cong Vận tốc → Gain",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = if (config.strafeMode) "Strafe BẬT" else "Strafe TẮT",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (config.strafeMode) TelemetryCyan else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF070B14))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                val w = size.width
                val h = size.height
                val maxGain = 3.8f
                val minGain = 0.4f

                fun mapY(g: Float): Float {
                    val norm = ((g - minGain) / (maxGain - minGain)).coerceIn(0f, 1f)
                    return h * (1f - norm)
                }

                fun mapX(v: Float): Float {
                    return ((v - 100f) / 1900f).coerceIn(0f, 1f) * w
                }

                // Horizontal reference grid lines (1x, 2x, 3x)
                listOf(1.0f, 2.0f, 3.0f).forEach { gLine ->
                    val y = mapY(gLine)
                    drawLine(
                        color = Color.White.copy(alpha = 0.12f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                if (hasDriveCap) {
                    val capY = mapY(config.driveCapMax)
                    drawLine(
                        color = StatusWarnAmber.copy(alpha = 0.7f),
                        start = Offset(0f, capY),
                        end = Offset(w, capY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                }

                // Diagonal 35° curve (dashed cyan)
                val diagPath = Path().apply {
                    diagPts.forEachIndexed { idx, (v, g) ->
                        val x = mapX(v)
                        val y = mapY(g)
                        if (idx == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = diagPath,
                    color = TelemetryCyan,
                    style = Stroke(
                        width = 3.5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                )

                // Straight 0° curve (solid primary)
                val straightPath = Path().apply {
                    straightPts.forEachIndexed { idx, (v, g) ->
                        val x = mapX(v)
                        val y = mapY(g)
                        if (idx == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = straightPath,
                    color = primary,
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LegendDot(color = primary, text = "Kéo thẳng 0°")
                LegendDot(color = TelemetryCyan, text = "Kéo chéo 35°")
                if (hasDriveCap) {
                    LegendDot(color = StatusWarnAmber, text = "Trần Drive Cap")
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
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
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

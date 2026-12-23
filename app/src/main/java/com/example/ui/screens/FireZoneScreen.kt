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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.TouchCurveEngine
import com.example.model.CalibrationTarget
import com.example.model.JumpPhase
import com.example.model.SandboxPoint
import com.example.model.SliderCatalog
import com.example.ui.components.FullScreenFireZoneCalibratorDialog
import com.example.ui.components.ScopeAccentPurple
import com.example.ui.components.TouchCurveGraphCard
import com.example.ui.components.TuningSliderCard
import com.example.ui.theme.CockpitWellSurface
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

private val JDragDipOrange = Color(0xFFFB923C)

@Composable
fun FireZoneScreen(
    uiState: TouchSwitchUiState,
    onUpdateFireZone: (enabled: Boolean, cx: Float, cy: Float, r: Float, rot: Int) -> Unit,
    onSelectCalibrationTarget: (CalibrationTarget) -> Unit,
    onMoveActiveCalibrationZone: (Float, Float) -> Unit,
    onResizeActiveCalibrationZone: (Float) -> Unit,
    onNudgeActiveCalibrationZone: (Float, Float) -> Unit,
    onThreeTapComplete: (List<Pair<Float, Float>>, Float) -> Unit,
    onOpenFullScreenCalibrator: (Boolean, CalibrationTarget) -> Unit,
    onApplyPreset: (name: String, cx: Float, cy: Float, r: Float) -> Unit,
    onSetHudGuideUri: (Uri?) -> Unit,
    onToggleShowDefaultHud: (Boolean) -> Unit,
    onToggleSandboxScope: () -> Unit,
    onToggleNonFiringCalibration: (Boolean) -> Unit,
    onSetSandboxJumpPhase: (JumpPhase) -> Unit,
    onSetSandboxMoveVector: (Float, Float) -> Unit,
    onSandboxTap: (Float, Float, Float) -> Unit,
    onUpdateGestureGate: (
        enabled: Boolean,
        minVel: Float,
        minTravel: Float,
        maxCone: Float,
        glooBypass: Boolean,
        glooReversalEnabled: Boolean,
        glooReversalPx: Float,
        glooReversalVel: Float,
        glooReversalMult: Float
    ) -> Unit,
    onSliderChange: (String, Float) -> Unit,
    onStepSlider: (String, Int) -> Unit,
    onOpenMaxCap: (String) -> Unit,
    onRecordSandboxSwipe: (
        startNormX: Float,
        startNormY: Float,
        points: List<SandboxPoint>,
        canvasWidthPx: Float,
        canvasHeightPx: Float,
        dxPx: Float,
        dyPx: Float,
        durationMs: Long
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = uiState.config
    val fz = cfg.fireZone
    val sc = cfg.scopeConfig
    val gg = cfg.gestureGate
    val primary = MaterialTheme.colorScheme.primary
    val context = LocalContext.current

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

    if (uiState.showFullScreenCalibrator) {
        FullScreenFireZoneCalibratorDialog(
            fireZone = fz,
            scopeConfig = sc,
            moveZone = cfg.moveZone,
            jumpZone = cfg.jumpZone,
            activeTarget = uiState.calibrationTarget,
            showDefaultHudBackground = uiState.uiSettings.showDefaultHudBackground,
            hudGuideBitmap = hudGuideBitmap,
            onSelectTarget = onSelectCalibrationTarget,
            onMoveCenter = onMoveActiveCalibrationZone,
            onChangeRadius = onResizeActiveCalibrationZone,
            onNudge = onNudgeActiveCalibrationZone,
            onThreeTapComplete = onThreeTapComplete,
            onApplyPreset = onApplyPreset,
            onToggleDefaultHud = onToggleShowDefaultHud,
            onPickHudImage = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDismiss = { onOpenFullScreenCalibrator(false, uiState.calibrationTarget) }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Dual-Zone Full-Screen Calibrator CTA + Live Scope 2X Toggle
        item(key = "zone_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Căn 4 Nút HUD · Nhảy 3D & Ống Ngắm 2X",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "4 vùng: Nút Bắn · Nút 2X (Tím) · Di Chuyển (Xanh) · Nút Nhảy (Vàng) · Thả di chuyển = đứng im",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenFullScreenCalibrator(true, CalibrationTarget.FIRE_BUTTON) },
                        modifier = Modifier
                            .weight(1.35f)
                            .height(50.dp)
                            .testTag("open_fullscreen_calibrator_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Căn 4 Nút (Full)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onToggleSandboxScope)
                            .testTag("sandbox_scope_toggle_chip"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (uiState.sandboxScopeActive) ScopeAccentPurple.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (uiState.sandboxScopeActive) ScopeAccentPurple else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CenterFocusStrong,
                                contentDescription = "Bật hoặc tắt ống ngắm test",
                                tint = if (uiState.sandboxScopeActive) ScopeAccentPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (uiState.sandboxScopeActive) "2X: BẬT" else "2X: TẮT",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (uiState.sandboxScopeActive) ScopeAccentPurple else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 2-Mode Sandbox Switcher: Combat Test (1.5s Burst) vs Clean Non-Firing Calibration (48dp touch height)
                val isNonFiringCalib = cfg.hipfireStabilizer.nonFiringCalibrationMode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CockpitWellSurface)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        false to "Test Bắn · Nhịp 1.5s",
                        true to "Đo Chuẩn KHÔNG Bắn"
                    ).forEach { (calibMode, label) ->
                        val selected = isNonFiringCalib == calibMode
                        val modeAccent = if (calibMode) StatusPassGreen else TelemetryCyan
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) modeAccent.copy(alpha = 0.18f) else Color.Transparent)
                                .clickable { onToggleNonFiringCalibration(calibMode) }
                                .testTag(if (calibMode) "sandbox_mode_non_firing_calib" else "sandbox_mode_combat_1500"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) modeAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Interactive Combat Sandbox Viewport with Bundled HUD, 4 Zones & Trails
        item(key = "interactive_viewport") {
            InteractiveCombatSandboxViewport(
                uiState = uiState,
                hudGuideBitmap = hudGuideBitmap,
                onSandboxTap = onSandboxTap,
                onRecordSwipe = onRecordSandboxSwipe
            )
        }

        // 3D Jump & Move Sandbox Test Bar (Hip-Fire ONLY — hidden when 2X Scope or Non-Firing mode is active)
        if (!uiState.sandboxScopeActive && !cfg.hipfireStabilizer.nonFiringCalibrationMode) {
            item(key = "sandbox_kinematic_3d_tester") {
                val kState = uiState.sandboxKinematic3D
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sandbox_kinematic_3d_bar"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Thử Vật Lý 3D (Hip-Fire)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = TelemetryCyan
                            )
                            val (effX, effY) = TouchCurveEngine.resolveEffective3DMoveVector(
                                jumpPhase = kState.jumpPhase,
                                isMoveFingerDown = kState.isMoveHeld,
                                liveMoveX = kState.moveDirX,
                                liveMoveY = kState.moveDirY,
                                latchedJumpDirX = kState.latchedJumpDirX,
                                latchedJumpDirY = kState.latchedJumpDirY
                            )
                            val isLatchedAirborne = !kState.isMoveHeld && (effX != 0f || effY != 0f)
                            Text(
                                text = when {
                                    isLatchedAirborne -> "Giữ hướng nhảy (${TouchCurveEngine.fmt(effX, 1)}, ${TouchCurveEngine.fmt(effY, 1)})"
                                    effX == 0f && effY == 0f -> "Thả di chuyển = Đứng im (0,0)"
                                    else -> "Di chuyển (${TouchCurveEngine.fmt(effX, 1)}, ${TouchCurveEngine.fmt(effY, 1)})"
                                },
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (effX == 0f && effY == 0f) StatusPassGreen else StatusWarnAmber
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            JumpPhase.entries.forEach { phase ->
                                val selected = kState.jumpPhase == phase
                                val chipAccent = when (phase) {
                                    JumpPhase.GROUNDED -> TelemetryCyan
                                    JumpPhase.ASCENT -> StatusWarnAmber
                                    JumpPhase.DESCENT -> StatusFailRed
                                    JumpPhase.LANDING -> StatusPassGreen
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) chipAccent.copy(alpha = 0.22f) else CockpitWellSurface)
                                        .clickable { onSetSandboxJumpPhase(phase) }
                                        .testTag("sandbox_jump_${phase.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = phase.shortTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) chipAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val dirs = listOf(
                                Triple("Đứng im", 0f, 0f),
                                Triple("Tiến", 0f, -1f),
                                Triple("Lùi", 0f, 1f),
                                Triple("Trái", -1f, 0f),
                                Triple("Phải", 1f, 0f)
                            )
                            dirs.forEach { (label, dx, dy) ->
                                val selected = kState.moveDirX == dx && kState.moveDirY == dy
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) StatusPassGreen.copy(alpha = 0.22f) else CockpitWellSurface)
                                        .clickable { onSetSandboxMoveVector(dx, dy) }
                                        .testTag("sandbox_move_${label.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Real-Combat Telemetry Strip
        item(key = "sandbox_telemetry") {
            val sb = uiState.sandbox
            val eval = sb.gateEval
            val isNonFiringCalib = cfg.hipfireStabilizer.nonFiringCalibrationMode
            val bannerColor = when {
                !sb.hasData -> MaterialTheme.colorScheme.outline
                isNonFiringCalib -> StatusPassGreen
                eval.isContinuousGlooReversal -> TelemetryCyan
                eval.isScopeShotActive -> ScopeAccentPurple
                eval.isJDragHook -> JDragDipOrange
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
                border = BorderStroke(1.2.dp, bannerColor.copy(alpha = 0.75f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isNonFiringCalib) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ĐO CHUẨN KHÔNG BẮN (Camera Sạch)",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = StatusPassGreen
                            )
                            Text(
                                text = "0.4345°/đv · DZ 12px · FOV 60°",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = TelemetryCyan
                            )
                        }
                        Text(
                            text = if (sb.hasData) sb.gainSample.phaseLabel else "Vuốt thử bất kỳ vị trí nào để đo góc xoay thuần (hiệu chuẩn độ nhạy phải làm khi KHÔNG bắn).",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (sb.hasData) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetricBox(
                                label = "Quãng vuốt",
                                value = "${sb.travelPx.toInt()} px",
                                accent = if (sb.travelPx >= TouchCurveEngine.HIP_REF_DEADZONE_PX) StatusPassGreen else StatusWarnAmber,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Deadzone 12px",
                                value = if (!sb.hasData) "--" else if (sb.travelPx >= 12f) "ĐẠT" else "CHƯA",
                                accent = if (sb.travelPx >= 12f) StatusPassGreen else StatusWarnAmber,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Góc quay ước tính",
                                value = "${TouchCurveEngine.fmt(sb.estimatedTurnDeg, 1)}°",
                                accent = TelemetryCyan,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Cam Gain",
                                value = "${TouchCurveEngine.fmt(sb.gainSample.gainX)}x",
                                accent = StatusPassGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ConditionStatusChip(
                                title = if (eval.isScopeShotActive) "ỐNG NGẮM 2X" else "ĐK1 · Vùng Bắn",
                                passed = sb.hasData && eval.condition1FireZone,
                                waiting = !sb.hasData,
                                overrideAccent = if (eval.isScopeShotActive) ScopeAccentPurple else null,
                                modifier = Modifier.weight(1f)
                            )
                            ConditionStatusChip(
                                title = when {
                                    eval.isContinuousGlooReversal -> "TURBO KEO"
                                    eval.isJDragHook -> "J-DRAG ĐÁY J"
                                    else -> "ĐK2 · Cử Chỉ"
                                },
                                passed = sb.hasData && (eval.condition2GestureGate || eval.isContinuousGlooReversal),
                                waiting = !sb.hasData,
                                overrideAccent = when {
                                    eval.isContinuousGlooReversal -> TelemetryCyan
                                    eval.isJDragHook -> JDragDipOrange
                                    else -> null
                                },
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
                                label = when {
                                    eval.isContinuousGlooReversal -> "Tốc giật keo"
                                    eval.isScopeShotActive -> "Xung F1"
                                    else -> "Vận tốc"
                                },
                                value = when {
                                    eval.isContinuousGlooReversal -> "${sb.reversalVelPxS.toInt()} px/s"
                                    eval.isScopeShotActive -> "+${sb.gainSample.additiveKickPx.toInt()} px"
                                    else -> "${sb.velocityPxS.toInt()} px/s"
                                },
                                accent = if (eval.isScopeShotActive && sb.gainSample.additiveKickPx > 0.5f) ScopeAccentPurple else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = when {
                                    eval.isContinuousGlooReversal -> "Tụt đỉnh"
                                    eval.isScopeShotActive -> "Ngân sách"
                                    else -> "Quãng kéo"
                                },
                                value = when {
                                    eval.isContinuousGlooReversal -> "${sb.dropFromPeakPx.toInt()} px"
                                    eval.isScopeShotActive -> "${(sb.gainSample.scopeBudgetProgress * 100f).toInt()}%"
                                    else -> "${sb.travelPx.toInt()} px"
                                },
                                accent = if (eval.isScopeShotActive && sb.gainSample.scopeBudgetProgress >= 0.99f) StatusPassGreen else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Gain Y",
                                value = "${TouchCurveEngine.fmt(sb.gainSample.gainY)}x",
                                accent = bannerColor,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = if (eval.isScopeShotActive || sb.angleDeg > 12f) "Lia X" else "Nhịp",
                                value = if (eval.isScopeShotActive || sb.angleDeg > 12f) {
                                    "${TouchCurveEngine.fmt(sb.gainSample.gainX)}x"
                                } else {
                                    sb.gainSample.phaseLabel.take(12)
                                },
                                accent = if (eval.isScopeShotActive && sb.gainSample.gainX >= 1.5f) TelemetryCyan else if (eval.isScopeShotActive) ScopeAccentPurple else StatusPassGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Live 1.5s Burst Rhythm Coach strip (Hip-Fire only; explicitly does NOT apply to 2X Scope!)
                        if (!eval.isScopeShotActive && sb.hasData && sb.burstCoachLabel.isNotBlank()) {
                            val burstGood = sb.durationMs <= cfg.hipfireStabilizer.burstTargetMs.toLong()
                            val burstColor = if (burstGood) StatusPassGreen else if (sb.durationMs < 1500L) TelemetryCyan else StatusWarnAmber
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CockpitWellSurface)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = sb.burstCoachLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = burstColor,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "t=${(sb.referenceDecayT * 100f).toInt()}%",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = burstColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Turbo Gloo Reversal Card (0-lag Full Torque)
        item(key = "gloo_reversal_card") {
            val peakGlooGain = (cfg.downBoostMax * gg.glooReversalMult).coerceAtMost(180.00f)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.2.dp,
                    if (gg.glooReversalEnabled) TelemetryCyan.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TelemetryCyan.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = TelemetryCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Turbo Kéo Keo (0-Lag Không Nhả Tay)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Bung 100% lực ngay mẫu đảo chiều đầu tiên · Đỉnh ${TouchCurveEngine.fmt(peakGlooGain)}x",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TelemetryCyan
                                )
                            }
                        }
                        Switch(
                            checked = gg.glooReversalEnabled,
                            onCheckedChange = {
                                onUpdateGestureGate(
                                    gg.enabled, gg.minVelocityPxS, gg.minTravelPx, gg.maxConeAngleDeg,
                                    gg.glooDownBypass, it, gg.glooReversalPx, gg.glooReversalVelPxS, gg.glooReversalMult
                                )
                            },
                            modifier = Modifier.testTag("gloo_reversal_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = TelemetryCyan
                            )
                        )
                    }

                    if (gg.glooReversalEnabled) {
                        GateSliderRow(
                            label = "Ngưỡng tụt đỉnh kích hoạt siêu nhạy (gloo_reversal_px)",
                            valueText = "${gg.glooReversalPx.toInt()} px",
                            value = gg.glooReversalPx,
                            range = 4f..30f,
                            accent = TelemetryCyan,
                            tag = "slider_gloo_reversal_px",
                            onChange = {
                                onUpdateGestureGate(
                                    gg.enabled, gg.minVelocityPxS, gg.minTravelPx, gg.maxConeAngleDeg,
                                    gg.glooDownBypass, gg.glooReversalEnabled, it, gg.glooReversalVelPxS, gg.glooReversalMult
                                )
                            }
                        )

                        GateSliderRow(
                            label = "Tốc độ đảo chiều tối thiểu (gloo_reversal_vel)",
                            valueText = "${gg.glooReversalVelPxS.toInt()} px/s",
                            value = gg.glooReversalVelPxS,
                            range = 40f..280f,
                            accent = TelemetryCyan,
                            tag = "slider_gloo_reversal_vel",
                            onChange = {
                                onUpdateGestureGate(
                                    gg.enabled, gg.minVelocityPxS, gg.minTravelPx, gg.maxConeAngleDeg,
                                    gg.glooDownBypass, gg.glooReversalEnabled, gg.glooReversalPx, it, gg.glooReversalMult
                                )
                            }
                        )

                        TuningSliderCard(
                            spec = SliderCatalog.glooReversalMultSpec,
                            value = gg.glooReversalMult,
                            maxCap = uiState.maxCaps[SliderCatalog.glooReversalMultSpec.key]
                                ?: SliderCatalog.glooReversalMultSpec.defaultMax,
                            compact = uiState.uiSettings.compactSliders,
                            onValueChange = { onSliderChange(SliderCatalog.glooReversalMultSpec.key, it) },
                            onStepDelta = { onStepSlider(SliderCatalog.glooReversalMultSpec.key, it) },
                            onOpenMaxCap = { onOpenMaxCap(SliderCatalog.glooReversalMultSpec.key) }
                        )
                    }
                }
            }
        }

        // Dual Zone Coordinates (Fire Zone + Scope 2X Zone) & HUD Background Controls
        item(key = "fire_zone_controls") {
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
                                text = "Tọa độ 4 Nút HUD (Bắn · 2X · Di Chuyển · Nhảy)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Bắn (${TouchCurveEngine.fmt(fz.centerX * 100f, 0)}%,${TouchCurveEngine.fmt(fz.centerY * 100f, 0)}%) · 2X (${TouchCurveEngine.fmt(sc.zoneCenterX * 100f, 0)}%,${TouchCurveEngine.fmt(sc.zoneCenterY * 100f, 0)}%) · Chạy (${TouchCurveEngine.fmt(cfg.moveZone.centerX * 100f, 0)}%,${TouchCurveEngine.fmt(cfg.moveZone.centerY * 100f, 0)}%) · Nhảy (${TouchCurveEngine.fmt(cfg.jumpZone.centerX * 100f, 0)}%,${TouchCurveEngine.fmt(cfg.jumpZone.centerY * 100f, 0)}%)",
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenFullScreenCalibrator(true, CalibrationTarget.FIRE_BUTTON) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("calibrate_fire_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.6f))
                        ) {
                            Text("Căn Nút Bắn", color = primary, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onOpenFullScreenCalibrator(true, CalibrationTarget.SCOPE_BUTTON) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("calibrate_scope_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ScopeAccentPurple.copy(alpha = 0.65f))
                        ) {
                            Text("Căn Nút 2X", color = ScopeAccentPurple, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenFullScreenCalibrator(true, CalibrationTarget.MOVE_JOYSTICK) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("calibrate_move_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StatusPassGreen.copy(alpha = 0.65f))
                        ) {
                            Text("Căn Di Chuyển", color = StatusPassGreen, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onOpenFullScreenCalibrator(true, CalibrationTarget.JUMP_BUTTON) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("calibrate_jump_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StatusWarnAmber.copy(alpha = 0.65f))
                        ) {
                            Text("Căn Nút Nhảy", color = StatusWarnAmber, style = MaterialTheme.typography.labelLarge)
                        }
                    }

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
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.hudGuideUri == null) "Đổi ảnh HUD khác" else "Đổi ảnh HUD",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { onToggleShowDefaultHud(!uiState.uiSettings.showDefaultHudBackground) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("toggle_default_hud_bg_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.uiSettings.showDefaultHudBackground) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Ẩn hoặc hiện ảnh HUD mặc định",
                                tint = primary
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
                                    contentDescription = "Về ảnh HUD mặc định",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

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
                                    text = "Điều kiện 2 · Lọc Cử Chỉ & J-Drag",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Hỗ trợ kéo thẳng, kéo chéo và J-Drag kéo xuống lấy đà → móc lên",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = gg.enabled,
                            onCheckedChange = {
                                onUpdateGestureGate(
                                    it, gg.minVelocityPxS, gg.minTravelPx, gg.maxConeAngleDeg,
                                    gg.glooDownBypass, gg.glooReversalEnabled, gg.glooReversalPx, gg.glooReversalVelPxS, gg.glooReversalMult
                                )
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
                        onChange = {
                            onUpdateGestureGate(
                                gg.enabled, it, gg.minTravelPx, gg.maxConeAngleDeg,
                                gg.glooDownBypass, gg.glooReversalEnabled, gg.glooReversalPx, gg.glooReversalVelPxS, gg.glooReversalMult
                            )
                        }
                    )

                    GateSliderRow(
                        label = "Quãng vuốt khởi động (gate_min_travel)",
                        valueText = "${gg.minTravelPx.toInt()} px",
                        value = gg.minTravelPx,
                        range = 6f..55f,
                        accent = TelemetryCyan,
                        tag = "slider_gate_min_travel",
                        onChange = {
                            onUpdateGestureGate(
                                gg.enabled, gg.minVelocityPxS, it, gg.maxConeAngleDeg,
                                gg.glooDownBypass, gg.glooReversalEnabled, gg.glooReversalPx, gg.glooReversalVelPxS, gg.glooReversalMult
                            )
                        }
                    )

                    GateSliderRow(
                        label = if (cfg.strafeMode) {
                            "Góc hình nón (tự nới ≥60° khi Strafe/J-Drag)"
                        } else {
                            "Góc hình nón cho phép (gate_max_cone_deg)"
                        },
                        valueText = "±${gg.maxConeAngleDeg.toInt()}°",
                        value = gg.maxConeAngleDeg,
                        range = 20f..75f,
                        accent = TelemetryCyan,
                        tag = "slider_gate_max_cone",
                        onChange = {
                            onUpdateGestureGate(
                                gg.enabled, gg.minVelocityPxS, gg.minTravelPx, it,
                                gg.glooDownBypass, gg.glooReversalEnabled, gg.glooReversalPx, gg.glooReversalVelPxS, gg.glooReversalMult
                            )
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bảo vệ kéo thẳng xuống đặt keo (Direct Down)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Vuốt thẳng xuống ≥ 135 px/s mở lực xuống tức thì (tự tắt Ngắm)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = gg.glooDownBypass,
                            onCheckedChange = {
                                onUpdateGestureGate(
                                    gg.enabled, gg.minVelocityPxS, gg.minTravelPx, gg.maxConeAngleDeg,
                                    it, gg.glooReversalEnabled, gg.glooReversalPx, gg.glooReversalVelPxS, gg.glooReversalMult
                                )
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

        // 2-Tab Interactive Curve Graph (Hipfire Velocity->Gain & Scope 2-Stage 0..100px)
        item(key = "curve_chart") {
            TouchCurveGraphCard(
                config = cfg,
                scopeActiveHint = uiState.sandboxScopeActive
            )
        }

        item(key = "bottom_spacer_zone") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InteractiveCombatSandboxViewport(
    uiState: TouchSwitchUiState,
    hudGuideBitmap: ImageBitmap?,
    onSandboxTap: (Float, Float, Float) -> Unit,
    onRecordSwipe: (
        startNormX: Float,
        startNormY: Float,
        points: List<SandboxPoint>,
        canvasWidthPx: Float,
        canvasHeightPx: Float,
        dxPx: Float,
        dyPx: Float,
        durationMs: Long
    ) -> Unit
) {
    val cfg = uiState.config
    val fz = cfg.fireZone
    val sc = cfg.scopeConfig
    val primary = MaterialTheme.colorScheme.primary
    val aspectRatio = 2.05f

    val livePoints = remember { mutableStateListOf<SandboxPoint>() }
    var dragStartOffset by remember { mutableStateOf(Offset.Zero) }
    var dragCurrentOffset by remember { mutableStateOf(Offset.Zero) }
    var dragStartTime by remember { mutableStateOf(0L) }
    var isSwipingNow by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CockpitWellSurface,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (uiState.sandboxScopeActive) ScopeAccentPurple else TelemetryCyan.copy(alpha = 0.7f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(RoundedCornerShape(16.dp))
                .testTag("landscape_viewport_canvas")
                .pointerInput(sc.enabled, sc.zoneCenterX, sc.zoneCenterY, sc.zoneRadius) {
                    detectTapGestures { pos ->
                        val nx = (pos.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val ny = (pos.y / size.height.toFloat()).coerceIn(0f, 1f)
                        val ar = size.width.toFloat() / size.height.toFloat().coerceAtLeast(1f)
                        onSandboxTap(nx, ny, ar)
                    }
                }
                .pointerInput(cfg, uiState.sandboxScopeActive) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val now = System.currentTimeMillis()
                            isSwipingNow = true
                            dragStartOffset = offset
                            dragCurrentOffset = offset
                            dragStartTime = now
                            livePoints.clear()
                            livePoints.add(
                                SandboxPoint(
                                    (offset.x / size.width.toFloat()).coerceIn(0f, 1f),
                                    (offset.y / size.height.toFloat()).coerceIn(0f, 1f),
                                    now
                                )
                            )
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val now = System.currentTimeMillis()
                            dragCurrentOffset += dragAmount
                            val nx = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            val ny = (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                            livePoints.add(SandboxPoint(nx, ny, now))
                            val dx = dragCurrentOffset.x - dragStartOffset.x
                            val dy = dragCurrentOffset.y - dragStartOffset.y
                            val dt = (now - dragStartTime).coerceAtLeast(16L)
                            onRecordSwipe(
                                (dragStartOffset.x / size.width.toFloat()).coerceIn(0f, 1f),
                                (dragStartOffset.y / size.height.toFloat()).coerceIn(0f, 1f),
                                livePoints.toList(),
                                size.width.toFloat(),
                                size.height.toFloat(),
                                dx,
                                dy,
                                dt
                            )
                        },
                        onDragEnd = { isSwipingNow = false },
                        onDragCancel = { isSwipingNow = false }
                    )
                }
        ) {
            if (hudGuideBitmap != null) {
                Image(
                    bitmap = hudGuideBitmap,
                    contentDescription = "Ảnh nền HUD tùy chỉnh",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.56f
                )
            } else if (uiState.uiSettings.showDefaultHudBackground) {
                Image(
                    painter = painterResource(id = R.drawable.img_hud_default),
                    contentDescription = "Ảnh nền HUD mặc định của bạn",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.56f
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Tactical grid
                val gridColor = Color.White.copy(alpha = 0.08f)
                for (i in 1..7) {
                    drawLine(gridColor, Offset(w * i / 8f, 0f), Offset(w * i / 8f, h), strokeWidth = 1f)
                }
                for (j in 1..3) {
                    drawLine(gridColor, Offset(0f, h * j / 4f), Offset(w, h * j / 4f), strokeWidth = 1f)
                }

                // Draw Move Joystick Zone (Green) & Jump Button Zone (Amber)
                val mvCenter = Offset(cfg.moveZone.centerX * w, cfg.moveZone.centerY * h)
                val mvRadiusPx = cfg.moveZone.radius * h
                drawCircle(StatusPassGreen.copy(alpha = 0.14f), radius = mvRadiusPx, center = mvCenter)
                drawCircle(StatusPassGreen.copy(alpha = 0.72f), radius = mvRadiusPx, center = mvCenter, style = Stroke(2.2f))

                val jpCenter = Offset(cfg.jumpZone.centerX * w, cfg.jumpZone.centerY * h)
                val jpRadiusPx = cfg.jumpZone.radius * h
                val isJumpingNow = uiState.sandboxKinematic3D.jumpPhase != JumpPhase.GROUNDED
                drawCircle(StatusWarnAmber.copy(alpha = if (isJumpingNow) 0.34f else 0.14f), radius = jpRadiusPx, center = jpCenter)
                drawCircle(StatusWarnAmber.copy(alpha = if (isJumpingNow) 1f else 0.72f), radius = jpRadiusPx, center = jpCenter, style = Stroke(if (isJumpingNow) 3.5f else 2.2f))

                // Draw Scope 2X Zone (Purple) — tap inside to toggle Scope Headshot Mode!
                if (sc.enabled) {
                    val scCenter = Offset(sc.zoneCenterX * w, sc.zoneCenterY * h)
                    val scRadiusPx = sc.zoneRadius * h
                    val isLit = uiState.sandboxScopeActive
                    drawCircle(
                        color = ScopeAccentPurple.copy(alpha = if (isLit) 0.34f else 0.14f),
                        radius = scRadiusPx,
                        center = scCenter
                    )
                    drawCircle(
                        color = if (isLit) ScopeAccentPurple else ScopeAccentPurple.copy(alpha = 0.7f),
                        radius = scRadiusPx,
                        center = scCenter,
                        style = Stroke(if (isLit) 4f else 2.2f)
                    )
                    drawLine(ScopeAccentPurple, Offset(scCenter.x - 10f, scCenter.y), Offset(scCenter.x + 10f, scCenter.y), 2f)
                    drawLine(ScopeAccentPurple, Offset(scCenter.x, scCenter.y - 10f), Offset(scCenter.x, scCenter.y + 10f), 2f)
                }

                // Draw Fire Zone (Gold) + Gesture Cone
                val fzCenter = Offset(fz.centerX * w, fz.centerY * h)
                val fzRadiusPx = fz.radius * h
                if (cfg.gestureGate.enabled) {
                    val coneDeg = if (cfg.strafeMode) maxOf(cfg.gestureGate.maxConeAngleDeg, 60f) else cfg.gestureGate.maxConeAngleDeg
                    val coneLen = h * 0.42f
                    val leftRad = Math.toRadians(-90.0 - coneDeg)
                    val rightRad = Math.toRadians(-90.0 + coneDeg)
                    val leftTip = Offset(fzCenter.x + (cos(leftRad) * coneLen).toFloat(), fzCenter.y + (sin(leftRad) * coneLen).toFloat())
                    val rightTip = Offset(fzCenter.x + (cos(rightRad) * coneLen).toFloat(), fzCenter.y + (sin(rightRad) * coneLen).toFloat())
                    val conePath = Path().apply {
                        moveTo(fzCenter.x, fzCenter.y)
                        lineTo(leftTip.x, leftTip.y)
                        lineTo(rightTip.x, rightTip.y)
                        close()
                    }
                    drawPath(conePath, color = TelemetryCyan.copy(alpha = 0.08f))
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    drawLine(TelemetryCyan.copy(alpha = 0.5f), fzCenter, leftTip, strokeWidth = 1.8f, pathEffect = dash)
                    drawLine(TelemetryCyan.copy(alpha = 0.5f), fzCenter, rightTip, strokeWidth = 1.8f, pathEffect = dash)
                }

                val zoneColor = if (fz.enabled) primary else Color.Gray
                drawCircle(zoneColor.copy(alpha = 0.22f), radius = fzRadiusPx, center = fzCenter)
                drawCircle(zoneColor, radius = fzRadiusPx, center = fzCenter, style = Stroke(3.2f))
                drawCircle(zoneColor, radius = 5f, center = fzCenter)

                // Draw 4-State Real-Combat Swipe Trajectory
                val pathToDraw = if (isSwipingNow && livePoints.size >= 2) livePoints.toList() else uiState.sandbox.path
                val eval = uiState.sandbox.gateEval
                val peakIdx = uiState.sandbox.peakIndex
                val valleyIdx = uiState.sandbox.valleyIndex

                if (pathToDraw.size >= 2) {
                    val mainUpColor = if (eval.isScopeShotActive) ScopeAccentPurple else StatusPassGreen
                    when {
                        eval.isContinuousGlooReversal && peakIdx in 1 until pathToDraw.size - 1 -> {
                            val upPath = Path().apply {
                                moveTo(pathToDraw[0].normX * w, pathToDraw[0].normY * h)
                                for (i in 1..peakIdx) lineTo(pathToDraw[i].normX * w, pathToDraw[i].normY * h)
                            }
                            drawPath(upPath, mainUpColor, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                            val downPath = Path().apply {
                                moveTo(pathToDraw[peakIdx].normX * w, pathToDraw[peakIdx].normY * h)
                                for (i in (peakIdx + 1) until pathToDraw.size) lineTo(pathToDraw[i].normX * w, pathToDraw[i].normY * h)
                            }
                            drawPath(downPath, TelemetryCyan, style = Stroke(7.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                            val peakPt = Offset(pathToDraw[peakIdx].normX * w, pathToDraw[peakIdx].normY * h)
                            drawCircle(StatusWarnAmber.copy(alpha = 0.35f), radius = 16f, center = peakPt)
                            drawCircle(StatusWarnAmber, radius = 7f, center = peakPt)
                        }
                        eval.isJDragHook && valleyIdx in 1 until pathToDraw.size - 1 -> {
                            // Orange initial dip to valley pivot -> Green/Purple upward hook
                            val dipPath = Path().apply {
                                moveTo(pathToDraw[0].normX * w, pathToDraw[0].normY * h)
                                for (i in 1..valleyIdx) lineTo(pathToDraw[i].normX * w, pathToDraw[i].normY * h)
                            }
                            drawPath(dipPath, JDragDipOrange, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                            val hookPath = Path().apply {
                                moveTo(pathToDraw[valleyIdx].normX * w, pathToDraw[valleyIdx].normY * h)
                                for (i in (valleyIdx + 1) until pathToDraw.size) lineTo(pathToDraw[i].normX * w, pathToDraw[i].normY * h)
                            }
                            drawPath(hookPath, mainUpColor, style = Stroke(7f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                            val valleyPt = Offset(pathToDraw[valleyIdx].normX * w, pathToDraw[valleyIdx].normY * h)
                            drawCircle(JDragDipOrange.copy(alpha = 0.38f), radius = 16f, center = valleyPt)
                            drawCircle(Color.White, radius = 6f, center = valleyPt)
                        }
                        else -> {
                            val trailColor = when {
                                eval.isScopeShotActive -> ScopeAccentPurple
                                eval.dualGateActive -> StatusPassGreen
                                eval.isGlooDownBypass -> TelemetryCyan
                                else -> StatusWarnAmber
                            }
                            val trailPath = Path().apply {
                                moveTo(pathToDraw.first().normX * w, pathToDraw.first().normY * h)
                                for (i in 1 until pathToDraw.size) lineTo(pathToDraw[i].normX * w, pathToDraw[i].normY * h)
                            }
                            drawPath(trailPath, trailColor, style = Stroke(6.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                    drawCircle(
                        color = Color.White,
                        radius = 6f,
                        center = Offset(pathToDraw.first().normX * w, pathToDraw.first().normY * h)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.72f)
            ) {
                Text(
                    text = if (uiState.sandboxScopeActive) {
                        "ỐNG NGẮM 2X BẬT · Vuốt Nút Bắn (Tím) · Chạm 2X / Kéo keo để tắt"
                    } else {
                        "Chạm 2X (Tím) bật ngắm · Vuốt J-Drag (Cam→Xanh) hoặc Lên→Keo (Cyan)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uiState.sandboxScopeActive) ScopeAccentPurple else Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ConditionStatusChip(
    title: String,
    passed: Boolean,
    waiting: Boolean,
    overrideAccent: Color? = null,
    modifier: Modifier = Modifier
) {
    val color = overrideAccent ?: when {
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
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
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
                color = accent,
                maxLines = 1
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

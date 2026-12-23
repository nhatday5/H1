package com.example.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.engine.TouchCurveEngine
import com.example.model.CalibrationTarget
import com.example.model.FireZoneConfig
import com.example.model.HudButtonZone
import com.example.model.ScopeModeConfig
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan

val ScopeAccentPurple = Color(0xFFB366FF)

@Composable
fun FullScreenFireZoneCalibratorDialog(
    fireZone: FireZoneConfig,
    scopeConfig: ScopeModeConfig,
    moveZone: HudButtonZone,
    jumpZone: HudButtonZone,
    activeTarget: CalibrationTarget,
    showDefaultHudBackground: Boolean,
    hudGuideBitmap: ImageBitmap?,
    onSelectTarget: (CalibrationTarget) -> Unit,
    onMoveCenter: (Float, Float) -> Unit,
    onChangeRadius: (Float) -> Unit,
    onNudge: (Float, Float) -> Unit,
    onThreeTapComplete: (List<Pair<Float, Float>>, Float) -> Unit,
    onApplyPreset: (String, Float, Float, Float) -> Unit,
    onToggleDefaultHud: (Boolean) -> Unit,
    onPickHudImage: () -> Unit,
    onDismiss: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val activeColor = when (activeTarget) {
        CalibrationTarget.FIRE_BUTTON -> primary
        CalibrationTarget.SCOPE_BUTTON -> ScopeAccentPurple
        CalibrationTarget.MOVE_JOYSTICK -> StatusPassGreen
        CalibrationTarget.JUMP_BUTTON -> StatusWarnAmber
    }
    val activeCx = when (activeTarget) {
        CalibrationTarget.FIRE_BUTTON -> fireZone.centerX
        CalibrationTarget.SCOPE_BUTTON -> scopeConfig.zoneCenterX
        CalibrationTarget.MOVE_JOYSTICK -> moveZone.centerX
        CalibrationTarget.JUMP_BUTTON -> jumpZone.centerX
    }
    val activeCy = when (activeTarget) {
        CalibrationTarget.FIRE_BUTTON -> fireZone.centerY
        CalibrationTarget.SCOPE_BUTTON -> scopeConfig.zoneCenterY
        CalibrationTarget.MOVE_JOYSTICK -> moveZone.centerY
        CalibrationTarget.JUMP_BUTTON -> jumpZone.centerY
    }
    val activeRadius = when (activeTarget) {
        CalibrationTarget.FIRE_BUTTON -> fireZone.radius
        CalibrationTarget.SCOPE_BUTTON -> scopeConfig.zoneRadius
        CalibrationTarget.MOVE_JOYSTICK -> moveZone.radius
        CalibrationTarget.JUMP_BUTTON -> jumpZone.radius
    }

    val aspectRatio = 2.05f
    var threeTapMode by remember { mutableStateOf(false) }
    var fineStep by remember { mutableStateOf(true) }
    val tapSamples = remember { mutableStateListOf<Pair<Float, Float>>() }
    val stepDelta = if (fineStep) 0.005f else 0.020f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("close_fullscreen_calibrator")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Đóng căn toàn màn hình")
                        }
                        Column {
                            Text(
                                text = "Căn ${activeTarget.label} · Khóa cuộn",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            val pxX = (activeCx * TouchCurveEngine.REF_LANDSCAPE_W).toInt()
                            val pxY = (activeCy * TouchCurveEngine.REF_LANDSCAPE_H).toInt()
                            Text(
                                text = "X=${TouchCurveEngine.fmt(activeCx * 100f, 1)}% · Y=${TouchCurveEngine.fmt(activeCy * 100f, 1)}% ($pxX, $pxY)",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = activeColor
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("done_fullscreen_calibrator"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = activeColor)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Xong", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // 4-Target selector (2x2 grid, 48dp height): Nút Bắn · Nút Ngắm 2X · Di Chuyển · Nút Nhảy
                val targetRows = listOf(
                    listOf(CalibrationTarget.FIRE_BUTTON, CalibrationTarget.SCOPE_BUTTON),
                    listOf(CalibrationTarget.MOVE_JOYSTICK, CalibrationTarget.JUMP_BUTTON)
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    targetRows.forEach { rowTargets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowTargets.forEach { target ->
                                val selected = target == activeTarget
                                val chipColor = when (target) {
                                    CalibrationTarget.FIRE_BUTTON -> primary
                                    CalibrationTarget.SCOPE_BUTTON -> ScopeAccentPurple
                                    CalibrationTarget.MOVE_JOYSTICK -> StatusPassGreen
                                    CalibrationTarget.JUMP_BUTTON -> StatusWarnAmber
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            tapSamples.clear()
                                            onSelectTarget(target)
                                        }
                                        .testTag("cal_target_${target.name.lowercase()}"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) chipColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.2.dp, if (selected) chipColor else MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (target == CalibrationTarget.SCOPE_BUTTON) Icons.Default.CenterFocusStrong else Icons.Default.MyLocation,
                                            contentDescription = null,
                                            tint = if (selected) chipColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = target.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) chipColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Mode pills: Free Drag vs 3-Tap Auto-Learn + HUD Visibility/Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !threeTapMode,
                        onClick = {
                            threeTapMode = false
                            tapSamples.clear()
                        },
                        label = { Text("Kéo tự do", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("cal_mode_drag"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeColor.copy(alpha = 0.22f),
                            selectedLabelColor = activeColor
                        )
                    )
                    FilterChip(
                        selected = threeTapMode,
                        onClick = {
                            threeTapMode = true
                            tapSamples.clear()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(15.dp))
                        },
                        label = {
                            Text(
                                if (threeTapMode) "3 chạm (${tapSamples.size}/3)" else "Tự học 3 chạm",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("cal_mode_3tap"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusPassGreen.copy(alpha = 0.22f),
                            selectedLabelColor = StatusPassGreen
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = { onToggleDefaultHud(!showDefaultHudBackground) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .testTag("fullscreen_toggle_hud_bg")
                    ) {
                        Icon(
                            imageVector = if (showDefaultHudBackground) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Bật hoặc ẩn ảnh HUD mẫu",
                            tint = activeColor
                        )
                    }
                    IconButton(
                        onClick = onPickHudImage,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, activeColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .testTag("fullscreen_pick_hud")
                    ) {
                        Icon(Icons.Default.Image, contentDescription = "Đổi ảnh HUD khác", tint = activeColor)
                    }
                }

                // Scroll-locked large Dual-Zone interactive viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(aspectRatio)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF060A13))
                            .border(
                                1.5.dp,
                                if (threeTapMode) StatusPassGreen else activeColor,
                                RoundedCornerShape(16.dp)
                            )
                            .testTag("fullscreen_calibrator_canvas")
                            .pointerInput(threeTapMode, activeTarget) {
                                detectTapGestures { pos ->
                                    val nx = (pos.x / size.width.toFloat()).coerceIn(0.04f, 0.96f)
                                    val ny = (pos.y / size.height.toFloat()).coerceIn(0.06f, 0.96f)
                                    if (threeTapMode) {
                                        tapSamples.add(nx to ny)
                                        if (tapSamples.size >= 3) {
                                            val result = tapSamples.toList()
                                            tapSamples.clear()
                                            threeTapMode = false
                                            onThreeTapComplete(
                                                result,
                                                size.width.toFloat() / size.height.toFloat().coerceAtLeast(1f)
                                            )
                                        }
                                    } else {
                                        onMoveCenter(nx, ny)
                                    }
                                }
                            }
                            .pointerInput(threeTapMode, activeTarget) {
                                if (!threeTapMode) {
                                    detectDragGestures { change, _ ->
                                        change.consume()
                                        val nx = (change.position.x / size.width.toFloat()).coerceIn(0.04f, 0.96f)
                                        val ny = (change.position.y / size.height.toFloat()).coerceIn(0.06f, 0.96f)
                                        onMoveCenter(nx, ny)
                                    }
                                }
                            }
                    ) {
                        // Show custom picked HUD image OR user's bundled default HUD screenshot
                        if (hudGuideBitmap != null) {
                            Image(
                                bitmap = hudGuideBitmap,
                                contentDescription = "Ảnh HUD tùy chỉnh",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                alpha = 0.62f
                            )
                        } else if (showDefaultHudBackground) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hud_default),
                                contentDescription = "Ảnh HUD mặc định của bạn",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                alpha = 0.62f
                            )
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            val gridColor = Color.White.copy(alpha = 0.10f)
                            for (i in 1..9) {
                                drawLine(gridColor, Offset(w * i / 10f, 0f), Offset(w * i / 10f, h), 1f)
                            }
                            for (j in 1..4) {
                                drawLine(gridColor, Offset(0f, h * j / 5f), Offset(w, h * j / 5f), 1f)
                            }

                            val guideDash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                            // Draw Move Joystick Zone (Green)
                            val mvCenter = Offset(moveZone.centerX * w, moveZone.centerY * h)
                            val mvRadiusPx = moveZone.radius * h
                            val mvActive = activeTarget == CalibrationTarget.MOVE_JOYSTICK
                            drawCircle(StatusPassGreen.copy(alpha = if (mvActive) 0.26f else 0.11f), mvRadiusPx, mvCenter)
                            drawCircle(StatusPassGreen.copy(alpha = if (mvActive) 1f else 0.55f), mvRadiusPx, mvCenter, style = Stroke(if (mvActive) 3.5f else 2f))
                            drawCircle(Color.White.copy(alpha = if (mvActive) 1f else 0.5f), 4.5f, mvCenter)

                            // Draw Jump Button Zone (Amber/Gold — yellow when jumping in HUD)
                            val jpCenter = Offset(jumpZone.centerX * w, jumpZone.centerY * h)
                            val jpRadiusPx = jumpZone.radius * h
                            val jpActive = activeTarget == CalibrationTarget.JUMP_BUTTON
                            drawCircle(StatusWarnAmber.copy(alpha = if (jpActive) 0.28f else 0.12f), jpRadiusPx, jpCenter)
                            drawCircle(StatusWarnAmber.copy(alpha = if (jpActive) 1f else 0.55f), jpRadiusPx, jpCenter, style = Stroke(if (jpActive) 3.5f else 2f))
                            drawCircle(Color.White.copy(alpha = if (jpActive) 1f else 0.5f), 4.5f, jpCenter)

                            // Draw Scope 2X Zone (Purple)
                            val scCenter = Offset(scopeConfig.zoneCenterX * w, scopeConfig.zoneCenterY * h)
                            val scRadiusPx = scopeConfig.zoneRadius * h
                            val scActive = activeTarget == CalibrationTarget.SCOPE_BUTTON
                            drawCircle(ScopeAccentPurple.copy(alpha = if (scActive) 0.25f else 0.12f), scRadiusPx, scCenter)
                            drawCircle(ScopeAccentPurple.copy(alpha = if (scActive) 1f else 0.55f), scRadiusPx, scCenter, style = Stroke(if (scActive) 3.5f else 2f))
                            drawCircle(Color.White.copy(alpha = if (scActive) 1f else 0.5f), 4.5f, scCenter)

                            // Draw Fire Zone (Primary)
                            val fzCenter = Offset(fireZone.centerX * w, fireZone.centerY * h)
                            val fzRadiusPx = fireZone.radius * h
                            val fzActive = activeTarget == CalibrationTarget.FIRE_BUTTON
                            drawCircle(primary.copy(alpha = if (fzActive) 0.25f else 0.12f), fzRadiusPx, fzCenter)
                            drawCircle(primary.copy(alpha = if (fzActive) 1f else 0.55f), fzRadiusPx, fzCenter, style = Stroke(if (fzActive) 3.5f else 2f))
                            drawCircle(Color.White.copy(alpha = if (fzActive) 1f else 0.5f), 4.5f, fzCenter)

                            // Full-span alignment crosshairs on whichever zone is currently selected
                            val targetCenter = when (activeTarget) {
                                CalibrationTarget.FIRE_BUTTON -> fzCenter
                                CalibrationTarget.SCOPE_BUTTON -> scCenter
                                CalibrationTarget.MOVE_JOYSTICK -> mvCenter
                                CalibrationTarget.JUMP_BUTTON -> jpCenter
                            }
                            drawLine(activeColor.copy(alpha = 0.65f), Offset(0f, targetCenter.y), Offset(w, targetCenter.y), 1.5f, pathEffect = guideDash)
                            drawLine(activeColor.copy(alpha = 0.65f), Offset(targetCenter.x, 0f), Offset(targetCenter.x, h), 1.5f, pathEffect = guideDash)

                            // Draw 3-Tap recorded markers
                            tapSamples.forEach { (tx, ty) ->
                                val pt = Offset(tx * w, ty * h)
                                drawCircle(StatusPassGreen.copy(alpha = 0.35f), radius = 18f, center = pt)
                                drawCircle(StatusPassGreen, radius = 7f, center = pt)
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
                                text = if (threeTapMode) {
                                    "Chạm 3 lần lên ${activeTarget.label} (${tapSamples.size}/3)"
                                } else {
                                    "Đang căn: ${activeTarget.label} · Kéo hoặc dùng D-Pad"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (threeTapMode) StatusPassGreen else Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Bottom Precision Control Deck: D-Pad + X/Y/Radius sliders + Quick Presets
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                DPadKey(
                                    icon = Icons.Default.KeyboardArrowUp,
                                    desc = "Dịch lên",
                                    tag = "dpad_up",
                                    onClick = { onNudge(0f, -stepDelta) }
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    DPadKey(
                                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        desc = "Dịch trái",
                                        tag = "dpad_left",
                                        onClick = { onNudge(-stepDelta, 0f) }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(activeColor.copy(alpha = 0.18f))
                                            .clickable { fineStep = !fineStep }
                                            .testTag("dpad_step_toggle"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (fineStep) "0.5%" else "2%",
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = activeColor
                                        )
                                    }
                                    DPadKey(
                                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        desc = "Dịch phải",
                                        tag = "dpad_right",
                                        onClick = { onNudge(stepDelta, 0f) }
                                    )
                                }
                                DPadKey(
                                    icon = Icons.Default.KeyboardArrowDown,
                                    desc = "Dịch xuống",
                                    tag = "dpad_down",
                                    onClick = { onNudge(0f, stepDelta) }
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                CompactCoordSlider(
                                    label = "Ngang X (${activeTarget.label})",
                                    valueText = "${TouchCurveEngine.fmt(activeCx * 100f, 1)}%",
                                    value = activeCx,
                                    range = 0.04f..0.96f,
                                    accent = activeColor,
                                    onChange = { onMoveCenter(it, activeCy) }
                                )
                                CompactCoordSlider(
                                    label = "Dọc Y (${activeTarget.label})",
                                    valueText = "${TouchCurveEngine.fmt(activeCy * 100f, 1)}%",
                                    value = activeCy,
                                    range = 0.06f..0.96f,
                                    accent = activeColor,
                                    onChange = { onMoveCenter(activeCx, it) }
                                )
                                CompactCoordSlider(
                                    label = "Bán kính R",
                                    valueText = "${TouchCurveEngine.fmt(activeRadius * 100f, 1)}%",
                                    value = activeRadius,
                                    range = 0.05f..0.24f,
                                    accent = TelemetryCyan,
                                    onChange = onChangeRadius
                                )
                            }
                        }

                        // Target-aware quick presets for all 4 HUD zones
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            when (activeTarget) {
                                CalibrationTarget.FIRE_BUTTON -> {
                                    FilterChip(
                                        selected = fireZone.centerX in 0.80f..0.83f && fireZone.centerY in 0.89f..0.94f,
                                        onClick = { onApplyPreset("Nút Bắn HUD của bạn", 0.815f, 0.915f, 0.115f) },
                                        label = { Text("HUD của bạn", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = primary.copy(alpha = 0.2f),
                                            selectedLabelColor = primary
                                        )
                                    )
                                    FilterChip(
                                        selected = fireZone.centerX in 0.82f..0.86f && fireZone.centerY in 0.71f..0.77f,
                                        onClick = { onApplyPreset("Chuẩn phải", 0.840f, 0.740f, 0.110f) },
                                        label = { Text("Chuẩn phải", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = primary.copy(alpha = 0.2f),
                                            selectedLabelColor = primary
                                        )
                                    )
                                    FilterChip(
                                        selected = fireZone.centerX in 0.31f..0.37f && fireZone.centerY in 0.84f..0.92f,
                                        onClick = { onApplyPreset("Nút phụ trái", 0.340f, 0.880f, 0.100f) },
                                        label = { Text("Nút trái", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = primary.copy(alpha = 0.2f),
                                            selectedLabelColor = primary
                                        )
                                    )
                                }
                                CalibrationTarget.SCOPE_BUTTON -> {
                                    FilterChip(
                                        selected = scopeConfig.zoneCenterX in 0.22f..0.27f && scopeConfig.zoneCenterY in 0.14f..0.20f,
                                        onClick = { onApplyPreset("Nút 2X HUD của bạn", 0.245f, 0.165f, 0.135f) },
                                        label = { Text("Nút 2X HUD bạn", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ScopeAccentPurple.copy(alpha = 0.2f),
                                            selectedLabelColor = ScopeAccentPurple
                                        )
                                    )
                                    FilterChip(
                                        selected = scopeConfig.zoneCenterX in 0.86f..0.95f && scopeConfig.zoneCenterY in 0.36f..0.48f,
                                        onClick = { onApplyPreset("Ngắm phải chuẩn", 0.910f, 0.420f, 0.110f) },
                                        label = { Text("Ngắm phải mặc định", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ScopeAccentPurple.copy(alpha = 0.2f),
                                            selectedLabelColor = ScopeAccentPurple
                                        )
                                    )
                                }
                                CalibrationTarget.MOVE_JOYSTICK -> {
                                    FilterChip(
                                        selected = moveZone.centerX in 0.13f..0.18f && moveZone.centerY in 0.69f..0.76f,
                                        onClick = { onApplyPreset("Joystick HUD của bạn", 0.155f, 0.725f, 0.145f) },
                                        label = { Text("Joystick HUD bạn", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = StatusPassGreen.copy(alpha = 0.2f),
                                            selectedLabelColor = StatusPassGreen
                                        )
                                    )
                                    FilterChip(
                                        selected = moveZone.centerX in 0.10f..0.14f && moveZone.centerY in 0.76f..0.85f,
                                        onClick = { onApplyPreset("Joystick góc trái dưới", 0.120f, 0.800f, 0.140f) },
                                        label = { Text("Trái dưới mặc định", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = StatusPassGreen.copy(alpha = 0.2f),
                                            selectedLabelColor = StatusPassGreen
                                        )
                                    )
                                }
                                CalibrationTarget.JUMP_BUTTON -> {
                                    FilterChip(
                                        selected = jumpZone.centerX in 0.06f..0.11f && jumpZone.centerY in 0.14f..0.20f,
                                        onClick = { onApplyPreset("Nút Nhảy HUD của bạn", 0.085f, 0.165f, 0.115f) },
                                        label = { Text("Nút Nhảy HUD bạn", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = StatusWarnAmber.copy(alpha = 0.2f),
                                            selectedLabelColor = StatusWarnAmber
                                        )
                                    )
                                    FilterChip(
                                        selected = jumpZone.centerX in 0.88f..0.95f && jumpZone.centerY in 0.56f..0.66f,
                                        onClick = { onApplyPreset("Nút Nhảy phải chuẩn", 0.915f, 0.610f, 0.105f) },
                                        label = { Text("Nhảy phải mặc định", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = StatusWarnAmber.copy(alpha = 0.2f),
                                            selectedLabelColor = StatusWarnAmber
                                        )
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

@Composable
private fun DPadKey(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    tag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CompactCoordSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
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
                text = valueText,
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.height(28.dp),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
    }
}

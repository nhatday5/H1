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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.engine.TouchCurveEngine
import com.example.model.FireZoneConfig
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.TelemetryCyan

@Composable
fun FullScreenFireZoneCalibratorDialog(
    fireZone: FireZoneConfig,
    hudGuideBitmap: ImageBitmap?,
    onMoveCenter: (Float, Float) -> Unit,
    onChangeRadius: (Float) -> Unit,
    onNudge: (Float, Float) -> Unit,
    onThreeTapComplete: (List<Pair<Float, Float>>, Float) -> Unit,
    onApplyPreset: (String, Float, Float, Float) -> Unit,
    onPickHudImage: () -> Unit,
    onDismiss: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                text = "Căn Vùng Nút Bắn · Khóa cuộn",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            val pxX = (fireZone.centerX * TouchCurveEngine.REF_LANDSCAPE_W).toInt()
                            val pxY = (fireZone.centerY * TouchCurveEngine.REF_LANDSCAPE_H).toInt()
                            Text(
                                text = "X=${TouchCurveEngine.fmt(fireZone.centerX * 100f, 1)}% · Y=${TouchCurveEngine.fmt(fireZone.centerY * 100f, 1)}% ($pxX, $pxY)",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = primary
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("done_fullscreen_calibrator"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primary)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Xong", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Mode pills: Free Drag vs 3-Tap Auto-Learn + HUD Photo button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !threeTapMode,
                        onClick = {
                            threeTapMode = false
                            tapSamples.clear()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Kéo & Chạm trực tiếp", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("cal_mode_drag"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primary.copy(alpha = 0.22f),
                            selectedLabelColor = primary
                        )
                    )
                    FilterChip(
                        selected = threeTapMode,
                        onClick = {
                            threeTapMode = true
                            tapSamples.clear()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(
                                if (threeTapMode) "Tự học 3 chạm (${tapSamples.size}/3)" else "Tự học 3 chạm",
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
                        onClick = onPickHudImage,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .testTag("fullscreen_pick_hud")
                    ) {
                        Icon(Icons.Default.Image, contentDescription = "Chọn ảnh HUD mẫu", tint = primary)
                    }
                }

                // Scroll-locked large interactive viewport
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
                                if (threeTapMode) StatusPassGreen else primary,
                                RoundedCornerShape(16.dp)
                            )
                            .testTag("fullscreen_calibrator_canvas")
                            .pointerInput(threeTapMode) {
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
                            .pointerInput(threeTapMode) {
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
                        if (hudGuideBitmap != null) {
                            Image(
                                bitmap = hudGuideBitmap,
                                contentDescription = "Ảnh HUD mẫu",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                alpha = 0.55f
                            )
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Fine technical coordinate grid
                            val gridColor = Color.White.copy(alpha = 0.10f)
                            for (i in 1..9) {
                                drawLine(gridColor, Offset(w * i / 10f, 0f), Offset(w * i / 10f, h), 1f)
                            }
                            for (j in 1..4) {
                                drawLine(gridColor, Offset(0f, h * j / 5f), Offset(w, h * j / 5f), 1f)
                            }

                            val fzCenter = Offset(fireZone.centerX * w, fireZone.centerY * h)
                            val fzRadiusPx = fireZone.radius * h

                            // Full-span alignment crosshairs passing through Fire Zone center
                            val guideDash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            drawLine(
                                color = primary.copy(alpha = 0.55f),
                                start = Offset(0f, fzCenter.y),
                                end = Offset(w, fzCenter.y),
                                strokeWidth = 1.5f,
                                pathEffect = guideDash
                            )
                            drawLine(
                                color = primary.copy(alpha = 0.55f),
                                start = Offset(fzCenter.x, 0f),
                                end = Offset(fzCenter.x, h),
                                strokeWidth = 1.5f,
                                pathEffect = guideDash
                            )

                            // Fire Zone glowing target circle
                            drawCircle(
                                color = primary.copy(alpha = 0.22f),
                                radius = fzRadiusPx,
                                center = fzCenter
                            )
                            drawCircle(
                                color = primary,
                                radius = fzRadiusPx,
                                center = fzCenter,
                                style = Stroke(width = 3.5f)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5f,
                                center = fzCenter
                            )

                            // Draw 3-Tap recorded markers
                            tapSamples.forEach { (tx, ty) ->
                                val pt = Offset(tx * w, ty * h)
                                drawCircle(StatusPassGreen.copy(alpha = 0.35f), radius = 18f, center = pt)
                                drawCircle(StatusPassGreen, radius = 7f, center = pt)
                            }
                        }

                        // Floating status hint
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.72f)
                        ) {
                            Text(
                                text = if (threeTapMode) {
                                    "Chạm đúng vị trí nút bắn (${tapSamples.size}/3 lần)"
                                } else {
                                    "Chạm hoặc kéo tự do · Khóa cuộn hoàn toàn"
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Tactile D-Pad cluster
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
                                        icon = Icons.Default.KeyboardArrowLeft,
                                        desc = "Dịch trái",
                                        tag = "dpad_left",
                                        onClick = { onNudge(-stepDelta, 0f) }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(primary.copy(alpha = 0.16f))
                                            .clickable { fineStep = !fineStep }
                                            .testTag("dpad_step_toggle"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (fineStep) "0.5%" else "2%",
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = primary
                                        )
                                    }
                                    DPadKey(
                                        icon = Icons.Default.KeyboardArrowRight,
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

                            // Direct X / Y / Radius sliders
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                CompactCoordSlider(
                                    label = "Ngang X",
                                    valueText = "${TouchCurveEngine.fmt(fireZone.centerX * 100f, 1)}%",
                                    value = fireZone.centerX,
                                    range = 0.04f..0.96f,
                                    accent = primary,
                                    onChange = { onMoveCenter(it, fireZone.centerY) }
                                )
                                CompactCoordSlider(
                                    label = "Dọc Y",
                                    valueText = "${TouchCurveEngine.fmt(fireZone.centerY * 100f, 1)}%",
                                    value = fireZone.centerY,
                                    range = 0.06f..0.96f,
                                    accent = primary,
                                    onChange = { onMoveCenter(fireZone.centerX, it) }
                                )
                                CompactCoordSlider(
                                    label = "Bán kính R",
                                    valueText = "${TouchCurveEngine.fmt(fireZone.radius * 100f, 1)}%",
                                    value = fireZone.radius,
                                    range = 0.05f..0.22f,
                                    accent = TelemetryCyan,
                                    onChange = onChangeRadius
                                )
                            }
                        }

                        // Quick presets strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = fireZone.centerX in 0.80f..0.83f && fireZone.centerY in 0.89f..0.94f,
                                onClick = { onApplyPreset("HUD dưới phải", 0.815f, 0.915f, 0.115f) },
                                label = { Text("HUD dưới phải", style = MaterialTheme.typography.labelSmall) },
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

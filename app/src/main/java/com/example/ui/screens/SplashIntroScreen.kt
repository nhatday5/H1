package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CreatorBylinePill
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonIndigo
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.TelemetryCyan
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Minimalist Luxury Hardware Splash Screen (Obsidian Carbon Precision — Zero Raster Images).
 * Displays a live mathematical Stribeck-Jerk touch waveform inside a precision vector reticle,
 * razor-thin progress telemetry, skip action, and prominent "by @nhatday05" signature.
 */
@Composable
fun SplashIntroScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var targetProgress by remember { mutableFloatStateOf(0f) }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "splash_instrument")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    LaunchedEffect(Unit) {
        targetProgress = 1f
        delay(2000L)
        onFinished()
    }

    val pct = (progress * 100f).toInt().coerceIn(0, 100)
    val bootMessage = when {
        pct < 38 -> "Khởi tạo lõi Stribeck-Jerk F1..."
        pct < 78 -> "Đồng bộ 4 thanh chính & 59 khóa cảm ứng..."
        else -> "Sẵn sàng · TouchSwitch Studio"
    }

    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07080D))
            .drawBehind {
                val w = size.width
                val h = size.height

                // Subtle centered studio top spotlight
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.14f),
                            TelemetryCyan.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.38f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.5f, h * 0.38f)
                )

                // Engineering micro-dot matrix
                val step = 26.dp.toPx()
                val r = 0.85.dp.toPx()
                val dotColor = Color.White.copy(alpha = 0.045f)
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        drawCircle(color = dotColor, radius = r, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
            .clickable(onClick = onFinished)
            .testTag("splash_intro_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Minimal Edition Tag + Ghost Skip Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (pct >= 95) StatusPassGreen else TelemetryCyan)
                    )
                    Text(
                        text = "HYPER V8 · ENGINE",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF94A3B8)
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onFinished)
                        .testTag("splash_skip_button"),
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF131622),
                    border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Vào ngay",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFE2E8F0)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Vào ứng dụng ngay",
                            tint = Color(0xFFE2E8F0),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            // Centerpiece: Precision Vector Reticle & Live Touch Acceleration Curve
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Canvas(modifier = Modifier.size(164.dp)) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val outerR = size.minDimension * 0.46f
                    val innerR = size.minDimension * 0.34f

                    // Outer architectural hairline circle
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = outerR,
                        center = c,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Subtle inner dashed/solid ring
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = innerR,
                        center = c,
                        style = Stroke(width = 0.85.dp.toPx())
                    )

                    // Cardinal precision reticle ticks
                    val tickLen = 8.dp.toPx()
                    val tickColor = Color.White.copy(alpha = 0.28f)
                    drawLine(tickColor, Offset(c.x, c.y - outerR - 4.dp.toPx()), Offset(c.x, c.y - outerR + tickLen), 1.2.dp.toPx())
                    drawLine(tickColor, Offset(c.x, c.y + outerR - tickLen), Offset(c.x, c.y + outerR + 4.dp.toPx()), 1.2.dp.toPx())
                    drawLine(tickColor, Offset(c.x - outerR - 4.dp.toPx(), c.y), Offset(c.x - outerR + tickLen, c.y), 1.2.dp.toPx())
                    drawLine(tickColor, Offset(c.x + outerR - tickLen, c.y), Offset(c.x + outerR + 4.dp.toPx(), c.y), 1.2.dp.toPx())

                    // Rotating luminous precision sweep arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                NeonIndigo.copy(alpha = 0.65f),
                                TelemetryCyan.copy(alpha = 0.95f),
                                Color.Transparent
                            ),
                            center = c
                        ),
                        startAngle = orbitAngle,
                        sweepAngle = 115f,
                        useCenter = false,
                        topLeft = Offset(c.x - outerR, c.y - outerR),
                        size = Size(outerR * 2f, outerR * 2f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Live Stribeck-Jerk touch response curve drawn cleanly inside reticle
                    val curveW = innerR * 1.55f
                    val curveH = innerR * 0.90f
                    val startX = c.x - curveW / 2f
                    val baseY = c.y + curveH * 0.36f
                    val steps = 40
                    val visibleSteps = (steps * progress.coerceIn(0.08f, 1f)).toInt().coerceAtLeast(2)
                    val path = Path()
                    for (i in 0..visibleSteps) {
                        val t = i.toFloat() / steps.toFloat()
                        val x = startX + curveW * t
                        // Crisp Stribeck-Jerk F1 burst + steady sustain curve shape
                        val f1Bump = exp(-((t - 0.32f) * 6.5f) * ((t - 0.32f) * 6.5f)) * 0.55f
                        val lift = (1f - exp(-4.2f * t)) * 0.68f + f1Bump * 0.35f + sin(t * PI.toFloat()) * 0.05f
                        val y = baseY - (lift.coerceIn(0f, 1f) * curveH)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        brush = Brush.horizontalGradient(listOf(NeonIndigo, TelemetryCyan)),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Center pinpoint glow
                    drawCircle(
                        color = TelemetryCyan.copy(alpha = 0.20f * pulse),
                        radius = 7.dp.toPx(),
                        center = c
                    )
                    drawCircle(
                        color = TelemetryCyan,
                        radius = 2.6.dp.toPx(),
                        center = c
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "TouchSwitch",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 34.sp,
                            letterSpacing = (-0.8).sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF8FAFC)
                    )
                    Text(
                        text = "PRECISION AIM & SENSITIVITY STUDIO",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = Color(0xFF7B859E)
                    )
                }
            }

            // Bottom: Razor-thin Progress Telemetry + Minimalist Creator Signature
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bootMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9AA4BC),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$pct%",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF8FAFC)
                        )
                    }

                    // Razor-thin 3.dp hardware boot rail
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(NeonIndigo, TelemetryCyan)
                                    )
                                )
                        )
                    }
                }

                CreatorBylinePill(
                    modifier = Modifier.testTag("splash_creator_byline"),
                    showAvatar = false,
                    compact = false
                )
            }
        }
    }
}

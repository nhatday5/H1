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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CreatorBylinePill
import com.example.ui.theme.AmoledBackground
import com.example.ui.theme.CockpitPillSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.HyperViolet
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Esports Tactical Cockpit OLED Splash Screen (Pure #000000 Black — Zero Raster Images).
 * Plots a live dual-channel mathematical reticle (Hipfire v8 Cyan + Scope 2X Hyper Violet),
 * 48dp skip trigger, razor-thin telemetry progress rail, and prominent "by @nhatday05" badge.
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
            animation = tween(durationMillis = 4400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    LaunchedEffect(Unit) {
        targetProgress = 1f
        delay(1950L)
        onFinished()
    }

    val pct = (progress * 100f).toInt().coerceIn(0, 100)
    val bootMessage = when {
        pct < 38 -> "Khởi tạo nền v8 & ống ngắm 2X/4X siêu nhạy..."
        pct < 78 -> "Nạp 5 cặp đấu công thức A/B & 59 khóa cảm ứng..."
        else -> "Sẵn sàng · TouchSwitch Cockpit Pro"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBackground)
            .drawBehind {
                val w = size.width
                val h = size.height

                // Dual Esports zenith aura (Electric Cyan + Hyper Violet)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricCyan.copy(alpha = 0.13f),
                            HyperViolet.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.38f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.5f, h * 0.38f)
                )

                // Precision crosshair telemetry matrix
                val step = 32.dp.toPx()
                val arm = 2.dp.toPx()
                val tickColor = Color.White.copy(alpha = 0.05f)
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        drawLine(tickColor, Offset(x - arm, y), Offset(x + arm, y), 1f)
                        drawLine(tickColor, Offset(x, y - arm), Offset(x, y + arm), 1f)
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
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Cockpit Pro Edition Tag + 48dp Skip Button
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
                            .background(if (pct >= 95) StatusPassGreen else ElectricCyan)
                    )
                    Text(
                        text = "COCKPIT PRO · V8 + 2X MAX",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        fontWeight = FontWeight.Bold,
                        color = TextSecondaryDark
                    )
                }

                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onFinished)
                        .testTag("splash_skip_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = CockpitPillSurface,
                    border = BorderStroke(1.dp, GlassBorderLight)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Vào ngay",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimaryDark
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Vào ứng dụng ngay",
                            tint = ElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Centerpiece: Precision Vector Reticle & Dual Live Curves (Hipfire Cyan + Scope 2X Violet)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Canvas(modifier = Modifier.size(174.dp)) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val outerR = size.minDimension * 0.46f
                    val innerR = size.minDimension * 0.34f

                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f),
                        radius = outerR,
                        center = c,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = innerR,
                        center = c,
                        style = Stroke(width = 0.85.dp.toPx())
                    )

                    val tickLen = 9.dp.toPx()
                    val tickColor = ElectricCyan.copy(alpha = 0.45f)
                    drawLine(tickColor, Offset(c.x, c.y - outerR - 4.dp.toPx()), Offset(c.x, c.y - outerR + tickLen), 1.4.dp.toPx())
                    drawLine(tickColor, Offset(c.x, c.y + outerR - tickLen), Offset(c.x, c.y + outerR + 4.dp.toPx()), 1.4.dp.toPx())
                    drawLine(tickColor, Offset(c.x - outerR - 4.dp.toPx(), c.y), Offset(c.x - outerR + tickLen, c.y), 1.4.dp.toPx())
                    drawLine(tickColor, Offset(c.x + outerR - tickLen, c.y), Offset(c.x + outerR + 4.dp.toPx(), c.y), 1.4.dp.toPx())

                    // Rotating luminous Esports sweep arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                HyperViolet.copy(alpha = 0.78f),
                                ElectricCyan.copy(alpha = 0.98f),
                                Color.Transparent
                            ),
                            center = c
                        ),
                        startAngle = orbitAngle,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(c.x - outerR, c.y - outerR),
                        size = Size(outerR * 2f, outerR * 2f),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Dual curves inside reticle: Hipfire v8 (Cyan solid) + Scope 2X Max (Hyper Violet dashed)
                    val curveW = innerR * 1.56f
                    val curveH = innerR * 0.94f
                    val startX = c.x - curveW / 2f
                    val baseY = c.y + curveH * 0.38f
                    val steps = 40
                    val visibleSteps = (steps * progress.coerceIn(0.08f, 1f)).toInt().coerceAtLeast(2)

                    val scopePath = Path()
                    val hipPath = Path()
                    for (i in 0..visibleSteps) {
                        val t = i.toFloat() / steps.toFloat()
                        val x = startX + curveW * t

                        val scopeLift = (1f - exp(-5.4f * t)) * 0.88f + exp(-((t - 0.18f) * 7f) * ((t - 0.18f) * 7f)) * 0.12f
                        val sy = baseY - (scopeLift.coerceIn(0f, 1f) * curveH)
                        if (i == 0) scopePath.moveTo(x, sy) else scopePath.lineTo(x, sy)

                        val f1Bump = exp(-((t - 0.32f) * 6.5f) * ((t - 0.32f) * 6.5f)) * 0.48f
                        val hipLift = (1f - exp(-3.8f * t)) * 0.58f + f1Bump * 0.32f + sin(t * PI.toFloat()) * 0.04f
                        val hy = baseY - (hipLift.coerceIn(0f, 1f) * curveH)
                        if (i == 0) hipPath.moveTo(x, hy) else hipPath.lineTo(x, hy)
                    }

                    drawPath(
                        path = scopePath,
                        color = HyperViolet.copy(alpha = 0.88f),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                        )
                    )
                    drawPath(
                        path = hipPath,
                        color = ElectricCyan,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    drawCircle(
                        color = ElectricCyan.copy(alpha = 0.24f * pulse),
                        radius = 7.dp.toPx(),
                        center = c
                    )
                    drawCircle(
                        color = ElectricCyan,
                        radius = 2.8.dp.toPx(),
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
                        color = TextPrimaryDark
                    )
                    Text(
                        text = "ESPORTS TACTICAL COCKPIT · 5 A/B LAB",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                        color = TextSecondaryDark
                    )
                }
            }

            // Bottom: Razor-thin Progress Telemetry + Creator Signature
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            color = TextSecondaryDark,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$pct%",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(ElectricCyan, HyperViolet)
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

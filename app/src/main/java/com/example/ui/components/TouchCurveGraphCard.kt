package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.DuelCurveComparison
import com.example.engine.TouchCurveEngine
import com.example.model.CustomModuleId
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.ui.theme.CockpitWellSurface
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan

private enum class CurveChartTab(val label: String) {
    HIPFIRE("Bắn thường"),
    SCOPE("Ống ngắm 2X"),
    TIMELINE_1500("Nhịp 1.5s")
}

@Composable
fun TouchCurveGraphCard(
    config: EngineConfig,
    scopeActiveHint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    var activeTab by remember(scopeActiveHint) {
        mutableStateOf(
            when {
                scopeActiveHint -> CurveChartTab.SCOPE
                config.hipfireStabilizer.enabled -> CurveChartTab.TIMELINE_1500
                else -> CurveChartTab.HIPFIRE
            }
        )
    }

    val straightPts = remember(config) { TouchCurveEngine.generateCurvePoints(config, angleDeg = 0f) }
    val diagPts = remember(config) { TouchCurveEngine.generateCurvePoints(config, angleDeg = 35f) }
    val scopePts = remember(config) { TouchCurveEngine.generateScopeTravelCurve(config, angleDeg = 0f) }
    val scopeDiagPts = remember(config) { TouchCurveEngine.generateScopeTravelCurve(config, angleDeg = 38f) }
    val timelinePair = remember(config) { TouchCurveEngine.generateDecayTimelineCurve(config) }
    val timelineGainPts = timelinePair.first
    val timelineDecayPts = timelinePair.second

    val hipPeak = remember(straightPts, diagPts) {
        maxOf(
            straightPts.maxOfOrNull { it.second } ?: 12f,
            diagPts.maxOfOrNull { it.second } ?: 12f
        )
    }
    val scopePeak = remember(scopePts, scopeDiagPts) {
        maxOf(
            scopePts.maxOfOrNull { it.second } ?: 24f,
            scopeDiagPts.maxOfOrNull { it.second } ?: 24f
        )
    }
    val timelinePeak = remember(timelineGainPts) {
        timelineGainPts.maxOfOrNull { it.second } ?: 12f
    }

    val hasCapCorridor = config.mode == EngineMode.CUSTOM && CustomModuleId.CAP_CORRIDOR in config.activeModules
    val hasSyncTanh = config.mode == EngineMode.CUSTOM && CustomModuleId.SYNC_TANH in config.activeModules

    val activeAccent = when (activeTab) {
        CurveChartTab.HIPFIRE -> primary
        CurveChartTab.SCOPE -> ScopeAccentPurple
        CurveChartTab.TIMELINE_1500 -> StatusPassGreen
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (activeTab != CurveChartTab.HIPFIRE) activeAccent.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ShowChart,
                        contentDescription = null,
                        tint = activeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when {
                            activeTab == CurveChartTab.SCOPE -> "Đồ thị Ống Ngắm 2X/4X (0..100px)"
                            activeTab == CurveChartTab.TIMELINE_1500 -> "Nhịp Giữ Cò 0→2.0s vs Suy Giảm 1.5s"
                            hasSyncTanh -> "Đồ thị Sync tanh · Nền v8"
                            else -> "Đồ thị Vận tốc → Gain"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = when (activeTab) {
                        CurveChartTab.SCOPE -> "Đỉnh ${TouchCurveEngine.fmt(scopePeak, 1)}x · F1 +${config.scopeConfig.stictionKickPx.toInt()}px"
                        CurveChartTab.TIMELINE_1500 -> "Burst ${config.hipfireStabilizer.burstTargetMs}ms · ${if (config.hipfireStabilizer.enabled) "Ổn định BẬT" else "Gốc v8"}"
                        CurveChartTab.HIPFIRE -> "Đỉnh ${TouchCurveEngine.fmt(hipPeak, 1)}x · ${if (config.strafeMode) "Strafe BẬT" else "Strafe TẮT"}"
                    },
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = activeAccent
                )
            }

            // 3-Mode Chart Switcher (strict 48.dp touch height)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CockpitWellSurface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CurveChartTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val accent = when (tab) {
                        CurveChartTab.HIPFIRE -> primary
                        CurveChartTab.SCOPE -> ScopeAccentPurple
                        CurveChartTab.TIMELINE_1500 -> StatusPassGreen
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) accent.copy(alpha = 0.20f) else Color.Transparent)
                            .border(
                                width = if (selected) 1.dp else 0.dp,
                                color = if (selected) accent.copy(alpha = 0.6f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { activeTab = tab }
                            .testTag("chart_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CockpitWellSurface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(158.dp)
                        .padding(12.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    if (activeTab == CurveChartTab.HIPFIRE) {
                        // Dynamic Y-axis auto-scaling (Bug #2 fix — no more 3.8f clipping!)
                        val maxGain = maxOf(hipPeak * 1.15f, 12.0f)
                        val minGain = 0f
                        fun mapY(g: Float): Float = h * (1f - ((g - minGain) / (maxGain - minGain)).coerceIn(0f, 1f))
                        fun mapX(v: Float): Float = ((v - 100f) / 1900f).coerceIn(0f, 1f) * w

                        // 4 dynamic horizontal telemetry grid lines
                        for (i in 1..4) {
                            val y = h * (i / 4f)
                            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y), Offset(w, y), 1f)
                        }

                        if (hasCapCorridor) {
                            val capY = mapY(config.driveCapMax)
                            drawLine(
                                color = StatusWarnAmber.copy(alpha = 0.78f),
                                start = Offset(0f, capY),
                                end = Offset(w, capY),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        }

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
                                3.2f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        )

                        val straightPath = Path().apply {
                            straightPts.forEachIndexed { idx, (v, g) ->
                                val x = mapX(v)
                                val y = mapY(g)
                                if (idx == 0) moveTo(x, y) else lineTo(x, y)
                            }
                        }
                        drawPath(straightPath, primary, style = Stroke(4.2f, cap = StrokeCap.Round))
                    } else if (activeTab == CurveChartTab.SCOPE) {
                        val sc = config.scopeConfig
                        val maxGain = maxOf(scopePeak * 1.15f, 24.0f)
                        val minGain = 0f
                        fun mapY(g: Float): Float = h * (1f - ((g - minGain) / (maxGain - minGain)).coerceIn(0f, 1f))
                        fun mapX(px: Float): Float = (px / 100f).coerceIn(0f, 1f) * w

                        for (i in 1..4) {
                            val y = h * (i / 4f)
                            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y), Offset(w, y), 1f)
                        }

                        val breakX = mapX(sc.breakPx)
                        drawLine(
                            color = StatusWarnAmber.copy(alpha = 0.75f),
                            start = Offset(breakX, 0f),
                            end = Offset(breakX, h),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )

                        val capY = mapY(sc.afterCap)
                        drawLine(
                            color = StatusPassGreen.copy(alpha = 0.85f),
                            start = Offset(0f, capY),
                            end = Offset(w, capY),
                            strokeWidth = 2.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                        )

                        val scopeDiagPath = Path().apply {
                            scopeDiagPts.forEachIndexed { idx, (px, g) ->
                                val x = mapX(px)
                                val y = mapY(g)
                                if (idx == 0) moveTo(x, y) else lineTo(x, y)
                            }
                        }
                        drawPath(
                            path = scopeDiagPath,
                            color = TelemetryCyan,
                            style = Stroke(
                                3.2f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
                            )
                        )

                        val scopePath = Path().apply {
                            scopePts.forEachIndexed { idx, (px, g) ->
                                val x = mapX(px)
                                val y = mapY(g)
                                if (idx == 0) moveTo(x, y) else lineTo(x, y)
                            }
                        }
                        drawPath(scopePath, ScopeAccentPurple, style = Stroke(4.2f, cap = StrokeCap.Round))
                    } else if (activeTab == CurveChartTab.TIMELINE_1500) {
                        val maxGain = maxOf(timelinePeak * 1.15f, 12.0f)
                        fun mapX(ms: Float): Float = (ms / 2000f).coerceIn(0f, 1f) * w
                        fun mapGainY(g: Float): Float = h * (1f - (g / maxGain).coerceIn(0f, 1f))
                        fun mapPctY(pct: Float): Float = h * (1f - (pct / 100f).coerceIn(0f, 1f))

                        for (i in 1..4) {
                            val y = h * (i / 4f)
                            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y), Offset(w, y), 1f)
                        }

                        // Vertical marker: Recommended Burst Target (e.g. 450ms)
                        val burstX = mapX(config.hipfireStabilizer.burstTargetMs.toFloat())
                        drawLine(
                            color = StatusPassGreen.copy(alpha = 0.72f),
                            start = Offset(burstX, 0f),
                            end = Offset(burstX, h),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
                        )

                        // Vertical marker: 1500ms handoff (t reaches 0%)
                        val x1500 = mapX(1500f)
                        drawLine(
                            color = StatusWarnAmber.copy(alpha = 0.80f),
                            start = Offset(x1500, 0f),
                            end = Offset(x1500, h),
                            strokeWidth = 2.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                        )

                        // Reference decay line t(ms) = 1 - min(ms/1500, 1) (Amber dashed)
                        val decayPath = Path().apply {
                            timelineDecayPts.forEachIndexed { idx, (ms, pct) ->
                                val x = mapX(ms)
                                val y = mapPctY(pct)
                                if (idx == 0) moveTo(x, y) else lineTo(x, y)
                            }
                        }
                        drawPath(
                            path = decayPath,
                            color = StatusWarnAmber,
                            style = Stroke(
                                3.0f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        )

                        // Effective TouchSwitch Hip-Fire gain(ms) (Cyan solid)
                        val gainPath = Path().apply {
                            timelineGainPts.forEachIndexed { idx, (ms, g) ->
                                val x = mapX(ms)
                                val y = mapGainY(g)
                                if (idx == 0) moveTo(x, y) else lineTo(x, y)
                            }
                        }
                        drawPath(gainPath, TelemetryCyan, style = Stroke(4.2f, cap = StrokeCap.Round))
                    }
                }

                // Dynamic Y-max scale badge at top-right inside graph
                val yMaxLabel = when (activeTab) {
                    CurveChartTab.HIPFIRE -> "MAX ${TouchCurveEngine.fmt(maxOf(hipPeak * 1.15f, 12f), 0)}x"
                    CurveChartTab.SCOPE -> "MAX ${TouchCurveEngine.fmt(maxOf(scopePeak * 1.15f, 24f), 0)}x"
                    CurveChartTab.TIMELINE_1500 -> "0→2.0s · MAX ${TouchCurveEngine.fmt(maxOf(timelinePeak * 1.15f, 12f), 0)}x"
                }
                Text(
                    text = yMaxLabel,
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    CurveChartTab.HIPFIRE -> {
                        ChartLegendDot(color = primary, text = if (hasSyncTanh) "Sync tanh 0°" else "Kéo thẳng 0°")
                        ChartLegendDot(color = TelemetryCyan, text = "Kéo chéo 35°")
                        if (hasCapCorridor) {
                            ChartLegendDot(color = StatusWarnAmber, text = "Trần Drive Cap")
                        }
                    }
                    CurveChartTab.SCOPE -> {
                        ChartLegendDot(color = ScopeAccentPurple, text = "Thẳng 0° (F1)")
                        ChartLegendDot(color = TelemetryCyan, text = "Địch chạy 38°")
                        ChartLegendDot(color = StatusPassGreen, text = "Giữ ≤${TouchCurveEngine.fmt(config.scopeConfig.afterCap)}x")
                    }
                    CurveChartTab.TIMELINE_1500 -> {
                        ChartLegendDot(color = TelemetryCyan, text = "Gain TouchSwitch")
                        ChartLegendDot(color = StatusWarnAmber, text = "Suy giảm t (1.5s)")
                        ChartLegendDot(color = StatusPassGreen, text = "Burst ${config.hipfireStabilizer.burstTargetMs}ms")
                    }
                }
            }
        }
    }
}

/**
 * Dual-Curve live comparison graph rendered directly inside each of the 5 A/B Formula Duel cards.
 * Formula A is rendered as a crisp solid curve; Formula B is rendered as a dashed overlay curve
 * with the active winner highlighted at full stroke weight.
 */
@Composable
fun DuelComparisonGraphCanvas(
    comparison: DuelCurveComparison,
    selectedIsB: Boolean,
    accentA: Color,
    accentB: Color,
    modifier: Modifier = Modifier
) {
    val maxY = remember(comparison) {
        val rawPeak = maxOf(
            comparison.pointsA.maxOfOrNull { it.second } ?: 1f,
            comparison.pointsB.maxOfOrNull { it.second } ?: 1f
        )
        maxOf(rawPeak * 1.16f, 1.5f)
    }
    val minX = remember(comparison) {
        minOf(
            comparison.pointsA.firstOrNull()?.first ?: 0f,
            comparison.pointsB.firstOrNull()?.first ?: 0f
        )
    }
    val maxX = remember(comparison) {
        maxOf(
            comparison.pointsA.lastOrNull()?.first ?: 100f,
            comparison.pointsB.lastOrNull()?.first ?: 100f
        ).coerceAtLeast(minX + 1f)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CockpitWellSurface)
                .border(
                    1.dp,
                    if (selectedIsB) accentB.copy(alpha = 0.45f) else accentA.copy(alpha = 0.45f),
                    RoundedCornerShape(10.dp)
                )
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .padding(horizontal = 10.dp, vertical = 12.dp)
            ) {
                val w = size.width
                val h = size.height
                fun mapX(x: Float): Float = ((x - minX) / (maxX - minX)).coerceIn(0f, 1f) * w
                fun mapY(y: Float): Float = h * (1f - (y / maxY).coerceIn(0f, 1f))

                // Horizontal & vertical telemetry gridlines
                for (i in 1..3) {
                    val gy = h * (i / 4f)
                    drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, gy), Offset(w, gy), 1f)
                    val gx = w * (i / 4f)
                    drawLine(Color.White.copy(alpha = 0.05f), Offset(gx, 0f), Offset(gx, h), 1f)
                }

                // Active curve area glow fill
                val activePts = if (selectedIsB) comparison.pointsB else comparison.pointsA
                val activeColor = if (selectedIsB) accentB else accentA
                if (activePts.size >= 2) {
                    val fillPath = Path().apply {
                        moveTo(mapX(activePts.first().first), h)
                        activePts.forEach { (x, y) -> lineTo(mapX(x), mapY(y)) }
                        lineTo(mapX(activePts.last().first), h)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                activeColor.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    )
                }

                // Curve A (Solid line)
                if (comparison.pointsA.size >= 2) {
                    val pathA = Path().apply {
                        comparison.pointsA.forEachIndexed { idx, (x, y) ->
                            val px = mapX(x)
                            val py = mapY(y)
                            if (idx == 0) moveTo(px, py) else lineTo(px, py)
                        }
                    }
                    drawPath(
                        path = pathA,
                        color = if (!selectedIsB) accentA else accentA.copy(alpha = 0.45f),
                        style = Stroke(
                            width = if (!selectedIsB) 4.4f else 2.6f,
                            cap = StrokeCap.Round
                        )
                    )
                }

                // Curve B (Dashed line when inactive, bright crisp dashed when active)
                if (comparison.pointsB.size >= 2) {
                    val pathB = Path().apply {
                        comparison.pointsB.forEachIndexed { idx, (x, y) ->
                            val px = mapX(x)
                            val py = mapY(y)
                            if (idx == 0) moveTo(px, py) else lineTo(px, py)
                        }
                    }
                    drawPath(
                        path = pathB,
                        color = if (selectedIsB) accentB else accentB.copy(alpha = 0.50f),
                        style = Stroke(
                            width = if (selectedIsB) 4.4f else 2.8f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 7f), 0f)
                        )
                    )
                }

                // Peak dot marker on active curve
                val peakPt = activePts.maxByOrNull { it.second }
                if (peakPt != null) {
                    val cx = mapX(peakPt.first)
                    val cy = mapY(peakPt.second)
                    drawCircle(activeColor.copy(alpha = 0.28f), radius = 10f, center = Offset(cx, cy))
                    drawCircle(activeColor, radius = 4.5f, center = Offset(cx, cy))
                }
            }

            Text(
                text = "Y-MAX ${TouchCurveEngine.fmt(maxY, 1)}${comparison.yUnit}",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Text(
                text = comparison.xAxisLabel,
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendDot(
                color = accentA,
                text = "A (Nét liền): ${TouchCurveEngine.fmt(comparison.peakA, 1)}${comparison.yUnit}"
            )
            ChartLegendDot(
                color = accentB,
                text = "B (Nét đứt): ${TouchCurveEngine.fmt(comparison.peakB, 1)}${comparison.yUnit}"
            )
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, text: String) {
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
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

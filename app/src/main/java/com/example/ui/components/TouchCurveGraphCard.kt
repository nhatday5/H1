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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.TouchCurveEngine
import com.example.model.CustomModuleId
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan

private enum class CurveChartTab(val label: String) {
    HIPFIRE("Bắn thường (V→Gain)"),
    SCOPE("Ống ngắm 2 Nhịp (px)")
}

@Composable
fun TouchCurveGraphCard(
    config: EngineConfig,
    scopeActiveHint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    var activeTab by remember(scopeActiveHint) {
        mutableStateOf(if (scopeActiveHint) CurveChartTab.SCOPE else CurveChartTab.HIPFIRE)
    }

    val straightPts = remember(config) { TouchCurveEngine.generateCurvePoints(config, angleDeg = 0f) }
    val diagPts = remember(config) { TouchCurveEngine.generateCurvePoints(config, angleDeg = 35f) }
    val scopePts = remember(config) { TouchCurveEngine.generateScopeTravelCurve(config, angleDeg = 0f) }
    val scopeDiagPts = remember(config) { TouchCurveEngine.generateScopeTravelCurve(config, angleDeg = 38f) }

    val hasCapCorridor = config.mode == EngineMode.CUSTOM && CustomModuleId.CAP_CORRIDOR in config.activeModules
    val hasSyncTanh = config.mode == EngineMode.CUSTOM && CustomModuleId.SYNC_TANH in config.activeModules

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (activeTab == CurveChartTab.SCOPE) ScopeAccentPurple.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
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
                        tint = if (activeTab == CurveChartTab.SCOPE) ScopeAccentPurple else primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when {
                            activeTab == CurveChartTab.SCOPE -> "Đồ thị Bắn Ống Ngắm (0..100px)"
                            hasSyncTanh -> "Đồ thị RawAccel Sync tanh"
                            else -> "Đồ thị Vận tốc → Gain"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = if (activeTab == CurveChartTab.SCOPE) {
                        "F1 +${config.scopeConfig.stictionKickPx.toInt()}px · Bám X ${TouchCurveEngine.fmt(config.scopeConfig.baseGain * config.scopeConfig.movingTrackX)}x"
                    } else if (config.strafeMode) {
                        "Strafe BẬT"
                    } else {
                        "Strafe TẮT"
                    },
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activeTab == CurveChartTab.SCOPE) ScopeAccentPurple else TelemetryCyan
                )
            }

            // 2-Mode Chart Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CurveChartTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val accent = if (tab == CurveChartTab.SCOPE) ScopeAccentPurple else primary
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) accent.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { activeTab = tab }
                            .testTag("chart_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF070B14))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                val w = size.width
                val h = size.height

                if (activeTab == CurveChartTab.HIPFIRE) {
                    val maxGain = 3.8f
                    val minGain = 0.4f
                    fun mapY(g: Float): Float = h * (1f - ((g - minGain) / (maxGain - minGain)).coerceIn(0f, 1f))
                    fun mapX(v: Float): Float = ((v - 100f) / 1900f).coerceIn(0f, 1f) * w

                    listOf(1.0f, 2.0f, 3.0f).forEach { gLine ->
                        val y = mapY(gLine)
                        drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, y), Offset(w, y), 1f)
                    }

                    if (hasCapCorridor) {
                        val capY = mapY(config.driveCapMax)
                        drawLine(
                            color = StatusWarnAmber.copy(alpha = 0.75f),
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
                            3.5f,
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
                    drawPath(straightPath, primary, style = Stroke(4.5f, cap = StrokeCap.Round))
                } else {
                    // Scope v6: Stribeck-Ballistic F1 Breakaway (0 deg straight + 38 deg moving-target diagonal)
                    val sc = config.scopeConfig
                    val peakVal = maxOf(
                        scopePts.maxOfOrNull { it.second } ?: 6.0f,
                        scopeDiagPts.maxOfOrNull { it.second } ?: 6.0f
                    )
                    val maxGain = maxOf(8.0f, peakVal * 1.10f)
                    val minGain = 0.5f
                    fun mapY(g: Float): Float = h * (1f - ((g - minGain) / (maxGain - minGain)).coerceIn(0f, 1f))
                    fun mapX(px: Float): Float = (px / 100f).coerceIn(0f, 1f) * w

                    listOf(2.0f, 4.0f, 6.0f, 8.0f, 10.0f).forEach { gLine ->
                        if (gLine <= maxGain) {
                            val y = mapY(gLine)
                            drawLine(Color.White.copy(alpha = 0.10f), Offset(0f, y), Offset(w, y), 1f)
                        }
                    }

                    // Vertical boundary at scope_break_px
                    val breakX = mapX(sc.breakPx)
                    drawLine(
                        color = StatusWarnAmber.copy(alpha = 0.7f),
                        start = Offset(breakX, 0f),
                        end = Offset(breakX, h),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )

                    // Horizontal hard anti-overshoot ceiling at scope_after_cap
                    val capY = mapY(sc.afterCap)
                    drawLine(
                        color = StatusPassGreen.copy(alpha = 0.85f),
                        start = Offset(0f, capY),
                        end = Offset(w, capY),
                        strokeWidth = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                    )

                    // Moving-target diagonal curve (38 deg — Anti-Cosine Lift Compensation!)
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
                            3.5f,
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
                    drawPath(scopePath, ScopeAccentPurple, style = Stroke(4.5f, cap = StrokeCap.Round))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (activeTab == CurveChartTab.HIPFIRE) {
                    ChartLegendDot(color = primary, text = if (hasSyncTanh) "Sync tanh 0°" else "Kéo thẳng 0°")
                    ChartLegendDot(color = TelemetryCyan, text = "Kéo chéo 35°")
                    if (hasCapCorridor) {
                        ChartLegendDot(color = StatusWarnAmber, text = "Trần Drive Cap")
                    }
                } else {
                    ChartLegendDot(color = ScopeAccentPurple, text = "Thẳng 0° (F1)")
                    ChartLegendDot(color = TelemetryCyan, text = "Địch chạy 38°")
                    ChartLegendDot(color = StatusPassGreen, text = "Giữ ≤${TouchCurveEngine.fmt(config.scopeConfig.afterCap)}x")
                }
            }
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
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

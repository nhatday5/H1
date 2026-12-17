package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Lightbulb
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TouchCurveEngine
import com.example.model.EngineConfig
import com.example.model.FormulaDuelId
import com.example.model.FormulaDuelSpec
import com.example.model.ParameterExplainCatalog
import com.example.ui.components.DuelComparisonGraphCanvas
import com.example.ui.components.GamingGlassCard
import com.example.ui.components.ScopeAccentPurple
import com.example.ui.theme.CockpitActiveTile
import com.example.ui.theme.CockpitWellSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.viewmodel.TouchSwitchUiState

/**
 * Esports Formula Lab ("Đấu A/B") — 5 world-class A/B algorithm duels.
 * Every card provides a tactile A/B segmented switch, a LIVE dual-curve comparison Canvas
 * (A solid vs B dashed), an always-visible 1-line verdict, and a tap-to-expand deep breakdown.
 * All choices project cleanly onto the exact 59 real Root daemon keys.
 */
fun LazyListScope.tuneDuelSection(
    uiState: TouchSwitchUiState,
    onSelectDuelOption: (FormulaDuelId, Boolean) -> Unit
) {
    val cfg = uiState.config

    item(key = "duel_lab_header") {
        GamingGlassCard(
            modifier = Modifier.testTag("duel_lab_header_card"),
            accentBorder = ScopeAccentPurple,
            contentPadding = 14.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ScopeAccentPurple.copy(alpha = 0.16f))
                        .border(1.dp, ScopeAccentPurple.copy(alpha = 0.50f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CompareArrows,
                        contentDescription = null,
                        tint = ScopeAccentPurple,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Đấu Trường 5 Cặp Công Thức Mạnh Nhất",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Gạt A/B đổi thử trực tiếp · Xem đồ thị so sánh thật & tự động xuất chuẩn 59 khóa daemon Root",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Compact live active summary chips for all 5 duels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FormulaDuelId.entries.forEachIndexed { idx, id ->
                    val isB = cfg.formulaSelection.isOptionB(id)
                    val chipAccent = if (isB) ScopeAccentPurple else ElectricCyan
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = chipAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, chipAccent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "0${idx + 1}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isB) "B" else "A",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                color = chipAccent
                            )
                        }
                    }
                }
            }
        }
    }

    items(items = ParameterExplainCatalog.duelSpecs, key = { "duel_${it.duelId.key}" }) { spec ->
        FormulaDuelCard(
            spec = spec,
            config = cfg,
            selectedIsB = cfg.formulaSelection.isOptionB(spec.duelId),
            onSelectOption = { useB -> onSelectDuelOption(spec.duelId, useB) }
        )
    }
}

@Composable
private fun FormulaDuelCard(
    spec: FormulaDuelSpec,
    config: EngineConfig,
    selectedIsB: Boolean,
    onSelectOption: (Boolean) -> Unit
) {
    val accentA = ElectricCyan
    val accentB = ScopeAccentPurple
    val activeAccent by animateColorAsState(
        targetValue = if (selectedIsB) accentB else accentA,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "duel_accent_${spec.duelId.key}"
    )

    val comparison = remember(config, spec.duelId) {
        TouchCurveEngine.generateDuelComparisonCurves(config, spec.duelId)
    }
    var deepExpanded by remember(spec.duelId) { mutableStateOf(false) }

    GamingGlassCard(
        modifier = Modifier.testTag("duel_card_${spec.duelId.key}"),
        cornerRadius = 14.dp,
        accentBorder = activeAccent,
        contentPadding = 14.dp
    ) {
        // Header + live delta badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = spec.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = activeAccent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.50f))
            ) {
                Text(
                    text = comparison.deltaBadge,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    color = activeAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Tactile A / B Segmented Switch (strict 48.dp+ touch target)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CockpitWellSurface)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DuelToggleSegment(
                title = spec.optionATitle,
                subtitle = spec.optionAShort,
                selected = !selectedIsB,
                accent = accentA,
                testTag = "duel_${spec.duelId.key}_opt_a",
                onClick = { onSelectOption(false) },
                modifier = Modifier.weight(1f)
            )
            DuelToggleSegment(
                title = spec.optionBTitle,
                subtitle = spec.optionBShort,
                selected = selectedIsB,
                accent = accentB,
                testTag = "duel_${spec.duelId.key}_opt_b",
                onClick = { onSelectOption(true) },
                modifier = Modifier.weight(1f)
            )
        }

        // Live Dual-Curve Comparison Graph directly on the card
        DuelComparisonGraphCanvas(
            comparison = comparison,
            selectedIsB = selectedIsB,
            accentA = accentA,
            accentB = accentB
        )

        // Always-visible 1-line plain-Vietnamese verdict
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(9.dp),
            color = activeAccent.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.30f))
        ) {
            Text(
                text = spec.oneLineVerdict,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }

        // 48.dp Expandable Deep Analysis Trigger
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (deepExpanded) activeAccent.copy(alpha = 0.14f) else CockpitWellSurface)
                .border(
                    1.dp,
                    if (deepExpanded) activeAccent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    RoundedCornerShape(9.dp)
                )
                .clickable { deepExpanded = !deepExpanded }
                .padding(horizontal = 12.dp)
                .testTag("duel_explain_${spec.duelId.key}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (deepExpanded) "Ẩn phân tích sâu A vs B" else "Bấm mở giải thích sâu, công thức & ví dụ thực chiến",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (deepExpanded) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (deepExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (deepExpanded) "Thu gọn phân tích" else "Mở phân tích sâu",
                tint = if (deepExpanded) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(
            visible = deepExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DuelOptionDetailBox(
                    title = spec.optionATitle,
                    pros = spec.optionAPros,
                    math = spec.optionAMath,
                    whenToPick = spec.whenToPickA,
                    accent = accentA,
                    active = !selectedIsB
                )
                DuelOptionDetailBox(
                    title = spec.optionBTitle,
                    pros = spec.optionBPros,
                    math = spec.optionBMath,
                    whenToPick = spec.whenToPickB,
                    accent = accentB,
                    active = selectedIsB
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = StatusPassGreen.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, StatusPassGreen.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = StatusPassGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "VÍ DỤ THỰC CHIẾN FREE FIRE",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = StatusPassGreen
                            )
                        }
                        Text(
                            text = spec.combatExample,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DuelToggleSegment(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) CockpitActiveTile else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "seg_bg_$testTag"
    )
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(
                width = if (selected) 1.2.dp else 0.dp,
                color = if (selected) accent.copy(alpha = 0.78f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 7.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = subtitle,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DuelOptionDetailBox(
    title: String,
    pros: String,
    math: String,
    whenToPick: String,
    accent: Color,
    active: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CockpitWellSurface,
        border = BorderStroke(
            width = if (active) 1.2.dp else 1.dp,
            color = if (active) accent.copy(alpha = 0.60f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                if (active) {
                    Text(
                        text = "ĐANG DÙNG",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = StatusPassGreen
                    )
                }
            }
            Text(
                text = pros,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(7.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Functions,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = math,
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            Text(
                text = whenToPick,
                style = MaterialTheme.typography.bodySmall,
                color = StatusWarnAmber
            )
        }
    }
}

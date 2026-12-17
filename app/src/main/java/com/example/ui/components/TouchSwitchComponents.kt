package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.TouchCurveEngine
import com.example.model.ConflictSeverity
import com.example.model.ConflictWarning
import com.example.model.EngineMode
import com.example.model.ParameterExplainCatalog
import com.example.model.RichParamExplanation
import com.example.model.SliderSpec
import com.example.ui.theme.CockpitWellSurface
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusFailRed
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber

@Composable
fun TacticalHeroHeader(
    enabled: Boolean,
    mode: EngineMode,
    onToggleEnabled: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = surface,
        border = BorderStroke(1.dp, outline.copy(alpha = 0.85f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            surface,
                            surface,
                            primary.copy(alpha = 0.10f)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "TouchSwitch",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = primary.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "V10",
                                style = MaterialTheme.typography.labelSmall,
                                color = primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.brand_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val statusColor = if (enabled) StatusPassGreen else MaterialTheme.colorScheme.error
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onToggleEnabled)
                                .testTag("engine_power_toggle"),
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(statusColor)
                                )
                                Text(
                                    text = if (enabled) "ĐANG BẬT" else "TẠM DỪNG",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }
                        Text(
                            text = "mode=${mode.key}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onToggleEnabled,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .testTag("power_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = stringResource(R.string.cd_power_toggle),
                            tint = if (enabled) StatusPassGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(primary.copy(alpha = 0.15f))
                            .border(1.dp, primary.copy(alpha = 0.40f), RoundedCornerShape(10.dp))
                            .testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModeSegmentBar(
    selectedMode: EngineMode,
    onSelectMode: (EngineMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = surface,
        border = BorderStroke(1.dp, outline.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EngineMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                val bg = if (isSelected) primary else Color.Transparent
                val fg = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(bg)
                        .clickable { onSelectMode(mode) }
                        .testTag("mode_tab_${mode.key}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (mode == EngineMode.CUSTOM) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = fg
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConflictGuardBanner(
    conflicts: List<ConflictWarning>,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = conflicts.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            conflicts.forEach { warning ->
                val accent = if (warning.severity == ConflictSeverity.WARNING) {
                    StatusWarnAmber
                } else {
                    MaterialTheme.colorScheme.secondary
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("conflict_banner_${warning.id}"),
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.50f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (warning.severity == ConflictSeverity.WARNING) {
                                Icons.Default.Warning
                            } else {
                                Icons.Default.Info
                            },
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = warning.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = accent
                            )
                            Text(
                                text = warning.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable 4-block plain-Vietnamese Deep Explanation panel displayed when the user taps
 * "Giải thích sâu" on ANY Master Slider or fine-grained Slider in the app.
 */
@Composable
fun DeepExplanationPanel(
    explanation: RichParamExplanation,
    accent: Color,
    expanded: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            shape = RoundedCornerShape(10.dp),
            color = CockpitWellSurface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExplainDetailBlock(
                    badge = "HIỂU CỰC DỄ",
                    badgeColor = accent,
                    body = explanation.plainMeaning
                )
                ExplainDetailBlock(
                    badge = "CẢM GIÁC TRONG GAME",
                    badgeColor = StatusPassGreen,
                    body = explanation.inGameFeel
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = StatusPassGreen.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, StatusPassGreen.copy(alpha = 0.30f))
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "▲ TĂNG KHI",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = StatusPassGreen
                            )
                            Text(
                                text = explanation.increaseWhen,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = StatusFailRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, StatusFailRed.copy(alpha = 0.30f))
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "▼ GIẢM KHI",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = StatusFailRed
                            )
                            Text(
                                text = explanation.decreaseWhen,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Functions,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = explanation.formulaMath,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplainDetailBlock(
    badge: String,
    badgeColor: Color,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = badge,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = badgeColor
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
        )
    }
}

@Composable
fun TuningSliderCard(
    spec: SliderSpec,
    value: Float,
    maxCap: Float,
    compact: Boolean,
    onValueChange: (Float) -> Unit,
    onStepDelta: (Int) -> Unit,
    onOpenMaxCap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val outline = MaterialTheme.colorScheme.outline
    val isCapRaised = maxCap > spec.defaultMax + 0.001f
    val isAtMax = value >= maxCap - spec.step * 0.5f

    val richExplain = remember(spec.key) { ParameterExplainCatalog.forKey(spec.key) }
    var deepExpanded by remember(spec.key) { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = surface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                deepExpanded -> primary.copy(alpha = 0.65f)
                isAtMax -> primary.copy(alpha = 0.50f)
                else -> outline.copy(alpha = 0.85f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = if (compact) 8.dp else 11.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = spec.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    // Always-visible plain-Vietnamese 1-line summary on every slider
                    Text(
                        text = richExplain.oneLiner,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (compact) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Clickable value pill opening the MAX ceiling editor (>= 48.dp touch height)
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onOpenMaxCap)
                        .testTag("value_pill_${spec.key}"),
                    shape = RoundedCornerShape(9.dp),
                    color = primary.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        if (isCapRaised) MaterialTheme.colorScheme.secondary else primary.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${TouchCurveEngine.fmt(value, spec.decimals)}${spec.unit}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            color = primary
                        )
                        Text(
                            text = "MAX ${TouchCurveEngine.fmt(maxCap, spec.decimals)}",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCapRaised) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onStepDelta(-1) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(surfaceVariant.copy(alpha = 0.85f))
                        .border(1.dp, outline.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                        .testTag("dec_${spec.key}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = stringResource(R.string.cd_decrease_value),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Slider(
                    value = value.coerceIn(spec.minValue, maxCap),
                    onValueChange = onValueChange,
                    valueRange = spec.minValue..maxCap,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slider_${spec.key}"),
                    colors = SliderDefaults.colors(
                        thumbColor = primary,
                        activeTrackColor = primary,
                        inactiveTrackColor = surfaceVariant
                    )
                )

                IconButton(
                    onClick = { onStepDelta(1) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(surfaceVariant.copy(alpha = 0.85f))
                        .border(1.dp, outline.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                        .testTag("inc_${spec.key}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.cd_increase_value),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Accessible 48.dp toggle row for Deep Explanation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (deepExpanded) primary.copy(alpha = 0.12f)
                        else CockpitWellSurface.copy(alpha = 0.7f)
                    )
                    .border(
                        1.dp,
                        if (deepExpanded) primary.copy(alpha = 0.45f) else outline.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { deepExpanded = !deepExpanded }
                    .padding(horizontal = 10.dp)
                    .testTag("explain_toggle_${spec.key}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = if (deepExpanded) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (deepExpanded) "Ẩn giải thích sâu (${spec.key})" else "Giải thích sâu & công thức (${spec.key})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (deepExpanded) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (deepExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (deepExpanded) "Thu gọn giải thích" else "Mở giải thích sâu",
                    tint = if (deepExpanded) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            DeepExplanationPanel(
                explanation = richExplain,
                accent = primary,
                expanded = deepExpanded
            )
        }
    }
}

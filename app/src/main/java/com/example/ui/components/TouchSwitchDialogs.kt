package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.engine.TouchCurveEngine
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle
import com.example.model.CustomModuleId
import com.example.model.SliderSpec
import com.example.model.UiSettings
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.primaryColor

@Composable
fun SettingsDialog(
    uiSettings: UiSettings,
    onSelectAccent: (AccentTheme) -> Unit,
    onSelectBackground: (BackgroundStyle) -> Unit,
    onToggleCompact: (Boolean) -> Unit,
    onToggleShowLog: (Boolean) -> Unit,
    onResetAllMaxCaps: () -> Unit,
    onDismiss: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Cài đặt · bynhatday05",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // 6 Accent themes
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Màu nhấn giao diện (6 Accent)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AccentTheme.entries.forEach { accent ->
                            val selected = accent == uiSettings.accentTheme
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(accent.primaryColor())
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectAccent(accent) }
                                    .testTag("accent_${accent.key}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = accent.label,
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3 Dark Gaming backgrounds
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Phong cách nền tối",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BackgroundStyle.entries.forEach { bg ->
                            val selected = bg == uiSettings.backgroundStyle
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectBackground(bg) }
                                    .testTag("bg_${bg.key}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = bg.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // UI toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Thanh trượt gọn (Compact)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = uiSettings.compactSliders,
                        onCheckedChange = onToggleCompact,
                        modifier = Modifier.testTag("switch_compact_sliders"),
                        colors = SwitchDefaults.colors(checkedTrackColor = primary)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Hiển thị nhật ký trạng thái",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = uiSettings.showCommandLog,
                        onCheckedChange = onToggleShowLog,
                        modifier = Modifier.testTag("switch_show_log"),
                        colors = SwitchDefaults.colors(checkedTrackColor = primary)
                    )
                }

                // Reset all MAX caps
                OutlinedButton(
                    onClick = onResetAllMaxCaps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_all_max_caps_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StatusWarnAmber.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = StatusWarnAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Khôi phục toàn bộ trần MAX mặc định", color = StatusWarnAmber)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = primary)
            ) {
                Text("Đóng")
            }
        }
    )
}

@Composable
fun MaxCapEditorDialog(
    spec: SliderSpec,
    currentMax: Float,
    onSaveMax: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    var textValue by remember(spec.key, currentMax) {
        mutableStateOf(TouchCurveEngine.fmt(currentMax, spec.decimals))
    }
    val parsed = textValue.toFloatOrNull()
    val stepAmt = if (spec.decimals == 0) 20f else 0.20f

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column {
                Text(
                    text = "Chỉnh trần MAX · ${spec.key}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Mặc định: ${TouchCurveEngine.fmt(spec.defaultMax, spec.decimals)}${spec.unit} · Giới hạn C: ${TouchCurveEngine.fmt(spec.hardMax, spec.decimals)}${spec.unit}",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            val next = ((parsed ?: currentMax) - stepAmt).coerceIn(spec.defaultMax, spec.hardMax)
                            textValue = TouchCurveEngine.fmt(next, spec.decimals)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Giảm trần MAX")
                    }

                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        singleLine = true,
                        suffix = { Text(spec.unit, fontFamily = MonoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("max_cap_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    IconButton(
                        onClick = {
                            val next = ((parsed ?: currentMax) + stepAmt).coerceIn(spec.defaultMax, spec.hardMax)
                            textValue = TouchCurveEngine.fmt(next, spec.decimals)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tăng trần MAX")
                    }
                }

                TextButton(
                    onClick = {
                        textValue = TouchCurveEngine.fmt(spec.defaultMax, spec.decimals)
                    },
                    modifier = Modifier.testTag("reset_single_max_button")
                ) {
                    Text(
                        text = "Reset về trần mặc định (${TouchCurveEngine.fmt(spec.defaultMax, spec.decimals)}${spec.unit})",
                        color = StatusWarnAmber
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = (parsed ?: currentMax).coerceIn(spec.defaultMax, spec.hardMax)
                    onSaveMax(v)
                    onDismiss()
                },
                modifier = Modifier.testTag("save_max_cap_button"),
                colors = ButtonDefaults.buttonColors(containerColor = primary)
            ) {
                Text("Áp dụng MAX")
            }
        }
    )
}

@Composable
fun ModulePickerDialog(
    activeModules: Set<CustomModuleId>,
    onAddModule: (CustomModuleId) -> Unit,
    onDismiss: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val grouped = remember {
        com.example.model.ModuleCategory.entries.map { cat ->
            cat to CustomModuleId.entries.filter { it.category == cat }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column {
                Text(
                    text = "Thêm tính năng Tự Build",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Gồm bộ công thức toán học ghìm đầu v4.5 & cơ chế kinh điển",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                grouped.forEach { (category, mods) ->
                    item(key = "cat_${category.name}") {
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = primary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(items = mods, key = { it.key }) { mod ->
                        val alreadyAdded = mod in activeModules
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !alreadyAdded) { onAddModule(mod) }
                                .testTag("pick_module_${mod.key}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (alreadyAdded) {
                                StatusPassGreen.copy(alpha = 0.10f)
                            } else if (mod.isRecommended) {
                                primary.copy(alpha = 0.10f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    alreadyAdded -> StatusPassGreen.copy(alpha = 0.55f)
                                    mod.isRecommended -> primary.copy(alpha = 0.6f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = mod.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (alreadyAdded) StatusPassGreen else primary
                                        )
                                        if (mod.isRecommended && !alreadyAdded) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = primary.copy(alpha = 0.22f)
                                            ) {
                                                Text(
                                                    text = "ĐỀ XUẤT",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = primary,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (alreadyAdded) "ĐÃ THÊM" else "+ THÊM",
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (alreadyAdded) StatusPassGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = mod.shortDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (mod.conflictHint != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = StatusWarnAmber,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = mod.conflictHint,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StatusWarnAmber
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        }
    )
}

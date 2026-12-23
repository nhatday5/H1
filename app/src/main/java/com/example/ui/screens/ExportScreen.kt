package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.TouchCurveEngine
import com.example.model.DeviceExecutionMode
import com.example.model.NoRootSensitivityAdvisor
import com.example.model.SavedProfile
import com.example.ui.components.CreatorBylinePill
import com.example.ui.theme.CockpitWellSurface
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusPassGreen
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextOnAccentDark
import com.example.ui.theme.TextPrimaryDark
import com.example.viewmodel.TouchSwitchUiState

@Composable
fun ExportScreen(
    uiState: TouchSwitchUiState,
    onSaveProfile: (String) -> Unit,
    onLoadProfile: (SavedProfile) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onSetTargetDpi: (Int) -> Unit,
    onToggleFps120: (Boolean) -> Unit,
    onApplyRootNow: () -> Unit,
    onResetDeviceToStock: () -> Unit,
    onLogAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val cfg = uiState.config
    val isRootMode = uiState.uiSettings.executionMode == DeviceExecutionMode.ROOT
    val confText = remember(cfg) { TouchCurveEngine.generateConfText(cfg) }
    val shellCommand = remember(cfg, isRootMode) { TouchCurveEngine.generateShellCommand(cfg, isRootMode = isRootMode) }
    val stockResetCommand = remember(isRootMode) { TouchCurveEngine.generateStockResetCommand(isRootMode = isRootMode) }
    val noRootAdbCommand = remember(cfg) { NoRootSensitivityAdvisor.generateNoRootAdbCommand(cfg) }
    val noRootRec = remember(cfg) { NoRootSensitivityAdvisor.compute(cfg) }

    var newProfileName by remember { mutableStateOf("") }

    // Zero-permission Storage Access Framework saver for touch_accel.conf
    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(confText.toByteArray(Charsets.UTF_8))
                }
                onLogAction("Đã xuất file touch_accel.conf thành công")
            } catch (_: Exception) {
                onLogAction("Không thể ghi tệp cấu hình")
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "export_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isRootMode) "Xuất Cấu Hình & Nạp Root" else "Xuất Thông Số & Lệnh Không Root",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    CreatorBylinePill(showAvatar = false, compact = true)
                }
                Text(
                    text = if (isRootMode) {
                        "Đồng bộ chuẩn 100% /data/adb/auto_touch_accel & 98-auto-dpi.sh"
                    } else {
                        "Bảng độ nhạy Free Fire, lệnh ADB/Shizuku (không cần Root) & lưu Profile"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 1-Tap Full Stock Device Reset Card (DPI + Pointer Speed + Daemon OFF)
        item(key = "stock_device_reset_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("export_stock_reset_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, StatusWarnAmber.copy(alpha = 0.72f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Khôi Phục Độ Nhạy & DPI Gốc Máy (1 Chạm)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StatusWarnAmber
                    )
                    Text(
                        text = "Tắt toàn bộ tăng nhạy, trả `wm density reset` và `pointer_speed 0` về đúng gốc nhà sản xuất. Ở chế độ Root, app còn cài Guard tự hoàn nguyên nếu bạn gỡ app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stockResetCommand,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusWarnAmber,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CockpitWellSurface)
                            .padding(10.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onResetDeviceToStock,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_reset_stock_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusWarnAmber)
                        ) {
                            Text("Reset Về Gốc Máy", color = TextOnAccentDark, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, "touchswitch_stock_reset", stockResetCommand)
                                onLogAction("Đã chép lệnh Reset độ nhạy & DPI gốc máy")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_stock_reset_cmd_button"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StatusWarnAmber.copy(alpha = 0.65f))
                        ) {
                            Text("Chép lệnh Reset", color = StatusWarnAmber)
                        }
                    }
                }
            }
        }

        if (!isRootMode) {
            item(key = "noroot_adb_export_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("noroot_adb_export_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, TelemetryCyan.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Lệnh ADB / Shizuku (Không cần Root)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TelemetryCyan
                        )
                        Text(
                            text = "Độ nhạy Free Fire gợi ý: Nhìn quanh ${noRootRec.general} · Red Dot ${noRootRec.redDot} · 2X ${noRootRec.scope2x} · 4X ${noRootRec.scope4x} · Nút bắn ${noRootRec.fireButtonPct}% · DPI ${noRootRec.recommendedSmallestWidthDp}dp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = noRootAdbCommand,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = TelemetryCyan,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CockpitWellSurface)
                                .padding(10.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    copyToClipboard(context, "touchswitch_noroot_adb", noRootAdbCommand)
                                    onLogAction("Đã sao chép lệnh ADB / Shizuku Không Root")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("copy_noroot_adb_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TelemetryCyan)
                            ) {
                                Text("Chép lệnh ADB", color = TextOnAccentDark, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val sensSummary = "TouchSwitch Free Fire (${cfg.daemon.activePreset.label}): Nhìn quanh=${noRootRec.general}, RedDot=${noRootRec.redDot}, 2X=${noRootRec.scope2x}, 4X=${noRootRec.scope4x}, Nút bắn=${noRootRec.fireButtonPct}%, DPI=${noRootRec.recommendedSmallestWidthDp}dp"
                                    copyToClipboard(context, "touchswitch_ff_sens", sensSummary)
                                    onLogAction("Đã sao chép bảng độ nhạy Free Fire")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, StatusPassGreen.copy(alpha = 0.65f))
                            ) {
                                Text("Chép Độ nhạy FF", color = StatusPassGreen)
                            }
                        }
                    }
                }
            }
        } else {
            item(key = "root_quick_apply_export_card") {
                Button(
                    onClick = onApplyRootNow,
                    enabled = !uiState.daemonRootStatus.isApplying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusPassGreen)
                ) {
                    Text(
                        text = if (uiState.daemonRootStatus.isApplying) {
                            "Đang nạp trực tiếp qua Root..."
                        } else {
                            "Nạp trực tiếp 59 khóa vào 98-auto-dpi.sh (Root)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextOnAccentDark
                    )
                }
            }
        }

        // Save new profile card
        item(key = "save_profile_card") {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Lưu cấu hình hiện tại thành Profile",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newProfileName,
                            onValueChange = { newProfileName = it },
                            placeholder = {
                                Text(
                                    "Ví dụ: OneTap M1887 · DualGate",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_name_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        Button(
                            onClick = {
                                if (newProfileName.isNotBlank()) {
                                    onSaveProfile(newProfileName)
                                    newProfileName = ""
                                }
                            },
                            enabled = newProfileName.isNotBlank(),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("save_profile_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primary)
                        ) {
                            Text("Lưu", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Saved profile list
        item(key = "profiles_section_title") {
            Text(
                text = "Bộ Profile đã lưu (${uiState.profiles.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(items = uiState.profiles, key = { it.id }) { profile ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_card_${profile.id}"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "mode=${profile.config.mode.key} · g_mid=${TouchCurveEngine.fmt(profile.config.gMid)} · strafe=${if (profile.config.strafeMode) 1 else 0} · ${profile.timestamp}",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = { onLoadProfile(profile) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("load_profile_${profile.id}"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StatusPassGreen.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = StatusPassGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Nạp", color = StatusPassGreen, style = MaterialTheme.typography.labelLarge)
                        }
                        if (!profile.id.startsWith("preset_1357")) {
                            IconButton(
                                onClick = { onDeleteProfile(profile.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("delete_profile_${profile.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Xóa profile",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        // touch_accel.conf preview & export card
        item(key = "conf_preview_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, primary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "touch_accel.conf · Khớp 59 khóa thật",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Preset: ${cfg.daemon.activePreset.label} · enabled=${if (cfg.enabled) 1 else 0} · mode=${cfg.mode.key}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusPassGreen
                            )
                        }
                    }

                    Text(
                        text = confText,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimaryDark.copy(alpha = 0.88f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CockpitWellSurface)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                copyToClipboard(context, "touch_accel.conf", confText)
                                onLogAction("Đã sao chép nội dung touch_accel.conf")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_conf_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_config),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sao chép", style = MaterialTheme.typography.labelLarge)
                        }

                        OutlinedButton(
                            onClick = { createDocLauncher.launch("touch_accel.conf") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_conf_file_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.65f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = stringResource(R.string.cd_save_config),
                                tint = TelemetryCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lưu .conf", color = TelemetryCyan, style = MaterialTheme.typography.labelLarge)
                        }

                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "touch_accel.conf — TouchSwitch Cockpit Pro V10")
                                    putExtra(Intent.EXTRA_TEXT, confText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Chia sẻ touch_accel.conf"))
                                onLogAction("Đã mở bảng chia sẻ touch_accel.conf")
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("share_conf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(R.string.cd_share_config),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // One-line daemon command for 98-auto-dpi.sh (preset + numeric-only tune + accel on + optional DPI/FPS)
        item(key = "shell_command_card") {
            val d = cfg.daemon
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, TelemetryCyan.copy(alpha = 0.65f))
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
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = TelemetryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Lệnh 98-auto-dpi.sh (1 dòng · Kèm accel ${if (cfg.enabled) "on" else "off"})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Đúng chuẩn giá trị số [0-9.-] · Tự bật auto_touch_accel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusPassGreen
                                )
                            }
                        }
                    }

                    // Optional DPI (0 = Stock Device DPI, or 320..640) + FPS 120 controls for 98-auto-dpi.sh
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "DPI game com.garena.ffvn",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (d.targetDpi == 0) "Giữ nguyên gốc máy (Khuyên dùng)" else "${d.targetDpi} DPI",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (d.targetDpi == 0) StatusPassGreen else TelemetryCyan
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0, 420, 460, 500).forEach { dpiPreset ->
                                val selected = d.targetDpi == dpiPreset
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSetTargetDpi(dpiPreset) },
                                    label = {
                                        Text(
                                            text = if (dpiPreset == 0) "Gốc máy" else "$dpiPreset",
                                            fontFamily = MonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dpi_chip_$dpiPreset"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = (if (dpiPreset == 0) StatusPassGreen else TelemetryCyan).copy(alpha = 0.22f),
                                        selectedLabelColor = if (dpiPreset == 0) StatusPassGreen else TelemetryCyan
                                    )
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Kèm lệnh khóa FPS 120 (fps 120)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Switch(
                                checked = d.fps120,
                                onCheckedChange = onToggleFps120,
                                modifier = Modifier.testTag("fps_120_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = TelemetryCyan
                                )
                            )
                        }
                    }

                    Text(
                        text = shellCommand,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = TelemetryCyan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CockpitWellSurface)
                            .padding(10.dp)
                    )
                    Button(
                        onClick = {
                            copyToClipboard(context, "touchswitch_cmd", shellCommand)
                            onLogAction("Đã sao chép lệnh 98-auto-dpi.sh (59 khóa + accel ${if (cfg.enabled) "on" else "off"})")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("copy_shell_cmd_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TelemetryCyan)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = TextOnAccentDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sao chép lệnh 98-auto-dpi.sh (59 khóa + accel ${if (cfg.enabled) "on" else "off"})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextOnAccentDark
                        )
                    }
                }
            }
        }

        item(key = "bottom_spacer_export") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

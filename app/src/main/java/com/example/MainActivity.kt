package com.example

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.projection.MediaProjectionConfig
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MainTab
import com.example.model.SliderCatalog
import com.example.overlay.FloatingMacroService
import com.example.overlay.OverlayRuntimeBridge
import com.example.overlay.ScreenPoseOverlayService
import com.example.ui.components.MaxCapEditorDialog
import com.example.ui.components.ModulePickerDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.FireZoneScreen
import com.example.ui.screens.PoseOverlayScreen
import com.example.ui.screens.TuneScreen
import com.example.ui.theme.TouchSwitchTheme
import com.example.viewmodel.TouchSwitchUiState
import com.example.viewmodel.TouchSwitchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            TouchSwitchApp()
        }
    }
}

@Composable
fun TouchSwitchApp(viewModel: TouchSwitchViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAccessibilityStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    // Handle system back press when on secondary tabs
    BackHandler(enabled = uiState.selectedTab != MainTab.TUNE) {
        viewModel.selectTab(MainTab.TUNE)
    }

    TouchSwitchTheme(
        accentTheme = uiState.uiSettings.accentTheme,
        backgroundStyle = uiState.uiSettings.backgroundStyle
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val useNavRail = maxWidth >= 640.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        TouchSwitchBottomBar(
                            selectedTab = uiState.selectedTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        TouchSwitchNavRail(
                            selectedTab = uiState.selectedTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp)
                        ) {
                            TouchSwitchTabContent(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }

            // Settings dialog
            if (uiState.showSettingsDialog) {
                SettingsDialog(
                    uiSettings = uiState.uiSettings,
                    onSelectAccent = viewModel::setAccentTheme,
                    onSelectBackground = viewModel::setBackgroundStyle,
                    onToggleCompact = { compact ->
                        viewModel.updateUiSettings { it.copy(compactSliders = compact) }
                    },
                    onToggleShowLog = { show ->
                        viewModel.updateUiSettings { it.copy(showCommandLog = show) }
                    },
                    onResetAllMaxCaps = viewModel::resetAllMaxCaps,
                    onDismiss = { viewModel.openSettings(false) }
                )
            }

            // Per-slider MAX ceiling editor dialog
            val editingKey = uiState.editingMaxCapKey
            val editingSpec = editingKey?.let { SliderCatalog.byKey(it) }
            if (editingSpec != null) {
                MaxCapEditorDialog(
                    spec = editingSpec,
                    currentMax = uiState.maxCaps[editingSpec.key] ?: editingSpec.defaultMax,
                    onSaveMax = { newMax -> viewModel.updateMaxCap(editingSpec.key, newMax) },
                    onDismiss = { viewModel.openMaxCapEditor(null) }
                )
            }

            // Custom build module picker dialog
            if (uiState.showModulePickerDialog) {
                ModulePickerDialog(
                    activeModules = uiState.config.activeModules,
                    onAddModule = viewModel::addCustomModule,
                    onDismiss = { viewModel.openModulePicker(false) }
                )
            }
        }
    }
}

@Composable
private fun TouchSwitchTabContent(
    uiState: TouchSwitchUiState,
    viewModel: TouchSwitchViewModel
) {
    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Proceed to launch floating overlay whether notification is granted or not
        if (FloatingMacroService.canDrawOverlays(context)) {
            OverlayRuntimeBridge.syncConfigFromApp(uiState.config)
            FloatingMacroService.start(context)
        }
    }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (FloatingMacroService.canDrawOverlays(context)) {
            OverlayRuntimeBridge.syncConfigFromApp(uiState.config)
            FloatingMacroService.start(context)
            viewModel.logExportAction("Đã bật Icon Nổi Màn Hình (chạm icon để Bật/Tắt tự ngắm 2X)")
        } else {
            viewModel.logExportAction("Cần bật quyền Hiển thị trên ứng dụng khác để hiện Icon Nổi")
        }
    }

    val onToggleFloatingOverlay: () -> Unit = {
        if (uiState.overlayRuntime.isOverlayRunning) {
            FloatingMacroService.stop(context)
            viewModel.logExportAction("Đã tắt Icon Nổi Màn Hình")
        } else if (!FloatingMacroService.canDrawOverlays(context)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            overlayPermissionLauncher.launch(intent)
            viewModel.logExportAction("Mở cài đặt cấp quyền Hiển thị trên ứng dụng khác")
        } else {
            OverlayRuntimeBridge.syncConfigFromApp(uiState.config)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                FloatingMacroService.start(context)
            }
            viewModel.logExportAction("Đã bật Icon Nổi Màn Hình (chạm icon để Bật/Tắt tự ngắm 2X)")
        }
    }

    val mediaProjectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            OverlayRuntimeBridge.syncConfigFromApp(uiState.config)
            ScreenPoseOverlayService.start(context, result.resultCode, data)
            val poseCfg = uiState.poseRuntime.config
            viewModel.logExportAction("Đã bật Quét Đầu thời gian thực trên ${poseCfg.targetAppLabel}")
            val pkg = poseCfg.targetPackageName
            if (poseCfg.autoLaunchTargetApp && !pkg.isNullOrBlank()) {
                // Delay 550ms so Foreground Service + VirtualDisplay initialize cleanly BEFORE the game rotates/takes focus!
                Handler(Looper.getMainLooper()).postDelayed({
                    runCatching {
                        val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(launchIntent)
                        }
                    }
                }, 550L)
            }
        } else {
            viewModel.logExportAction("Bạn cần bấm Bắt đầu ngay (Toàn màn hình) để bật đọc màn hình trong game")
        }
    }

    val launchScreenCaptureConsent: () -> Unit = {
        val mpManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val captureIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            // Force entire-screen capture on Android 14+ so switching into Free Fire NEVER drops projection!
            mpManager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
        } else {
            mpManager.createScreenCaptureIntent()
        }
        mediaProjectionLauncher.launch(captureIntent)
    }

    val poseOverlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (FloatingMacroService.canDrawOverlays(context)) {
            launchScreenCaptureConsent()
        } else {
            viewModel.logExportAction("Cần cấp quyền Hiển thị trên ứng dụng khác để vẽ lớp phủ trong game")
        }
    }

    val onTogglePoseScan: () -> Unit = {
        if (uiState.poseRuntime.isRunning) {
            ScreenPoseOverlayService.stop(context)
            viewModel.logExportAction("Đã dừng Quét Màn Hình")
        } else if (!FloatingMacroService.canDrawOverlays(context)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            poseOverlayPermissionLauncher.launch(intent)
            viewModel.logExportAction("Mở cài đặt cấp quyền Hiển thị trên ứng dụng khác")
        } else {
            launchScreenCaptureConsent()
        }
    }

    when (uiState.selectedTab) {
        MainTab.TUNE -> TuneScreen(
            uiState = uiState,
            onToggleEnabled = viewModel::toggleEngineEnabled,
            onOpenSettings = { viewModel.openSettings(true) },
            onSelectExecutionMode = viewModel::selectExecutionMode,
            onSelectMode = viewModel::selectMode,
            onSelectDaemonPreset = viewModel::selectDaemonCombatPreset,
            onApplySteadySprayTier = viewModel::applySteadySprayTier,
            onUpdateMasterLift = viewModel::updateMasterLift,
            onUpdateMasterSteady = viewModel::updateMasterSteady,
            onUpdateMasterStrafe = viewModel::updateMasterStrafe,
            onUpdateMasterGlooReflex = viewModel::updateMasterGlooReflex,
            onToggleAutoApplyRoot = viewModel::toggleAutoApplyDaemonRoot,
            onApplyRootNow = viewModel::applyCurrentConfigToRootNow,
            onRefreshRootStatus = viewModel::refreshDaemonRootStatus,
            onToggleSteadyClimb = viewModel::toggleSteadyClimbEnabled,
            onToggleNoRootCrosshair = viewModel::toggleNoRootCrosshair,
            onSelectCrosshairStyle = viewModel::setCrosshairStyle,
            onToggleNoRootDragGuide = viewModel::toggleNoRootDragGuide,
            onRefreshAccessibility = viewModel::refreshAccessibilityStatus,
            onToggleFloatingOverlay = onToggleFloatingOverlay,
            onToggleQuickScopeArmed = viewModel::toggleQuickScopeArmed,
            onToggleQuickScopeAutoPreset = viewModel::toggleQuickScopeAutoPreset,
            onApplyQuickScopeSpeed = viewModel::applyQuickScopeSpeedPreset,
            onSelectQuickScopeMode = viewModel::selectQuickScopeInjectionMode,
            onToggleQuickScopeFlash = viewModel::toggleQuickScopeTapFlash,
            onSelectWeaponPreset = viewModel::selectWeaponPreset,
            onToggleStrafe = viewModel::toggleStrafeMode,
            onToggleScopeMode = viewModel::toggleScopeModeEnabled,
            onSelectScopeRange = viewModel::selectScopeRangePreset,
            onToggleScopeZeroGate = viewModel::toggleScopeZeroGate,
            onToggleScopeAutoOffGloo = viewModel::toggleScopeAutoOffOnGloo,
            onSliderChange = viewModel::updateSliderValue,
            onStepSlider = viewModel::stepSlider,
            onOpenMaxCap = { viewModel.openMaxCapEditor(it) },
            onOpenModulePicker = { viewModel.openModulePicker(true) },
            onRemoveModule = viewModel::removeCustomModule,
            onResetBaseline = viewModel::resetToDefaultBaseline,
            onJumpToZoneTab = { viewModel.selectTab(MainTab.ZONE) },
            onJumpToCalibrateScope = {
                viewModel.selectTab(MainTab.ZONE)
                viewModel.openFullScreenCalibrator(true, com.example.model.CalibrationTarget.SCOPE_BUTTON)
            }
        )

        MainTab.ZONE -> FireZoneScreen(
            uiState = uiState,
            onUpdateFireZone = viewModel::updateFireZone,
            onSelectCalibrationTarget = viewModel::selectCalibrationTarget,
            onMoveActiveCalibrationZone = viewModel::moveActiveCalibrationZone,
            onResizeActiveCalibrationZone = viewModel::resizeActiveCalibrationZone,
            onNudgeActiveCalibrationZone = viewModel::nudgeActiveCalibrationZone,
            onThreeTapComplete = viewModel::applyThreeTapCalibration,
            onOpenFullScreenCalibrator = viewModel::openFullScreenCalibrator,
            onApplyPreset = viewModel::applyFireZonePreset,
            onSetHudGuideUri = viewModel::setHudGuideUri,
            onToggleShowDefaultHud = viewModel::toggleShowDefaultHudBackground,
            onToggleSandboxScope = viewModel::toggleSandboxScopeActive,
            onSandboxTap = viewModel::handleSandboxTap,
            onUpdateGestureGate = viewModel::updateGestureGate,
            onSliderChange = viewModel::updateSliderValue,
            onStepSlider = viewModel::stepSlider,
            onOpenMaxCap = { viewModel.openMaxCapEditor(it) },
            onRecordSandboxSwipe = viewModel::recordSandboxSwipe
        )

        MainTab.POSE -> PoseOverlayScreen(
            uiState = uiState,
            onTogglePoseScan = onTogglePoseScan,
            onSelectTargetApp = viewModel::selectPoseTargetApp,
            onRefreshInstalledApps = viewModel::loadInstalledApps,
            onUpdatePoseConfig = viewModel::updatePoseOverlayConfig,
            onApplySelfPreset = viewModel::applySelfExclusionPreset,
            onApplyMeasuredFormula = viewModel::applyMeasuredHeadFormula
        )

        MainTab.EXPORT -> ExportScreen(
            uiState = uiState,
            onSaveProfile = viewModel::saveCurrentAsProfile,
            onLoadProfile = viewModel::loadProfile,
            onDeleteProfile = viewModel::deleteProfile,
            onSetTargetDpi = viewModel::setTargetDpi,
            onToggleFps120 = viewModel::toggleFps120,
            onApplyRootNow = viewModel::applyCurrentConfigToRootNow,
            onLogAction = viewModel::logExportAction
        )
    }
}

@Composable
private fun TouchSwitchBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = primary,
                    selectedTextColor = primary,
                    indicatorColor = primary.copy(alpha = 0.16f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun TouchSwitchNavRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = primary,
                    selectedTextColor = primary,
                    indicatorColor = primary.copy(alpha = 0.16f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.TUNE -> if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
    MainTab.ZONE -> if (selected) Icons.Filled.MyLocation else Icons.Outlined.MyLocation
    MainTab.POSE -> if (selected) Icons.Filled.AccessibilityNew else Icons.Outlined.AccessibilityNew
    MainTab.EXPORT -> if (selected) Icons.Filled.Description else Icons.Outlined.Description
}

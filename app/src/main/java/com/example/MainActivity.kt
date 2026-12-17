package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.MaxCapEditorDialog
import com.example.ui.components.MidnightAmbientBackdrop
import com.example.ui.components.ModulePickerDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.FireZoneScreen
import com.example.ui.screens.SplashIntroScreen
import com.example.ui.screens.TuneScreen
import com.example.ui.theme.CockpitActiveTile
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassDockSurface
import com.example.ui.theme.TextPrimaryDark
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
    var showSplash by rememberSaveable { mutableStateOf(true) }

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
    BackHandler(enabled = !showSplash && uiState.selectedTab != MainTab.TUNE) {
        viewModel.selectTab(MainTab.TUNE)
    }

    TouchSwitchTheme(
        accentTheme = uiState.uiSettings.accentTheme,
        backgroundStyle = uiState.uiSettings.backgroundStyle
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MidnightAmbientBackdrop(accentColor = MaterialTheme.colorScheme.primary) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 640.dp

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = ComposeColor.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useNavRail) {
                                TouchSwitchFloatingGlassDock(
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

            // Cinematic Waiting / Splash Intro Overlay before entering the dashboard
            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(),
                exit = fadeOut() + scaleOut(targetScale = 1.04f)
            ) {
                SplashIntroScreen(onFinished = { showSplash = false })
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

    when (uiState.selectedTab) {
        MainTab.TUNE -> TuneScreen(
            uiState = uiState,
            onToggleEnabled = viewModel::toggleEngineEnabled,
            onOpenSettings = { viewModel.openSettings(true) },
            onSelectExecutionMode = viewModel::selectExecutionMode,
            onSelectMode = viewModel::selectMode,
            onSelectDaemonPreset = viewModel::selectDaemonCombatPreset,
            onApplySteadySprayTier = viewModel::applySteadySprayTier,
            onApplyHyperBoost = viewModel::applyHyperSensitivityBoost,
            onToggleCloseRange = viewModel::toggleCloseRangeEnabled,
            onApplyCloseRangeTier = viewModel::applyCloseRangeTier,
            onUpdateMasterF1CloseHead = viewModel::updateMasterF1CloseHead,
            onUpdateMasterLiftAndSustain = viewModel::updateMasterLiftAndSustain,
            onUpdateMasterScopeUltraLight = viewModel::updateMasterScopeUltraLight,
            onUpdateMasterStrafe = viewModel::updateMasterStrafe,
            onUpdateMasterGlooReflex = viewModel::updateMasterGlooReflex,
            onSelectFormulaDuelOption = viewModel::selectFormulaDuelOption,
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

/**
 * Liquid Glass 2.0 Floating Capsule Navigation Dock — minimal, tactile, and edge-to-edge safe
 * via navigationBarsPadding().
 */
@Composable
private fun TouchSwitchFloatingGlassDock(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val dockShape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .clip(dockShape)
                .background(GlassDockSurface)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GlassBorderLight,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        )
                    ),
                    shape = dockShape
                )
                .padding(horizontal = 5.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val itemShape = RoundedCornerShape(10.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(itemShape)
                        .background(
                            if (selected) CockpitActiveTile else ComposeColor.Transparent
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) primary.copy(alpha = 0.65f) else ComposeColor.Transparent,
                            shape = itemShape
                        )
                        .clickable { onSelectTab(tab) }
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label,
                        tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) TextPrimaryDark else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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
        containerColor = GlassDockSurface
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
                    selectedIconColor = ComposeColor.White,
                    selectedTextColor = ComposeColor.White,
                    indicatorColor = primary.copy(alpha = 0.28f),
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
    MainTab.EXPORT -> if (selected) Icons.Filled.Description else Icons.Outlined.Description
}

package com.example.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Point
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Display
import android.view.Gravity
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.TouchSwitchRepository
import com.example.model.CrosshairStyle
import com.example.model.DaemonCombatPreset
import com.example.model.DaemonPresetFactory
import com.example.model.DeviceExecutionMode
import com.example.model.EngineConfig
import com.example.model.NoRootToolkitConfig
import com.example.model.QuickScopeInjectionMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * Floating Tactical Macro Bubble Service (SYSTEM_ALERT_WINDOW).
 *
 * - Sources 100% of Fire & 2X Scope button coordinates directly from the user's calibrated
 *   "Vùng bắn" DataStore (auto-loaded on service start + live synced with the app).
 * - Draggable 56dp circular HUD icon stays on top of Free Fire without stealing game touch focus.
 * - Single tap: Arms/Disarms Quick-Scope Mode (lia lên nhẹ nút bắn → tự bấm nút 2X siêu tốc).
 * - Tap "⚙ CHỈNH": Compact in-game control panel with live Vùng bắn coordinates, 1-tap injection
 *   channel selector (Tự động / Input 1ms / Stylus 1ms / Evdev), Test 2X with 200ms visual purple
 *   hit flash, live ms/px steppers, and 98-auto-dpi.sh quick presets.
 */
class FloatingMacroService : Service() {

    companion object {
        const val ACTION_START = "com.example.overlay.ACTION_START"
        const val ACTION_STOP = "com.example.overlay.ACTION_STOP"
        private const val CHANNEL_ID = "touchswitch_floating_macro"
        private const val NOTIF_ID = 5901

        fun canDrawOverlays(context: Context): Boolean =
            Settings.canDrawOverlays(context)

        fun start(context: Context) {
            val intent = Intent(context, FloatingMacroService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingMacroService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private lateinit var windowManager: WindowManager
    private lateinit var displayManager: DisplayManager
    private lateinit var repository: TouchSwitchRepository
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var rootEngine: QuickScopeRootEngine? = null

    private var bubbleRoot: LinearLayout? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panelRoot: LinearLayout? = null
    private var panelParams: WindowManager.LayoutParams? = null

    // Brief non-touchable purple flash ring to visually verify the exact tapped 2X pixel
    private var flashView: View? = null
    private var flashHideJob: Job? = null

    // No-Root & Universal non-touchable visual assists (Center Crosshair + Fire-Zone Drag Guide)
    private var crosshairView: CrosshairOverlayView? = null
    private var dragGuideView: DragGuideOverlayView? = null

    private var bubbleCircleView: FrameLayout? = null
    private var bubbleTitleText: TextView? = null
    private var bubbleSubText: TextView? = null
    private var panelStatusText: TextView? = null
    private var panelCoordsText: TextView? = null
    private var panelDebugText: TextView? = null
    private var panelArmButton: TextView? = null
    private var panelSteadyClimbButton: TextView? = null
    private var panelDelayValue: TextView? = null
    private var panelHoldValue: TextView? = null
    private var panelDragValue: TextView? = null
    private var panelSteadySpeedValue: TextView? = null
    private val panelModeButtons = LinkedHashMap<QuickScopeInjectionMode, TextView>()

    private var panelVisible = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        repository = TouchSwitchRepository(applicationContext)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        startAsForeground()

        if (!canDrawOverlays(this)) {
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(isOverlayRunning = false, lastStatus = "Chưa cấp quyền Hiển thị trên ứng dụng khác")
            }
            stopSelf()
            return START_NOT_STICKY
        }

        if (bubbleRoot == null) {
            attachFloatingBubble()
            syncSavedZoneConfigAndStartEngine()
            observeStateUpdates()
        }

        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(isOverlayRunning = true)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        rootEngine?.stop()
        rootEngine = null
        removeOverlayViews()
        uiScope.cancel()
        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(isOverlayRunning = false, lastStatus = "Đã ẩn icon nổi")
        }
        super.onDestroy()
    }

    /**
     * Loads the exact saved "Vùng bắn" config from DataStore immediately so Fire & 2X coordinates
     * are 100% accurate even if MainActivity was swiped away, then keeps observing updates.
     */
    private fun syncSavedZoneConfigAndStartEngine() {
        uiScope.launch {
            var initialMode = DeviceExecutionMode.ROOT
            runCatching {
                val persisted = repository.persistedState.first()
                initialMode = persisted.uiSettings.executionMode
                OverlayRuntimeBridge.syncConfigFromApp(persisted.config)
                OverlayRuntimeBridge.syncExecutionSettingsFromApp(
                    mode = persisted.uiSettings.executionMode,
                    noRootToolkit = persisted.uiSettings.noRootToolkit,
                    accessibilityConnected = TouchAssistAccessibilityService.isEnabledInSettings(applicationContext)
                )
            }
            if (initialMode == DeviceExecutionMode.ROOT) {
                startRootEngine()
            } else {
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(
                        lastStatus = if (TouchAssistAccessibilityService.isConnected()) {
                            "Không Root · Trợ năng sẵn sàng"
                        } else {
                            "Không Root · Chưa bật Trợ năng (Tâm nổi vẫn chạy)"
                        }
                    )
                }
            }
            // Keep syncing whenever user modifies settings, mode, or Fire/Scope coords in the app
            repository.persistedState.collectLatest { persisted ->
                OverlayRuntimeBridge.syncConfigFromApp(persisted.config)
                OverlayRuntimeBridge.syncExecutionSettingsFromApp(
                    mode = persisted.uiSettings.executionMode,
                    noRootToolkit = persisted.uiSettings.noRootToolkit,
                    accessibilityConnected = TouchAssistAccessibilityService.isEnabledInSettings(applicationContext)
                )
                if (persisted.uiSettings.executionMode == DeviceExecutionMode.ROOT) {
                    if (rootEngine == null) startRootEngine()
                } else {
                    rootEngine?.stop()
                    rootEngine = null
                }
            }
        }
    }

    private fun startAsForeground() {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, FloatingMacroService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("TouchSwitch · Icon Bật Ngắm Nhanh")
            .setContentText("Lấy tọa độ trực tiếp từ Vùng bắn · Chạm icon nổi để bật/tắt 2X⚡")
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "Tắt icon nổi", stopIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(
                CHANNEL_ID,
                "TouchSwitch Icon Nổi",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Giữ icon nổi chuyển chế độ bắn ống ngắm & bật ngắm nhanh"
                setShowBadge(false)
            }
            nm.createNotificationChannel(ch)
        }
    }

    private fun currentDisplayRotationDeg(): Int {
        val rot = displayManager.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        return when (rot) {
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }
    }

    private fun currentScreenSizePx(): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.maximumWindowMetrics.bounds
            bounds.width().coerceAtLeast(1) to bounds.height().coerceAtLeast(1)
        } else {
            val pt = Point()
            @Suppress("DEPRECATION")
            displayManager.getDisplay(Display.DEFAULT_DISPLAY)?.getRealSize(pt)
            val w = if (pt.x > 0) pt.x else resources.displayMetrics.widthPixels
            val h = if (pt.y > 0) pt.y else resources.displayMetrics.heightPixels
            w.coerceAtLeast(1) to h.coerceAtLeast(1)
        }
    }

    private fun overlayWindowType(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    } else {
        @Suppress("DEPRECATION")
        WindowManager.LayoutParams.TYPE_PHONE
    }

    private fun startRootEngine() {
        if (rootEngine != null) return
        val engine = QuickScopeRootEngine(
            apkPath = applicationInfo.sourceDir,
            rotationProvider = ::currentDisplayRotationDeg,
            screenSizeProvider = ::currentScreenSizePx,
            onTapInjected = { nx, ny -> flashScopeHitMarker(nx, ny) }
        )
        rootEngine = engine
        engine.start()
    }

    /**
     * Flashes a tiny non-touchable purple crosshair ring at (normX, normY) for 200ms so the user
     * can visually verify on Free Fire that the tap hits dead-center on their calibrated 2X button.
     */
    private fun flashScopeHitMarker(normX: Float, normY: Float) {
        uiScope.launch {
            hideFlashMarker()
            val (screenW, screenH) = currentScreenSizePx()
            val sizePx = dp(34)
            val params = WindowManager.LayoutParams(
                sizePx,
                sizePx,
                overlayWindowType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = (normX * screenW - sizePx / 2f).toInt()
                y = (normY * screenH - sizePx / 2f).toInt()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }

            val marker = View(this@FloatingMacroService).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#66C084FC"))
                    setStroke(dp(3), Color.parseColor("#FFF0ABFC"))
                }
            }
            flashView = marker
            runCatching { windowManager.addView(marker, params) }
            flashHideJob?.cancel()
            flashHideJob = uiScope.launch {
                delay(200L)
                hideFlashMarker()
            }
        }
    }

    private fun hideFlashMarker() {
        flashHideJob?.cancel()
        flashHideJob = null
        flashView?.let { runCatching { windowManager.removeView(it) } }
        flashView = null
    }

    private fun observeStateUpdates() {
        uiScope.launch {
            OverlayRuntimeBridge.state.collectLatest { state ->
                renderBubbleState(state)
                renderPanelState(state)
                syncCrosshairOverlay(state.noRootToolkit)
                syncDragGuideOverlay(state)
            }
        }
    }

    private fun syncCrosshairOverlay(toolkit: NoRootToolkitConfig) {
        if (!toolkit.crosshairEnabled) {
            crosshairView?.let { runCatching { windowManager.removeView(it) } }
            crosshairView = null
            return
        }
        val sizePx = dp((toolkit.crosshairSizeDp * 2 + 12).coerceIn(32, 88))
        val existing = crosshairView
        if (existing != null) {
            existing.updateConfig(toolkit.crosshairStyle, dp(toolkit.crosshairSizeDp).toFloat())
            return
        }
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        val view = CrosshairOverlayView(this, toolkit.crosshairStyle, dp(toolkit.crosshairSizeDp).toFloat())
        crosshairView = view
        runCatching { windowManager.addView(view, params) }
    }

    private fun syncDragGuideOverlay(state: OverlayRuntimeState) {
        if (!state.noRootToolkit.dragGuideEnabled) {
            dragGuideView?.let { runCatching { windowManager.removeView(it) } }
            dragGuideView = null
            return
        }
        val (screenW, screenH) = currentScreenSizePx()
        val fz = state.activeConfig.fireZone
        val guideW = dp(44)
        val guideH = dp(132)
        val targetX = (fz.centerX * screenW - guideW / 2f).toInt()
        val targetY = (fz.centerY * screenH - guideH + dp(18)).toInt().coerceAtLeast(0)

        val existing = dragGuideView
        if (existing != null) {
            val lp = existing.layoutParams as? WindowManager.LayoutParams
            if (lp != null && (lp.x != targetX || lp.y != targetY)) {
                lp.x = targetX
                lp.y = targetY
                runCatching { windowManager.updateViewLayout(existing, lp) }
            }
            return
        }

        val params = WindowManager.LayoutParams(
            guideW,
            guideH,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = targetX
            y = targetY
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        val view = DragGuideOverlayView(this)
        dragGuideView = view
        runCatching { windowManager.addView(view, params) }
    }

    private fun fireTestScopeTapUniversal() {
        val st = OverlayRuntimeBridge.state.value
        if (st.executionMode == DeviceExecutionMode.ROOT) {
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(lastStatus = "Đang test bấm vào tâm 2X (Root)...")
            }
            rootEngine?.fireTestScopeTap()
            return
        }

        val sc = st.activeConfig.scopeConfig
        val (w, h) = currentScreenSizePx()
        val px = sc.zoneCenterX * w
        val py = sc.zoneCenterY * h
        val holdMs = st.activeConfig.quickScope.tapHoldMs.toLong()
        val dispatched = TouchAssistAccessibilityService.performTap(px, py, holdMs) { ok ->
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    triggerCount = if (ok) it.triggerCount + 1 else it.triggerCount,
                    lastStatus = if (ok) "Trợ năng: Đã bấm nút 2X (${holdMs}ms)" else "Trợ năng bị hủy giữa chừng"
                )
            }
        }
        if (dispatched) {
            if (st.activeConfig.quickScope.showTapFlash) {
                flashScopeHitMarker(sc.zoneCenterX, sc.zoneCenterY)
            }
        } else {
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(lastStatus = "Chưa bật Trợ năng TouchSwitch (vào Cài đặt → Trợ năng)")
            }
        }
    }

    private fun fireTestSteadyGlideUniversal() {
        val st = OverlayRuntimeBridge.state.value
        if (st.executionMode == DeviceExecutionMode.ROOT) {
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(lastStatus = "Đang test Bù Kéo Đều 100Hz (Root)...")
            }
            rootEngine?.fireTestSteadyGlide()
            return
        }

        val fz = st.activeConfig.fireZone
        val scClimb = st.activeConfig.steadyClimb
        val (w, h) = currentScreenSizePx()
        val startX = fz.centerX * w
        val startY = fz.centerY * h
        val durationMs = scClimb.durationMs.coerceIn(160, 1800).toLong()
        val travelPx = (scClimb.speedPxS * (durationMs / 1000f)).coerceIn(140f, h * 0.72f)
        val endY = (startY - travelPx).coerceAtLeast(h * 0.05f)
        val dispatched = TouchAssistAccessibilityService.performSteadyGlide(
            startX = startX,
            startY = startY,
            endX = startX,
            endY = endY,
            durationMs = durationMs
        ) { ok ->
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    steadyClimbTriggerCount = if (ok) it.steadyClimbTriggerCount + 1 else it.steadyClimbTriggerCount,
                    lastStatus = if (ok) "Trợ năng: Đã kéo đều ${travelPx.toInt()}px (${durationMs}ms)" else "Trợ năng kéo đều bị hủy"
                )
            }
        }
        if (!dispatched) {
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(lastStatus = "Chưa bật Trợ năng TouchSwitch (vào Cài đặt → Trợ năng)")
            }
        }
    }

    private fun persistOverlayMutation(updated: EngineConfig) {
        OverlayRuntimeBridge.emitOverlayConfigMutation(updated)
        if (OverlayRuntimeBridge.onConfigMutatedFromOverlay == null) {
            uiScope.launch {
                runCatching { repository.saveConfig(updated) }
            }
        }
    }

    private fun attachFloatingBubble() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(18)
            y = dp(130)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        bubbleParams = params

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val circle = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
            elevation = dp(8).toFloat()
        }
        val innerCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        val titleTv = TextView(this).apply {
            text = "QS"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val subTv = TextView(this).apply {
            text = "TẮT"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
        }
        innerCol.addView(titleTv)
        innerCol.addView(subTv)
        circle.addView(innerCol)

        val menuPill = TextView(this).apply {
            text = "CHỈNH"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#E2E8F0"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(3), dp(8), dp(3))
            background = roundedBg(Color.parseColor("#D90F172A"), Color.parseColor("#64748B"), 10f, 1)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(3)
            }
            setOnClickListener { toggleControlPanel() }
        }

        container.addView(circle)
        container.addView(menuPill)

        var initX = 0
        var initY = 0
        var downRawX = 0f
        var downRawY = 0f
        var dragged = false

        circle.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initX = params.x
                    initY = params.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    dragged = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) {
                        dragged = true
                    }
                    params.x = initX + dx
                    params.y = initY + dy
                    runCatching { windowManager.updateViewLayout(container, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragged) {
                        if (OverlayRuntimeBridge.state.value.executionMode == DeviceExecutionMode.NO_ROOT) {
                            fireTestScopeTapUniversal()
                        } else {
                            toggleQuickScopeArmed()
                        }
                    }
                    true
                }
                else -> false
            }
        }

        bubbleCircleView = circle
        bubbleTitleText = titleTv
        bubbleSubText = subTv
        bubbleRoot = container

        windowManager.addView(container, params)
        renderBubbleState(OverlayRuntimeBridge.state.value)
    }

    private fun toggleQuickScopeArmed() {
        val cur = OverlayRuntimeBridge.state.value.activeConfig
        val nextArmed = !cur.quickScope.quickScopeArmed
        var nextCfg = cur.copy(quickScope = cur.quickScope.copy(quickScopeArmed = nextArmed))

        if (cur.quickScope.autoSwitchDaemonPreset) {
            val targetPreset = if (nextArmed) {
                DaemonCombatPreset.SCOPE_2X_4X
            } else {
                DaemonCombatPreset.SMG_STEADY_SPRAY
            }
            nextCfg = DaemonPresetFactory.buildConfig(
                preset = targetPreset,
                preserveFireZone = cur.fireZone,
                preserveScopeConfig = cur.scopeConfig,
                preserveGestureGate = cur.gestureGate,
                preserveQuickScope = nextCfg.quickScope,
                preserveSteadyClimb = cur.steadyClimb,
                preserveAutoApplyRoot = cur.daemon.autoApplyDaemonRoot,
                preserveDpi = cur.daemon.targetDpi,
                preserveFps120 = cur.daemon.fps120
            )
            rootEngine?.applyDaemonConfigAsync(nextCfg, targetPreset.label)
        }

        persistOverlayMutation(nextCfg)
    }

    private fun toggleSteadyClimbFromOverlay() {
        val cur = OverlayRuntimeBridge.state.value.activeConfig
        val nextEnabled = !cur.steadyClimb.enabled
        val updated = cur.copy(steadyClimb = cur.steadyClimb.copy(enabled = nextEnabled))
        persistOverlayMutation(updated)
        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(lastStatus = if (nextEnabled) "Đã BẬT Bù Kéo Đều 100Hz (${updated.steadyClimb.speedPxS} px/s)" else "Đã TẮT Bù Kéo Đều 100Hz")
        }
    }

    private fun toggleControlPanel() {
        if (panelVisible) {
            hideControlPanel()
        } else {
            showControlPanel()
        }
    }

    private fun showControlPanel() {
        if (panelRoot != null) {
            panelVisible = true
            return
        }

        val bParams = bubbleParams
        val params = WindowManager.LayoutParams(
            dp(290),
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = ((bParams?.x ?: dp(18)) + dp(68)).coerceAtLeast(dp(12))
            y = (bParams?.y ?: dp(48)).coerceAtLeast(dp(14))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        panelParams = params

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = roundedBg(Color.parseColor("#EB0B1220"), Color.parseColor("#C084FC"), 16f, 2)
            elevation = dp(10).toFloat()
        }

        // Header row
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val headerTitle = TextView(this).apply {
            text = "TouchSwitch · Macro Bật Ngắm"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#F8FAFC"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val closeBtn = TextView(this).apply {
            text = "✕"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(dp(10), dp(4), dp(4), dp(4))
            setOnClickListener { hideControlPanel() }
        }
        headerRow.addView(headerTitle)
        headerRow.addView(closeBtn)
        root.addView(headerRow)

        val statusTv = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, dp(2), 0, dp(2))
        }
        panelStatusText = statusTv
        root.addView(statusTv)

        val coordsTv = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#E9D5FF"))
            setPadding(0, 0, 0, dp(2))
        }
        panelCoordsText = coordsTv
        root.addView(coordsTv)

        val debugTv = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#34D399"))
            setPadding(0, 0, 0, dp(6))
        }
        panelDebugText = debugTv
        root.addView(debugTv)

        // Primary Quick-Scope ARM toggle button
        val armBtn = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(7), dp(10), dp(7))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(5) }
            setOnClickListener { toggleQuickScopeArmed() }
        }
        panelArmButton = armBtn
        root.addView(armBtn)

        // Active 100Hz Steady-Climb toggle button (Bullets #2-#15 anti-chest-drop)
        val steadyBtn = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(7), dp(10), dp(7))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(6) }
            setOnClickListener { toggleSteadyClimbFromOverlay() }
        }
        panelSteadyClimbButton = steadyBtn
        root.addView(steadyBtn)

        // Dual Action Test Row: Test 2X + Test Kéo Đều 100Hz
        val testRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(7) }
        }
        val testBtn = TextView(this).apply {
            text = "Test 2X"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#0B1220"))
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(7), dp(6), dp(7))
            background = roundedBg(Color.parseColor("#38BDF8"), Color.parseColor("#7DD3FC"), 9f, 1)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { fireTestScopeTapUniversal() }
        }
        val testGlideBtn = TextView(this).apply {
            text = "Test Kéo Đều"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#0B1220"))
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(7), dp(6), dp(7))
            background = roundedBg(Color.parseColor("#34D399"), Color.parseColor("#6EE7B7"), 9f, 1)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(5)
            }
            setOnClickListener { fireTestSteadyGlideUniversal() }
        }
        testRow.addView(testBtn)
        testRow.addView(testGlideBtn)
        root.addView(testRow)

        // Injection Channel Selector (Tự động / Input 1ms / Stylus 1ms / Evdev)
        val modeLabel = TextView(this).apply {
            text = "Kênh bơm chạm Root (<1ms):"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, dp(3))
        }
        root.addView(modeLabel)

        val modeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(7) }
        }
        panelModeButtons.clear()
        QuickScopeInjectionMode.entries.forEachIndexed { idx, mode ->
            val btn = TextView(this).apply {
                text = mode.shortLabel
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(6), dp(4), dp(6))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) marginStart = dp(4)
                }
                setOnClickListener {
                    adjustQuickScope { it.copy(injectionMode = mode) }
                    OverlayRuntimeBridge.updateFromOverlay {
                        it.copy(lastStatus = "Kênh bơm chạm → ${mode.label}")
                    }
                }
            }
            panelModeButtons[mode] = btn
            modeRow.addView(btn)
        }
        root.addView(modeRow)

        // Live Delay / Hold / TriggerDrag stepper rows
        val delayRow = buildStepperRow(
            label = "Trễ bật ngắm",
            onMinus = { adjustQuickScope { it.copy(triggerDelayMs = (it.triggerDelayMs - 2).coerceAtLeast(0)) } },
            onPlus = { adjustQuickScope { it.copy(triggerDelayMs = (it.triggerDelayMs + 2).coerceAtMost(120)) } }
        )
        panelDelayValue = delayRow.second
        root.addView(delayRow.first)

        val holdRow = buildStepperRow(
            label = "Giữ chạm 2X",
            onMinus = { adjustQuickScope { it.copy(tapHoldMs = (it.tapHoldMs - 2).coerceAtLeast(8)) } },
            onPlus = { adjustQuickScope { it.copy(tapHoldMs = (it.tapHoldMs + 2).coerceAtMost(100)) } }
        )
        panelHoldValue = holdRow.second
        root.addView(holdRow.first)

        val dragRow = buildStepperRow(
            label = "Nhích lia bắn",
            onMinus = { adjustQuickScope { it.copy(triggerDragPx = (it.triggerDragPx - 1).coerceAtLeast(0)) } },
            onPlus = { adjustQuickScope { it.copy(triggerDragPx = (it.triggerDragPx + 1).coerceAtMost(48)) } }
        )
        panelDragValue = dragRow.second
        root.addView(dragRow.first)

        val steadySpeedRow = buildStepperRow(
            label = "Kéo đều 100Hz",
            onMinus = { adjustSteadyClimb { it.copy(speedPxS = (it.speedPxS - 100).coerceAtLeast(80)) } },
            onPlus = { adjustSteadyClimb { it.copy(speedPxS = (it.speedPxS + 100).coerceAtMost(7200)) } }
        )
        panelSteadySpeedValue = steadySpeedRow.second
        root.addView(steadySpeedRow.first)

        // Quick 98-auto-dpi.sh Preset Row (4 presets including Tiểu Liên Sấy Đầu)
        val presetLabel = TextView(this).apply {
            text = "Nạp nhanh 59 khóa (98-auto-dpi.sh):"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, dp(4), 0, dp(4))
        }
        root.addView(presetLabel)

        val presetRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        listOf(
            "Tiểu Liên" to DaemonCombatPreset.SMG_STEADY_SPRAY,
            "Ngắm 2X" to DaemonCombatPreset.SCOPE_2X_4X,
            "Địch Chạy" to DaemonCombatPreset.MOVING_ALLROUND,
            "Shotgun" to DaemonCombatPreset.SHOTGUN_JDRAG
        ).forEachIndexed { idx, (shortName, preset) ->
            val btn = TextView(this).apply {
                text = shortName
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#F8FAFC"))
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(7), dp(4), dp(7))
                background = roundedBg(Color.parseColor("#1E293B"), Color.parseColor("#475569"), 8f, 1)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) marginStart = dp(4)
                }
                setOnClickListener { applyPresetFromOverlay(preset) }
            }
            presetRow.addView(btn)
        }
        root.addView(presetRow)

        // Stop overlay footer button
        val stopOverlayBtn = TextView(this).apply {
            text = "Ẩn icon nổi khỏi màn hình"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            setTextColor(Color.parseColor("#FB7185"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(2))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(4) }
            setOnClickListener { stopSelf() }
        }
        root.addView(stopOverlayBtn)

        panelRoot = root
        panelVisible = true
        windowManager.addView(root, params)
        renderPanelState(OverlayRuntimeBridge.state.value)
    }

    private fun buildStepperRow(
        label: String,
        onMinus: () -> Unit,
        onPlus: () -> Unit
    ): Pair<LinearLayout, TextView> {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(5) }
        }
        val labelTv = TextView(this).apply {
            text = label
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTextColor(Color.parseColor("#CBD5E1"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val minusBtn = TextView(this).apply {
            text = "−"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#F8FAFC"))
            gravity = Gravity.CENTER
            background = roundedBg(Color.parseColor("#1E293B"), Color.parseColor("#475569"), 8f, 1)
            layoutParams = LinearLayout.LayoutParams(dp(30), dp(28))
            setOnClickListener { onMinus() }
        }
        val valTv = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#F59E0B"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(dp(56), LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        val plusBtn = TextView(this).apply {
            text = "+"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#F8FAFC"))
            gravity = Gravity.CENTER
            background = roundedBg(Color.parseColor("#1E293B"), Color.parseColor("#475569"), 8f, 1)
            layoutParams = LinearLayout.LayoutParams(dp(30), dp(28))
            setOnClickListener { onPlus() }
        }
        row.addView(labelTv)
        row.addView(minusBtn)
        row.addView(valTv)
        row.addView(plusBtn)
        return row to valTv
    }

    private fun adjustQuickScope(transform: (com.example.model.QuickScopeMacroConfig) -> com.example.model.QuickScopeMacroConfig) {
        val cur = OverlayRuntimeBridge.state.value.activeConfig
        val updated = cur.copy(quickScope = transform(cur.quickScope))
        persistOverlayMutation(updated)
    }

    private fun adjustSteadyClimb(transform: (com.example.model.SteadyClimbMacroConfig) -> com.example.model.SteadyClimbMacroConfig) {
        val cur = OverlayRuntimeBridge.state.value.activeConfig
        val updated = cur.copy(steadyClimb = transform(cur.steadyClimb))
        persistOverlayMutation(updated)
    }

    private fun applyPresetFromOverlay(preset: DaemonCombatPreset) {
        val cur = OverlayRuntimeBridge.state.value.activeConfig
        val built = DaemonPresetFactory.buildConfig(
            preset = preset,
            preserveFireZone = cur.fireZone,
            preserveScopeConfig = cur.scopeConfig,
            preserveGestureGate = cur.gestureGate,
            preserveQuickScope = cur.quickScope,
            preserveSteadyClimb = cur.steadyClimb,
            preserveAutoApplyRoot = cur.daemon.autoApplyDaemonRoot,
            preserveDpi = cur.daemon.targetDpi,
            preserveFps120 = cur.daemon.fps120
        )
        persistOverlayMutation(built)
        rootEngine?.applyDaemonConfigAsync(built, preset.label)
    }

    private fun hideControlPanel() {
        panelRoot?.let { runCatching { windowManager.removeView(it) } }
        panelRoot = null
        panelParams = null
        panelStatusText = null
        panelCoordsText = null
        panelDebugText = null
        panelArmButton = null
        panelSteadyClimbButton = null
        panelDelayValue = null
        panelHoldValue = null
        panelDragValue = null
        panelSteadySpeedValue = null
        panelModeButtons.clear()
        panelVisible = false
    }

    private fun removeOverlayViews() {
        hideFlashMarker()
        hideControlPanel()
        crosshairView?.let { runCatching { windowManager.removeView(it) } }
        crosshairView = null
        dragGuideView?.let { runCatching { windowManager.removeView(it) } }
        dragGuideView = null
        bubbleRoot?.let { runCatching { windowManager.removeView(it) } }
        bubbleRoot = null
        bubbleParams = null
    }

    private fun renderBubbleState(state: OverlayRuntimeState) {
        val isNoRoot = state.executionMode == DeviceExecutionMode.NO_ROOT
        val armed = state.quickScopeArmed
        val steadyOn = state.activeConfig.steadyClimb.enabled
        val bgColor = when {
            isNoRoot -> Color.parseColor("#EB0C2A42")
            armed -> Color.parseColor("#EB3B0764")
            steadyOn -> Color.parseColor("#EB064E3B")
            else -> Color.parseColor("#DE0F172A")
        }
        val strokeColor = when {
            isNoRoot -> if (state.accessibilityConnected) Color.parseColor("#38BDF8") else Color.parseColor("#F59E0B")
            armed -> Color.parseColor("#C084FC")
            steadyOn -> Color.parseColor("#34D399")
            else -> Color.parseColor("#64748B")
        }
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(bgColor)
            setStroke(dp(if (armed || steadyOn || isNoRoot) 3 else 2), strokeColor)
        }
        bubbleCircleView?.background = drawable
        bubbleTitleText?.text = when {
            isNoRoot -> "2X"
            armed -> "2X ON"
            steadyOn -> "SẤY"
            else -> "TS"
        }
        bubbleTitleText?.setTextColor(
            when {
                isNoRoot -> Color.parseColor("#38BDF8")
                armed -> Color.parseColor("#E9D5FF")
                steadyOn -> Color.parseColor("#6EE7B7")
                else -> Color.parseColor("#F59E0B")
            }
        )
        val delayMs = state.activeConfig.quickScope.triggerDelayMs
        val steadySpd = state.activeConfig.steadyClimb.speedPxS
        bubbleSubText?.text = when {
            isNoRoot -> if (state.accessibilityConnected) "TAP" else "HUD"
            armed && steadyOn -> "${delayMs}ms+"
            armed -> "${delayMs}ms"
            steadyOn -> "${steadySpd}px"
            else -> "TẮT"
        }
        bubbleSubText?.setTextColor(if (armed || steadyOn || state.accessibilityConnected) Color.parseColor("#34D399") else Color.parseColor("#94A3B8"))
    }

    private fun renderPanelState(state: OverlayRuntimeState) {
        if (!panelVisible) return
        val isNoRoot = state.executionMode == DeviceExecutionMode.NO_ROOT
        val qs = state.activeConfig.quickScope
        val scClimb = state.activeConfig.steadyClimb
        val fz = state.activeConfig.fireZone
        val sc = state.activeConfig.scopeConfig
        val armed = state.quickScopeArmed

        val modePrefix = if (isNoRoot) "[KHÔNG ROOT] " else "[ROOT] "
        panelStatusText?.text = "$modePrefix${state.lastStatus} · 2X#${state.triggerCount} · Đều#${state.steadyClimbTriggerCount}"
        panelCoordsText?.text = String.format(
            Locale.US,
            "Vùng nút: Bắn(%.0f%%,%.0f%%) · 2X(%.0f%%,%.0f%%)",
            fz.centerX * 100f,
            fz.centerY * 100f,
            sc.zoneCenterX * 100f,
            sc.zoneCenterY * 100f
        )
        panelDebugText?.text = if (isNoRoot) {
            if (state.accessibilityConnected) {
                "Chạm vòng tròn 2X để bấm ngắm nhanh qua Trợ năng · Test Kéo Đều để vuốt mẫu"
            } else {
                "Bật Trợ năng TouchSwitch trong Cài đặt để dùng nút bấm 2X & kéo đều"
            }
        } else if (state.lastTouchDebug.isNotBlank()) {
            state.lastTouchDebug
        } else {
            "Chạm nút bắn trong game để xem báo TRONG/NGOÀI vùng bắn"
        }

        panelArmButton?.apply {
            text = if (isNoRoot) {
                "BẤM NGẮM 2X NGAY (TRỢ NĂNG KHÔNG ROOT)"
            } else if (armed) {
                "ĐANG BẬT: Lia bắn → Bật ngắm ${qs.triggerDelayMs}ms"
            } else {
                "BẬT CHẾ ĐỘ LIA BẮN TỰ NGẮM 2X"
            }
            setTextColor(if (armed || isNoRoot) Color.parseColor("#0B1220") else Color.parseColor("#F8FAFC"))
            background = roundedBg(
                fill = if (isNoRoot) Color.parseColor("#38BDF8") else if (armed) Color.parseColor("#C084FC") else Color.parseColor("#1E293B"),
                stroke = if (isNoRoot) Color.parseColor("#7DD3FC") else if (armed) Color.parseColor("#E9D5FF") else Color.parseColor("#C084FC"),
                radiusDp = 10f,
                strokeDp = 1
            )
            setOnClickListener {
                if (isNoRoot) fireTestScopeTapUniversal() else toggleQuickScopeArmed()
            }
        }

        panelSteadyClimbButton?.apply {
            text = if (scClimb.enabled) {
                "BÙ KÉO ĐỀU 100Hz: BẬT (${scClimb.speedPxS} px/s)"
            } else {
                "BÙ KÉO ĐỀU 100Hz: ĐANG TẮT"
            }
            setTextColor(if (scClimb.enabled) Color.parseColor("#0B1220") else Color.parseColor("#CBD5E1"))
            background = roundedBg(
                fill = if (scClimb.enabled) Color.parseColor("#34D399") else Color.parseColor("#1E293B"),
                stroke = if (scClimb.enabled) Color.parseColor("#6EE7B7") else Color.parseColor("#475569"),
                radiusDp = 10f,
                strokeDp = 1
            )
        }

        panelModeButtons.forEach { (mode, btn) ->
            val selected = qs.injectionMode == mode
            btn.setTextColor(if (selected) Color.parseColor("#0B1220") else Color.parseColor("#CBD5E1"))
            btn.background = roundedBg(
                fill = if (selected) Color.parseColor("#34D399") else Color.parseColor("#1E293B"),
                stroke = if (selected) Color.parseColor("#6EE7B7") else Color.parseColor("#475569"),
                radiusDp = 7f,
                strokeDp = 1
            )
        }

        panelDelayValue?.text = "${qs.triggerDelayMs}ms"
        panelHoldValue?.text = "${qs.tapHoldMs}ms"
        panelDragValue?.text = if (qs.triggerDragPx == 0) "0px" else "${qs.triggerDragPx}px"
        panelSteadySpeedValue?.text = "${scClimb.speedPxS}px"
    }

    private fun roundedBg(fill: Int, stroke: Int, radiusDp: Float, strokeDp: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp.toInt()).toFloat()
            setColor(fill)
            setStroke(dp(strokeDp), stroke)
        }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}

private class CrosshairOverlayView(
    context: Context,
    private var style: CrosshairStyle,
    private var radiusPx: Float
) : View(context) {

    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC000000")
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }
    private val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF22D3EE")
        style = Paint.Style.STROKE
        strokeWidth = 2.6f
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFEF4444")
        style = Paint.Style.FILL
    }

    fun updateConfig(newStyle: CrosshairStyle, newRadiusPx: Float) {
        if (style != newStyle || radiusPx != newRadiusPx) {
            style = newStyle
            radiusPx = newRadiusPx
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val r = radiusPx.coerceAtLeast(8f)
        when (style) {
            CrosshairStyle.DOT -> {
                canvas.drawCircle(cx, cy, 6.5f, haloPaint)
                canvas.drawCircle(cx, cy, 4.5f, dotPaint)
            }
            CrosshairStyle.CROSS -> {
                val gap = r * 0.28f
                val drawLines: (Paint) -> Unit = { p ->
                    canvas.drawLine(cx - r, cy, cx - gap, cy, p)
                    canvas.drawLine(cx + gap, cy, cx + r, cy, p)
                    canvas.drawLine(cx, cy - r, cx, cy - gap, p)
                    canvas.drawLine(cx, cy + gap, cx, cy + r, p)
                }
                drawLines(haloPaint)
                drawLines(mainPaint)
                canvas.drawCircle(cx, cy, 3f, dotPaint)
            }
            CrosshairStyle.RING_DOT -> {
                canvas.drawCircle(cx, cy, r * 0.72f, haloPaint)
                canvas.drawCircle(cx, cy, r * 0.72f, mainPaint)
                canvas.drawCircle(cx, cy, 3.8f, dotPaint)
            }
        }
    }
}

private class DragGuideOverlayView(context: Context) : View(context) {
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9934D399")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val headBandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6638BDF8")
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val bottomY = height - 18f
        val topY = 18f
        // Vertical steady-drag guide line
        canvas.drawLine(cx, bottomY, cx, topY, linePaint)
        // Arrowhead at top (head level target)
        canvas.drawLine(cx, topY, cx - 10f, topY + 12f, linePaint)
        canvas.drawLine(cx, topY, cx + 10f, topY + 12f, linePaint)
        // Subtle head-band zone marker
        canvas.drawRoundRect(6f, topY + 8f, width - 6f, topY + 28f, 6f, 6f, headBandPaint)
    }
}

package com.example.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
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
import com.example.model.DaemonCombatPreset
import com.example.model.DaemonPresetFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Floating Tactical Macro Bubble Service (SYSTEM_ALERT_WINDOW).
 *
 * - Draggable 54dp circular HUD icon stays on top of Free Fire without stealing game touch focus.
 * - Single tap: Arms/Disarms Quick-Scope Mode (Lia bắn -> tự bật ngắm 2X siêu tốc + nạp preset Ống Ngắm).
 * - Tap the mini settings pill (or long-press): Expands compact in-game control panel to adjust
 *   Quick-Scope delay (ms), hold (ms), trigger drag (px), and switch 98-auto-dpi.sh presets live!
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
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var rootEngine: QuickScopeRootEngine? = null

    private var bubbleRoot: LinearLayout? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panelRoot: LinearLayout? = null
    private var panelParams: WindowManager.LayoutParams? = null

    private var bubbleCircleView: FrameLayout? = null
    private var bubbleTitleText: TextView? = null
    private var bubbleSubText: TextView? = null
    private var panelStatusText: TextView? = null
    private var panelArmButton: TextView? = null
    private var panelDelayValue: TextView? = null
    private var panelHoldValue: TextView? = null
    private var panelDragValue: TextView? = null

    private var panelVisible = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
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
            startRootEngine()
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
            .setContentText("Chạm icon nổi để bật/tắt chế độ lia bắn tự bật ngắm 2X")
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
        @Suppress("DEPRECATION")
        val rot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display?.rotation ?: windowManager.defaultDisplay.rotation
        } else {
            windowManager.defaultDisplay.rotation
        }
        return when (rot) {
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }
    }

    private fun startRootEngine() {
        val engine = QuickScopeRootEngine(rotationProvider = ::currentDisplayRotationDeg)
        rootEngine = engine
        engine.start()
    }

    private fun observeStateUpdates() {
        uiScope.launch {
            OverlayRuntimeBridge.state.collectLatest { state ->
                renderBubbleState(state)
                renderPanelState(state)
            }
        }
    }

    private fun attachFloatingBubble() {
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(18)
            y = dp(130)
        }
        bubbleParams = params

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        // Main circular 54dp macro bubble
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

        // Tiny menu pill directly below bubble to open live ms / preset controls
        val menuPill = TextView(this).apply {
            text = "⚙ CHỈNH"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#E2E8F0"))
            gravity = Gravity.CENTER
            setPadding(dp(7), dp(3), dp(7), dp(3))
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

        // Smooth drag + single-tap Quick-Scope toggle on the circular bubble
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
                    try {
                        windowManager.updateViewLayout(container, params)
                    } catch (_: Exception) {
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragged) {
                        toggleQuickScopeArmed()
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
                DaemonCombatPreset.MOVING_ALLROUND
            }
            nextCfg = DaemonPresetFactory.buildConfig(
                preset = targetPreset,
                preserveFireZone = cur.fireZone,
                preserveScopeConfig = cur.scopeConfig,
                preserveGestureGate = cur.gestureGate,
                preserveQuickScope = nextCfg.quickScope,
                preserveDpi = cur.daemon.targetDpi,
                preserveFps120 = cur.daemon.fps120
            )
            rootEngine?.applyDaemonConfigAsync(nextCfg, targetPreset.label)
        }

        OverlayRuntimeBridge.emitOverlayConfigMutation(nextCfg)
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
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val bParams = bubbleParams
        val params = WindowManager.LayoutParams(
            dp(268),
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = ((bParams?.x ?: dp(18)) + dp(68)).coerceAtLeast(dp(12))
            y = (bParams?.y ?: dp(80)).coerceAtLeast(dp(24))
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
            text = "TouchSwitch · Bật Ngắm Nhanh"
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
            setPadding(0, dp(2), 0, dp(8))
        }
        panelStatusText = statusTv
        root.addView(statusTv)

        // Primary Quick-Scope ARM toggle button
        val armBtn = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(9), dp(10), dp(9))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
            setOnClickListener { toggleQuickScopeArmed() }
        }
        panelArmButton = armBtn
        root.addView(armBtn)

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
            onMinus = { adjustQuickScope { it.copy(tapHoldMs = (it.tapHoldMs - 2).coerceAtLeast(6)) } },
            onPlus = { adjustQuickScope { it.copy(tapHoldMs = (it.tapHoldMs + 2).coerceAtMost(80)) } }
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

        // Quick 98-auto-dpi.sh Preset Row
        val presetLabel = TextView(this).apply {
            text = "Nạp nhanh 59 khóa (98-auto-dpi.sh):"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, dp(6), 0, dp(4))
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
            "Ngắm 2X" to DaemonCombatPreset.SCOPE_2X_4X,
            "Địch Chạy" to DaemonCombatPreset.MOVING_ALLROUND,
            "Shotgun" to DaemonCombatPreset.SHOTGUN_JDRAG
        ).forEachIndexed { idx, (shortName, preset) ->
            val btn = TextView(this).apply {
                text = shortName
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#F8FAFC"))
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(7), dp(6), dp(7))
                background = roundedBg(Color.parseColor("#1E293B"), Color.parseColor("#475569"), 8f, 1)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) marginStart = dp(5)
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
            setPadding(dp(8), dp(8), dp(8), dp(4))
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
        OverlayRuntimeBridge.emitOverlayConfigMutation(updated)
    }

    private fun applyPresetFromOverlay(preset: DaemonCombatPreset) {
        val cur = OverlayRuntimeBridge.state.value.activeConfig
        val built = DaemonPresetFactory.buildConfig(
            preset = preset,
            preserveFireZone = cur.fireZone,
            preserveScopeConfig = cur.scopeConfig,
            preserveGestureGate = cur.gestureGate,
            preserveQuickScope = cur.quickScope,
            preserveDpi = cur.daemon.targetDpi,
            preserveFps120 = cur.daemon.fps120
        )
        OverlayRuntimeBridge.emitOverlayConfigMutation(built)
        rootEngine?.applyDaemonConfigAsync(built, preset.label)
    }

    private fun hideControlPanel() {
        panelRoot?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
        panelRoot = null
        panelParams = null
        panelStatusText = null
        panelArmButton = null
        panelDelayValue = null
        panelHoldValue = null
        panelDragValue = null
        panelVisible = false
    }

    private fun removeOverlayViews() {
        hideControlPanel()
        bubbleRoot?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
        bubbleRoot = null
        bubbleParams = null
    }

    private fun renderBubbleState(state: OverlayRuntimeState) {
        val armed = state.quickScopeArmed
        val bgColor = if (armed) Color.parseColor("#EB3B0764") else Color.parseColor("#DE0F172A")
        val strokeColor = if (armed) Color.parseColor("#C084FC") else Color.parseColor("#F59E0B")
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(bgColor)
            setStroke(dp(if (armed) 3 else 2), strokeColor)
        }
        bubbleCircleView?.background = drawable
        bubbleTitleText?.text = if (armed) "2X⚡" else "QS"
        bubbleTitleText?.setTextColor(if (armed) Color.parseColor("#E9D5FF") else Color.parseColor("#F59E0B"))
        val delayMs = state.activeConfig.quickScope.triggerDelayMs
        bubbleSubText?.text = if (armed) "${delayMs}ms" else "TẮT"
        bubbleSubText?.setTextColor(if (armed) Color.parseColor("#34D399") else Color.parseColor("#94A3B8"))
    }

    private fun renderPanelState(state: OverlayRuntimeState) {
        if (!panelVisible) return
        val qs = state.activeConfig.quickScope
        val armed = state.quickScopeArmed
        panelStatusText?.text = "${state.lastStatus} · #${state.triggerCount}"
        panelArmButton?.apply {
            text = if (armed) "⚡ ĐANG BẬT: Lia bắn → Bật ngắm ${qs.triggerDelayMs}ms" else "BẬT CHẾ ĐỘ LIA BẮN TỰ NGẮM"
            setTextColor(if (armed) Color.parseColor("#0B1220") else Color.parseColor("#F8FAFC"))
            background = roundedBg(
                fill = if (armed) Color.parseColor("#C084FC") else Color.parseColor("#1E293B"),
                stroke = if (armed) Color.parseColor("#E9D5FF") else Color.parseColor("#C084FC"),
                radiusDp = 10f,
                strokeDp = 1
            )
        }
        panelDelayValue?.text = "${qs.triggerDelayMs}ms"
        panelHoldValue?.text = "${qs.tapHoldMs}ms"
        panelDragValue?.text = if (qs.triggerDragPx == 0) "0px" else "${qs.triggerDragPx}px"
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

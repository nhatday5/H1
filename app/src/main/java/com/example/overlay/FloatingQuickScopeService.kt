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
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Simple, uncluttered Red/Green Floating Circle Overlay for Root Drag-Before-Scope Bullet #1 Headshot:
 * - Solid RED (#EF4444) = OFF (normal 3D Hip-Fire)
 * - Solid GREEN (#22C55E) = ON (drag Fire button first -> Root injects <1ms Scope 2X tap for Bullet #1 headshot)
 *
 * Uses SYSTEM_ALERT_WINDOW + FOREGROUND_SERVICE_SPECIAL_USE (ZERO Accessibility Service).
 */
class FloatingQuickScopeService : Service() {

    private var windowManager: WindowManager? = null
    private var circleView: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var rootEngine: QuickScopeRootEngine? = null

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var stateCollectJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundCompat()

        if (!Settings.canDrawOverlays(this)) {
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    isOverlayRunning = false,
                    lastStatus = "Cần cấp quyền Hiển thị trên ứng dụng khác cho nút tròn nổi"
                )
            }
            stopSelf()
            return
        }

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        attachFloatingCircle()
        startRootMonitor()

        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(
                isOverlayRunning = true,
                lastStatus = if (it.quickScopeArmed) {
                    "Nút nổi XANH · BẬT Tự 2X Viên 1"
                } else {
                    "Nút nổi ĐỎ · TẮT Tự 2X Viên 1"
                }
            )
        }

        stateCollectJob = serviceScope.launch {
            OverlayRuntimeBridge.state.collectLatest { rt ->
                updateCircleAppearance(rt.quickScopeArmed)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        stateCollectJob?.cancel()
        serviceScope.cancel()
        rootEngine?.stop()
        rootEngine = null
        detachFloatingCircle()
        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(
                isOverlayRunning = false,
                lastStatus = "Đã tắt nút tròn nổi"
            )
        }
        super.onDestroy()
    }

    private fun startForegroundCompat() {
        val channelId = CHANNEL_ID
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                channelId,
                "TouchSwitch Nút Tròn Nổi",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Nút tròn Đỏ/Xanh bật tắt 2X Viên 1 (Không dùng Trợ Năng)"
                setShowBadge(false)
            }
            nm?.createNotificationChannel(channel)
        }

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, FloatingQuickScopeService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.presence_online)
            .setContentTitle("TouchSwitch · Nút Tròn 2X")
            .setContentText("Đỏ = Tắt · Xanh = Bật tự 2X viên 1 (Chạm để đổi · Kéo để di chuyển)")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "Tắt nút nổi", stopIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun attachFloatingCircle() {
        val density = resources.displayMetrics.density
        // Clean, uncluttered 48dp minimum touch target circle (simple Red = OFF / Green = ON)
        val sizePx = (48f * density).toInt()
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop

        val container = FrameLayout(this).apply {
            contentDescription = "Bật tắt tự bật ngắm 2X viên đầu"
            elevation = 6f * density
        }

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (24f * density).toInt()
            y = (160f * density).toInt()
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        container.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    v.scaleX = 0.92f
                    v.scaleY = 0.92f
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                        moved = true
                    }
                    if (moved) {
                        params.x = initialX + dx
                        params.y = initialY + dy
                        runCatching { windowManager?.updateViewLayout(v, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    v.scaleX = 1.0f
                    v.scaleY = 1.0f
                    if (!moved) {
                        v.performClick()
                        val nextArmed = !OverlayRuntimeBridge.state.value.quickScopeArmed
                        OverlayRuntimeBridge.notifyQuickScopeToggled(nextArmed)
                        updateCircleAppearance(nextArmed)
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    v.scaleX = 1.0f
                    v.scaleY = 1.0f
                    true
                }
                else -> false
            }
        }

        circleView = container
        layoutParams = params
        updateCircleAppearance(OverlayRuntimeBridge.state.value.quickScopeArmed)
        runCatching { windowManager?.addView(container, params) }
    }

    private fun updateCircleAppearance(armed: Boolean) {
        val view = circleView ?: return
        val density = resources.displayMetrics.density
        val strokePx = (2.5f * density).toInt().coerceAtLeast(2)
        val fillColor = if (armed) Color.parseColor("#22C55E") else Color.parseColor("#EF4444")
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(fillColor)
            setStroke(strokePx, Color.WHITE)
        }
        view.background = drawable
        view.contentDescription = if (armed) {
            "Nút tròn Xanh: Đang BẬT tự 2X viên 1"
        } else {
            "Nút tròn Đỏ: Đang TẮT tự 2X viên 1"
        }
    }

    private fun detachFloatingCircle() {
        val v = circleView ?: return
        runCatching { windowManager?.removeView(v) }
        circleView = null
        layoutParams = null
    }

    private fun startRootMonitor() {
        val apkPath = applicationInfo.sourceDir ?: return
        val engine = QuickScopeRootEngine(
            apkPath = apkPath,
            rotationProvider = { currentRotationDeg() },
            screenSizeProvider = { currentScreenSizePx() },
            onTapInjected = { _, _ -> }
        )
        rootEngine = engine
        engine.start()
    }

    private fun currentRotationDeg(): Int {
        val dm = getSystemService(DisplayManager::class.java)
        val rot = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        return when (rot) {
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }
    }

    private fun currentScreenSizePx(): Pair<Int, Int> {
        val metrics = resources.displayMetrics
        val w = metrics.widthPixels.coerceAtLeast(1)
        val h = metrics.heightPixels.coerceAtLeast(1)
        return w to h
    }

    companion object {
        private const val CHANNEL_ID = "touchswitch_floating_circle"
        private const val NOTIFICATION_ID = 4105
        const val ACTION_STOP = "com.example.overlay.ACTION_STOP_FLOATING_CIRCLE"

        fun start(context: Context) {
            val intent = Intent(context, FloatingQuickScopeService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingQuickScopeService::class.java))
        }
    }
}

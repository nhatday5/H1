package com.example.overlay

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.model.ArmlessSkeletonFrame
import com.example.model.HeadSwipeFormulaEngine
import com.example.model.PosePoint
import com.example.model.ScreenPoseRuntimeBridge
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Real-time Screen Capture + On-Device ML Kit Pose Detection + Arm-Free Skeleton Overlay Service.
 *
 * - Runs as an explicit user-consented `mediaProjection` Foreground Service (Android 14/15/16 compliant).
 * - Captures screen frames via VirtualDisplay + ImageReader, runs ML Kit Pose Detection locally on device,
 *   strips all arm/hand/finger landmarks, measures Head & Body lengths + Chest-to-Head lift,
 *   and renders the live skeleton, measurement rulers, and Head-Swipe formula over any chosen app.
 */
class ScreenPoseOverlayService : Service() {

    companion object {
        const val ACTION_START = "com.example.overlay.POSE_ACTION_START"
        const val ACTION_STOP = "com.example.overlay.POSE_ACTION_STOP"
        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_RESULT_DATA = "extra_result_data"
        private const val CHANNEL_ID = "touchswitch_pose_projection"
        private const val NOTIF_ID = 5902

        fun start(context: Context, resultCode: Int, resultData: Intent) {
            val intent = Intent(context, ScreenPoseOverlayService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, resultData)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, ScreenPoseOverlayService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private lateinit var windowManager: WindowManager
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var poseDetector: PoseDetector? = null

    private var skeletonView: PoseSkeletonOverlayView? = null
    private var controlPillView: LinearLayout? = null
    private var controlPillParams: WindowManager.LayoutParams? = null
    private var pillApplyBtn: TextView? = null

    private val processingFrame = AtomicBoolean(false)
    private val maskPaint = Paint().apply {
        color = Color.rgb(34, 38, 44)
        style = Paint.Style.FILL
    }
    private var lastFrameProcessMs = 0L
    private var smoothedFrame: ArmlessSkeletonFrame? = null
    private var lastDetectedMs = 0L
    private var fpsEma = 0f
    private var lastFpsTickMs = 0L

    private var displayWidth = 1080
    private var displayHeight = 2400
    private var displayDpi = 320
    private var captureWidth = 360
    private var captureHeight = 800

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            mainHandler.post {
                ScreenPoseRuntimeBridge.updateRuntime {
                    it.copy(
                        isRunning = false,
                        statusMessage = "Đã dừng quét màn hình",
                        latestFrame = null
                    )
                }
                stopSelf()
            }
        }

        override fun onCapturedContentResize(width: Int, height: Int) {
            if (width >= 160 && height >= 160) {
                mainHandler.post {
                    displayWidth = width
                    displayHeight = height
                    recreateVirtualDisplay()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        startMediaProjectionForeground()

        if (!Settings.canDrawOverlays(this)) {
            ScreenPoseRuntimeBridge.updateRuntime {
                it.copy(
                    isRunning = false,
                    statusMessage = "Cần cấp quyền Hiển thị trên ứng dụng khác"
                )
            }
            stopSelf()
            return START_NOT_STICKY
        }

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
            ?: Activity.RESULT_CANCELED
        val resultData: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        }

        if (resultCode != Activity.RESULT_OK || resultData == null) {
            ScreenPoseRuntimeBridge.updateRuntime {
                it.copy(
                    isRunning = false,
                    statusMessage = "Chưa có quyền đọc màn hình (MediaProjection)"
                )
            }
            stopSelf()
            return START_NOT_STICKY
        }

        stopProjectionResourcesOnly()
        refreshDisplayMetrics()
        ensureCaptureThread()
        ensurePoseDetector()
        attachOverlayViews()

        try {
            val mp = mediaProjectionManager.getMediaProjection(resultCode, resultData)
            if (mp == null) {
                ScreenPoseRuntimeBridge.updateRuntime {
                    it.copy(isRunning = false, statusMessage = "Không thể khởi tạo MediaProjection")
                }
                stopSelf()
                return START_NOT_STICKY
            }
            mediaProjection = mp
            // Mandatory on Android 14+ BEFORE createVirtualDisplay()
            mp.registerCallback(projectionCallback, mainHandler)
            recreateVirtualDisplay()

            val cfg = ScreenPoseRuntimeBridge.state.value.config
            ScreenPoseRuntimeBridge.updateRuntime {
                it.copy(
                    isRunning = true,
                    statusMessage = "Đang quét khung xương trên ${cfg.targetAppLabel}"
                )
            }
        } catch (t: Throwable) {
            ScreenPoseRuntimeBridge.updateRuntime {
                it.copy(
                    isRunning = false,
                    statusMessage = "Lỗi khởi động quét màn hình: ${t.javaClass.simpleName}"
                )
            }
            stopSelf()
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopProjectionResourcesOnly()
        detachOverlayViews()
        runCatching { poseDetector?.close() }
        poseDetector = null
        captureThread?.quitSafely()
        captureThread = null
        captureHandler = null
        ScreenPoseRuntimeBridge.updateRuntime {
            it.copy(
                isRunning = false,
                fps = 0f,
                latestFrame = null,
                statusMessage = "Đã dừng chế độ Quét Xương"
            )
        }
        super.onDestroy()
    }

    private fun startMediaProjectionForeground() {
        val notif = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIF_ID,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )
        } else {
            startForeground(NOTIF_ID, notif)
        }
    }

    private fun ensureCaptureThread() {
        if (captureThread?.isAlive == true) return
        val thread = HandlerThread("TouchSwitchPoseCapture").apply { start() }
        captureThread = thread
        captureHandler = Handler(thread.looper)
    }

    private fun ensurePoseDetector() {
        if (poseDetector != null) return
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
        poseDetector = PoseDetection.getClient(options)
    }

    private fun refreshDisplayMetrics() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.maximumWindowMetrics.bounds
            displayWidth = bounds.width().coerceAtLeast(320)
            displayHeight = bounds.height().coerceAtLeast(320)
            displayDpi = resources.configuration.densityDpi.coerceAtLeast(160)
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(dm)
            displayWidth = dm.widthPixels.coerceAtLeast(320)
            displayHeight = dm.heightPixels.coerceAtLeast(320)
            displayDpi = dm.densityDpi.coerceAtLeast(160)
        }
    }

    private fun recreateVirtualDisplay() {
        val mp = mediaProjection ?: return
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null

        // Scale down to ~540px short side so distant/mid-range targets stay crisp for ML Kit Pose (~16-22 FPS)
        val shortSide = min(displayWidth, displayHeight).toFloat()
        val scale = (540f / shortSide).coerceIn(0.26f, 0.85f)
        captureWidth = max(160, (displayWidth * scale).toInt() and 0xFFFE)
        captureHeight = max(160, (displayHeight * scale).toInt() and 0xFFFE)

        val reader = ImageReader.newInstance(captureWidth, captureHeight, PixelFormat.RGBA_8888, 2)
        reader.setOnImageAvailableListener({ r -> onScreenFrameAvailable(r) }, captureHandler)
        imageReader = reader

        virtualDisplay = mp.createVirtualDisplay(
            "TouchSwitchPoseDisplay",
            captureWidth,
            captureHeight,
            displayDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            captureHandler
        )
    }

    private fun onScreenFrameAvailable(reader: ImageReader) {
        val image = try {
            reader.acquireLatestImage()
        } catch (_: Throwable) {
            null
        } ?: return

        val now = System.currentTimeMillis()
        // Cap inference rate to ~20 FPS (50ms) so the foreground game stays buttery smooth
        if (now - lastFrameProcessMs < 48L || !processingFrame.compareAndSet(false, true)) {
            image.close()
            return
        }
        lastFrameProcessMs = now

        val bitmap: Bitmap? = try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * image.width
            val paddedW = image.width + rowPadding / pixelStride
            val rawBmp = Bitmap.createBitmap(paddedW, image.height, Bitmap.Config.ARGB_8888)
            rawBmp.copyPixelsFromBuffer(buffer)
            if (paddedW != image.width) {
                val cropped = Bitmap.createBitmap(rawBmp, 0, 0, image.width, image.height)
                rawBmp.recycle()
                cropped
            } else {
                rawBmp
            }
        } catch (_: Throwable) {
            null
        } finally {
            image.close()
        }

        if (bitmap == null) {
            processingFrame.set(false)
            return
        }

        val detector = poseDetector
        if (detector == null) {
            bitmap.recycle()
            processingFrame.set(false)
            return
        }

        val poseCfg = ScreenPoseRuntimeBridge.state.value.config
        val fullW = bitmap.width
        val fullH = bitmap.height
        val isLandscapeCapture = fullW > fullH

        // Layer 1: Pre-inference masking of the user's own 3rd-person foreground character
        // ML Kit Pose is single-person — erasing the foreground avatar guarantees ML Kit locks onto targets!
        if (poseCfg.excludeSelfPlayer && isLandscapeCapture) {
            val ex = poseCfg.selfExclusion.normalized()
            val maskCanvas = Canvas(bitmap)
            maskCanvas.drawRect(
                ex.left * fullW,
                ex.top * fullH,
                ex.right * fullW,
                ex.bottom * fullH,
                maskPaint
            )
        }

        // Layer 2: In landscape gameplay, crop out top/bottom HUD chrome to maximize target resolution
        var cropOffsetX = 0
        var cropOffsetY = 0
        val inferenceBitmap: Bitmap = if (poseCfg.excludeSelfPlayer && isLandscapeCapture && fullW >= 320 && fullH >= 200) {
            val leftPx = (fullW * 0.04f).toInt().coerceIn(0, fullW - 120)
            val topPx = (fullH * 0.14f).toInt().coerceIn(0, fullH - 120)
            val cropW = ((fullW * 0.94f).toInt()).coerceIn(120, fullW - leftPx)
            val cropH = ((fullH * 0.76f).toInt()).coerceIn(120, fullH - topPx)
            cropOffsetX = leftPx
            cropOffsetY = topPx
            try {
                val cropped = Bitmap.createBitmap(bitmap, leftPx, topPx, cropW, cropH)
                bitmap.recycle()
                cropped
            } catch (_: Throwable) {
                cropOffsetX = 0
                cropOffsetY = 0
                bitmap
            }
        } else {
            bitmap
        }

        val inputImage = InputImage.fromBitmap(inferenceBitmap, 0)
        detector.process(inputImage)
            .addOnSuccessListener { pose ->
                handlePoseResult(
                    pose = pose,
                    fullCaptureW = fullW,
                    fullCaptureH = fullH,
                    cropOffsetX = cropOffsetX,
                    cropOffsetY = cropOffsetY
                )
            }
            .addOnCompleteListener {
                inferenceBitmap.recycle()
                processingFrame.set(false)
            }
    }

    private fun handlePoseResult(
        pose: Pose,
        fullCaptureW: Int,
        fullCaptureH: Int,
        cropOffsetX: Int,
        cropOffsetY: Int
    ) {
        val now = System.currentTimeMillis()
        if (lastFpsTickMs > 0L) {
            val dt = (now - lastFpsTickMs).coerceAtLeast(16L)
            val instFps = (1000f / dt).coerceIn(1f, 60f)
            fpsEma = if (fpsEma <= 0f) instFps else (fpsEma * 0.72f + instFps * 0.28f)
        }
        lastFpsTickMs = now

        // Update screen bounds dynamically if user rotated phone into landscape game!
        refreshDisplayMetrics()

        val scaleX = displayWidth.toFloat() / fullCaptureW.coerceAtLeast(1).toFloat()
        val scaleY = displayHeight.toFloat() / fullCaptureH.coerceAtLeast(1).toFloat()

        // Extract ONLY Head, Torso, and Legs landmarks — 100% strip arms, elbows, wrists, fingers!
        val filteredMap = HashMap<Int, PosePoint>(16)
        for (lmId in HeadSwipeFormulaEngine.ALLOWED_LANDMARK_IDS) {
            val lm = pose.getPoseLandmark(lmId) ?: continue
            filteredMap[lmId] = PosePoint(
                x = (lm.position.x + cropOffsetX) * scaleX,
                y = (lm.position.y + cropOffsetY) * scaleY,
                confidence = lm.inFrameLikelihood
            )
        }

        val poseState = ScreenPoseRuntimeBridge.state.value
        val activeEngineCfg = OverlayRuntimeBridge.state.value.activeConfig
        val activeExclusion = if (poseState.config.excludeSelfPlayer && displayWidth > displayHeight) {
            poseState.config.selfExclusion
        } else null

        val rawFrameWithoutFilter = if (activeExclusion != null) {
            HeadSwipeFormulaEngine.extractArmlessSkeleton(
                landmarks = filteredMap,
                screenWidthPx = displayWidth,
                screenHeightPx = displayHeight,
                fps = fpsEma,
                timestampMs = now,
                excludeSelfRect = null
            )
        } else null

        // Layer 3: Post-inference safety rejection if any landmark still belongs to the self-player box
        val rawFrame = HeadSwipeFormulaEngine.extractArmlessSkeleton(
            landmarks = filteredMap,
            screenWidthPx = displayWidth,
            screenHeightPx = displayHeight,
            fps = fpsEma,
            timestampMs = now,
            excludeSelfRect = activeExclusion
        )

        val wasSelfRejected = rawFrame == null && rawFrameWithoutFilter != null

        if (rawFrame != null) {
            val smooth = HeadSwipeFormulaEngine.smoothSkeleton(
                prev = smoothedFrame,
                next = rawFrame,
                alpha = 0.62f,
                leadPredictionMs = poseState.config.leadPredictionMs
            )
            smoothedFrame = smooth
            lastDetectedMs = now
            val formula = HeadSwipeFormulaEngine.computeHeadSwipeFormula(
                frame = smooth,
                config = activeEngineCfg,
                comfortDragPx = poseState.config.comfortDragPx
            )
            ScreenPoseRuntimeBridge.updateRuntime {
                it.copy(
                    isRunning = true,
                    fps = fpsEma,
                    detectionCount = it.detectionCount + 1,
                    latestFrame = smooth,
                    latestFormula = formula,
                    statusMessage = "${formula.targetRangeLabel} · ${formula.postureLabel} (${String.format(java.util.Locale.US, "%+.0f°", formula.headTiltAngleDeg)})"
                )
            }
            skeletonView?.updateState(
                newFrame = smooth,
                newFormula = formula,
                newConfig = poseState.config,
                newFireZone = activeEngineCfg.fireZone,
                newStatus = "Đã khóa vùng đầu",
                fps = fpsEma
            )
            mainHandler.post {
                pillApplyBtn?.alpha = 1.0f
            }
        } else if (wasSelfRejected || now - lastDetectedMs > 450L) {
            smoothedFrame = null
            val waitMsg = if (poseState.config.excludeSelfPlayer) {
                "Đã loại trừ NV chính · Đang tìm mục tiêu..."
            } else {
                "Đang tìm nhân vật trên màn hình..."
            }
            ScreenPoseRuntimeBridge.updateRuntime {
                it.copy(
                    isRunning = true,
                    fps = fpsEma,
                    selfRejectedCount = it.selfRejectedCount + if (wasSelfRejected) 1 else 0,
                    latestFrame = null,
                    statusMessage = waitMsg
                )
            }
            skeletonView?.updateState(
                newFrame = null,
                newFormula = poseState.latestFormula,
                newConfig = poseState.config,
                newFireZone = activeEngineCfg.fireZone,
                newStatus = waitMsg,
                fps = fpsEma
            )
        }
    }

    private fun attachOverlayViews() {
        if (skeletonView == null) {
            val view = PoseSkeletonOverlayView(this)
            val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                overlayType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            windowManager.addView(view, lp)
            skeletonView = view
        }

        if (controlPillView == null) {
            attachControlPill()
        }
    }

    private fun attachControlPill() {
        val density = resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(6), dp(8), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.argb(228, 13, 21, 38))
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), Color.parseColor("#38BDF8"))
            }
        }

        val dragHandle = TextView(this).apply {
            text = "⠿ XƯƠNG"
            setTextColor(Color.parseColor("#38BDF8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(4), dp(4), dp(8), dp(4))
        }

        val applyBtn = TextView(this).apply {
            text = "ÁP DỤNG"
            setTextColor(Color.parseColor("#0B1120"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F59E0B"))
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener {
                val fm = ScreenPoseRuntimeBridge.state.value.latestFormula
                if (fm != null) {
                    ScreenPoseRuntimeBridge.requestApplyFormula(fm)
                    text = "ĐÃ NẠP ✓"
                    mainHandler.postDelayed({ text = "ÁP DỤNG" }, 1200L)
                } else {
                    text = "CHƯA ĐO"
                    mainHandler.postDelayed({ text = "ÁP DỤNG" }, 900L)
                }
            }
        }
        pillApplyBtn = applyBtn

        val stopBtn = TextView(this).apply {
            text = "DỪNG"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E11D48"))
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener { stopSelf() }
        }

        root.addView(dragHandle)
        root.addView(applyBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = dp(6) })
        root.addView(stopBtn)

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = dp(38)
        }

        // Make handle draggable across the screen
        var startX = 0
        var startY = 0
        var downRawX = 0f
        var downRawY = 0f
        dragHandle.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x
                    startY = lp.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (downRawX - event.rawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (abs(dx) > 2 || abs(dy) > 2) {
                        lp.x = (startX + dx).coerceAtLeast(0)
                        lp.y = (startY + dy).coerceAtLeast(0)
                        runCatching { windowManager.updateViewLayout(root, lp) }
                    }
                    true
                }
                else -> false
            }
        }

        windowManager.addView(root, lp)
        controlPillView = root
        controlPillParams = lp
    }

    private fun detachOverlayViews() {
        skeletonView?.let { runCatching { windowManager.removeView(it) } }
        skeletonView = null
        controlPillView?.let { runCatching { windowManager.removeView(it) } }
        controlPillView = null
        controlPillParams = null
        pillApplyBtn = null
    }

    private fun stopProjectionResourcesOnly() {
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null
        runCatching { mediaProjection?.unregisterCallback(projectionCallback) }
        runCatching { mediaProjection?.stop() }
        mediaProjection = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(
                CHANNEL_ID,
                "TouchSwitch · Quét Khung Xương Màn Hình",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Đọc màn hình thời gian thực để vẽ khung xương đầu-thân-chân và đo công thức vuốt đầu"
            }
            nm.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, ScreenPoseOverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("TouchSwitch · Đang quét khung xương")
            .setContentText("Phủ khung xương Đầu-Thân-Chân & thước đo vuốt đầu")
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(0, "Dừng quét", stopIntent)
            .build()
    }
}

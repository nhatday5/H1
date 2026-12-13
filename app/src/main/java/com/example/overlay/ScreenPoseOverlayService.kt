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
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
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
import com.example.model.FoveaRoiCalculator
import com.example.model.HeadSwipeFormulaEngine
import com.example.model.NormalizedRoiRect
import com.example.model.OneEuroSkeletonFilter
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
    private var pillVisualBtn: TextView? = null
    private var lastAutoSyncMs = 0L

    private val processingFrame = AtomicBoolean(false)
    private val maskPaint = Paint().apply {
        color = Color.rgb(34, 38, 44)
        style = Paint.Style.FILL
    }
    private val roiFilterPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val reusableSrcRect = Rect()
    private val reusableDstRect = Rect(0, 0, FoveaRoiCalculator.MLKIT_NATIVE_INPUT_PX, FoveaRoiCalculator.MLKIT_NATIVE_INPUT_PX)
    private var reusablePaddedBitmap: Bitmap? = null
    private var reusablePaddedCanvas: Canvas? = null
    private var reusableRoi256Bitmap: Bitmap? = null
    private var reusableRoi256Canvas: Canvas? = null
    private val prevLumaSamples = IntArray(24)
    private var hasLumaBaseline = false
    private var isSleepThrottled = false
    private var consecutiveZoomMisses = 0
    private val oneEuroFilter = OneEuroSkeletonFilter(minCutoffHz = 1.25f, beta = 0.009f)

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
    private var activePerfShortSide = 400

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            mainHandler.post {
                ScreenPoseRuntimeBridge.updateRuntime {
                    it.copy(
                        isRunning = false,
                        statusMessage = "Hệ thống đã dừng (MediaProjection kết thúc)",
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
                    // CRITICAL Android 14+ fix: NEVER release/recreate VirtualDisplay! Resize in-place!
                    resizeVirtualDisplayInPlace()
                }
            }
        }

        override fun onCapturedContentVisibilityChanged(isVisible: Boolean) {
            // Never stop service when game transitions/immersive bars toggle; reset luma baseline cleanly
            hasLumaBaseline = false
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
            createVirtualDisplayOnce()

            val cfg = ScreenPoseRuntimeBridge.state.value.config
            ScreenPoseRuntimeBridge.updateRuntime {
                it.copy(
                    isRunning = true,
                    statusMessage = "Đang đọc đầu địch trên ${cfg.targetAppLabel}"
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

        return START_REDELIVER_INTENT
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Handles Portrait -> Landscape rotation when entering Free Fire / games without killing VirtualDisplay!
        mainHandler.post {
            refreshDisplayMetrics()
            resizeVirtualDisplayInPlace()
            reclampControlPill()
            skeletonView?.requestLayout()
            skeletonView?.postInvalidate()
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Keep overlay & projection alive when user launches or switches to fullscreen games!
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        stopProjectionResourcesOnly()
        detachOverlayViews()
        runCatching { poseDetector?.close() }
        poseDetector = null
        recycleReusableBitmaps()
        captureThread?.quitSafely()
        captureThread = null
        captureHandler = null
        ScreenPoseRuntimeBridge.updateRuntime {
            it.copy(
                isRunning = false,
                fps = 0f,
                isSleepThrottled = false,
                activeRoiRect = null,
                latestFrame = null,
                statusMessage = "Đã dừng chế độ Quét Xương"
            )
        }
        super.onDestroy()
    }

    private fun recycleReusableBitmaps() {
        runCatching { reusablePaddedBitmap?.recycle() }
        reusablePaddedBitmap = null
        reusablePaddedCanvas = null
        runCatching { reusableRoi256Bitmap?.recycle() }
        reusableRoi256Bitmap = null
        reusableRoi256Canvas = null
        hasLumaBaseline = false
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

    /**
     * Creates the MediaProjection VirtualDisplay EXACTLY ONCE per consent session.
     * Required on Android 14/15/16 where calling createVirtualDisplay() a second time revokes the token!
     */
    private fun createVirtualDisplayOnce() {
        val mp = mediaProjection ?: return
        val perf = ScreenPoseRuntimeBridge.state.value.config.perfProfile
        activePerfShortSide = perf.shortSidePx

        val (newW, newH) = computeCaptureDimensions(perf.shortSidePx)
        captureWidth = newW
        captureHeight = newH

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

    /**
     * Safely resizes the existing VirtualDisplay in-place when entering a landscape game or switching
     * performance profiles — ZERO token revocation on Android 14+!
     */
    private fun resizeVirtualDisplayInPlace() {
        val vd = virtualDisplay ?: return
        val perf = ScreenPoseRuntimeBridge.state.value.config.perfProfile
        activePerfShortSide = perf.shortSidePx

        val (newW, newH) = computeCaptureDimensions(perf.shortSidePx)
        if (newW == captureWidth && newH == captureHeight && imageReader != null) {
            return
        }

        captureWidth = newW
        captureHeight = newH
        hasLumaBaseline = false
        smoothedFrame = null
        oneEuroFilter.reset()

        val oldReader = imageReader
        val newReader = ImageReader.newInstance(captureWidth, captureHeight, PixelFormat.RGBA_8888, 2)
        newReader.setOnImageAvailableListener({ r -> onScreenFrameAvailable(r) }, captureHandler)

        runCatching {
            vd.resize(captureWidth, captureHeight, displayDpi)
            vd.setSurface(newReader.surface)
        }.onSuccess {
            imageReader = newReader
            oldReader?.setOnImageAvailableListener(null, null)
            runCatching { oldReader?.close() }
        }.onFailure {
            runCatching { newReader.close() }
        }
    }

    private fun computeCaptureDimensions(targetShortSide: Int): Pair<Int, Int> {
        val shortSide = min(displayWidth, displayHeight).toFloat().coerceAtLeast(160f)
        val scale = (targetShortSide.toFloat() / shortSide).coerceIn(0.22f, 0.85f)
        val w = max(160, (displayWidth * scale).toInt() and 0xFFFE)
        val h = max(160, (displayHeight * scale).toInt() and 0xFFFE)
        return w to h
    }

    private fun reclampControlPill() {
        val root = controlPillView ?: return
        val lp = controlPillParams ?: return
        lp.x = lp.x.coerceIn(0, (displayWidth - 120).coerceAtLeast(0))
        lp.y = lp.y.coerceIn(0, (displayHeight - 80).coerceAtLeast(0))
        runCatching { windowManager.updateViewLayout(root, lp) }
    }

    private fun onScreenFrameAvailable(reader: ImageReader) {
        val image = try {
            reader.acquireLatestImage()
        } catch (_: Throwable) {
            null
        } ?: return

        val poseCfg = ScreenPoseRuntimeBridge.state.value.config
        val perf = poseCfg.perfProfile
        val minIntervalMs = when {
            isSleepThrottled && poseCfg.motionSleepEnabled -> perf.sleepIntervalMs
            smoothedFrame != null -> perf.activeIntervalMs
            else -> perf.searchIntervalMs
        }

        val now = System.currentTimeMillis()
        if (now - lastFrameProcessMs < minIntervalMs || !processingFrame.compareAndSet(false, true)) {
            image.close()
            return
        }
        lastFrameProcessMs = now

        // Dynamically adapt VirtualDisplay resolution IN-PLACE if user switched PerfProfile live!
        if (perf.shortSidePx != activePerfShortSide) {
            image.close()
            processingFrame.set(false)
            mainHandler.post { resizeVirtualDisplayInPlace() }
            return
        }

        var fullW = 0
        var fullH = 0
        val copiedOk: Boolean = try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * image.width
            val paddedW = image.width + rowPadding / pixelStride
            fullW = image.width
            fullH = image.height

            // Zero-GC reusable capture Bitmap (re-allocated ONLY on orientation/size change!)
            var capBmp = reusablePaddedBitmap
            if (capBmp == null || capBmp.isRecycled || capBmp.width != paddedW || capBmp.height != fullH) {
                runCatching { capBmp?.recycle() }
                capBmp = Bitmap.createBitmap(paddedW, fullH, Bitmap.Config.ARGB_8888)
                reusablePaddedBitmap = capBmp
                reusablePaddedCanvas = Canvas(capBmp)
            }
            buffer.rewind()
            capBmp.copyPixelsFromBuffer(buffer)
            true
        } catch (_: Throwable) {
            false
        } finally {
            image.close()
        }

        val capBmp = reusablePaddedBitmap
        val capCanvas = reusablePaddedCanvas
        val detector = poseDetector
        if (!copiedOk || capBmp == null || capCanvas == null || detector == null || fullW < 64 || fullH < 64) {
            processingFrame.set(false)
            return
        }

        val isLandscapeCapture = fullW > fullH

        // Layer 1: Pre-inference masking of the user's own 3rd-person foreground character
        if (poseCfg.excludeSelfPlayer && isLandscapeCapture) {
            val ex = poseCfg.selfExclusion.normalized()
            capCanvas.drawRect(
                ex.left * fullW,
                ex.top * fullH,
                ex.right * fullW,
                ex.bottom * fullH,
                maskPaint
            )
        }

        // Layer 2: Foveated 256×256 Crosshair-Zoom ROI + Rapid 1-Miss Omni-Angle Full-Screen Sweep!
        val prevLocked = smoothedFrame
        val lockedNormX = prevLocked?.let { (it.headCenter.x / displayWidth.coerceAtLeast(1)).coerceIn(0.04f, 0.96f) }
        val lockedNormY = prevLocked?.let { (((it.headCenter.y + it.chestAnchor.y) * 0.5f) / displayHeight.coerceAtLeast(1)).coerceIn(0.08f, 0.92f) }
        val useWideFallback = prevLocked == null && consecutiveZoomMisses >= 1
        val activeRoi = FoveaRoiCalculator.computeRoi(
            zoomMode = poseCfg.zoomMode,
            isLandscape = isLandscapeCapture,
            selfExclusion = if (poseCfg.excludeSelfPlayer) poseCfg.selfExclusion else null,
            lockedTargetNormX = lockedNormX,
            lockedTargetNormY = lockedNormY,
            useWideFallback = useWideFallback
        )

        var roiBmp = reusableRoi256Bitmap
        var roiCanvas = reusableRoi256Canvas
        if (roiBmp == null || roiBmp.isRecycled || roiCanvas == null) {
            roiBmp = Bitmap.createBitmap(
                FoveaRoiCalculator.MLKIT_NATIVE_INPUT_PX,
                FoveaRoiCalculator.MLKIT_NATIVE_INPUT_PX,
                Bitmap.Config.ARGB_8888
            )
            roiCanvas = Canvas(roiBmp)
            reusableRoi256Bitmap = roiBmp
            reusableRoi256Canvas = roiCanvas
        }

        val srcL = (activeRoi.left * fullW).toInt().coerceIn(0, fullW - 32)
        val srcT = (activeRoi.top * fullH).toInt().coerceIn(0, fullH - 32)
        val srcR = (activeRoi.right * fullW).toInt().coerceIn(srcL + 32, fullW)
        val srcB = (activeRoi.bottom * fullH).toInt().coerceIn(srcT + 32, fullH)
        reusableSrcRect.set(srcL, srcT, srcR, srcB)
        roiCanvas.drawBitmap(capBmp, reusableSrcRect, reusableDstRect, roiFilterPaint)

        // Layer 3: Ultra-fast 24-pt Motion Sleep Gate (<0.05 ms) — saves battery & FPS on static menus!
        if (poseCfg.motionSleepEnabled) {
            val avgDiff = computeRoiLumaDiff(roiBmp)
            if (prevLocked == null && avgDiff < 5) {
                isSleepThrottled = true
                ScreenPoseRuntimeBridge.updateRuntime {
                    it.copy(
                        isRunning = true,
                        isSleepThrottled = true,
                        activeRoiRect = activeRoi,
                        statusMessage = "Ngủ đông tiết kiệm FPS (màn hình tĩnh)"
                    )
                }
                processingFrame.set(false)
                return
            } else {
                isSleepThrottled = false
            }
        } else {
            isSleepThrottled = false
        }

        val inputImage = InputImage.fromBitmap(roiBmp, 0)
        detector.process(inputImage)
            .addOnSuccessListener { pose ->
                handlePoseResult(
                    pose = pose,
                    roi = activeRoi,
                    roiBmpW = FoveaRoiCalculator.MLKIT_NATIVE_INPUT_PX,
                    roiBmpH = FoveaRoiCalculator.MLKIT_NATIVE_INPUT_PX
                )
            }
            .addOnCompleteListener {
                processingFrame.set(false)
            }
    }

    private fun computeRoiLumaDiff(bmp: Bitmap): Int {
        var idx = 0
        var totalDiff = 0
        val stepX = bmp.width / 7
        val stepY = bmp.height / 5
        for (row in 1..4) {
            val y = (row * stepY).coerceIn(0, bmp.height - 1)
            for (col in 1..6) {
                val x = (col * stepX).coerceIn(0, bmp.width - 1)
                val px = bmp.getPixel(x, y)
                val r = (px shr 16) and 0xFF
                val g = (px shr 8) and 0xFF
                val b = px and 0xFF
                val luma = (r * 3 + g * 6 + b) / 10
                if (hasLumaBaseline) {
                    totalDiff += abs(luma - prevLumaSamples[idx])
                }
                prevLumaSamples[idx] = luma
                idx++
            }
        }
        val diff = if (hasLumaBaseline) totalDiff / 24 else 99
        hasLumaBaseline = true
        return diff
    }

    private fun handlePoseResult(
        pose: Pose,
        roi: NormalizedRoiRect,
        roiBmpW: Int,
        roiBmpH: Int
    ) {
        val now = System.currentTimeMillis()
        if (lastFpsTickMs > 0L) {
            val dt = (now - lastFpsTickMs).coerceAtLeast(16L)
            val instFps = (1000f / dt).coerceIn(1f, 60f)
            fpsEma = if (fpsEma <= 0f) instFps else (fpsEma * 0.72f + instFps * 0.28f)
        }
        lastFpsTickMs = now

        refreshDisplayMetrics()

        // Extract ONLY Head, Torso, and Legs landmarks — 100% strip arms, elbows, wrists, fingers!
        val filteredMap = HashMap<Int, PosePoint>(16)
        for (lmId in HeadSwipeFormulaEngine.ALLOWED_LANDMARK_IDS) {
            val lm = pose.getPoseLandmark(lmId) ?: continue
            val (sx, sy) = roi.unprojectToScreen(
                roiX = lm.position.x,
                roiY = lm.position.y,
                roiBmpW = roiBmpW,
                roiBmpH = roiBmpH,
                screenW = displayWidth,
                screenH = displayHeight
            )
            filteredMap[lmId] = PosePoint(
                x = sx,
                y = sy,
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

        // Post-inference safety rejection if any landmark still belongs to the self-player box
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
            consecutiveZoomMisses = 0
            val smooth = HeadSwipeFormulaEngine.smoothSkeleton(
                prev = smoothedFrame,
                next = rawFrame,
                alpha = 0.60f,
                leadPredictionMs = poseState.config.leadPredictionMs,
                oneEuroFilter = oneEuroFilter
            )
            smoothedFrame = smooth
            lastDetectedMs = now
            val formula = HeadSwipeFormulaEngine.computeHeadSwipeFormula(
                frame = smooth,
                config = activeEngineCfg,
                comfortDragPx = poseState.config.comfortDragPx
            )
            // Keep sensitivity & TouchSwitch parameters synced live even when skeleton/head visuals are dimmed or hidden!
            if (poseState.config.autoSyncFormulaLive && now - lastAutoSyncMs >= 420L) {
                lastAutoSyncMs = now
                val tuned = HeadSwipeFormulaEngine.applyFormulaToConfig(activeEngineCfg, formula)
                OverlayRuntimeBridge.syncConfigFromApp(tuned)
            }
            val visualTag = when {
                poseState.config.headVisualAlpha <= 0.02f && poseState.config.skeletonVisualAlpha <= 0.02f -> "Tàng hình · Đọc 100%"
                poseState.config.headOnlyVisualMode && poseState.config.skeletonVisualAlpha <= 0.02f -> "Chỉ Đầu"
                else -> "Xương ${(poseState.config.skeletonVisualAlpha * 100f).toInt()}%"
            }
            ScreenPoseRuntimeBridge.updateRuntime {
                it.copy(
                    isRunning = true,
                    fps = fpsEma,
                    isSleepThrottled = false,
                    activeRoiRect = roi,
                    detectionCount = it.detectionCount + 1,
                    latestFrame = smooth,
                    latestFormula = formula,
                    statusMessage = "$visualTag · ${formula.targetRangeLabel} · ${formula.postureLabel} (${String.format(java.util.Locale.US, "%+.0f°", formula.headTiltAngleDeg)})"
                )
            }
            skeletonView?.updateState(
                newFrame = smooth,
                newFormula = formula,
                newConfig = poseState.config,
                newFireZone = activeEngineCfg.fireZone,
                newRoiRect = roi,
                newStatus = "Đã khóa đầu ($visualTag)",
                fps = fpsEma
            )
            mainHandler.post {
                pillApplyBtn?.alpha = 1.0f
            }
        } else {
            consecutiveZoomMisses = if (roi.isWideFallback) 0 else (consecutiveZoomMisses + 1)
            if (wasSelfRejected || now - lastDetectedMs > 450L) {
                smoothedFrame = null
                oneEuroFilter.reset()
                val waitMsg = if (poseState.config.excludeSelfPlayer) {
                    "Zoom ${poseState.config.zoomMode.label} · Đã bỏ NV chính · Đang dò mục tiêu..."
                } else {
                    "Zoom ${poseState.config.zoomMode.label} · Đang dò mục tiêu..."
                }
                ScreenPoseRuntimeBridge.updateRuntime {
                    it.copy(
                        isRunning = true,
                        fps = fpsEma,
                        isSleepThrottled = false,
                        activeRoiRect = roi,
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
                    newRoiRect = roi,
                    newStatus = waitMsg,
                    fps = fpsEma
                )
            }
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
            text = "⠿ ĐẦU"
            setTextColor(Color.parseColor("#38BDF8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(4), dp(4), dp(6), dp(4))
        }

        // 1-Tap Visual Mode Cycle right on top of the game: CHỈ ĐẦU -> NHẠT 25% -> ẨN (Đọc 100%) -> XƯƠNG
        fun visualLabelFor(cfg: com.example.model.PoseOverlayConfig): String = when {
            cfg.headVisualAlpha <= 0.02f && cfg.skeletonVisualAlpha <= 0.02f -> "ẨN (ĐỌC)"
            cfg.headOnlyVisualMode && cfg.skeletonVisualAlpha <= 0.02f && cfg.headVisualAlpha <= 0.40f -> "ĐẦU NHẠT"
            cfg.headOnlyVisualMode && cfg.skeletonVisualAlpha <= 0.02f -> "CHỈ ĐẦU"
            else -> "XƯƠNG"
        }

        val visualBtn = TextView(this).apply {
            text = visualLabelFor(ScreenPoseRuntimeBridge.state.value.config)
            setTextColor(Color.parseColor("#34D399"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(6), dp(8), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.argb(55, 16, 185, 129))
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener {
                ScreenPoseRuntimeBridge.updateConfig { cfg ->
                    when {
                        // Mode 1: Head-Only bright -> Mode 2: Head-Only dim (25%)
                        cfg.headOnlyVisualMode && cfg.skeletonVisualAlpha <= 0.02f && cfg.headVisualAlpha > 0.40f ->
                            cfg.copy(headOnlyVisualMode = true, skeletonVisualAlpha = 0.0f, headVisualAlpha = 0.28f)
                        // Mode 2: Head-Only dim -> Mode 3: Full Stealth (0% visuals, 100% reading & sensitivity!)
                        cfg.headOnlyVisualMode && cfg.skeletonVisualAlpha <= 0.02f && cfg.headVisualAlpha > 0.02f ->
                            cfg.copy(headOnlyVisualMode = true, skeletonVisualAlpha = 0.0f, headVisualAlpha = 0.0f)
                        // Mode 3: Full Stealth -> Mode 4: Full Head-Only bright again
                        else ->
                            cfg.copy(headOnlyVisualMode = true, skeletonVisualAlpha = 0.0f, headVisualAlpha = 0.85f)
                    }
                }
                val updated = ScreenPoseRuntimeBridge.state.value.config
                text = visualLabelFor(updated)
                skeletonView?.updateState(
                    newFrame = smoothedFrame,
                    newFormula = ScreenPoseRuntimeBridge.state.value.latestFormula,
                    newConfig = updated,
                    newFireZone = OverlayRuntimeBridge.state.value.activeConfig.fireZone,
                    newRoiRect = ScreenPoseRuntimeBridge.state.value.activeRoiRect,
                    newStatus = "Chế độ hiển thị: ${visualLabelFor(updated)}",
                    fps = fpsEma
                )
            }
        }
        pillVisualBtn = visualBtn

        val applyBtn = TextView(this).apply {
            text = "NẠP"
            setTextColor(Color.parseColor("#0B1120"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(9), dp(6), dp(9), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F59E0B"))
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener {
                val fm = ScreenPoseRuntimeBridge.state.value.latestFormula
                if (fm != null) {
                    ScreenPoseRuntimeBridge.requestApplyFormula(fm)
                    text = "OK ✓"
                    mainHandler.postDelayed({ text = "NẠP" }, 1200L)
                } else {
                    text = "CHỜ"
                    mainHandler.postDelayed({ text = "NẠP" }, 900L)
                }
            }
        }
        pillApplyBtn = applyBtn

        val stopBtn = TextView(this).apply {
            text = "TẮT"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(9), dp(6), dp(9), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E11D48"))
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener { stopSelf() }
        }

        root.addView(dragHandle)
        root.addView(visualBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = dp(5) })
        root.addView(applyBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = dp(5) })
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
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
        pillVisualBtn = null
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

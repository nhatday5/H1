package com.example.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import com.example.model.ArmlessSkeletonFrame
import com.example.model.FireZoneConfig
import com.example.model.HeadSwipeFormulaResult
import com.example.model.NormalizedRoiRect
import com.example.model.PoseOverlayConfig
import com.example.model.PosePoint
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Full-screen non-touchable transparent Canvas overlay that draws:
 * 1. Arm-free, hand-free anatomical skeleton (Head, Torso, Legs ONLY — zero arms/fingers).
 * 2. Dual measurement ruler axes for Head Length (H_đầu), Body/Torso Length (H_thân),
 *    and Chest-to-Head lift vector (ΔY_ngực→đầu).
 * 3. Compact live Head-Swipe formula HUD card in the top-left corner.
 */
class PoseSkeletonOverlayView(context: Context) : View(context) {

    @Volatile
    private var frame: ArmlessSkeletonFrame? = null

    @Volatile
    private var formula: HeadSwipeFormulaResult? = null

    @Volatile
    private var config: PoseOverlayConfig = PoseOverlayConfig()

    @Volatile
    private var fireZone: FireZoneConfig = FireZoneConfig()

    @Volatile
    private var activeRoiRect: NormalizedRoiRect? = null

    @Volatile
    private var statusText: String = "Đang quét khung xương..."

    @Volatile
    private var liveFps: Float = 0f

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private val headRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B")
        style = Paint.Style.STROKE
        strokeWidth = dp(2.6f)
    }

    private val headFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(42, 245, 158, 11)
        style = Paint.Style.FILL
    }

    private val headCrossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FDE68A")
        style = Paint.Style.STROKE
        strokeWidth = dp(1.8f)
    }

    private val torsoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8")
        style = Paint.Style.STROKE
        strokeWidth = dp(3.0f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val spinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#22D3EE")
        style = Paint.Style.STROKE
        strokeWidth = dp(2.4f)
        strokeCap = Paint.Cap.ROUND
    }

    private val legPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#10B981")
        style = Paint.Style.STROKE
        strokeWidth = dp(3.0f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val jointFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val jointStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        style = Paint.Style.STROKE
        strokeWidth = dp(1.6f)
    }

    private val headRulerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FBBF24")
        style = Paint.Style.STROKE
        strokeWidth = dp(2.0f)
        strokeCap = Paint.Cap.ROUND
    }

    private val bodyRulerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#34D399")
        style = Paint.Style.STROKE
        strokeWidth = dp(2.0f)
        strokeCap = Paint.Cap.ROUND
    }

    private val liftArrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FB7185")
        style = Paint.Style.STROKE
        strokeWidth = dp(2.2f)
        pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(4f)), 0f)
    }

    private val labelBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(215, 11, 18, 33)
        style = Paint.Style.FILL
    }

    private val labelBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(175, 56, 189, 248)
        style = Paint.Style.STROKE
        strokeWidth = dp(1.1f)
    }

    private val rulerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = dp(10.5f)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    private val hudTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8")
        textSize = dp(10.5f)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val hudBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FAFC")
        textSize = dp(10f)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    private val hudAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FBBF24")
        textSize = dp(10.5f)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    private val selfExcludeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(26, 244, 63, 94)
        style = Paint.Style.FILL
    }

    private val selfExcludeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(135, 244, 63, 94)
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
        pathEffect = DashPathEffect(floatArrayOf(dp(7f), dp(5f)), 0f)
    }

    private val headBracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#34D399")
        style = Paint.Style.STROKE
        strokeWidth = dp(2.4f)
        strokeCap = Paint.Cap.ROUND
    }

    private val guideStemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 56, 189, 248)
        style = Paint.Style.STROKE
        strokeWidth = dp(3.0f)
        strokeCap = Paint.Cap.ROUND
    }

    private val guideHeadBandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(235, 16, 185, 129)
        style = Paint.Style.STROKE
        strokeWidth = dp(9.0f)
        strokeCap = Paint.Cap.ROUND
    }

    private val guideStopWallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FB7185")
        style = Paint.Style.STROKE
        strokeWidth = dp(2.8f)
        strokeCap = Paint.Cap.ROUND
    }

    private val zoomReticlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 56, 189, 248)
        style = Paint.Style.STROKE
        strokeWidth = dp(1.4f)
        strokeCap = Paint.Cap.ROUND
    }

    private val sprayHoldRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 245, 158, 11)
        style = Paint.Style.STROKE
        strokeWidth = dp(2.2f)
    }

    private val tempRect = RectF()

    fun updateState(
        newFrame: ArmlessSkeletonFrame?,
        newFormula: HeadSwipeFormulaResult?,
        newConfig: PoseOverlayConfig,
        newFireZone: FireZoneConfig = fireZone,
        newRoiRect: NormalizedRoiRect? = activeRoiRect,
        newStatus: String,
        fps: Float
    ) {
        frame = newFrame
        formula = newFormula
        config = newConfig
        fireZone = newFireZone
        activeRoiRect = newRoiRect
        statusText = newStatus
        liveFps = fps
        postInvalidateOnAnimation()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cfg = config
        val sk = frame
        val fm = formula
        val roi = activeRoiRect

        if (cfg.excludeSelfPlayer && cfg.showSelfExclusionBox && width > height) {
            drawSelfExclusionZone(canvas, cfg)
        }
        if (cfg.showZoomReticle && roi != null && !roi.isWideFallback && width > height) {
            drawFoveaZoomReticle(canvas, roi, cfg)
        }
        if (sk != null) {
            drawArmlessSkeleton(canvas, sk, cfg)
            if (cfg.showRulerAxis && !cfg.headOnlyVisualMode && cfg.skeletonVisualAlpha > 0.04f) {
                drawMeasurementRulers(canvas, sk)
            }
        }
        if (cfg.showFireSwipeGuide && fm != null && width > 200 && height > 200) {
            drawFireButtonSwipeGuide(canvas, fm, sk != null)
        }
        if (cfg.showFormulaHud) {
            drawFormulaHud(canvas, sk, fm)
        }
    }

    private fun drawFoveaZoomReticle(canvas: Canvas, roi: NormalizedRoiRect, cfg: PoseOverlayConfig) {
        val l = roi.left * width
        val t = roi.top * height
        val r = roi.right * width
        val b = roi.bottom * height
        val arm = dp(14f)
        // Minimal 4-corner bracket reticle so user sees the magnified Fovea scan box without clutter
        canvas.drawLine(l, t, l + arm, t, zoomReticlePaint)
        canvas.drawLine(l, t, l, t + arm, zoomReticlePaint)
        canvas.drawLine(r, t, r - arm, t, zoomReticlePaint)
        canvas.drawLine(r, t, r, t + arm, zoomReticlePaint)
        canvas.drawLine(l, b, l + arm, b, zoomReticlePaint)
        canvas.drawLine(l, b, l, b - arm, zoomReticlePaint)
        canvas.drawLine(r, b, r - arm, b, zoomReticlePaint)
        canvas.drawLine(r, b, r, b - arm, zoomReticlePaint)
        drawTagPill(
            canvas = canvas,
            text = "ZOOM ${cfg.zoomMode.label}",
            anchorX = l + dp(4f),
            centerY = (t - dp(10f)).coerceAtLeast(dp(14f)),
            accentColor = Color.parseColor("#38BDF8")
        )
    }

    private fun drawSelfExclusionZone(canvas: Canvas, cfg: PoseOverlayConfig) {
        val ex = cfg.selfExclusion.normalized()
        val l = ex.left * width
        val t = ex.top * height
        val r = ex.right * width
        val b = ex.bottom * height
        tempRect.set(l, t, r, b)
        canvas.drawRoundRect(tempRect, dp(8f), dp(8f), selfExcludeFillPaint)
        canvas.drawRoundRect(tempRect, dp(8f), dp(8f), selfExcludeBorderPaint)
        drawTagPill(
            canvas = canvas,
            text = "Bỏ qua NV chính",
            anchorX = l + dp(4f),
            centerY = (t - dp(10f)).coerceAtLeast(dp(14f)),
            accentColor = Color.parseColor("#FB7185")
        )
    }

    private fun drawArmlessSkeleton(
        canvas: Canvas,
        sk: ArmlessSkeletonFrame,
        cfg: PoseOverlayConfig
    ) {
        val skAlphaFrac = if (cfg.headOnlyVisualMode) 0f else cfg.skeletonVisualAlpha.coerceIn(0f, 1f)
        val headAlphaFrac = cfg.headVisualAlpha.coerceIn(0f, 1f)

        // 1 & 2. Body Skeleton (Torso, Spine, Legs, Joints) — ONLY drawn when NOT Head-Only & alpha > 2%
        // Even at 0% (completely hidden), ML Kit pose reading + formula calculation continue at 100% sensitivity!
        if (skAlphaFrac > 0.02f) {
            val skAlphaInt = (skAlphaFrac * 255f).toInt().coerceIn(5, 255)
            legPaint.alpha = skAlphaInt
            torsoPaint.alpha = skAlphaInt
            spinePaint.alpha = skAlphaInt
            liftArrowPaint.alpha = skAlphaInt
            jointFillPaint.alpha = skAlphaInt
            jointStrokePaint.alpha = skAlphaInt

            // Legs ONLY (Hip -> Knee -> Ankle, ZERO arms/hands!)
            drawBone(canvas, sk.leftHip, sk.leftKnee, legPaint)
            drawBone(canvas, sk.leftKnee, sk.leftAnkle, legPaint)
            drawBone(canvas, sk.rightHip, sk.rightKnee, legPaint)
            drawBone(canvas, sk.rightKnee, sk.rightAnkle, legPaint)

            // Torso cage (Shoulders, Hips, Side Ribs, Center Spine, Neck)
            drawBone(canvas, sk.leftShoulder, sk.rightShoulder, torsoPaint)
            drawBone(canvas, sk.leftHip, sk.rightHip, torsoPaint)
            drawBone(canvas, sk.leftShoulder, sk.leftHip, torsoPaint)
            drawBone(canvas, sk.rightShoulder, sk.rightHip, torsoPaint)
            canvas.drawLine(sk.neckMid.x, sk.neckMid.y, sk.hipMid.x, sk.hipMid.y, spinePaint)
            canvas.drawLine(sk.chin.x, sk.chin.y, sk.neckMid.x, sk.neckMid.y, spinePaint)

            // 2D Diagonal Chest-to-Predicted-Head target vector
            val targetHead = sk.predictedHeadCenter
            canvas.drawLine(sk.chestAnchor.x, sk.chestAnchor.y, targetHead.x, targetHead.y, liftArrowPaint)

            val joints = listOfNotNull(
                sk.leftShoulder, sk.rightShoulder,
                sk.chestAnchor, sk.hipMid,
                sk.leftHip, sk.rightHip,
                sk.leftKnee, sk.rightKnee,
                sk.leftAnkle, sk.rightAnkle
            )
            val jr = dp(3.4f)
            for (pt in joints) {
                canvas.drawCircle(pt.x, pt.y, jr, jointFillPaint)
                canvas.drawCircle(pt.x, pt.y, jr, jointStrokePaint)
            }
        }

        // 3. Enemy HEAD Marker ONLY (oval + predicted 2D Head-Lock brackets + crosshair) — respects headVisualAlpha!
        if (headAlphaFrac > 0.02f) {
            val headAlphaInt = (headAlphaFrac * 255f).toInt().coerceIn(5, 255)
            headRingPaint.alpha = headAlphaInt
            headFillPaint.alpha = (headAlphaFrac * 44f).toInt().coerceIn(0, 80)
            headCrossPaint.alpha = headAlphaInt
            headBracketPaint.alpha = headAlphaInt

            val pred = sk.predictedHeadCenter
            val halfW = (sk.headRadiusPx * 0.86f).coerceAtLeast(dp(7.5f))
            val halfH = (sk.headLengthPx * 0.50f).coerceAtLeast(dp(8.0f))
            tempRect.set(
                pred.x - halfW,
                pred.y - halfH,
                pred.x + halfW,
                pred.y + halfH
            )
            canvas.drawOval(tempRect, headFillPaint)
            canvas.drawOval(tempRect, headRingPaint)

            if (cfg.showHeadCrosshair) {
                val r = (sk.headRadiusPx * 0.42f).coerceIn(dp(5f), dp(16f))
                val cx = pred.x
                val cy = pred.y - sk.headLengthPx * 0.05f
                canvas.drawLine(cx - r, cy, cx + r, cy, headCrossPaint)
                canvas.drawLine(cx, cy - r, cx, cy + r, headCrossPaint)
                canvas.drawCircle(cx, cy, dp(2.4f), headRingPaint)
            }

            if (cfg.showHeadLockCorridor) {
                val bw = (sk.headBoxWidthPx * 0.54f).coerceAtLeast(dp(9.5f))
                val bh = (sk.headBoxHeightPx * 0.54f).coerceAtLeast(dp(9.5f))
                val arm = min(bw, bh) * 0.52f
                val l = pred.x - bw
                val r = pred.x + bw
                val t = pred.y - bh
                val b = pred.y + bh
                canvas.drawLine(l, t, l + arm, t, headBracketPaint)
                canvas.drawLine(l, t, l, t + arm, headBracketPaint)
                canvas.drawLine(r, t, r - arm, t, headBracketPaint)
                canvas.drawLine(r, t, r, t + arm, headBracketPaint)
                canvas.drawLine(l, b, l + arm, b, headBracketPaint)
                canvas.drawLine(l, b, l, b - arm, headBracketPaint)
                canvas.drawLine(r, b, r - arm, b, headBracketPaint)
                canvas.drawLine(r, b, r, b - arm, headBracketPaint)
            }
        }
    }

    private fun drawMeasurementRulers(canvas: Canvas, sk: ArmlessSkeletonFrame) {
        val rightmostX = listOfNotNull(
            sk.headCenter.x + sk.headRadiusPx,
            sk.leftShoulder?.x,
            sk.rightShoulder?.x,
            sk.leftHip?.x,
            sk.rightHip?.x,
            sk.leftAnkle?.x,
            sk.rightAnkle?.x
        ).maxOrNull() ?: (sk.headCenter.x + dp(30f))

        val headAxisX = (rightmostX + dp(14f)).coerceAtMost(width - dp(92f))
        val bodyAxisX = (headAxisX + dp(16f)).coerceAtMost(width - dp(72f))
        val tick = dp(5f)

        // Axis 1: Head Length Ruler (headTop.y .. chin.y)
        canvas.drawLine(headAxisX, sk.headTop.y, headAxisX, sk.chin.y, headRulerPaint)
        canvas.drawLine(headAxisX - tick, sk.headTop.y, headAxisX + tick, sk.headTop.y, headRulerPaint)
        canvas.drawLine(headAxisX - tick, sk.chin.y, headAxisX + tick, sk.chin.y, headRulerPaint)

        val headLabel = String.format(Locale.US, "Đầu %.0fpx", sk.headLengthPx)
        drawTagPill(
            canvas = canvas,
            text = headLabel,
            anchorX = headAxisX + dp(8f),
            centerY = (sk.headTop.y + sk.chin.y) * 0.5f,
            accentColor = Color.parseColor("#FBBF24")
        )

        // Axis 2: Total Body / Torso Length Ruler (headTop.y .. bodyBottomY)
        val bodyBottomY = min(height.toFloat() - dp(8f), sk.headTop.y + sk.bodyLengthPx)
        canvas.drawLine(bodyAxisX, sk.headTop.y, bodyAxisX, bodyBottomY, bodyRulerPaint)
        canvas.drawLine(bodyAxisX - tick, sk.headTop.y, bodyAxisX + tick, sk.headTop.y, bodyRulerPaint)
        canvas.drawLine(bodyAxisX - tick, bodyBottomY, bodyAxisX + tick, bodyBottomY, bodyRulerPaint)

        // Graduated intermediate ruler ticks (5 segments)
        val segments = 5
        for (i in 1 until segments) {
            val ty = sk.headTop.y + (bodyBottomY - sk.headTop.y) * (i.toFloat() / segments)
            canvas.drawLine(bodyAxisX - tick * 0.65f, ty, bodyAxisX + tick * 0.65f, ty, bodyRulerPaint)
        }

        val bodyTag = String.format(
            Locale.US,
            "%s %.0fpx",
            if (sk.hasFullLegs) "Thân" else "Thân*",
            sk.bodyLengthPx
        )
        drawTagPill(
            canvas = canvas,
            text = bodyTag,
            anchorX = bodyAxisX + dp(8f),
            centerY = max(sk.chin.y + dp(24f), (sk.headTop.y + bodyBottomY) * 0.52f),
            accentColor = Color.parseColor("#34D399")
        )

        // Chest -> Head ΔY badge on left of skeleton
        val leftX = listOfNotNull(
            sk.headCenter.x - sk.headRadiusPx,
            sk.leftShoulder?.x,
            sk.rightShoulder?.x
        ).minOrNull() ?: (sk.headCenter.x - dp(30f))
        val deltaText = String.format(Locale.US, "ΔY %.0fpx", sk.chestToHeadPx)
        val badgeW = rulerTextPaint.measureText(deltaText) + dp(12f)
        drawTagPill(
            canvas = canvas,
            text = deltaText,
            anchorX = (leftX - badgeW - dp(8f)).coerceAtLeast(dp(6f)),
            centerY = (sk.chestAnchor.y + sk.headCenter.y) * 0.5f,
            accentColor = Color.parseColor("#FB7185")
        )
    }

    /**
     * Real-time No-Root Fire-Button Head-Window Vector Guide:
     * Anchored directly at the user's calibrated Fire Button, rotated to match the target's live
     * diagonal head angle θ (standing / crouching / strafing), displaying:
     * - Cyan stem (0 .. S_min): must clear this distance to avoid sticking on body ("thoát ghim thân")
     * - Glowing Emerald band (S_min .. S_max): exact Head Hitbox landing corridor ("vào đúng khung đầu")
     * - Rose stop-wall at S_max: ceiling to prevent overshooting above head ("chống bung khỏi đầu")
     */
    private fun drawFireButtonSwipeGuide(
        canvas: Canvas,
        fm: HeadSwipeFormulaResult,
        isLiveLocked: Boolean
    ) {
        val fz = fireZone
        val originX = fz.centerX.coerceIn(0.10f, 0.94f) * width
        val originY = fz.centerY.coerceIn(0.20f, 0.95f) * height

        // Scale thumb-swipe corridor into clear physical pixels across ALL combat angles (-72..+72 deg)
        val angleRad = Math.toRadians(fm.headTiltAngleDeg.coerceIn(-72f, 72f).toDouble())
        val dirX = sin(angleRad).toFloat()
        val dirY = -cos(angleRad).toFloat()
        val perpX = -dirY
        val perpY = dirX

        val maxVisualSpan = min(height * 0.34f, dp(165f))
        val minDist = (fm.minThumbSwipePx * 1.65f).coerceIn(dp(18f), maxVisualSpan * 0.65f)
        val optDist = (fm.requiredThumbSwipePx * 1.65f).coerceIn(minDist + dp(8f), maxVisualSpan * 0.86f)
        val maxDist = (fm.maxThumbSwipePx * 1.65f).coerceIn(optDist + dp(8f), maxVisualSpan)

        val minX = originX + dirX * minDist
        val minY = originY + dirY * minDist
        val optX = originX + dirX * optDist
        val optY = originY + dirY * optDist
        val maxX = originX + dirX * maxDist
        val maxY = originY + dirY * maxDist

        val alphaMul = if (isLiveLocked) 235 else 130
        guideStemPaint.alpha = (alphaMul * 0.78f).toInt()
        guideHeadBandPaint.alpha = alphaMul
        guideStopWallPaint.alpha = alphaMul

        // Origin ring on Fire Button
        canvas.drawCircle(originX, originY, dp(5f), guideStemPaint)

        // 1) Body-break stem (origin -> S_min)
        canvas.drawLine(originX, originY, minX, minY, guideStemPaint)

        // 2) Glowing Head-Lock safe landing window (S_min -> S_max)
        canvas.drawLine(minX, minY, maxX, maxY, guideHeadBandPaint)

        // 3) Optimal 1-Tap head-center dot + SMG Spray hold ring inside the green band
        canvas.drawCircle(optX, optY, dp(8.5f), sprayHoldRingPaint)
        canvas.drawCircle(optX, optY, dp(4.5f), headRingPaint)
        canvas.drawCircle(optX, optY, dp(2.2f), jointFillPaint)

        // 4) Anti-overshoot red ceiling T-bar at S_max
        val capHalf = dp(11f)
        canvas.drawLine(
            maxX - perpX * capHalf,
            maxY - perpY * capHalf,
            maxX + perpX * capHalf,
            maxY + perpY * capHalf,
            guideStopWallPaint
        )

        val tag = String.format(
            Locale.US,
            "%s %.0f–%.0fpx · Sấy +%.0f (%+.0f°)",
            if (abs(fm.headTiltAngleDeg) >= 7f) "Chéo" else "1-Tap",
            fm.minThumbSwipePx,
            fm.maxThumbSwipePx,
            fm.sprayHoldSpeedPxS,
            fm.headTiltAngleDeg
        )
        drawTagPill(
            canvas = canvas,
            text = tag,
            anchorX = maxX - dp(62f),
            centerY = (maxY - dp(15f)).coerceAtLeast(dp(16f)),
            accentColor = Color.parseColor("#34D399")
        )
    }

    private fun drawFormulaHud(
        canvas: Canvas,
        sk: ArmlessSkeletonFrame?,
        fm: HeadSwipeFormulaResult?
    ) {
        val padX = dp(10f)
        val padY = dp(7f)
        val left = dp(12f)
        val top = dp(34f)
        val cfg = config

        val line1 = if (sk != null && fm != null) {
            String.format(
                Locale.US,
                "ZOOM %s · %s · %s · %.0f FPS",
                cfg.zoomMode.label,
                fm.targetRangeLabel,
                fm.postureLabel,
                liveFps
            )
        } else {
            String.format(Locale.US, "ZOOM %s · %s · %.0f FPS", cfg.zoomMode.label, cfg.perfProfile.label, liveFps)
        }
        val line2 = if (fm != null) {
            String.format(
                Locale.US,
                "1-Tap: %.0f–%.0fpx (%.0fpx/s) · Chéo %+.0f°",
                fm.minThumbSwipePx,
                fm.maxThumbSwipePx,
                fm.oneTapSpeedPxS,
                fm.headTiltAngleDeg
            )
        } else {
            statusText
        }
        val line3 = if (fm != null) {
            String.format(
                Locale.US,
                "Sấy 2+: +%.0fpx/s · g_mid %.2fx · Phanh %.2f",
                fm.sprayHoldSpeedPxS,
                fm.recommendedGMid,
                fm.recommendedBrakeRatio
            )
        } else {
            "Đầu–Thân–Chân · One-Euro 1€ · Bỏ NV chính"
        }

        val maxTextW = maxOf(
            hudTitlePaint.measureText(line1),
            hudBodyPaint.measureText(line2),
            hudAccentPaint.measureText(line3)
        )
        val boxW = (maxTextW + padX * 2).coerceAtMost(width - dp(24f))
        val boxH = dp(56f)
        tempRect.set(left, top, left + boxW, top + boxH)
        canvas.drawRoundRect(tempRect, dp(10f), dp(10f), labelBgPaint)
        canvas.drawRoundRect(tempRect, dp(10f), dp(10f), labelBorderPaint)

        canvas.drawText(line1, left + padX, top + padY + dp(10f), hudTitlePaint)
        canvas.drawText(line2, left + padX, top + padY + dp(26f), hudBodyPaint)
        canvas.drawText(line3, left + padX, top + padY + dp(42f), hudAccentPaint)
    }

    private fun drawTagPill(
        canvas: Canvas,
        text: String,
        anchorX: Float,
        centerY: Float,
        accentColor: Int
    ) {
        val tw = rulerTextPaint.measureText(text)
        val ph = dp(18f)
        val pw = tw + dp(10f)
        val x = anchorX.coerceIn(dp(4f), max(dp(4f), width - pw - dp(4f)))
        val y = (centerY - ph * 0.5f).coerceIn(dp(4f), max(dp(4f), height - ph - dp(4f)))
        tempRect.set(x, y, x + pw, y + ph)
        canvas.drawRoundRect(tempRect, dp(6f), dp(6f), labelBgPaint)
        val oldBorderColor = labelBorderPaint.color
        labelBorderPaint.color = accentColor
        canvas.drawRoundRect(tempRect, dp(6f), dp(6f), labelBorderPaint)
        labelBorderPaint.color = oldBorderColor
        rulerTextPaint.color = accentColor
        canvas.drawText(text, x + dp(5f), y + ph - dp(5f), rulerTextPaint)
        rulerTextPaint.color = Color.WHITE
    }

    private fun drawBone(canvas: Canvas, a: PosePoint?, b: PosePoint?, paint: Paint) {
        if (a == null || b == null) return
        canvas.drawLine(a.x, a.y, b.x, b.y, paint)
    }
}

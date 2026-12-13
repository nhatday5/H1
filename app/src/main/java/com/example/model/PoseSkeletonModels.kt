package com.example.model

import com.example.engine.TouchCurveEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.tan

/**
 * Single 2D keypoint in screen pixel coordinates with ML Kit confidence [0..1].
 */
data class PosePoint(
    val x: Float,
    val y: Float,
    val confidence: Float = 1.0f
)

enum class TargetPosture(val label: String) {
    STANDING("Đứng thẳng"),
    CROUCHING("Ngồi / Cúi"),
    HEAD_PEEK("Ló đầu sau keo"),
    JUMPING_UP("Nhảy cao / Dốc lên"),
    DROPPING_DOWN("Rơi / Ngồi gắt"),
    STRAFING_LEFT("Chạy chéo Trái"),
    STRAFING_RIGHT("Chạy chéo Phải"),
    FLANK_STEEP_LEFT("Đảo góc gắt Trái"),
    FLANK_STEEP_RIGHT("Đảo góc gắt Phải")
}

/**
 * Arm-free, hand-free anatomical skeleton extracted from real-time screen capture.
 * Contains ONLY Head, Torso, and Legs — arms, elbows, wrists, and fingers are completely removed.
 * Tracks 2D diagonal head offset (for crouching/strafing targets) and velocity-lead head prediction.
 */
data class ArmlessSkeletonFrame(
    val headTop: PosePoint,
    val headCenter: PosePoint,
    val chin: PosePoint,
    val headRadiusPx: Float,
    val neckMid: PosePoint,
    val chestAnchor: PosePoint,
    val leftShoulder: PosePoint?,
    val rightShoulder: PosePoint?,
    val leftHip: PosePoint?,
    val rightHip: PosePoint?,
    val hipMid: PosePoint,
    val leftKnee: PosePoint?,
    val leftAnkle: PosePoint?,
    val rightKnee: PosePoint?,
    val rightAnkle: PosePoint?,
    val headLengthPx: Float,
    val torsoLengthPx: Float,
    val bodyLengthPx: Float,
    val chestToHeadPx: Float,
    val headToBodyRatio: Float,
    val hasFullLegs: Boolean,
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val fps: Float = 0f,
    val timestampMs: Long = 0L,
    val headVelXPxS: Float = 0f,
    val headVelYPxS: Float = 0f,
    val predictedHeadCenter: PosePoint = headCenter,
    val chestToHeadDxPx: Float = 0f,
    val headTiltAngleDeg: Float = 0f,
    val posture: TargetPosture = TargetPosture.STANDING,
    val headBoxWidthPx: Float = headRadiusPx * 1.75f,
    val headBoxHeightPx: Float = headLengthPx
)

/**
 * Mathematical 2D Head-Lock Corridor formula derived directly from live screen skeleton measurements
 * (Head length H_head, Body length H_body, 2D Chest-to-Head vector (ΔX, ΔY), Tilt angle θ, and Posture).
 * Computes exact safe swipe window [minThumbSwipePx .. maxThumbSwipePx] to clear chest (no body-stick)
 * and brake inside the head hitbox (no overshoot above head) across Close/Mid/Far ranges.
 */
data class HeadSwipeFormulaResult(
    val targetRangeLabel: String,
    val postureLabel: String,
    val headLengthPx: Float,
    val torsoLengthPx: Float,
    val bodyLengthPx: Float,
    val chestToHeadPx: Float,
    val chestToHeadDxPx: Float,
    val headTiltAngleDeg: Float,
    val targetLiftPx: Float,
    val bodyHeightRatioPct: Float,
    val headBodyRatioPct: Float,
    val effectiveCurrentGainY: Float,
    val minThumbSwipePx: Float,
    val requiredThumbSwipePx: Float,
    val maxThumbSwipePx: Float,
    val headWindowBandPx: Float,
    val requiredSwipeSpeedPxS: Float,
    val oneTapSpeedPxS: Float = requiredSwipeSpeedPxS * 1.18f,
    val sprayHoldSpeedPxS: Float = 26f,
    val sprayStabilityScore: Int = 88,
    val comfortDragPx: Float,
    val recommendedGMid: Float,
    val recommendedBreakBoost: Float = 1.65f,
    val recommendedCushionGain: Float,
    val recommendedSustainGain: Float,
    val recommendedHeadBudgetPx: Float,
    val recommendedBreakPx: Float,
    val recommendedScopeBaseGain: Float,
    val recommendedTiltDeg: Float,
    val recommendedStrafeXBoost: Float,
    val recommendedBrakeRatio: Float,
    val formulaExpression: String
)

data class InstalledAppEntry(
    val packageName: String,
    val label: String
)

/**
 * Normalized [0..1] screen rectangle masking the user's own 3rd-person foreground character
 * (calibrated from Free Fire landscape gameplay: left-center foreground column x ∈ [0.32..0.472], y ∈ [0.39..1.00]).
 */
data class SelfExclusionRect(
    val left: Float = 0.32f,
    val top: Float = 0.39f,
    val right: Float = 0.472f,
    val bottom: Float = 1.00f
) {
    fun normalized(): SelfExclusionRect {
        val l = left.coerceIn(0.05f, 0.70f)
        val r = right.coerceIn(l + 0.06f, 0.85f)
        val t = top.coerceIn(0.10f, 0.80f)
        val b = bottom.coerceIn(t + 0.15f, 1.00f)
        return SelfExclusionRect(l, t, r, b)
    }

    fun containsNormalized(nx: Float, ny: Float, margin: Float = 0f): Boolean {
        val rect = normalized()
        return nx in (rect.left - margin)..(rect.right + margin) &&
            ny in (rect.top - margin)..(rect.bottom + margin)
    }
}

data class PoseOverlayConfig(
    val perfProfile: PosePerfProfile = PosePerfProfile.LOW_END_LITE,
    val zoomMode: CrosshairZoomMode = CrosshairZoomMode.STANDARD_2_2X,
    val headOnlyVisualMode: Boolean = true,
    val skeletonVisualAlpha: Float = 0.0f,
    val headVisualAlpha: Float = 0.85f,
    val autoSyncFormulaLive: Boolean = true,
    val showZoomReticle: Boolean = false,
    val motionSleepEnabled: Boolean = true,
    val showRulerAxis: Boolean = false,
    val showFormulaHud: Boolean = true,
    val showHeadCrosshair: Boolean = true,
    val showHeadLockCorridor: Boolean = true,
    val showFireSwipeGuide: Boolean = true,
    val leadPredictionMs: Int = 50,
    val autoLaunchTargetApp: Boolean = true,
    val excludeSelfPlayer: Boolean = true,
    val showSelfExclusionBox: Boolean = false,
    val selfExclusion: SelfExclusionRect = SelfExclusionRect(),
    val comfortDragPx: Float = 48f,
    val targetPackageName: String? = null,
    val targetAppLabel: String = "Toàn màn hình (Mọi ứng dụng)"
)

data class PoseOverlayRuntimeState(
    val isRunning: Boolean = false,
    val statusMessage: String = "Sẵn sàng quét Zoom quanh tâm siêu nhẹ",
    val fps: Float = 0f,
    val isSleepThrottled: Boolean = false,
    val activeRoiRect: NormalizedRoiRect? = null,
    val detectionCount: Int = 0,
    val selfRejectedCount: Int = 0,
    val latestFrame: ArmlessSkeletonFrame? = null,
    val latestFormula: HeadSwipeFormulaResult? = null,
    val config: PoseOverlayConfig = PoseOverlayConfig()
)

/**
 * Live state bridge shared between ScreenPoseOverlayService and TouchSwitch UI / ViewModel.
 */
object ScreenPoseRuntimeBridge {
    private val _state = MutableStateFlow(PoseOverlayRuntimeState())
    val state: StateFlow<PoseOverlayRuntimeState> = _state.asStateFlow()

    @Volatile
    var onApplyMeasuredFormula: ((HeadSwipeFormulaResult) -> Unit)? = null

    fun updateConfig(transform: (PoseOverlayConfig) -> PoseOverlayConfig) {
        _state.update { current ->
            current.copy(config = transform(current.config))
        }
    }

    fun updateRuntime(transform: (PoseOverlayRuntimeState) -> PoseOverlayRuntimeState) {
        _state.update(transform)
    }

    fun requestApplyFormula(result: HeadSwipeFormulaResult) {
        onApplyMeasuredFormula?.invoke(result)
    }
}

/**
 * Pure Kotlin anatomical arm-free skeleton extractor and Head-Swipe formula solver.
 *
 * Uses ML Kit Pose landmark IDs strictly for Head (0..10), Torso (11,12,23,24), and Legs (25..28).
 * Explicitly ignores all arm/hand/finger landmark IDs (13..22: elbows, wrists, pinkies, indexes, thumbs).
 */
object HeadSwipeFormulaEngine {

    // Standard ML Kit PoseLandmark integer IDs (kept decoupled so unit tests run on pure JVM)
    const val LM_NOSE = 0
    const val LM_LEFT_EYE = 2
    const val LM_RIGHT_EYE = 5
    const val LM_LEFT_EAR = 7
    const val LM_RIGHT_EAR = 8
    const val LM_LEFT_MOUTH = 9
    const val LM_RIGHT_MOUTH = 10
    const val LM_LEFT_SHOULDER = 11
    const val LM_RIGHT_SHOULDER = 12
    // 13..22 = ELBOWS, WRISTS, PINKY, INDEX, THUMB -> INTENTIONALLY EXCLUDED!
    const val LM_LEFT_HIP = 23
    const val LM_RIGHT_HIP = 24
    const val LM_LEFT_KNEE = 25
    const val LM_RIGHT_KNEE = 26
    const val LM_LEFT_ANKLE = 27
    const val LM_RIGHT_ANKLE = 28

    /**
     * Allowed landmark IDs: strictly Head + Torso + Legs (zero arms/hands/fingers).
     */
    val ALLOWED_LANDMARK_IDS: Set<Int> = setOf(
        LM_NOSE, LM_LEFT_EYE, LM_RIGHT_EYE, LM_LEFT_EAR, LM_RIGHT_EAR,
        LM_LEFT_MOUTH, LM_RIGHT_MOUTH,
        LM_LEFT_SHOULDER, LM_RIGHT_SHOULDER,
        LM_LEFT_HIP, LM_RIGHT_HIP,
        LM_LEFT_KNEE, LM_RIGHT_KNEE,
        LM_LEFT_ANKLE, LM_RIGHT_ANKLE
    )

    private const val MIN_CONFIDENCE = 0.34f

    /**
     * Builds a clean arm-free skeleton frame from raw landmark coordinates in screen pixels.
     * Supports FULL omni-angle visibility — including head-only peeks behind gloo walls/hills where
     * shoulders or legs are occluded! Strictly rejects foreground self-player when inside [excludeSelfRect].
     */
    fun extractArmlessSkeleton(
        landmarks: Map<Int, PosePoint>,
        screenWidthPx: Int,
        screenHeightPx: Int,
        fps: Float = 0f,
        timestampMs: Long = 0L,
        excludeSelfRect: SelfExclusionRect? = null
    ): ArmlessSkeletonFrame? {
        fun valid(id: Int): PosePoint? = landmarks[id]?.takeIf { it.confidence >= MIN_CONFIDENCE }

        val nose = valid(LM_NOSE)
        val leftEye = valid(LM_LEFT_EYE)
        val rightEye = valid(LM_RIGHT_EYE)
        val leftEar = valid(LM_LEFT_EAR)
        val rightEar = valid(LM_RIGHT_EAR)
        val leftMouth = valid(LM_LEFT_MOUTH)
        val rightMouth = valid(LM_RIGHT_MOUTH)

        val leftShoulder = valid(LM_LEFT_SHOULDER)
        val rightShoulder = valid(LM_RIGHT_SHOULDER)
        val leftHip = valid(LM_LEFT_HIP)
        val rightHip = valid(LM_RIGHT_HIP)
        val leftKnee = valid(LM_LEFT_KNEE)
        val rightKnee = valid(LM_RIGHT_KNEE)
        val leftAnkle = valid(LM_LEFT_ANKLE)
        val rightAnkle = valid(LM_RIGHT_ANKLE)

        val headPoints = listOfNotNull(nose, leftEye, rightEye, leftEar, rightEar, leftMouth, rightMouth)
        val shoulderPoints = listOfNotNull(leftShoulder, rightShoulder)
        val hipPoints = listOfNotNull(leftHip, rightHip)

        // Allow head-only peek behind gloo wall/cover even when shoulders are occluded!
        if (headPoints.isEmpty()) return null
        val isHeadOnlyPeek = shoulderPoints.isEmpty()

        val rawHeadX = nose?.x ?: headPoints.map { it.x }.average().toFloat()
        val eyeY = listOfNotNull(leftEye, rightEye).takeIf { it.isNotEmpty() }?.map { it.y }?.average()?.toFloat()
        val earSpan = if (leftEar != null && rightEar != null) {
            hypot(rightEar.x - leftEar.x, rightEar.y - leftEar.y)
        } else 0f
        val eyeSpan = if (leftEye != null && rightEye != null) {
            hypot(rightEye.x - leftEye.x, rightEye.y - leftEye.y)
        } else 0f
        val mouthY = listOfNotNull(leftMouth, rightMouth).takeIf { it.isNotEmpty() }?.map { it.y }?.average()?.toFloat()
        val headCenterY = when {
            nose != null && eyeY != null -> (nose.y * 0.55f + eyeY * 0.45f)
            nose != null -> nose.y
            eyeY != null -> eyeY
            else -> headPoints.map { it.y }.average().toFloat()
        }

        val provisionalHeadLen = maxOf(
            earSpan * 1.28f,
            eyeSpan * 2.65f,
            18f
        ).coerceIn(18f, screenHeightPx * 0.35f)

        val neckMid = if (shoulderPoints.isNotEmpty()) {
            averagePoint(shoulderPoints)
        } else {
            PosePoint(
                x = rawHeadX,
                y = (headCenterY + provisionalHeadLen * 0.78f).coerceAtMost(screenHeightPx.toFloat()),
                confidence = headPoints.maxOf { it.confidence } * 0.8f
            )
        }
        val shoulderWidth = if (leftShoulder != null && rightShoulder != null) {
            hypot(rightShoulder.x - leftShoulder.x, rightShoulder.y - leftShoulder.y)
        } else {
            max(provisionalHeadLen * 1.55f, (screenHeightPx * 0.075f).coerceAtLeast(22f))
        }

        // Anatomical head length estimate combining ear/eye span, nose-to-shoulder, and shoulder ratio (~0.56 * shoulderWidth)
        val noseToNeck = max(0f, neckMid.y - headCenterY)
        val estHeadLen = maxOf(
            earSpan * 1.28f,
            eyeSpan * 2.65f,
            shoulderWidth * 0.62f,
            noseToNeck * 1.05f,
            18f
        ).coerceIn(18f, screenHeightPx * 0.45f)

        val headTopY = (headCenterY - estHeadLen * 0.52f).coerceAtLeast(0f)
        val chinCandidateY = if (mouthY != null) mouthY + estHeadLen * 0.24f else headCenterY + estHeadLen * 0.48f
        val chinY = max(chinCandidateY, headTopY + estHeadLen).coerceAtMost(neckMid.y + estHeadLen * 0.12f)
        val finalHeadLen = (chinY - headTopY).coerceAtLeast(16f)
        val headCenterFinal = PosePoint(rawHeadX, (headTopY + chinY) * 0.5f, headPoints.maxOf { it.confidence })
        val headTop = PosePoint(rawHeadX, headTopY, headCenterFinal.confidence)
        val chin = PosePoint(rawHeadX, chinY, headCenterFinal.confidence)

        // Torso & Hip estimation (gracefully handles upper-body-only views when hips/legs are occluded)
        val hipMid = if (hipPoints.isNotEmpty()) {
            averagePoint(hipPoints)
        } else {
            val estTorso = max(finalHeadLen * 2.15f, shoulderWidth * 1.35f)
            PosePoint(neckMid.x, (neckMid.y + estTorso).coerceAtMost(screenHeightPx.toFloat()), 0.5f)
        }
        val torsoLenPx = max(hipMid.y - neckMid.y, finalHeadLen * 1.35f)

        // Chest anchor sits ~28% down the torso from shoulder midpoint (where aim-assist locks on chest!)
        val chestAnchor = PosePoint(
            x = neckMid.x + (hipMid.x - neckMid.x) * 0.24f,
            y = neckMid.y + torsoLenPx * 0.28f,
            confidence = neckMid.confidence
        )

        // Full body length from head crown down to lowest visible ankle/knee, or anatomical fallback (6.8 * head)
        val anklePoints = listOfNotNull(leftAnkle, rightAnkle)
        val kneePoints = listOfNotNull(leftKnee, rightKnee)
        val hasFullLegs = anklePoints.isNotEmpty()
        val bodyBottomY = when {
            anklePoints.isNotEmpty() -> anklePoints.maxOf { it.y }
            kneePoints.isNotEmpty() -> kneePoints.maxOf { it.y } + torsoLenPx * 0.72f
            else -> hipMid.y + torsoLenPx * 1.48f
        }.coerceIn(hipMid.y + 10f, screenHeightPx * 1.35f)

        val bodyLengthPx = (bodyBottomY - headTop.y).coerceAtLeast(finalHeadLen * 2.2f)
        val chestToHeadPx = (chestAnchor.y - headCenterFinal.y).coerceAtLeast(finalHeadLen * 0.65f)
        val headToBodyRatio = (finalHeadLen / bodyLengthPx).coerceIn(0.06f, 0.45f)

        // Post-inference safety guard: strictly reject the user's own 3rd-person foreground avatar
        if (excludeSelfRect != null && screenWidthPx > 0 && screenHeightPx > 0) {
            val safeW = screenWidthPx.toFloat()
            val safeH = screenHeightPx.toFloat()
            val normHeadX = headCenterFinal.x / safeW
            val normHeadY = headCenterFinal.y / safeH
            val normChestX = chestAnchor.x / safeW
            val normChestY = chestAnchor.y / safeH
            val normHipY = hipMid.y / safeH
            val bodyHeightRatio = bodyLengthPx / safeH

            val insideSelfBox = excludeSelfRect.containsNormalized(normHeadX, normHeadY) ||
                excludeSelfRect.containsNormalized(normChestX, normChestY)
            val foregroundPlayerAvatar = bodyHeightRatio > 0.44f &&
                excludeSelfRect.containsNormalized(normChestX, normChestY, margin = 0.045f) &&
                normHipY >= 0.60f

            if (insideSelfBox || foregroundPlayerAvatar) {
                return null
            }
        }

        val chestToHeadDxPx = headCenterFinal.x - chestAnchor.x
        val headTiltAngleDeg = Math.toDegrees(
            atan2(chestToHeadDxPx.toDouble(), chestToHeadPx.toDouble())
        ).toFloat().coerceIn(-75f, 75f)

        // Omni-angle posture classification: head-peek behind cover, crouch, steep flanks, diagonal strafes
        val torsoToShoulderRatio = torsoLenPx / shoulderWidth.coerceAtLeast(12f)
        val isCrouching = !isHeadOnlyPeek && (torsoToShoulderRatio < 1.08f || (hasFullLegs && bodyLengthPx / finalHeadLen < 4.85f))
        val posture = when {
            isHeadOnlyPeek -> TargetPosture.HEAD_PEEK
            isCrouching -> TargetPosture.CROUCHING
            headTiltAngleDeg <= -32f -> TargetPosture.FLANK_STEEP_LEFT
            headTiltAngleDeg >= 32f -> TargetPosture.FLANK_STEEP_RIGHT
            headTiltAngleDeg <= -9f -> TargetPosture.STRAFING_LEFT
            headTiltAngleDeg >= 9f -> TargetPosture.STRAFING_RIGHT
            else -> TargetPosture.STANDING
        }

        return ArmlessSkeletonFrame(
            headTop = headTop,
            headCenter = headCenterFinal,
            chin = chin,
            headRadiusPx = finalHeadLen * 0.46f,
            neckMid = neckMid,
            chestAnchor = chestAnchor,
            leftShoulder = leftShoulder,
            rightShoulder = rightShoulder,
            leftHip = leftHip,
            rightHip = rightHip,
            hipMid = hipMid,
            leftKnee = leftKnee,
            leftAnkle = leftAnkle,
            rightKnee = rightKnee,
            rightAnkle = rightAnkle,
            headLengthPx = finalHeadLen,
            torsoLengthPx = torsoLenPx,
            bodyLengthPx = bodyLengthPx,
            chestToHeadPx = chestToHeadPx,
            headToBodyRatio = headToBodyRatio,
            hasFullLegs = hasFullLegs,
            screenWidthPx = screenWidthPx,
            screenHeightPx = screenHeightPx,
            fps = fps,
            timestampMs = timestampMs,
            headVelXPxS = 0f,
            headVelYPxS = 0f,
            predictedHeadCenter = headCenterFinal,
            chestToHeadDxPx = chestToHeadDxPx,
            headTiltAngleDeg = headTiltAngleDeg,
            posture = posture,
            headBoxWidthPx = (finalHeadLen * 0.88f).coerceAtLeast(16f),
            headBoxHeightPx = finalHeadLen
        )
    }

    /**
     * Adaptive One-Euro (1€) + Velocity-Lead Predictive Smoothing between consecutive frames:
     * 1) Uses [oneEuroFilter] when supplied (f_c = f_min + β·|v|): eliminates far-range jitter
     *    while keeping zero lag during sudden crouch/strafe movement!
     * 2) Tracks horizontal/vertical head velocity (vx, vy) and projects [predictedHeadCenter]
     *    ahead by [leadPredictionMs] so the Head Hitbox tracks moving/crouching diagonal heads cleanly.
     */
    fun smoothSkeleton(
        prev: ArmlessSkeletonFrame?,
        next: ArmlessSkeletonFrame,
        alpha: Float = 0.58f,
        leadPredictionMs: Int = 45,
        oneEuroFilter: OneEuroSkeletonFilter? = null
    ): ArmlessSkeletonFrame {
        if (prev == null) {
            oneEuroFilter?.reset()
            oneEuroFilter?.filterHeadAndTorso(
                headCenter = next.headCenter,
                chestAnchor = next.chestAnchor,
                headTop = next.headTop,
                chin = next.chin,
                headLen = next.headLengthPx,
                bodyLen = next.bodyLengthPx,
                dtSec = 0.066f
            )
            return next
        }
        val a = alpha.coerceIn(0.20f, 1.0f)
        fun lerpPt(p: PosePoint?, n: PosePoint?): PosePoint? = when {
            n == null -> null
            p == null -> n
            else -> PosePoint(
                x = p.x + (n.x - p.x) * a,
                y = p.y + (n.y - p.y) * a,
                confidence = n.confidence
            )
        }
        fun lerpReq(p: PosePoint, n: PosePoint): PosePoint = PosePoint(
            x = p.x + (n.x - p.x) * a,
            y = p.y + (n.y - p.y) * a,
            confidence = n.confidence
        )
        fun lerpF(p: Float, n: Float): Float = p + (n - p) * a

        val dtMs = (next.timestampMs - prev.timestampMs)
        val dtSec = if (dtMs in 16L..350L) dtMs / 1000f else 0.066f

        val filteredCore = oneEuroFilter?.filterHeadAndTorso(
            headCenter = next.headCenter,
            chestAnchor = next.chestAnchor,
            headTop = next.headTop,
            chin = next.chin,
            headLen = next.headLengthPx,
            bodyLen = next.bodyLengthPx,
            dtSec = dtSec
        )

        val headLen = filteredCore?.headLengthPx ?: lerpF(prev.headLengthPx, next.headLengthPx)
        val bodyLen = filteredCore?.bodyLengthPx ?: lerpF(prev.bodyLengthPx, next.bodyLengthPx)
        val smoothHeadCenter = filteredCore?.headCenter ?: lerpReq(prev.headCenter, next.headCenter)
        val smoothChest = filteredCore?.chestAnchor ?: lerpReq(prev.chestAnchor, next.chestAnchor)
        val smoothHeadTop = filteredCore?.headTop ?: lerpReq(prev.headTop, next.headTop)
        val smoothChin = filteredCore?.chin ?: lerpReq(prev.chin, next.chin)

        // Track head velocity (px/s) for moving/strafing/crouching diagonal lead
        var vx = prev.headVelXPxS * 0.65f
        var vy = prev.headVelYPxS * 0.65f
        if (dtMs in 16L..260L) {
            val instVx = ((next.headCenter.x - prev.headCenter.x) / dtSec).coerceIn(-1400f, 1400f)
            val instVy = ((next.headCenter.y - prev.headCenter.y) / dtSec).coerceIn(-900f, 900f)
            vx = prev.headVelXPxS * 0.55f + instVx * 0.45f
            vy = prev.headVelYPxS * 0.55f + instVy * 0.45f
        }

        val leadSec = (leadPredictionMs.coerceIn(0, 95)) / 1000f
        val maxLeadOffset = (headLen * 1.15f).coerceAtLeast(18f)
        val leadDx = (vx * leadSec).coerceIn(-maxLeadOffset, maxLeadOffset)
        val leadDy = (vy * leadSec).coerceIn(-maxLeadOffset * 0.65f, maxLeadOffset * 0.65f)
        val predictedHead = PosePoint(
            x = (smoothHeadCenter.x + leadDx).coerceIn(0f, next.screenWidthPx.toFloat()),
            y = (smoothHeadCenter.y + leadDy).coerceIn(0f, next.screenHeightPx.toFloat()),
            confidence = smoothHeadCenter.confidence
        )

        val chestToHeadY = (smoothChest.y - predictedHead.y).coerceAtLeast(headLen * 0.55f)
        val chestToHeadDx = predictedHead.x - smoothChest.x
        val tiltDeg = Math.toDegrees(
            atan2(chestToHeadDx.toDouble(), chestToHeadY.toDouble())
        ).toFloat().coerceIn(-75f, 75f)

        val refinedPosture = when {
            next.posture == TargetPosture.HEAD_PEEK -> TargetPosture.HEAD_PEEK
            vy <= -115f -> TargetPosture.JUMPING_UP
            vy >= 115f -> TargetPosture.DROPPING_DOWN
            next.posture == TargetPosture.CROUCHING -> TargetPosture.CROUCHING
            tiltDeg <= -32f || vx <= -420f -> TargetPosture.FLANK_STEEP_LEFT
            tiltDeg >= 32f || vx >= 420f -> TargetPosture.FLANK_STEEP_RIGHT
            vx <= -85f || tiltDeg <= -8.5f -> TargetPosture.STRAFING_LEFT
            vx >= 85f || tiltDeg >= 8.5f -> TargetPosture.STRAFING_RIGHT
            else -> TargetPosture.STANDING
        }

        return next.copy(
            headTop = smoothHeadTop,
            headCenter = smoothHeadCenter,
            chin = smoothChin,
            headRadiusPx = headLen * 0.46f,
            neckMid = lerpReq(prev.neckMid, next.neckMid),
            chestAnchor = smoothChest,
            leftShoulder = lerpPt(prev.leftShoulder, next.leftShoulder),
            rightShoulder = lerpPt(prev.rightShoulder, next.rightShoulder),
            leftHip = lerpPt(prev.leftHip, next.leftHip),
            rightHip = lerpPt(prev.rightHip, next.rightHip),
            hipMid = lerpReq(prev.hipMid, next.hipMid),
            leftKnee = lerpPt(prev.leftKnee, next.leftKnee),
            leftAnkle = lerpPt(prev.leftAnkle, next.leftAnkle),
            rightKnee = lerpPt(prev.rightKnee, next.rightKnee),
            rightAnkle = lerpPt(prev.rightAnkle, next.rightAnkle),
            headLengthPx = headLen,
            torsoLengthPx = lerpF(prev.torsoLengthPx, next.torsoLengthPx),
            bodyLengthPx = bodyLen,
            chestToHeadPx = chestToHeadY,
            headToBodyRatio = (headLen / bodyLen.coerceAtLeast(1f)).coerceIn(0.06f, 0.45f),
            headVelXPxS = vx,
            headVelYPxS = vy,
            predictedHeadCenter = predictedHead,
            chestToHeadDxPx = chestToHeadDx,
            headTiltAngleDeg = tiltDeg,
            posture = refinedPosture,
            headBoxWidthPx = (headLen * 0.88f).coerceAtLeast(16f),
            headBoxHeightPx = headLen
        )
    }

    /**
     * Dual-Phase 2D Head-Lock Corridor Formula (Balanced for BOTH 1-Tap Flick & SMG Spray):
     *
     * - Phase 1 (1-Tap Ballistic Snap): Diagonal vector compensation D(θ) = 1/cos(|θ|),
     *   Anti-Body-Stick floor (S_min), Head-Center target (S_1tap), Anti-Overshoot crown cap (S_max),
     *   and sharp break_boost + brake_ratio so single shots land dead-center inside the head box.
     * - Phase 2 (Continuous SMG Spray — Bullet #2+): Computes steady micro-climb speed V_sấy (px/s),
     *   sustain_up_gain, and cushion_gain proportional to head height H_đầu so bullets #2–#8 stay pinned
     *   inside the head box without dropping back to chest or flying above the crown.
     */
    fun computeHeadSwipeFormula(
        frame: ArmlessSkeletonFrame,
        config: EngineConfig,
        comfortDragPx: Float = 48f
    ): HeadSwipeFormulaResult {
        val safeScreenH = frame.screenHeightPx.coerceAtLeast(480).toFloat()
        val safeComfort = comfortDragPx.coerceIn(22f, 110f)

        val refScale = TouchCurveEngine.REF_LANDSCAPE_H.toFloat() / safeScreenH
        val crouchScaleComp = when (frame.posture) {
            TargetPosture.CROUCHING -> 1.24f
            TargetPosture.HEAD_PEEK -> 1.15f
            else -> 1.0f
        }
        val bodyRatio = ((frame.bodyLengthPx * crouchScaleComp) / safeScreenH).coerceIn(0.05f, 0.95f)
        val rangeLabel = when {
            bodyRatio >= 0.36f -> "Tầm Gần"
            bodyRatio >= 0.19f -> "Tầm Trung"
            else -> "Tầm Xa"
        }

        // Full omni-angle 2D diagonal compensation up to +/-75 deg (capped smoothly at 2.15x so steep angles never overshoot)
        val absTiltDeg = abs(frame.headTiltAngleDeg).coerceIn(0f, 75f)
        val cosTilt = cos(Math.toRadians(absTiltDeg.coerceAtMost(62f).toDouble())).toFloat().coerceAtLeast(0.46f)
        val diagFactor = (1f / cosTilt).coerceIn(1.0f, 2.15f)
        val verticalMotionComp = when (frame.posture) {
            TargetPosture.JUMPING_UP -> 1.18f
            TargetPosture.DROPPING_DOWN -> 0.86f
            else -> 1.0f
        }

        val chestToChin = (frame.chestAnchor.y - frame.chin.y).coerceAtLeast(frame.headLengthPx * 0.32f)
        val chestToCrown = (frame.chestAnchor.y - frame.headTop.y).coerceAtLeast(frame.chestToHeadPx + frame.headLengthPx * 0.48f)

        val minLiftPx = ((chestToChin + 0.14f * frame.headLengthPx) * diagFactor * verticalMotionComp).coerceAtLeast(10f)
        val targetLiftPx = ((frame.chestToHeadPx + 0.15f * frame.headLengthPx) * diagFactor * verticalMotionComp)
            .coerceAtLeast(minLiftPx + frame.headLengthPx * 0.28f)
        val maxLiftPx = ((chestToCrown - 0.06f * frame.headLengthPx) * diagFactor * verticalMotionComp)
            .coerceAtLeast(targetLiftPx + frame.headLengthPx * 0.28f)

        val targetLift1220 = targetLiftPx * refScale
        val headLen1220 = frame.headLengthPx * refScale

        val activeSample = TouchCurveEngine.sampleGainCurve(
            config = config,
            velocityPxS = 580f,
            angleDeg = absTiltDeg,
            travelPx = safeComfort * 0.55f,
            elapsedMs = 45L
        )
        val effGainY = activeSample.gainY.coerceAtLeast(1.0f)

        // Phase 1 (1-Tap): Exact Safe Thumb Swipe Window [S_min .. S_opt .. S_max]
        val minSwipePx = (minLiftPx / effGainY).coerceIn(3f, safeScreenH * 0.38f)
        val reqSwipePx = (targetLiftPx / effGainY).coerceIn(minSwipePx + 2f, safeScreenH * 0.44f)
        val maxSwipePx = (maxLiftPx / effGainY).coerceIn(reqSwipePx + 3f, safeScreenH * 0.50f)
        val headWindowBandPx = (maxSwipePx - minSwipePx).coerceAtLeast(4f)
        val reqSpeedPxS = (reqSwipePx / 0.085f).coerceIn(80f, 2400f)
        val oneTapSpeedPxS = (reqSwipePx / 0.068f).coerceIn(110f, 2800f)

        // Phase 2 (SMG Continuous Spray): Steady micro-climb speed after hitting the head window
        // Scales gently with range so bullets #2–#8 counter recoil drop without escaping the head crown
        val sprayHoldSpeedPxS = ((headWindowBandPx * 1.45f) + (bodyRatio * 42f)).coerceIn(12f, 95f)

        val rangeComp = when {
            bodyRatio >= 0.36f -> 1.24f
            bodyRatio >= 0.19f -> 1.08f
            else -> 0.90f
        }
        val rawOptGMid = (((targetLift1220 * 2.15f) / safeComfort) * rangeComp)
            .coerceIn(2.20f, 11.50f)
        val recGMid = round2(rawOptGMid)
        val recBreakBoost = round2(
            when {
                bodyRatio >= 0.36f -> 2.10f // Close: punch chest aim-assist cleanly on 1-tap
                bodyRatio >= 0.19f -> 1.78f // Mid: balanced 1-tap + SMG burst
                else -> 1.45f               // Far: crisp controlled micro-flick without overshoot
            }
        )
        val recCushion = round2((recGMid * 1.80f).coerceIn(4.80f, 20.00f))
        val recSustain = round2((recGMid * 2.40f + (headLen1220 / 55f)).coerceIn(7.00f, 24.00f))
        val recHeadBudget = (maxLiftPx * refScale * 1.95f).roundToInt().toFloat().coerceIn(220f, 780f)
        val recBreakPx = (safeComfort * 0.70f).roundToInt().toFloat().coerceIn(22f, 82f)
        val recScopeBase = round2((recGMid * 0.82f).coerceIn(2.60f, 8.80f))

        val recTiltDeg = round2((frame.headTiltAngleDeg * 0.55f).coerceIn(-18f, 18f))
        val recStrafeXBoost = round2((1.15f + (absTiltDeg / 35f) * 0.65f).coerceIn(1.10f, 1.95f))
        val recBrakeRatio = round2(
            when {
                bodyRatio < 0.19f -> 0.86f
                bodyRatio < 0.36f -> 0.82f
                else -> 0.76f
            }
        )

        // Stability index [65..99] reflecting how generous the Head-Lock corridor is at current range/tilt
        val stabilityScore = (96f - absTiltDeg * 0.45f - (if (bodyRatio < 0.18f) 10f else 0f))
            .roundToInt()
            .coerceIn(65, 99)

        val tiltSign = if (frame.headTiltAngleDeg >= 0f) "+" else ""
        val expr = String.format(
            Locale.US,
            "%s · Chéo %s%.0f° → 1-Tap %.0f–%.0fpx · Sấy +%.0fpx/s",
            frame.posture.label,
            tiltSign,
            frame.headTiltAngleDeg,
            minSwipePx,
            maxSwipePx,
            sprayHoldSpeedPxS
        )

        return HeadSwipeFormulaResult(
            targetRangeLabel = rangeLabel,
            postureLabel = frame.posture.label,
            headLengthPx = frame.headLengthPx,
            torsoLengthPx = frame.torsoLengthPx,
            bodyLengthPx = frame.bodyLengthPx,
            chestToHeadPx = frame.chestToHeadPx,
            chestToHeadDxPx = frame.chestToHeadDxPx,
            headTiltAngleDeg = frame.headTiltAngleDeg,
            targetLiftPx = targetLiftPx,
            bodyHeightRatioPct = bodyRatio * 100f,
            headBodyRatioPct = frame.headToBodyRatio * 100f,
            effectiveCurrentGainY = effGainY,
            minThumbSwipePx = minSwipePx,
            requiredThumbSwipePx = reqSwipePx,
            maxThumbSwipePx = maxSwipePx,
            headWindowBandPx = headWindowBandPx,
            requiredSwipeSpeedPxS = reqSpeedPxS,
            oneTapSpeedPxS = oneTapSpeedPxS,
            sprayHoldSpeedPxS = sprayHoldSpeedPxS,
            sprayStabilityScore = stabilityScore,
            comfortDragPx = safeComfort,
            recommendedGMid = recGMid,
            recommendedBreakBoost = recBreakBoost,
            recommendedCushionGain = recCushion,
            recommendedSustainGain = recSustain,
            recommendedHeadBudgetPx = recHeadBudget,
            recommendedBreakPx = recBreakPx,
            recommendedScopeBaseGain = recScopeBase,
            recommendedTiltDeg = recTiltDeg,
            recommendedStrafeXBoost = recStrafeXBoost,
            recommendedBrakeRatio = recBrakeRatio,
            formulaExpression = expr
        )
    }

    /**
     * Applies the Dual-Phase Balanced formula (Phase 1: 1-Tap Snap + Phase 2: SMG Bullet #2+ Spray)
     * directly into TouchSwitch's EngineConfig while preserving all 59 daemon keys and Gloo settings.
     */
    fun applyFormulaToConfig(
        config: EngineConfig,
        result: HeadSwipeFormulaResult
    ): EngineConfig {
        val newGainYMax = max(config.daemon.gainYMax, round2(result.recommendedSustainGain + 8.0f))
            .coerceIn(12.0f, 38.0f)
        val newDriveCap = max(config.driveCapMax, round2(newGainYMax + 2.0f))
            .coerceIn(14.0f, 40.0f)
        val enableDiagonalStrafe = abs(result.headTiltAngleDeg) >= 7f || config.strafeMode
        return config.copy(
            gMid = result.recommendedGMid,
            breakBoost = result.recommendedBreakBoost,
            brakeGain = round2((result.recommendedCushionGain * 0.94f).coerceIn(4.0f, 18.0f)),
            sustainUpGain = result.recommendedSustainGain,
            strafeMode = enableDiagonalStrafe,
            strafeXBoost = result.recommendedStrafeXBoost,
            driveCapMax = newDriveCap,
            scopeConfig = config.scopeConfig.copy(
                baseGain = result.recommendedScopeBaseGain,
                headBudgetPx = result.recommendedHeadBudgetPx,
                afterCap = round2((result.recommendedScopeBaseGain * 1.48f).coerceIn(3.5f, 14.0f))
            ),
            daemon = config.daemon.copy(
                optDriveCap = false,
                optSoftBrake = true,
                tiltDeg = result.recommendedTiltDeg,
                brakeRatio = result.recommendedBrakeRatio,
                gainYBase = round2(result.recommendedGMid + 0.30f),
                gainYMax = newGainYMax,
                breakPx = result.recommendedBreakPx,
                cushionGain = result.recommendedCushionGain,
                sustainUpClamp = result.recommendedSustainGain,
                headPxFar = (result.recommendedHeadBudgetPx * 0.82f).roundToInt().toFloat().coerceIn(220f, 680f),
                headPxClose = (result.recommendedHeadBudgetPx * 1.38f).roundToInt().toFloat().coerceIn(360f, 1050f)
            )
        )
    }

    /**
     * Builds an anatomical reference skeleton for the in-app interactive preview canvas.
     * Supports simulating Close/Mid/Far scale, Crouching posture, and Diagonal Strafing head tilt!
     */
    fun buildPreviewSkeleton(
        bodyScaleRatio: Float,
        canvasW: Int = 1080,
        canvasH: Int = 620,
        tiltDeg: Float = 0f,
        crouching: Boolean = false
    ): ArmlessSkeletonFrame {
        val baseScale = bodyScaleRatio.coerceIn(0.14f, 0.72f)
        val effectiveScale = if (crouching) baseScale * 0.76f else baseScale
        val bodyH = canvasH * effectiveScale
        val headH = if (crouching) bodyH * 0.21f else bodyH * 0.145f
        val baseCx = canvasW * 0.62f
        val topY = (canvasH - bodyH) * (if (crouching) 0.56f else 0.48f)
        val headCenterY = topY + headH * 0.50f
        val chinY = topY + headH
        val shoulderY = chinY + headH * (if (crouching) 0.16f else 0.28f)
        val shoulderHalfW = headH * 0.92f
        val torsoSpan = bodyH * (if (crouching) 0.24f else 0.31f)
        val hipY = shoulderY + torsoSpan
        val hipHalfW = headH * 0.56f
        val kneeY = hipY + bodyH * (if (crouching) 0.15f else 0.24f)
        val ankleY = topY + bodyH

        // Apply full omni-angle diagonal head/upper-body lean when crouching, jumping, or flanking hard
        val chestYEst = shoulderY + torsoSpan * 0.28f
        val clampedTilt = tiltDeg.coerceIn(-62f, 62f)
        val headShiftX = tan(Math.toRadians(clampedTilt.toDouble())).toFloat() * (chestYEst - headCenterY)
        val headX = (baseCx + headShiftX).coerceIn(canvasW * 0.12f, canvasW * 0.88f)
        val shoulderX = (baseCx + headShiftX * 0.35f).coerceIn(canvasW * 0.12f, canvasW * 0.88f)

        val rawMap = mapOf(
            LM_NOSE to PosePoint(headX, headCenterY),
            LM_LEFT_EYE to PosePoint(headX - headH * 0.18f, headCenterY - headH * 0.12f),
            LM_RIGHT_EYE to PosePoint(headX + headH * 0.18f, headCenterY - headH * 0.12f),
            LM_LEFT_EAR to PosePoint(headX - headH * 0.38f, headCenterY),
            LM_RIGHT_EAR to PosePoint(headX + headH * 0.38f, headCenterY),
            LM_LEFT_MOUTH to PosePoint(headX - headH * 0.16f, headCenterY + headH * 0.22f),
            LM_RIGHT_MOUTH to PosePoint(headX + headH * 0.16f, headCenterY + headH * 0.22f),
            LM_LEFT_SHOULDER to PosePoint(shoulderX - shoulderHalfW, shoulderY),
            LM_RIGHT_SHOULDER to PosePoint(shoulderX + shoulderHalfW, shoulderY),
            LM_LEFT_HIP to PosePoint(baseCx - hipHalfW, hipY),
            LM_RIGHT_HIP to PosePoint(baseCx + hipHalfW, hipY),
            LM_LEFT_KNEE to PosePoint(baseCx - hipHalfW * (if (crouching) 1.35f else 0.92f), kneeY),
            LM_RIGHT_KNEE to PosePoint(baseCx + hipHalfW * (if (crouching) 1.35f else 0.92f), kneeY),
            LM_LEFT_ANKLE to PosePoint(baseCx - hipHalfW * 1.05f, ankleY),
            LM_RIGHT_ANKLE to PosePoint(baseCx + hipHalfW * 1.05f, ankleY)
        )
        return extractArmlessSkeleton(rawMap, canvasW, canvasH, fps = 30f, timestampMs = 0L)!!
    }

    private fun averagePoint(points: List<PosePoint>): PosePoint {
        val avgX = points.map { it.x }.average().toFloat()
        val avgY = points.map { it.y }.average().toFloat()
        val avgC = points.map { it.confidence }.average().toFloat()
        return PosePoint(avgX, avgY, avgC)
    }

    private fun round2(v: Float): Float = (v * 100f).roundToInt() / 100f
}

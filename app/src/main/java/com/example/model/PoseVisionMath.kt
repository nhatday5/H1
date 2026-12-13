package com.example.model

import kotlin.math.PI
import kotlin.math.abs

/**
 * Hardware performance profile tailored for zero game FPS drop on low-end devices.
 *
 * - [LOW_END_LITE]: Default for budget phones — 420p lightweight capture, 10–14 FPS active,
 *   4 FPS Motion Sleep Gate when static, zero per-frame Bitmap GC allocations.
 * - [BALANCED]: Mid-range devices — 480p capture, 15–18 FPS active.
 * - [TURBO]: Flagship devices — 540p capture, 20–24 FPS active.
 */
enum class PosePerfProfile(
    val label: String,
    val shortSidePx: Int,
    val activeIntervalMs: Long,
    val searchIntervalMs: Long,
    val sleepIntervalMs: Long
) {
    LOW_END_LITE(
        label = "Siêu nhẹ máy yếu",
        shortSidePx = 400,
        activeIntervalMs = 70L,   // ~14 FPS when locked
        searchIntervalMs = 95L,   // ~10 FPS when searching
        sleepIntervalMs = 240L    // ~4 FPS when screen is static (lobby/menu)
    ),
    BALANCED(
        label = "Cân bằng",
        shortSidePx = 480,
        activeIntervalMs = 56L,   // ~18 FPS
        searchIntervalMs = 75L,   // ~13 FPS
        sleepIntervalMs = 200L    // ~5 FPS static
    ),
    TURBO(
        label = "Nhanh (Máy mạnh)",
        shortSidePx = 540,
        activeIntervalMs = 44L,   // ~22 FPS
        searchIntervalMs = 58L,   // ~17 FPS
        sleepIntervalMs = 160L    // ~6 FPS static
    )
}

/**
 * Foveated Crosshair-Zoom preset mapping directly into ML Kit BlazePose's native 256×256 input tensor.
 * Higher zoom magnifies small distant targets (35–60m) by 2.2×–3.0× without increasing CPU load!
 */
enum class CrosshairZoomMode(
    val label: String,
    val zoomFactor: Float,
    val roiWidthFraction: Float,
    val roiHeightFraction: Float
) {
    WIDE_1_6X(
        label = "1.6× Rộng",
        zoomFactor = 1.6f,
        roiWidthFraction = 0.46f,
        roiHeightFraction = 0.68f
    ),
    STANDARD_2_2X(
        label = "2.2× Chuẩn FF",
        zoomFactor = 2.2f,
        roiWidthFraction = 0.34f,
        roiHeightFraction = 0.56f
    ),
    SNIPER_3_0X(
        label = "3.0× Siêu Xa",
        zoomFactor = 3.0f,
        roiWidthFraction = 0.25f,
        roiHeightFraction = 0.44f
    )
}

/**
 * Normalized [0..1] Region-of-Interest rectangle in full-screen coordinates.
 */
data class NormalizedRoiRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val isWideFallback: Boolean = false
) {
    val width: Float get() = (right - left).coerceAtLeast(0.05f)
    val height: Float get() = (bottom - top).coerceAtLeast(0.05f)

    /**
     * Maps a landmark point from ML Kit's ROI bitmap space ([0..roiBmpW], [0..roiBmpH])
     * directly back to full-screen pixel coordinates ([0..screenW], [0..screenH]).
     */
    fun unprojectToScreen(
        roiX: Float,
        roiY: Float,
        roiBmpW: Int,
        roiBmpH: Int,
        screenW: Int,
        screenH: Int
    ): Pair<Float, Float> {
        val u = (roiX / roiBmpW.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val v = (roiY / roiBmpH.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val sx = (left + u * width) * screenW.toFloat()
        val sy = (top + v * height) * screenH.toFloat()
        return sx to sy
    }
}

/**
 * Pure Kotlin Foveated Crosshair-Zoom ROI calculator.
 *
 * - In landscape Free Fire gameplay, centers the Fovea Zoom square around the crosshair corridor
 *   (default cx=0.55, cy=0.47 — immediately right of the masked foreground player!).
 * - When a target is actively locked, smoothly centers the Fovea Zoom window on the target's
 *   predicted chest/head midpoint so running/crouching enemies stay inside the 256×256 magnified window.
 * - Periodically yields a Wide Horizon fallback ROI when searching so off-center enemies are re-acquired.
 */
object FoveaRoiCalculator {

    const val MLKIT_NATIVE_INPUT_PX = 256

    fun computeRoi(
        zoomMode: CrosshairZoomMode,
        isLandscape: Boolean,
        selfExclusion: SelfExclusionRect?,
        lockedTargetNormX: Float? = null,
        lockedTargetNormY: Float? = null,
        useWideFallback: Boolean = false
    ): NormalizedRoiRect {
        if (!isLandscape) {
            // Portrait fallback: center crop ignoring status/nav bars
            return NormalizedRoiRect(
                left = 0.06f,
                top = 0.12f,
                right = 0.94f,
                bottom = 0.88f,
                isWideFallback = true
            )
        }

        if (useWideFallback) {
            // Full-screen omni-angle sweep: catches left flank, right flank, high ground, low ground!
            return NormalizedRoiRect(
                left = 0.02f,
                top = 0.06f,
                right = 0.98f,
                bottom = 0.94f,
                isWideFallback = true
            )
        }

        val halfW = zoomMode.roiWidthFraction * 0.5f
        val halfH = zoomMode.roiHeightFraction * 0.5f

        // Default crosshair combat center sits slightly right of center to clear main player
        val defaultCx = if (selfExclusion != null) {
            (selfExclusion.normalized().right + halfW * 0.42f).coerceIn(0.50f, 0.64f)
        } else 0.50f
        val defaultCy = 0.48f

        // When locked onto ANY enemy (left flank, right flank, high ground, low ground), follow seamlessly!
        val targetCx = (lockedTargetNormX ?: defaultCx).coerceIn(halfW + 0.01f, 0.99f - halfW)
        val targetCy = (lockedTargetNormY ?: defaultCy).coerceIn(halfH + 0.04f, 0.96f - halfH)

        val l = (targetCx - halfW).coerceIn(0.01f, 0.99f - zoomMode.roiWidthFraction)
        val t = (targetCy - halfH).coerceIn(0.04f, 0.96f - zoomMode.roiHeightFraction)
        val r = (l + zoomMode.roiWidthFraction).coerceAtMost(0.99f)
        val b = (t + zoomMode.roiHeightFraction).coerceAtMost(0.96f)

        return NormalizedRoiRect(
            left = l,
            top = t,
            right = r,
            bottom = b,
            isWideFallback = false
        )
    }
}

/**
 * Casiez et al. One-Euro (1€) Adaptive Low-Pass Filter for 1D signals.
 *
 * Solves the classic Latency-vs-Jitter trade-off on 12–18 FPS mobile pose landmarks:
 *   f_c = minCutoff + beta * |dx/dt|
 * - Stationary/slow enemy at far range -> low cutoff (minCutoff) -> rock-steady, jitter-free head box!
 * - Fast strafing/crouching enemy -> high cutoff via beta -> near-zero lag!
 */
class OneEuroFilter1D(
    private val minCutoffHz: Float = 1.25f,
    private val beta: Float = 0.009f,
    private val dCutoffHz: Float = 1.0f
) {
    private var initialized = false
    private var lastX = 0f
    private var lastDx = 0f

    fun reset() {
        initialized = false
        lastX = 0f
        lastDx = 0f
    }

    fun filter(value: Float, dtSec: Float): Float {
        if (!initialized || dtSec <= 0.001f || dtSec > 0.50f) {
            initialized = true
            lastX = value
            lastDx = 0f
            return value
        }

        val rawDx = (value - lastX) / dtSec
        val alphaD = smoothingFactor(dtSec, dCutoffHz)
        val smoothDx = alphaD * rawDx + (1f - alphaD) * lastDx

        val cutoff = (minCutoffHz + beta * abs(smoothDx)).coerceIn(0.25f, 35f)
        val alpha = smoothingFactor(dtSec, cutoff)
        val smoothX = alpha * value + (1f - alpha) * lastX

        lastX = smoothX
        lastDx = smoothDx
        return smoothX
    }

    private fun smoothingFactor(dtSec: Float, cutoffHz: Float): Float {
        val r = (2.0 * PI * cutoffHz.toDouble() * dtSec.toDouble()).toFloat()
        return (r / (r + 1f)).coerceIn(0.05f, 1.0f)
    }
}

/**
 * 2D One-Euro Pose Smoother managing adaptive low-pass filtering for key head/torso anchor points
 * and dimensions (headCenter, chestAnchor, headTop, chin, headLen, bodyLen) without per-frame allocations.
 */
class OneEuroSkeletonFilter(
    minCutoffHz: Float = 1.25f,
    beta: Float = 0.009f
) {
    private val headX = OneEuroFilter1D(minCutoffHz, beta)
    private val headY = OneEuroFilter1D(minCutoffHz, beta)
    private val chestX = OneEuroFilter1D(minCutoffHz, beta)
    private val chestY = OneEuroFilter1D(minCutoffHz, beta)
    private val headTopY = OneEuroFilter1D(minCutoffHz, beta)
    private val chinY = OneEuroFilter1D(minCutoffHz, beta)
    private val headLenF = OneEuroFilter1D(minCutoffHz * 0.85f, beta * 0.5f)
    private val bodyLenF = OneEuroFilter1D(minCutoffHz * 0.85f, beta * 0.5f)

    fun reset() {
        headX.reset()
        headY.reset()
        chestX.reset()
        chestY.reset()
        headTopY.reset()
        chinY.reset()
        headLenF.reset()
        bodyLenF.reset()
    }

    fun filterHeadAndTorso(
        headCenter: PosePoint,
        chestAnchor: PosePoint,
        headTop: PosePoint,
        chin: PosePoint,
        headLen: Float,
        bodyLen: Float,
        dtSec: Float
    ): FilteredCore {
        val hx = headX.filter(headCenter.x, dtSec)
        val hy = headY.filter(headCenter.y, dtSec)
        val cx = chestX.filter(chestAnchor.x, dtSec)
        val cy = chestY.filter(chestAnchor.y, dtSec)
        val topY = headTopY.filter(headTop.y, dtSec)
        val cY = chinY.filter(chin.y, dtSec)
        val hLen = headLenF.filter(headLen, dtSec).coerceAtLeast(14f)
        val bLen = bodyLenF.filter(bodyLen, dtSec).coerceAtLeast(hLen * 2.1f)
        return FilteredCore(
            headCenter = PosePoint(hx, hy, headCenter.confidence),
            chestAnchor = PosePoint(cx, cy, chestAnchor.confidence),
            headTop = PosePoint(hx, topY, headTop.confidence),
            chin = PosePoint(hx, cY, chin.confidence),
            headLengthPx = hLen,
            bodyLengthPx = bLen
        )
    }

    data class FilteredCore(
        val headCenter: PosePoint,
        val chestAnchor: PosePoint,
        val headTop: PosePoint,
        val chin: PosePoint,
        val headLengthPx: Float,
        val bodyLengthPx: Float
    )
}

package com.example.engine

import com.example.model.BaseCurveAlgo
import com.example.model.ConflictSeverity
import com.example.model.ConflictWarning
import com.example.model.CustomModuleId
import com.example.model.DualGateEvaluation
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.F1BreakAlgo
import com.example.model.FormulaDuelId
import com.example.model.GainSample
import com.example.model.ScopeOpticalAlgo
import com.example.model.SignalFilterAlgo
import com.example.model.SustainControlAlgo
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Live side-by-side comparison telemetry for any of the 5 A/B Formula Duels.
 */
data class DuelCurveComparison(
    val duelId: FormulaDuelId,
    val pointsA: List<Pair<Float, Float>>,
    val pointsB: List<Pair<Float, Float>>,
    val labelA: String,
    val labelB: String,
    val xAxisLabel: String,
    val yUnit: String,
    val peakA: Float,
    val peakB: Float,
    val deltaBadge: String
)

/**
 * Stateful Lund-Grenoble (LuGre) dynamic micro-bristle friction state for frame-by-frame drag simulation.
 * Equation: dz/dt = v - (|v| / g(v)) * z,  F_ff = sigma0 * z + sigma1 * dz/dt + sigma2 * v
 */
data class LuGreBristleState(
    var z: Float = 0f
) {
    fun step(velocityPxS: Float, dtSec: Float = 1f / 120f): Float {
        val v = velocityPxS.coerceIn(0f, 3500f)
        val dt = dtSec.coerceIn(0.002f, 0.030f)
        // Stribeck velocity envelope g(v) in bristle deflection units
        val fc = 1.0f
        val fs = 1.85f
        val vs = 260f
        val gv = fc + (fs - fc) * exp((-(v / vs) * (v / vs)).toDouble()).toFloat()
        val sigma0 = 2.40f
        val sigma1 = 0.018f
        val dz = v / 420f - (abs(v) / 420f) * z / gv.coerceAtLeast(0.4f)
        z = (z + dz * dt * 18f).coerceIn(0f, 2.2f)
        return (sigma0 * z + sigma1 * dz).coerceIn(0f, 4.5f)
    }
}

/**
 * Stateful constant-acceleration Alpha-Beta-Gamma (α-β-γ) predictive Kalman tracker.
 * Predicts thumb displacement 6–12ms ahead to compensate display + touch pipeline latency!
 */
class AlphaBetaGammaTracker(
    private val alpha: Float = 0.62f,
    private val beta: Float = 0.24f,
    private val gamma: Float = 0.045f
) {
    private var initialized = false
    private var xEst = 0f
    private var vEst = 0f
    private var aEst = 0f

    fun updateAndPredict(measuredPos: Float, dtSec: Float, leadHorizonSec: Float = 0.009f): Float {
        val dt = dtSec.coerceIn(0.003f, 0.035f)
        if (!initialized) {
            initialized = true
            xEst = measuredPos
            vEst = 0f
            aEst = 0f
            return measuredPos
        }
        val xPred = xEst + vEst * dt + 0.5f * aEst * dt * dt
        val vPred = vEst + aEst * dt
        val residual = measuredPos - xPred

        xEst = xPred + alpha * residual
        vEst = vPred + (beta / dt) * residual
        aEst = aEst + (2f * gamma / (dt * dt)) * residual

        val h = leadHorizonSec.coerceIn(0f, 0.014f)
        return xEst + vEst * h + 0.35f * aEst * h * h
    }
}

object TouchCurveEngine {

    // Redmi Turbo 3 (peridot) landscape reference resolution
    const val REF_LANDSCAPE_W = 2712
    const val REF_LANDSCAPE_H = 1220

    // Clean non-firing hip-fire calibration references (measured while NOT firing)
    const val HIP_REF_DEG_PER_UNIT = 0.4345f
    const val HIP_REF_DEADZONE_PX = 12.0f
    const val HIP_REF_FOV_DEG = 60.0f
    const val HIP_DECAY_WINDOW_MS = 1500.0f
    const val HIP_FRAME_MS = 33L
    const val HIP_AUX_RESET_MS = 175L
    const val HEAD_CENTER_OFFSET_M = 0.275f
    const val PITCH_MIN_DEG = -90.0f
    const val PITCH_MAX_DEG = 75.0f
    const val ROTATION_LAG_TICK_MS = 33.0f

    data class AdaptiveDistanceProfile(
        val liftMult: Float,
        val kickMult: Float,
        val zoneLabel: String,
        val targetAngleDeg: Float
    )

    private fun Float.finiteOr(fallback: Float): Float = if (isFinite()) this else fallback

    /**
     * Pure trigonometry: vertical pitch angle (degrees) needed to climb 0.275m from chest/center to head
     * at a given distance in meters (~3.15° at 5m, ~1.58° at 10m, ~0.63° at 25m).
     */
    fun headLiftAngleDeg(distanceMeters: Float): Float {
        val safeDist = distanceMeters.finiteOr(10f).coerceIn(1.5f, 120f)
        return Math.toDegrees(atan((HEAD_CENTER_OFFSET_M / safeDist).toDouble())).toFloat()
    }

    /**
     * Clamps simulated vertical pitch angle strictly within realistic vertical bounds [-90°, +75°].
     */
    fun clampPitchDeg(pitchDeg: Float): Float =
        pitchDeg.finiteOr(0f).coerceIn(PITCH_MIN_DEG, PITCH_MAX_DEG)

    data class CloseOvershootGuardResult(
        val ceilingMult: Float,
        val kickClampMult: Float,
        val followUpAssistMult: Float,
        val maxEffectiveRatePxS: Float,
        val statusLabel: String
    )

    /**
     * Automatic C¹ continuous velocity/acceleration distance adaptation (ZERO manual buttons, ZERO background polling):
     * - Slow Far drag (< 280 px/s, ~25m / 0.63°): calm forgiving plateau (~0.62x) with crisp early lock & soft over-pull compression
     *   so slight excess slow drag still lands cleanly on the head without requiring tiny micro-nudges.
     * - Medium drag (300..620 px/s, ~10m / 1.58°): preserves proven strong headshot lift (~1.12x).
     * - Fast Close flick (> 620 px/s, ~5m / 3.15°): preserves peak chest-break lift (~1.26x) with a longer climb duration
     *   so close targets get the full vertical climb before settling into head-hold.
     */
    fun computeAdaptiveDistanceProfile(
        velocityPxS: Float,
        accelJumpPx: Float,
        travelPx: Float,
        elapsedMs: Long,
        enabled: Boolean
    ): AdaptiveDistanceProfile {
        if (!enabled) {
            return AdaptiveDistanceProfile(1.0f, 1.0f, "", 0f)
        }
        val safeVel = velocityPxS.finiteOr(0f).coerceAtLeast(0f)
        val safeAccel = accelJumpPx.finiteOr(0f).coerceAtLeast(0f)
        val safeTravel = travelPx.finiteOr(0f).coerceAtLeast(0f)
        val safeElapsed = elapsedMs.coerceAtLeast(0L).toFloat()
        val effectiveSpeed = safeVel + safeAccel * 38f

        // Wider forgiving Far plateau (< 265 px/s stays calm; 265..470 transitions smoothly to Mid 10m; 520..860 to Close 5m)
        val midBlend = smoothstep(265f, 470f, effectiveSpeed)
        val closeBlend = smoothstep(520f, 860f, effectiveSpeed)
        val farWeight = (1f - midBlend).coerceIn(0f, 1f)

        // Keeps Mid 10m (1.12x) & Close 5m (1.26x) unchanged while calming Far 25m (0.62x) to eliminate long-range sky overshoot
        val baseFarLift = 0.62f
        val baseFarKick = 0.38f
        val farPlateauDamp = 1f / (1f + smoothstep(12f, 44f, safeTravel) * 0.34f * farWeight)
        // Slow Far drags engage crisply on opening frames (fast lock) before immediately settling into calm anti-overshoot plateau
        val farFastLockLead = 1f + 0.09f * farWeight * (1f - smoothstep(12f, 30f, safeElapsed))

        val rawLift = (baseFarLift + (1.12f - baseFarLift) * midBlend + (1.26f - 1.12f) * closeBlend) *
            farPlateauDamp * farFastLockLead
        val rawKick = (baseFarKick + (1.12f - baseFarKick) * midBlend + (1.28f - 1.12f) * closeBlend) *
            farPlateauDamp

        // Distance-aware climb timing: Far slow drags settle faster (20..42px / 22..46ms), Close fast flicks hold climb longer (56..90px / 62..96ms)
        val taperTravelStart = 20f + 22f * midBlend + 14f * closeBlend
        val taperTravelEnd = 42f + 28f * midBlend + 20f * closeBlend
        val taperMsStart = 22f + 24f * midBlend + 16f * closeBlend
        val taperMsEnd = 46f + 30f * midBlend + 20f * closeBlend

        val sustainTaper = smoothstep(taperTravelStart, taperTravelEnd, safeTravel) *
            smoothstep(taperMsStart, taperMsEnd, safeElapsed)
        val climbRelevance = (1f - sustainTaper).coerceIn(0f, 1f)

        val effLift = 1.0f + (rawLift - 1.0f) * climbRelevance
        val effKick = 1.0f + (rawKick - 1.0f) * climbRelevance

        val (label, angleDeg) = when {
            closeBlend >= 0.45f -> "Gần ~5m (3.15°)" to headLiftAngleDeg(5f)
            midBlend >= 0.45f -> "Trung ~10m (1.58°)" to headLiftAngleDeg(10f)
            else -> "Xa ~25m (0.63° · Êm)" to headLiftAngleDeg(25f)
        }
        return AdaptiveDistanceProfile(
            liftMult = effLift.coerceIn(0.46f, 1.30f),
            kickMult = effKick.coerceIn(0.28f, 1.32f),
            zoneLabel = label,
            targetAngleDeg = angleDeg
        )
    }

    /**
     * Close-Range Bullet #1 Anti-Overshoot Ceiling + Post-Overpull Follow-Up Assist (Hip-Fire ONLY, 100% isolated from Scope 2X/4X):
     * 1. Soft Head-Height Ceiling: keeps normal Mid/Close drags completely untouched (1.00x), but when a close flick is
     *    violently fast (> 820 px/s) and/or excessively tall (> 26..62px), smoothly compresses excess vertical lift with a
     *    logarithmic head ceiling so bullet #1 stops right on the head band instead of flying past the top of the skull.
     * 2. Post-Overpull Follow-Up Assist: if a tall pull loses thumb momentum into follow-up bullets (elapsed 38..360ms,
     *    travel >= 34px, speed stalling or decelerating), smoothly adds +10%..+28% recovery lift so bullets #2+ stay locked on head.
     */
    fun computeCloseOvershootGuard(
        velocityPxS: Float,
        travelPx: Float,
        elapsedMs: Long,
        baseCurveGain: Float,
        isDecelerating: Boolean,
        enabled: Boolean
    ): CloseOvershootGuardResult {
        if (!enabled) {
            return CloseOvershootGuardResult(1.0f, 1.0f, 1.0f, 0f, "")
        }
        val safeVel = velocityPxS.finiteOr(0f).coerceAtLeast(0f)
        val safeTravel = travelPx.finiteOr(0f).coerceAtLeast(0f)
        val safeElapsed = elapsedMs.coerceAtLeast(0L).toFloat()
        val safeBase = baseCurveGain.finiteOr(1f).coerceIn(0.5f, 120f)

        // Stage 1: Extreme close over-flick detection — engages once swipe climbs past chest-break (> 22px)
        // with excessive speed and/or height ("vừa nhanh vừa cao"), preserving full monotonic F1 launch on short swipes!
        val heightGate = smoothstep(22f, 42f, safeTravel)
        val speedExcess = ((safeVel - 780f) / 580f).coerceAtLeast(0f)
        val tallClosePull = smoothstep(26f, 60f, safeTravel) * smoothstep(460f, 800f, safeVel)
        val earlyWindow = 1f - smoothstep(75f, 130f, safeElapsed)
        val overpullScore = heightGate * (speedExcess * 0.85f + tallClosePull * 1.05f) * (0.45f + 0.55f * earlyWindow)

        val ceilingMult = (1f / (1f + overpullScore * 0.95f)).coerceIn(0.42f, 1.00f)
        val kickClampMult = (1f / (1f + overpullScore * 1.35f)).coerceIn(0.28f, 1.00f)

        // Logarithmic output-rate ceiling during fast+tall close over-flicks so violent pulls saturate right on head height
        val maxEffectiveRatePxS = if (overpullScore >= 0.14f && safeVel > 820f) {
            safeBase * 1240f * (1f + 0.14f * ln(1.0 + overpullScore.toDouble()).toFloat())
        } else {
            0f
        }

        // Stage 2: Post-overpull follow-up recovery boost when tall drag stalls into bullets #2–#6
        val heightFactor = smoothstep(34f, 76f, safeTravel)
        val stallFactor = (1f - smoothstep(200f, 540f, safeVel)) * (if (isDecelerating) 1.0f else 0.78f)
        val followWindow = smoothstep(36f, 64f, safeElapsed) * (1f - smoothstep(260f, 420f, safeElapsed))
        val followUpAssistMult = (1f + 0.28f * heightFactor * stallFactor * followWindow).coerceIn(1.00f, 1.28f)

        val status = when {
            overpullScore >= 0.20f -> "Trần Chống Vụt F1 · Dừng Đúng Tầm Đầu"
            followUpAssistMult >= 1.04f -> "Trợ Lực Bù Hụt Viên Sau (+${((followUpAssistMult - 1f) * 100f).toInt()}%)"
            else -> ""
        }
        return CloseOvershootGuardResult(
            ceilingMult = ceilingMult,
            kickClampMult = kickClampMult,
            followUpAssistMult = followUpAssistMult,
            maxEffectiveRatePxS = maxEffectiveRatePxS,
            statusLabel = status
        )
    }

    /**
     * Pure input-layer 1-tick (~33ms) phase-lead compensation for rapid rotations/flicks (Hip-Fire ONLY).
     */
    fun computePhaseLead33msBoost(
        velocityPxS: Float,
        accelJumpPx: Float,
        enabled: Boolean
    ): Float {
        if (!enabled) return 1.0f
        val safeVel = velocityPxS.finiteOr(0f).coerceAtLeast(0f)
        val safeAccel = accelJumpPx.finiteOr(0f).coerceAtLeast(0f)
        val speedW = smoothstep(260f, 980f, safeVel)
        val accelW = smoothstep(0.6f, 3.8f, safeAccel)
        return (1.0f + 0.08f * speedW + 0.07f * accelW).coerceIn(1.0f, 1.16f)
    }

    /**
     * Reference continuous-fire pull decay curve: t = 1 - min(elapsedMs / 1500, 1).
     * Used purely for ergonomic burst coaching, timeline visualization, and C¹ gain-transition smoothing.
     */
    fun referenceHipfireDecayT(elapsedMs: Long): Float =
        (1f - (elapsedMs.coerceAtLeast(0L) / HIP_DECAY_WINDOW_MS).coerceIn(0f, 1f)).coerceIn(0f, 1f)

    /**
     * Clean angular rotation estimate when calibrating WITHOUT firing (subtracts ~12px deadzone).
     */
    fun estimateNonFiringTurnDeg(travelPx: Float, effectiveGain: Float): Float {
        val safeTravel = travelPx.finiteOr(0f)
        val safeGain = effectiveGain.finiteOr(1f)
        val activePx = (safeTravel - HIP_REF_DEADZONE_PX).coerceAtLeast(0f)
        // Normalize virtual swipe units relative to 10px input unit scale
        return (activePx / 10f) * safeGain.coerceIn(0.5f, 20f) * HIP_REF_DEG_PER_UNIT
    }

    /**
     * Evaluates burst/tap rhythm relative to the 1.5s continuous-fire decay window and ~175ms reset pause.
     */
    fun evaluateBurstCadence(durationMs: Long, targetBurstMs: Int): String = when {
        durationMs <= 0L -> "Sẵn sàng đo nhịp"
        durationMs <= HIP_FRAME_MS -> "Khung mở đầu (${durationMs}ms ≤ 33ms) · Giữ mượt để tránh nổ tâm"
        durationMs <= targetBurstMs.toLong() -> "Burst đẹp (${durationMs}ms ≤ ${targetBurstMs}ms) · Nghỉ ~${HIP_AUX_RESET_MS}ms để reset gọn"
        durationMs < 1500L -> "Đang giữ cò (${durationMs}ms · t≈${(referenceHipfireDecayT(durationMs) * 100f).toInt()}%) · Nhả ~${HIP_AUX_RESET_MS}ms để giữ nhịp"
        else -> "Quá 1.5s (${durationMs}ms · t=0%) · 100% đường cong tay"
    }

    fun isPointInZone(
        normX: Float,
        normY: Float,
        centerX: Float,
        centerY: Float,
        radius: Float,
        aspectRatio: Float
    ): Boolean {
        val dx = (normX - centerX) * aspectRatio
        val dy = normY - centerY
        return hypot(dx, dy) <= radius
    }

    /**
     * Converts circular FireZoneConfig (centerX, centerY, radius) to the exact landscape bounding box
     * (fire_x_min, fire_x_max, fire_y_min, fire_y_max) read by /data/adb/auto_touch_accel.
     */
    fun computeFireBounds(config: EngineConfig): FloatArray {
        val fz = config.fireZone
        if (!fz.enabled) {
            return floatArrayOf(0.50f, 1.00f, 0.45f, 1.00f)
        }
        val aspect = REF_LANDSCAPE_W.toFloat() / REF_LANDSCAPE_H.toFloat()
        val halfW = (fz.radius / aspect).coerceIn(0.05f, 0.25f)
        val xMin = (fz.centerX - halfW).coerceIn(0.00f, 0.92f)
        val xMax = (fz.centerX + halfW).coerceIn(xMin + 0.08f, 1.00f)
        val yMin = (fz.centerY - fz.radius).coerceIn(0.00f, 0.92f)
        val yMax = (fz.centerY + fz.radius).coerceIn(yMin + 0.08f, 1.00f)
        return floatArrayOf(xMin, xMax, yMin, yMax)
    }

    fun evaluateConflicts(config: EngineConfig): List<ConflictWarning> {
        val warnings = mutableListOf<ConflictWarning>()
        val isCustom = config.mode == EngineMode.CUSTOM
        val d = config.daemon

        if (!config.enabled) {
            warnings += ConflictWarning(
                id = "daemon_disabled",
                severity = ConflictSeverity.WARNING,
                title = "Daemon auto_touch_accel đang TẮT (enabled=0)",
                detail = "Bật công tắc chính để lệnh 98-auto-dpi.sh chạy kèm 'accel on' kích hoạt bộ máy."
            )
        }

        if (d.cushionGain < 0.72f) {
            warnings += ConflictWarning(
                id = "daemon_cushion_mud",
                severity = ConflictSeverity.WARNING,
                title = "cushion_gain quá thấp (${fmt(d.cushionGain)}x) gây nặng ngực",
                detail = "Daemon auto_touch_accel hãm tâm rất sớm tại quãng đệm. Nâng cushion_gain >= 0.90x để thoát ngực mượt."
            )
        }

        if (d.sustainUpClamp < 1.00f) {
            warnings += ConflictWarning(
                id = "daemon_sustain_clamp_low",
                severity = ConflictSeverity.WARNING,
                title = "sustain_up_clamp (${fmt(d.sustainUpClamp)}x) đang khóa nặng viên 2–4",
                detail = "Giá trị dưới 1.00x ép trần lực sấy xuống thấp hơn tốc tay thật. Nâng >= 1.35x cho ống ngắm."
            )
        }

        if (d.sustainDownDamp > 0.85f) {
            warnings += ConflictWarning(
                id = "daemon_chest_drop_damp",
                severity = ConflictSeverity.WARNING,
                title = "sustain_down_damp (${fmt(d.sustainDownDamp)}x) quá cao dễ tụt tâm xuống ngực",
                detail = "Giá trị < 0.38 khóa trôi ngược xuống ngực lúc sấy liên hoàn (kéo mạnh >${d.sustainEscapePx.toInt()}px vẫn thoát đặt keo ngay)."
            )
        }

        if (config.strafeMode && d.conePower > 0.90f) {
            warnings += ConflictWarning(
                id = "daemon_cone_power_high",
                severity = ConflictSeverity.WARNING,
                title = "cone_power (${fmt(d.conePower)}) làm tụt lực kéo chéo địch chạy",
                detail = "Hạ cone_power về 0.12–0.35 để kéo chéo theo địch đang chạy không bị tụt lực lên đầu."
            )
        }

        if (isCustom && CustomModuleId.HEAD_BRAKE_PRO in config.activeModules && config.brakeGain < 0.65f) {
            warnings += ConflictWarning(
                id = "head_brake_pro_low_brake",
                severity = ConflictSeverity.WARNING,
                title = "Head-Lock Brake Pro kết hợp Brake Gain quá thấp",
                detail = "brake_gain (${fmt(config.brakeGain)}x) < 0.65x cộng thêm Head-Lock Brake Pro dễ làm tâm khựng nặng ở ngực."
            )
        }

        if (isCustom && CustomModuleId.CAP_CORRIDOR in config.activeModules &&
            config.driveCapMax < 2.20f && config.breakBoost > 0.65f
        ) {
            warnings += ConflictWarning(
                id = "cap_vs_break",
                severity = ConflictSeverity.WARNING,
                title = "Drive Cap đang cắt bớt lực Bật tâm đầu",
                detail = "drive_cap_max (${fmt(config.driveCapMax)}x) thấp hơn đỉnh bật tâm đầu. Hãy nâng trần >= 2.40x hoặc giảm break_boost."
            )
        }

        if (config.fireZone.enabled && config.fireZone.radius < 0.065f) {
            warnings += ConflictWarning(
                id = "small_fire_zone",
                severity = ConflictSeverity.WARNING,
                title = "Bán kính Vùng Nút Bắn khá hẹp",
                detail = "Bán kính ${fmt(config.fireZone.radius * 100f, 1)}% dễ làm trượt điều kiện 1 khi thao tác nhanh. Gợi ý 9%–14%."
            )
        }

        if (config.closeRange.enabled &&
            (d.optDriveCap || (isCustom && CustomModuleId.CAP_CORRIDOR in config.activeModules)) &&
            config.driveCapMax < 14.0f
        ) {
            warnings += ConflictWarning(
                id = "close_range_cap_clip",
                severity = ConflictSeverity.WARNING,
                title = "Trần lực drive_cap_max (${fmt(config.driveCapMax)}x) đang bóp Kéo Tầm Gần",
                detail = "Khi bật Kéo Tầm Gần Vào Đầu, hãy nâng drive_cap_max >= 24.0x hoặc tắt CAP_CORRIDOR để không cắt xung phá ngực."
            )
        }

        val hs = config.hipfireStabilizer
        if ((config.breakBoost > 3.50f || (config.closeRange.enabled && config.closeRange.boostMult > 3.20f)) &&
            (!hs.enabled || !hs.smoothFirstShotRamp)
        ) {
            warnings += ConflictWarning(
                id = "high_f1_spike_conflict",
                severity = ConflictSeverity.WARNING,
                title = "Gain mở màn rất cao dễ 'nổ tâm' ngay sau frame đầu",
                detail = "Ở frame 0 của loạt bắn, góc ngắm bị khóa về mục tiêu rồi mới giảm dần lực kéo; boost đầu cú vuốt quá gắt dễ bùng đột ngột ở frame 2–5. Bật 'Ổn định Thực Tế · Chống nổ viên đầu' để làm mượt."
            )
        }

        val peakReversal = config.downBoostMax * config.gestureGate.glooReversalMult
        if (config.gestureGate.glooReversalEnabled && peakReversal > 110.0f &&
            (!hs.enabled || !hs.limitReversalWhileFiring)
        ) {
            warnings += ConflictWarning(
                id = "turbo_reversal_whiplash",
                severity = ConflictSeverity.WARNING,
                title = "Turbo đảo chiều (${fmt(peakReversal, 0)}x) quá gắt khi giữ cò",
                detail = "Nhân đảo chiều quá cao trong lúc đang bắn liên tục (0–1.5s) dễ tạo cảm giác 'lúc dính lúc văng'. Bật 'Giảm văng khi giữ cò' hoặc hạ down_boost_max / gloo_reversal_mult."
            )
        }

        if (config.scopeConfig.enabled && hs.enabled) {
            warnings += ConflictWarning(
                id = "scope_unverified_notice",
                severity = ConflictSeverity.INFO,
                title = "Ống ngắm 2X/4X tách biệt hoàn toàn khỏi nhịp 1.5s Hip-Fire",
                detail = "Bộ Ổn Định 1.5s chỉ áp dụng cho bắn thường (Hip-Fire) và KHÔNG suy rộng sang đường quang học 2X/4X — đảm bảo bạn tự tinh chỉnh riêng 2X/4X an toàn."
            )
        }

        return warnings
    }

    fun evaluateDualGate(
        startNormX: Float,
        startNormY: Float,
        dxPx: Float,
        dyPx: Float,
        velocityPxS: Float,
        aspectRatio: Float,
        config: EngineConfig,
        peakUpPx: Float = 0f,
        dropFromPeakPx: Float = 0f,
        instDownVelPxS: Float = 0f,
        valleyDownPx: Float = 0f,
        hookDxPx: Float = dxPx,
        hookUpPx: Float = -dyPx,
        scopeActive: Boolean = false
    ): DualGateEvaluation {
        val fz = config.fireZone
        val gg = config.gestureGate

        val inFireZone = if (!fz.enabled) {
            true
        } else {
            isPointInZone(startNormX, startNormY, fz.centerX, fz.centerY, fz.radius, aspectRatio)
        }

        val isContinuousReversal = config.enabled &&
            gg.glooReversalEnabled &&
            peakUpPx >= 22f &&
            dropFromPeakPx >= gg.glooReversalPx &&
            instDownVelPxS >= gg.glooReversalVelPxS

        val isJDragHook = !isContinuousReversal &&
            inFireZone &&
            valleyDownPx >= 6f &&
            hookUpPx >= 10f

        val effDx = if (isJDragHook) hookDxPx else dxPx
        val effUp = if (isJDragHook) hookUpPx else -dyPx
        val effTravel = hypot(effDx, effUp)

        val downPx = dyPx
        val isDirectDownward = !isJDragHook && downPx > 18f && abs(downPx) > abs(dxPx) * 0.85f
        val isDirectGlooDown = gg.glooDownBypass && isDirectDownward && velocityPxS >= 135f

        val isGlooDown = isContinuousReversal || isDirectGlooDown

        val angleFromUpDeg = if (effTravel > 1f) {
            Math.toDegrees(atan2(abs(effDx).toDouble(), effUp.toDouble())).toFloat()
        } else {
            90f
        }

        val effectiveCone = if (config.strafeMode || isJDragHook) {
            max(gg.maxConeAngleDeg, 60f)
        } else {
            gg.maxConeAngleDeg
        }

        val isZeroGateScope = config.enabled &&
            config.scopeConfig.enabled &&
            scopeActive &&
            config.scopeConfig.zeroGateTrigger

        val gesturePassed = when {
            isGlooDown -> false
            !gg.enabled -> true
            isZeroGateScope -> (effUp >= 1.2f && angleFromUpDeg <= max(effectiveCone, 68f)) ||
                (abs(effDx) >= 4f && effUp >= 0.8f && angleFromUpDeg <= 72f)
            else -> effTravel >= gg.minTravelPx &&
                velocityPxS >= gg.minVelocityPxS &&
                effUp > 0f &&
                angleFromUpDeg <= effectiveCone
        }

        val dualActive = config.enabled && inFireZone && gesturePassed
        val isScopeShot = dualActive && config.scopeConfig.enabled && scopeActive
        val scopeAlgoTag = config.formulaSelection.scopeAlgo.shortTag

        val statusLabel = when {
            !config.enabled -> "Engine đang tạm dừng"
            isContinuousReversal -> "TURBO KEO LIÊN HOÀN · Tụt ${dropFromPeakPx.toInt()}px (${instDownVelPxS.toInt()} px/s)"
            isDirectGlooDown -> "KÉO KEO XUỐNG SIÊU TỐC · Bỏ qua nhẹ tâm"
            !inFireZone -> "Trượt ĐK1: Chạm ngoài Vùng Nút Bắn (Xoay cam thường)"
            isZeroGateScope && !gesturePassed -> "ỐNG NGẮM 0-LAG ($scopeAlgoTag): Nhích lên ≥1.2px là vút đầu toàn dải!"
            !gesturePassed && effTravel < gg.minTravelPx -> "Trượt ĐK2: Quãng vuốt ngắn hơn ${gg.minTravelPx.toInt()}px"
            !gesturePassed && velocityPxS < gg.minVelocityPxS -> "Trượt ĐK2: Tốc độ chưa đạt ${gg.minVelocityPxS.toInt()} px/s"
            !gesturePassed -> "Trượt ĐK2: Góc kéo (${angleFromUpDeg.toInt()}°) ngoài hình nón ${effectiveCone.toInt()}°"
            isScopeShot && angleFromUpDeg > 12f -> "2X SIÊU NHẸ ($scopeAlgoTag · ${angleFromUpDeg.toInt()}°) · Bù nâng Y + Lia X cực nhẹ!"
            isScopeShot && isZeroGateScope -> "2X SIÊU NHẸ ($scopeAlgoTag · ${config.scopeConfig.rangePreset.label}) · Vút đầu toàn dải!"
            isScopeShot && isJDragHook -> "2X SIÊU NHẸ + J-DRAG · Phá ngực F1 → Sấy đầu"
            isScopeShot -> "2X SIÊU NHẸ ($scopeAlgoTag) · Toàn dải F1 → Viên 2+"
            isJDragHook -> "J-DRAG THỰC CHIẾN · Dời gốc đáy chữ J (${valleyDownPx.toInt()}px) → Móc đầu"
            else -> "KÍCH HOẠT NHẸ TÂM v8 (${config.formulaSelection.baseCurveAlgo.shortTag} + ${config.formulaSelection.f1BreakAlgo.shortTag})"
        }

        return DualGateEvaluation(
            condition1FireZone = inFireZone,
            condition2GestureGate = gesturePassed,
            dualGateActive = dualActive,
            isGlooDownBypass = isGlooDown,
            isContinuousGlooReversal = isContinuousReversal,
            isJDragHook = isJDragHook,
            isScopeShotActive = isScopeShot,
            statusLabel = statusLabel,
            effectiveConeDeg = effectiveCone
        )
    }

    fun computeOneEuroAlpha(
        velocityPxS: Float,
        minCutoffHz: Float,
        beta: Float,
        dtSec: Float = 1f / 120f
    ): Float {
        val vNorm = abs(velocityPxS) / 1000f
        val fc = (minCutoffHz + beta * vNorm * 20f).coerceAtLeast(0.5f)
        val tau = (1.0 / (2.0 * PI * fc)).toFloat()
        return (1f / (1f + tau / dtSec.coerceAtLeast(0.002f))).coerceIn(0.05f, 1.0f)
    }

    /**
     * Computes effective responsiveness (inverse phase-lag score 0..150%) for Signal Filter A (1€) vs B (α-β-γ).
     * Used both in live Duel #5 graph and predictive lead-boost telemetry.
     */
    fun computeFilterResponsiveness(
        algo: SignalFilterAlgo,
        velocityPxS: Float,
        minCutoffHz: Float,
        beta: Float,
        dtSec: Float = 1f / 120f
    ): Float {
        val alpha1Euro = computeOneEuroAlpha(velocityPxS, minCutoffHz, beta, dtSec)
        return when (algo) {
            SignalFilterAlgo.ONE_EURO_ADAPTIVE -> {
                // 0..100% immediate tracking (zero overshoot, minimal lag at high speed)
                (alpha1Euro * 100f).coerceIn(15f, 100f)
            }
            SignalFilterAlgo.ALPHA_BETA_GAMMA -> {
                // Predictive lookahead exceeds 100% (102%..124%) during flicks to cancel 6-12ms display latency
                val vNorm = (abs(velocityPxS) / 950f).coerceIn(0f, 1.8f)
                val leadHorizonFactor = (0.08f + (beta / 2.2f).coerceIn(0f, 0.16f)) * smoothstep(0.12f, 1.10f, vNorm)
                val baseTrack = (alpha1Euro * 104f).coerceIn(24f, 102f)
                (baseTrack * (1f + leadHorizonFactor)).coerceIn(24f, 128f)
            }
        }
    }

    /**
     * TouchSwitch Cockpit Pro v10 unified math engine:
     * - Hipfire restored to proven v8 baseline
     * - Scope 2X/4X supercharged to Ultra-Light Full-Range
     * - All 5 A/B World-Class Formula Duels wired live into every phase!
     */
    fun sampleGainCurve(
        config: EngineConfig,
        velocityPxS: Float,
        angleDeg: Float = 0f,
        travelPx: Float = 45f,
        elapsedMs: Long = 55L,
        isDownwardGloo: Boolean = false,
        isContinuousReversal: Boolean = false,
        isJDragHook: Boolean = false,
        isScopeShot: Boolean = false,
        isDecelerating: Boolean = false,
        deltaUpPx: Float = 3.0f,
        prevDeltaUpPx: Float = 0f,
        cumulativeOutUpPx: Float = -1f,
        turnRateDeg: Float = 0f,
        luGreBristleZ: Float = -1f
    ): GainSample {
        if (!config.enabled) {
            return GainSample(1.0f, 1.0f, "Tắt")
        }

        // Strict NaN / Infinity guard on all touch-input scalars (e.g. 0-angle or 0-dt micro frames)
        val velocityPxS = velocityPxS.finiteOr(0f).coerceAtLeast(0f)
        val angleDeg = angleDeg.finiteOr(0f)
        val travelPx = travelPx.finiteOr(0f).coerceAtLeast(0f)
        val deltaUpPx = deltaUpPx.finiteOr(0f)
        val prevDeltaUpPx = prevDeltaUpPx.finiteOr(0f)
        val turnRateDeg = turnRateDeg.finiteOr(0f)

        val hs = config.hipfireStabilizer

        // 1. ZERO-LAG TURBO GLOO REVERSAL (100% isolated from Hipfire & Scope)
        val filterLeadBonus = if (config.formulaSelection.filterAlgo == SignalFilterAlgo.ALPHA_BETA_GAMMA) {
            1f + (0.06f * smoothstep(220f, 1100f, velocityPxS))
        } else 1.0f

        if (isContinuousReversal) {
            val rawRevGain = config.downBoostMax * config.gestureGate.glooReversalMult * filterLeadBonus
            val revGain = if (hs.enabled && hs.limitReversalWhileFiring) {
                rawRevGain.coerceIn(1.50f, 22.00f)
            } else {
                rawRevGain.coerceIn(1.50f, 240.00f)
            }
            val revLabel = if (hs.enabled && hs.limitReversalWhileFiring) {
                "Keo Ổn Định (Chống văng)"
            } else {
                "Turbo Keo (0-lag)"
            }
            return GainSample(revGain, 1.0f, revLabel)
        }
        if (isDownwardGloo) {
            val downFactor = (0.85f + 0.15f * (velocityPxS / 420f).coerceIn(0f, 1f))
            val rawDnGain = config.downBoostMax * downFactor * filterLeadBonus
            val dnGain = if (hs.enabled && hs.limitReversalWhileFiring) {
                rawDnGain.coerceIn(1.20f, 16.00f)
            } else {
                rawDnGain.coerceIn(1.20f, 160.00f)
            }
            return GainSample(dnGain, 1.0f, "Keo nhanh (Down)")
        }

        val isCustom = config.mode == EngineMode.CUSTOM
        val hasSyncTanh = isCustom && CustomModuleId.SYNC_TANH in config.activeModules
        val hasHeadBrakePro = isCustom && CustomModuleId.HEAD_BRAKE_PRO in config.activeModules
        val hasJDragSync = isCustom && CustomModuleId.JDRAG_BULLET_SYNC in config.activeModules
        val hasCapCorridor = isCustom && CustomModuleId.CAP_CORRIDOR in config.activeModules
        val sel = config.formulaSelection

        val absAngle = abs(angleDeg).coerceIn(0f, 85f)
        val rad = Math.toRadians(absAngle.toDouble())
        val lateralVelPxS = velocityPxS * sin(rad).toFloat()

        // 2. ULTRA-LIGHT FULL-RANGE SCOPE 2X/4X — DUEL #3 (Inverse-FOV Rocket vs Monitor-Distance 178%)
        if (isScopeShot) {
            val sc = config.scopeConfig
            val jBoost = if (isJDragHook) (1f + (config.jdragValleyBoost - 1f) * 0.60f) else 1f
            val safeDeltaIn = deltaUpPx.coerceAtLeast(1.2f)
            val expP = sc.subLinearExp.coerceIn(0.42f, 1.00f)

            val subLinearRatio = (safeDeltaIn / 4.2f).pow(expP - 1f).coerceIn(0.88f, 2.55f)

            // Tight Ballistic Stribeck Kick (0..22ms)
            val lambdaPx = (sc.breakPx * 0.28f).coerceIn(12f, 24f)
            val rawAdditiveKick = sc.stictionKickPx * exp((-travelPx / lambdaPx).toDouble()).toFloat()
            val f1WindowMult = if (elapsedMs <= 30L || travelPx <= 24f) {
                1.0f
            } else {
                exp((-(travelPx - 24f) / 22f).toDouble()).toFloat()
            }
            val kickGainContrib = ((rawAdditiveKick / (safeDeltaIn * 1.40f)) * f1WindowMult).coerceAtMost(14.0f)

            // Derivative phase-lead kick in first 38ms
            val accelJump = (safeDeltaIn - prevDeltaUpPx.coerceAtLeast(0f)).coerceAtLeast(0f)
            val derivFactor = if (elapsedMs <= 38L) {
                sc.derivKick * (accelJump / 3.0f).coerceIn(0f, 2.2f)
            } else 0f

            // Duel #3: Optical Algorithm Selection
            val cosTheta = cos(rad).toFloat().coerceAtLeast(0.42f)
            val opticalFullRangeMult: Float
            val diagYLift: Float
            val mdEdgeXBonus: Float
            val scopeAlgoTag: String

            when (sel.scopeAlgo) {
                ScopeOpticalAlgo.INVERSE_FOV_ROCKET -> {
                    // Inverse-FOV Focal-Length compensation: tan(FOV_hip/2)/tan(FOV_scope/2)
                    // Keeps ENTIRE scope range (F1 -> Sustain) effortlessly ultra-light!
                    val fovRatio = when (sc.rangePreset) {
                        com.example.model.ScopeRangePreset.CLOSE -> 1.38f
                        com.example.model.ScopeRangePreset.MID -> 1.32f
                        com.example.model.ScopeRangePreset.FAR -> 1.26f
                    }
                    opticalFullRangeMult = fovRatio
                    diagYLift = if (absAngle <= 62f) {
                        (1f / cosTheta).pow(sc.diagYComp.coerceIn(0f, 1f)).coerceIn(1.0f, 1.72f)
                    } else {
                        val maxLift = (1f / 0.47f).pow(sc.diagYComp.coerceIn(0f, 1f)).coerceIn(1.0f, 1.72f)
                        val taper = ((absAngle - 62f) / 23f).coerceIn(0f, 1f)
                        maxLift + (0.85f - maxLift) * taper
                    }
                    mdEdgeXBonus = 1.0f
                    scopeAlgoTag = "Inv-FOV"
                }
                ScopeOpticalAlgo.MONITOR_DIST_178 -> {
                    // Uniform Soldier Aiming / Monitor-Distance 178% Edge Flick:
                    // Matches screen-edge angular velocity + ultra-strong diagonal/moving target flick boost!
                    val edgeSpeedFactor = smoothstep(180f, 1150f, velocityPxS)
                    val angleFactor = smoothstep(8f, 48f, absAngle)
                    opticalFullRangeMult = (1.14f + 0.34f * edgeSpeedFactor + 0.16f * angleFactor)
                    // Full secant Anti-Cosine preservation on diagonal moving flicks
                    diagYLift = (1f / cosTheta).pow(max(sc.diagYComp, 0.94f)).coerceIn(1.0f, 2.05f)
                    mdEdgeXBonus = 1.34f + 0.26f * angleFactor
                    scopeAlgoTag = "MD-178%"
                }
            }

            // Integrated upward output displacement
            val estOutUpPx = if (cumulativeOutUpPx >= 0f) {
                cumulativeOutUpPx
            } else {
                val integratedKick = sc.stictionKickPx * (1f - exp((-travelPx / lambdaPx).toDouble()).toFloat())
                val climbPart = travelPx * sc.baseGain * sc.breakBoost * 0.85f
                integratedKick + climbPart
            }

            val budgetPx = sc.headBudgetPx.coerceAtLeast(140f)
            val uBudget = (estOutUpPx / budgetPx).coerceAtLeast(0f)
            val uTravel = (travelPx / sc.breakPx.coerceAtLeast(24f)).coerceAtLeast(0f)
            val uEffective = max(uBudget, uTravel * 0.78f)
            val budgetProgress = uBudget.coerceIn(0f, 1f)

            // Smooth logistic handoff from ultra-light F1 breakaway -> ultra-light full-range Sustain
            val climbWeight = (1.0 / (1.0 + exp(5.2 * (uEffective - 0.92)))).toFloat()

            val climbTorque = (sc.baseGain * sc.breakBoost * 0.62f * subLinearRatio + kickGainContrib + derivFactor) *
                opticalFullRangeMult * jBoost * diagYLift * filterLeadBonus

            // Full-range ultra-light sustain for Scope Bullets #2-#15 (never drops heavy!)
            val scopeSlowBoost = (360f / velocityPxS.coerceAtLeast(100f)).pow(0.32f).coerceIn(1.0f, 1.50f)
            var holdTarget = min(
                sc.baseGain * sc.headBrake * opticalFullRangeMult * scopeSlowBoost * diagYLift * 0.85f,
                sc.afterCap * opticalFullRangeMult
            ).coerceAtLeast(sc.baseGain * 0.90f)

            if (hasHeadBrakePro && isDecelerating) {
                holdTarget *= (1f - config.headLockStrength * 0.18f)
            }

            val blendedGain = holdTarget + (climbTorque - holdTarget) * climbWeight
            val finalGainY = if (uBudget >= 1.25f) {
                min(blendedGain, sc.afterCap * opticalFullRangeMult).coerceIn(2.0f, 220.0f)
            } else {
                blendedGain.coerceIn(2.5f, 280.0f)
            }

            // Adaptive Moving-Target X-Lead + Curvature Arc Boost
            val isStraightMicro = absAngle <= 8f && lateralVelPxS < 120f
            val scopeGainX = if (isStraightMicro) {
                sc.xRailDamp.coerceIn(0.30f, 0.95f)
            } else {
                val angleDrive = (absAngle - 7f).coerceAtLeast(0f) / 16f
                val velDrive = (lateralVelPxS - 100f).coerceAtLeast(0f) / 310f
                val moveWeight = tanh((angleDrive + velDrive).toDouble()).toFloat().coerceIn(0f, 1f)
                val strafeBonus = if (config.strafeMode) (1f + (config.strafeXBoost - 1f) * 0.45f) else 1.0f
                val arcLead = 1f + 0.35f * (abs(turnRateDeg) / 26f).coerceIn(0f, 1f)
                val trackTargetX = (sc.baseGain * 0.36f * sc.movingTrackX * strafeBonus * arcLead * mdEdgeXBonus)
                    .coerceIn(2.0f, 45.0f)
                sc.xRailDamp + (trackTargetX - sc.xRailDamp) * moveWeight
            }

            val effectiveKickPx = rawAdditiveKick * climbWeight
            val phaseLabel = when {
                uBudget < 0.72f && !isStraightMicro -> "2X $scopeAlgoTag · Vút đầu + Lia X"
                uBudget < 0.72f -> "2X $scopeAlgoTag · Phá ngực F1"
                uBudget < 1.08f -> "2X $scopeAlgoTag · Giữ đầu siêu nhẹ"
                !isStraightMicro -> "2X $scopeAlgoTag · Sấy + Đuổi địch"
                else -> "2X $scopeAlgoTag · Sấy toàn dải"
            }

            return GainSample(
                gainY = finalGainY,
                gainX = scopeGainX,
                phaseLabel = phaseLabel,
                additiveKickPx = effectiveKickPx,
                scopeBudgetProgress = budgetProgress
            )
        }

        // 3. HIPFIRE v8 BASELINE + DUELS #1, #2, #4, #5
        val d = config.daemon
        val cosHip = cos(rad).toFloat().coerceAtLeast(0.45f)
        val effectiveConePower = d.conePower.coerceIn(0.05f, 2.50f)
        val coneFactor = when {
            (config.strafeMode || isJDragHook) && absAngle <= 58f -> {
                (cosHip.pow(effectiveConePower * 0.45f) * (1f / cosHip).pow(0.16f)).coerceIn(0.88f, 1.24f)
            }
            config.strafeMode || isJDragHook -> cosHip.pow(effectiveConePower * 0.65f)
            else -> cosHip.pow(effectiveConePower)
        }

        val vyEff = if (config.strafeMode || isJDragHook || absAngle >= 14f) {
            velocityPxS * (0.90f + 0.10f * cosHip)
        } else {
            velocityPxS * cosHip
        }

        val vMid = config.syncSpeed.coerceAtLeast(15f)
        val vNorm = (vyEff / vMid).coerceIn(0.05f, 6.0f)

        // DUEL #1: Base Curve Algorithm (A: RawAccel Sync tanh vs B: Natural-Jump Sigmoid)
        val baseCurve: Float = when {
            !hasSyncTanh -> {
                val kSlope = d.kSlope.coerceIn(0.60f, 5.00f)
                config.gMid * (0.76f + 0.56f * (1f / (1f + exp((-kSlope * (vNorm - 1.0f)).toDouble()))).toFloat())
            }
            sel.baseCurveAlgo == BaseCurveAlgo.SYNC_TANH -> {
                val vSafe = vyEff.coerceAtLeast(15f)
                val motivity = config.syncMotivity.coerceAtLeast(1.05f)
                val smooth = config.syncSmooth.coerceIn(0.12f, 1.50f)
                val gamma = (0.5 / smooth).coerceIn(0.30, 4.20)
                val logRatio = ln((vSafe / vSyncSafe(vMid)).toDouble())
                val syncScale = exp(ln(motivity.toDouble()) * tanh(gamma * logRatio)).toFloat()
                config.gMid * syncScale
            }
            else -> {
                // B: Natural-Jump Sigmoid — rock-solid micro aim below v_mid, crisp step-jump above v_mid!
                val motivity = config.syncMotivity.coerceAtLeast(1.05f)
                val smooth = config.syncSmooth.coerceIn(0.12f, 1.50f)
                val jumpSteepness = (2.6f / smooth.coerceAtLeast(0.18f)).coerceIn(2.2f, 11.0f)
                val naturalEnvelope = 1f - exp((-0.95 * vNorm).toDouble()).toFloat()
                val jumpGate = (1.0 / (1.0 + exp((-jumpSteepness * (vNorm - 1.15f)).toDouble()))).toFloat()
                val floorScale = (1f / motivity.pow(0.42f)).coerceIn(0.55f, 0.95f)
                val capScale = (motivity * 1.12f).coerceAtMost(7.5f)
                val combinedScale = floorScale + (capScale - floorScale) * (0.28f * naturalEnvelope + 0.72f * jumpGate)
                config.gMid * combinedScale
            }
        }

        val headBandPx = if (hasHeadBrakePro) config.headBandWidth else d.headPxClose.coerceAtLeast(120f)
        val breakPx = d.breakPx.coerceIn(16f, 180f)
        val inFirstBulletWindow = elapsedMs <= config.shotDelayMs.toLong()
        val inHeadHoldWindow = elapsedMs > config.shotDelayMs.toLong() &&
            elapsedMs <= (config.shotDelayMs + config.headHoldMs).toLong()

        val jDragMult = if (isJDragHook) {
            val jDaemonBonus = if (d.jUnhookPx > 0f) 1.06f else 1.0f
            val baseJ = if (hasJDragSync) config.jdragValleyBoost else (1f + (config.jdragValleyBoost - 1f) * 0.5f)
            baseJ * jDaemonBonus
        } else 1f

        // DUEL #2: Close-Range Bullet #1 Chest-Break (A: Stribeck-Jerk vs B: LuGre Dynamic Bristle)
        val cr = config.closeRange
        val crVelGate = smoothstep(cr.velMinPxS * 0.80f, cr.velMinPxS * 1.45f, vyEff)
        val crDistGate = 1f - smoothstep(cr.punchPx * 0.45f, cr.punchPx, travelPx)
        val crTimeGate = 1f - smoothstep(70f, 130f, elapsedMs.toFloat())
        val crWeight = if (cr.enabled) (crVelGate * crDistGate * crTimeGate) else 0f

        val f1WindowMs = config.shotDelayMs.coerceIn(32f, 80f)
        val f1TimeGate = 1f - smoothstep(f1WindowMs * 0.55f, f1WindowMs * 1.25f, elapsedMs.toFloat())
        val f1DistGate = 1f - smoothstep(14f, (cr.punchPx * 0.55f).coerceAtLeast(28f), travelPx)
        val f1AccelJump = (deltaUpPx.coerceAtLeast(0f) - prevDeltaUpPx.coerceAtLeast(0f)).coerceAtLeast(0f)
        val safeF1Delta = deltaUpPx.coerceAtLeast(1.2f)

        val f1Weight: Float
        val f1Mult: Float
        val crKickPx: Float
        val f1KickTorqueBonus: Float

        when (sel.f1BreakAlgo) {
            F1BreakAlgo.STRIBECK_JERK -> {
                val f1JerkSignal = if (cr.enabled && crVelGate > 0.02f) {
                    max(
                        crVelGate,
                        smoothstep(0.8f, 3.0f, f1AccelJump) * smoothstep(cr.velMinPxS * 0.78f, cr.velMinPxS * 1.05f, vyEff)
                    )
                } else 0f
                f1Weight = if (cr.enabled) (f1JerkSignal * f1TimeGate * f1DistGate).coerceIn(0f, 1f) else 0f
                val f1SubLinearLift = if (f1Weight > 0.05f) {
                    1f + (((safeF1Delta / 4.2f).pow(-0.26f).coerceIn(1.0f, 1.42f)) - 1f) * f1Weight
                } else 1f
                f1Mult = (1f + (cr.f1JerkBoost.coerceIn(1.0f, 6.5f) - 1f) * 0.68f * f1Weight) * f1SubLinearLift
                crKickPx = if (crWeight > 0.02f || f1Weight > 0.02f) {
                    val lambdaCr = (cr.punchPx * 0.34f).coerceAtLeast(12f)
                    cr.snapKickPx * max(crWeight, f1Weight) * exp((-travelPx / lambdaCr).toDouble()).toFloat()
                } else 0f
                f1KickTorqueBonus = if (f1Weight > 0.05f) {
                    (crKickPx / (safeF1Delta * 3.8f)).coerceAtMost(10.0f) * f1Weight
                } else 0f
            }
            F1BreakAlgo.LUGRE_DYNAMIC -> {
                // Lund-Grenoble Dynamic Bristle Feedforward:
                // Eliminates 0..10px stick-slip stiction smoothly using bristle deflection state z(x, v)
                val bristleDeflection = if (luGreBristleZ >= 0f) {
                    luGreBristleZ
                } else {
                    val xScale = (travelPx / 7.5f).coerceIn(0f, 5f)
                    val gv = 1.0f + 0.85f * exp((-(vyEff / 260f) * (vyEff / 260f)).toDouble()).toFloat()
                    (gv * (1f - exp((-xScale).toDouble()).toFloat()) * exp((-travelPx / (cr.punchPx * 0.52f).coerceAtLeast(18f)).toDouble()).toFloat())
                }
                val luGreGate = if (cr.enabled) {
                    (smoothstep(cr.velMinPxS * 0.55f, cr.velMinPxS * 1.15f, vyEff) *
                        (1f - smoothstep(cr.punchPx * 0.38f, cr.punchPx * 0.92f, travelPx))).coerceIn(0f, 1f)
                } else 0f
                f1Weight = luGreGate
                // Front-loaded micro-stiction feedforward peak at 2..12px, smoother decay without bounce
                val bristlePeakBoost = (0.35f + 0.95f * bristleDeflection).coerceIn(0f, 1.85f)
                f1Mult = 1f + (cr.f1JerkBoost.coerceIn(1.0f, 6.5f) - 1f) * 0.78f * bristlePeakBoost * luGreGate
                crKickPx = if (luGreGate > 0.02f) {
                    // Releases energy right in the 0..14px stick-slip zone then tapers smoothly to 0
                    val microZone = exp((-((travelPx - 6f) / 14f).pow(2)).toDouble()).toFloat()
                    cr.snapKickPx * (0.70f + 0.55f * microZone) * luGreGate
                } else 0f
                f1KickTorqueBonus = if (luGreGate > 0.04f) {
                    (crKickPx / (safeF1Delta * 3.2f)).coerceAtMost(11.5f) * luGreGate
                } else 0f
            }
        }

        val crMult = (1f + (cr.boostMult - 1f) * 0.80f * crWeight) * f1Mult
        val punchEnvelope = if (isJDragHook && (crWeight > 0.05f || f1Weight > 0.05f)) {
            val dominant = max(jDragMult, crMult)
            val minor = min(jDragMult, crMult)
            dominant * (1f + (minor - 1f) * 0.25f)
        } else {
            jDragMult * crMult
        }

        val crSettleWindow = if (cr.enabled && crVelGate > 0.30f && travelPx > cr.punchPx * 0.78f && travelPx < cr.punchPx * 1.45f) {
            val rise = smoothstep(cr.punchPx * 0.78f, cr.punchPx * 1.02f, travelPx)
            val fall = 1f - smoothstep(cr.punchPx * 1.15f, cr.punchPx * 1.45f, travelPx)
            (rise * fall * crVelGate).coerceIn(0f, 1f)
        } else 0f
        val crSettleMult = 1f - (1f - cr.settleDamp.coerceIn(0.55f, 1.0f)) * crSettleWindow

        val leadMult = (1f + d.leadGain.coerceIn(0f, 10.0f) * (if (inFirstBulletWindow) 0.20f else 0.09f)) * filterLeadBonus

        val sustainTriggerMs = (d.sustainDelayS * 1000f).toLong().coerceAtLeast(10L)
        val inSustainWindow = elapsedMs >= sustainTriggerMs && travelPx >= breakPx * 0.45f

        var phaseLabel: String
        var gainY: Float = when {
            travelPx < breakPx || (hasJDragSync && inFirstBulletWindow && travelPx < breakPx * 1.35f) -> {
                val f1Tag = sel.f1BreakAlgo.shortTag
                phaseLabel = when {
                    f1Weight >= 0.25f && isJDragHook -> "Viên 1 ($f1Tag) + J-Drag"
                    f1Weight >= 0.25f -> "Viên 1 ($f1Tag) · Phá ngực"
                    crWeight >= 0.25f -> "Tầm Gần · Bứt lên đầu"
                    isJDragHook -> "Pha 1 · J-Drag Bật đầu"
                    else -> "Pha 1 · Phá ngực v8"
                }
                val syncLead = if (hasJDragSync) 1.08f else 1.0f
                (baseCurve * (1f + config.breakBoost) * syncLead * leadMult * punchEnvelope + f1KickTorqueBonus) * coneFactor
            }
            !inSustainWindow && travelPx < d.cushionPxFar.coerceAtLeast(breakPx + 10f) -> {
                phaseLabel = if (crWeight >= 0.25f) "Tầm Gần · Nối đà lên đầu" else "Pha 2a · Cầu đẩy viên 1→2"
                val bridgeGain = max(baseCurve, d.cushionGain.coerceIn(0.35f, 100.0f) * 1.25f)
                bridgeGain * crMult * crSettleMult * coneFactor * filterLeadBonus
            }
            !inSustainWindow && (travelPx < headBandPx * 0.72f || (hasJDragSync && inHeadHoldWindow)) -> {
                phaseLabel = "Pha 2b · Giữ lực vùng đầu"
                var brakeMult = config.brakeGain
                if (hasHeadBrakePro) {
                    val softBlend = brakeMult * 0.78f + 0.22f
                    val yHead = headBandPx * 0.48f
                    val sigma = (headBandPx * 0.22f).coerceAtLeast(24f)
                    val diff = (travelPx - yHead) / sigma
                    val gaussianBell = exp((-0.5 * diff * diff)).toFloat()
                    val decelFactor = if (isDecelerating) 1.0f else 0.45f
                    brakeMult = softBlend * (1f - config.headLockStrength * (0.45f * gaussianBell + 0.35f * decelFactor))
                }
                max(baseCurve, brakeMult * 1.22f) * crSettleMult * coneFactor
            }
            else -> {
                // DUEL #4: Sustain Control (A: Inverse-Velocity Constant Torque vs B: Sliding Mode Nonlinear PD)
                when (sel.sustainAlgo) {
                    SustainControlAlgo.INVERSE_VELOCITY -> {
                        phaseLabel = "Pha 3 · Bù nghịch đảo (Inv-Vel)"
                        val invVelBoost = (480f / vyEff.coerceAtLeast(95f)).pow(0.42f).coerceIn(1.0f, 2.15f)
                        val rawSustain = config.sustainUpGain * invVelBoost
                        val clampCeiling = max(d.sustainUpClamp.coerceAtLeast(0.50f) * 1.65f, config.sustainUpGain * 1.25f)
                        val boostedSustain = min(rawSustain, clampCeiling)
                        max(baseCurve, boostedSustain) * crSettleMult * coneFactor * filterLeadBonus
                    }
                    SustainControlAlgo.SLIDING_MODE_PD -> {
                        // Nonlinear Sliding Surface: s = e_dot + c * |e|^alpha * sgn(e)
                        // Drives aggressive torque while below head target, then finite-time zero-overshoot settle!
                        phaseLabel = "Pha 3 · Sliding Mode PD (0% lố)"
                        val targetHeadPx = (headBandPx * 0.34f).coerceIn(110f, 420f)
                        val err = ((targetHeadPx - travelPx) / targetHeadPx).coerceIn(-0.45f, 1.0f)
                        val absErrPow = abs(err).pow(0.62f)
                        val slidingSurface = sign(err) * absErrPow + 0.35f * ((380f - vyEff) / 480f).coerceIn(-0.6f, 0.85f)
                        val satControl = tanh((2.15 * slidingSurface).toDouble()).toFloat()
                        // Below head: boosts up to 1.38x; past head: gently settles to 0.74x with zero sky overshoot
                        val smScale = (1.02f + 0.38f * satControl).coerceIn(0.70f, 1.44f)
                        val decelHold = if (isDecelerating) 0.90f else 1.0f
                        val smSustain = min(
                            config.sustainUpGain * smScale * decelHold,
                            max(d.sustainUpClamp * 1.65f, config.sustainUpGain * 1.35f)
                        )
                        max(baseCurve * 0.92f, smSustain) * crSettleMult * coneFactor * filterLeadBonus
                    }
                }
            }
        }

        // Pure-Input Hip-Fire Stabilizer (NEVER applied to Scope 2X/4X):
        // 1) Smooth First-Shot Ramp: suppresses explosive frame 0..140ms spikes so aim doesn't burst when decay begins.
        // 2) Smooth C¹ 1500ms Transition: blends firingGainScale (at 0ms) smoothly to 1.00x (at 1500ms+) with ZERO step-jump.
        var effCrKickPx = crKickPx
        if (hs.enabled) {
            val firingScale = hs.firingGainScale.coerceIn(0.35f, 1.00f)
            val transitionScale = if (hs.smooth1500msTransition) {
                // C¹ smoothstep across the 0 -> 1500ms continuous-fire decay window
                val decayProgress = smoothstep(0f, HIP_DECAY_WINDOW_MS, elapsedMs.toFloat())
                firingScale + (1.0f - firingScale) * decayProgress
            } else {
                firingScale
            }

            if (hs.smoothFirstShotRamp && elapsedMs < HIP_AUX_RESET_MS) {
                // Smoothly tame opening 0..33ms tick and ramp cleanly up to ~175ms to prevent frame-2 overshoot
                val ramp = if (elapsedMs <= HIP_FRAME_MS) {
                    0.22f
                } else {
                    0.22f + 0.78f * smoothstep(HIP_FRAME_MS.toFloat(), HIP_AUX_RESET_MS.toFloat(), elapsedMs.toFloat())
                }
                val stableFloor = baseCurve * transitionScale
                val spikeExcess = (gainY - stableFloor).coerceAtLeast(0f)
                gainY = stableFloor + spikeExcess * ramp * 0.45f
                effCrKickPx *= (ramp * 0.35f)
                phaseLabel = "Ổn định F1 · Ramp mượt (${elapsedMs}ms)"
            } else {
                // Blend smoothly across 175ms -> 1500ms so sensitivity stays consistent as continuous-fire progresses
                val smoothTarget = baseCurve * (1.0f + 0.28f * smoothstep(HIP_AUX_RESET_MS.toFloat(), HIP_DECAY_WINDOW_MS, elapsedMs.toFloat()))
                val blendedGain = gainY * transitionScale
                gainY = if (hs.smooth1500msTransition) {
                    blendedGain * 0.65f + smoothTarget * 0.35f
                } else {
                    blendedGain
                }
                if (elapsedMs >= 1500L) {
                    phaseLabel = "Sau 1.5s · 100% Đường cong mượt"
                } else if (hs.smooth1500msTransition) {
                    val tPct = (referenceHipfireDecayT(elapsedMs) * 100f).toInt()
                    phaseLabel = "Ổn định 1.5s (t≈${tPct}% · scale ${fmt(transitionScale)}x)"
                }
            }
        }

        // Root-Exclusive Kernel/Evdev Headshot Suite (pure input-layer projection: Auto-Tilt, Pressure F1, Zero-Slop 1px, Head Corridor):
        val rp = config.rootHeadshotPro
        if (rp.enabled && !hs.enabled) {
            val power = rp.headPowerLevel.coerceIn(0.15f, 1.00f)
            // 1. Natural Thumb-Arc Auto-Tilt vector restoration (recovers vertical lift lost to 4..10° natural right-thumb arc)
            if (rp.autoTiltComp && absAngle in 1f..22f) {
                val alignedDeg = (absAngle - rp.tiltCompDeg).coerceAtLeast(0f)
                val rawCos = cos(Math.toRadians(absAngle.toDouble())).toFloat().coerceAtLeast(0.55f)
                val alignedCos = cos(Math.toRadians(alignedDeg.toDouble())).toFloat().coerceAtLeast(rawCos)
                val tiltRecovery = (alignedCos / rawCos).coerceIn(1.00f, 1.14f)
                gainY *= tiltRecovery
            }
            // 2. Evdev Zero-Slop 1px F1 Micro-Lift + Touch-Pressure Trigger (active in chest-break window 0..42px)
            if (travelPx <= 42f && elapsedMs <= 65L) {
                val slopBoost = if (rp.evdevZeroSlopPoll) 1.0f + (0.18f + 0.16f * power) else 1.0f
                val pressMult = if (rp.pressureBoost) 1.0f + (rp.pressureGainLevel * 0.24f) else 1.0f
                gainY *= (slopBoost * pressMult)
                if (rp.pressureBoost) {
                    effCrKickPx += (14f + 22f * rp.pressureGainLevel).coerceIn(0f, 40f) *
                        (1f - smoothstep(10f, 42f, travelPx))
                }
                phaseLabel = "Root Evdev 1px · Bật Đầu F1 (${(power * 100f).toInt()}%)"
            } else if (travelPx in 42f..105f) {
                // 3. Head-Band Soft-Brake Equilibrium: glides smoothly into head zone with easy red-number lock
                val headBoost = 1.0f + 0.14f * power
                val settleSoft = 1.0f - 0.08f * smoothstep(68f, 105f, travelPx)
                gainY *= (headBoost * settleSoft)
                phaseLabel = "Root Soft-Brake · Giữ Vùng Đầu"
            } else if (rp.antiChestDropLock) {
                // 4. Anti-Chest-Drop Lock during sustained spray
                gainY *= (1.0f + 0.12f * power)
                phaseLabel = "Root Khóa Tụt Ngực · Sấy Đầu"
            }
        }

        // Automatic 0.275m Velocity-Adaptive Distance Curve + 1-Tick 33ms Phase-Lead (Hip-Fire ONLY; 100% isolated from Scope 2X/4X!)
        val adaptiveDist = computeAdaptiveDistanceProfile(
            velocityPxS = vyEff,
            accelJumpPx = f1AccelJump,
            travelPx = travelPx,
            elapsedMs = elapsedMs,
            enabled = config.enabled && hs.adaptiveDistanceCurve
        )
        val phaseLead33 = computePhaseLead33msBoost(
            velocityPxS = velocityPxS,
            accelJumpPx = f1AccelJump,
            enabled = config.enabled && hs.phaseLead33msEnabled
        )
        if (config.enabled && (hs.adaptiveDistanceCurve || hs.phaseLead33msEnabled)) {
            gainY *= (adaptiveDist.liftMult * phaseLead33)
            effCrKickPx *= (adaptiveDist.kickMult * (1f + (phaseLead33 - 1f) * 0.5f))
        }

        // Close-Range Bullet #1 Anti-Overshoot Ceiling + Post-Overpull Follow-Up Assist (Hip-Fire ONLY; 100% isolated from Scope 2X/4X)
        val closeGuard = computeCloseOvershootGuard(
            velocityPxS = vyEff,
            travelPx = travelPx,
            elapsedMs = elapsedMs,
            baseCurveGain = baseCurve,
            isDecelerating = isDecelerating,
            enabled = config.enabled && hs.closeOvershootGuardEnabled
        )
        if (config.enabled && hs.closeOvershootGuardEnabled) {
            gainY *= (closeGuard.ceilingMult * closeGuard.followUpAssistMult)
            effCrKickPx *= closeGuard.kickClampMult
            if (closeGuard.maxEffectiveRatePxS > 0f && vyEff > 820f) {
                val cappedGain = (closeGuard.maxEffectiveRatePxS / vyEff.coerceAtLeast(1f)).coerceAtLeast(baseCurve * 0.85f)
                gainY = min(gainY, cappedGain)
            }
            if (closeGuard.statusLabel.isNotBlank() && !hs.enabled) {
                phaseLabel = closeGuard.statusLabel
            }
        }

        if (hasCapCorridor) {
            gainY = min(gainY, max(config.driveCapMax, d.gainYMax))
        }

        val hipStraightMicro = absAngle < 10f && lateralVelPxS < 130f
        val gainX = if (hipStraightMicro) {
            when {
                rp.enabled && rp.verticalCorridorLock -> (0.58f - 0.16f * rp.headPowerLevel.coerceIn(0f, 1f)).coerceIn(0.40f, 0.62f)
                hasCapCorridor && d.optVelCorridor -> config.corridorXDamp
                else -> d.gainX.coerceIn(0.50f, 12.00f)
            }
        } else {
            val angleDrive = (absAngle - 9f).coerceAtLeast(0f) / 22f
            val velDrive = (lateralVelPxS - 110f).coerceAtLeast(0f) / 380f
            val moveWeight = tanh((angleDrive + velDrive).toDouble()).toFloat().coerceIn(0f, 1f)
            val arcLead = 1f + 0.22f * (abs(turnRateDeg) / 28f).coerceIn(0f, 1f)
            val targetX = if (config.strafeMode) {
                max(config.strafeXBoost, d.sustainXGain) * arcLead
            } else {
                (d.gainX + 0.28f * moveWeight) * arcLead
            }
            d.gainX + (targetX - d.gainX) * moveWeight
        }

        val finalGainX = if (config.enabled && hs.phaseLead33msEnabled && !hipStraightMicro) {
            gainX * (1f + (phaseLead33 - 1f) * 0.75f)
        } else {
            gainX
        }

        return GainSample(
            gainY = gainY.coerceIn(0.40f, 5000.0f),
            gainX = finalGainX.coerceIn(0.35f, 45.00f),
            phaseLabel = phaseLabel,
            additiveKickPx = effCrKickPx
        )
    }

    private fun vSyncSafe(v: Float): Float = v.coerceAtLeast(15f)

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        if (edge1 <= edge0) return if (x >= edge1) 1f else 0f
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    fun generateCurvePoints(config: EngineConfig, angleDeg: Float, steps: Int = 28): List<Pair<Float, Float>> {
        val list = mutableListOf<Pair<Float, Float>>()
        for (i in 0..steps) {
            val vel = 100f + (i.toFloat() / steps) * 1900f
            val sample = sampleGainCurve(
                config = config,
                velocityPxS = vel,
                angleDeg = angleDeg,
                travelPx = 24f,
                elapsedMs = 40L
            )
            list += vel to sample.gainY
        }
        return list
    }

    /**
     * Plots Scope Ultra-Light Full-Range drag curve across 0..100px drag travel.
     */
    fun generateScopeTravelCurve(
        config: EngineConfig,
        angleDeg: Float = 0f,
        steps: Int = 32
    ): List<Pair<Float, Float>> {
        val list = mutableListOf<Pair<Float, Float>>()
        var cumOutPx = 0f
        var prevStepPx = 0f
        val dPx = 100f / steps
        val lambdaPx = (config.scopeConfig.breakPx * 0.28f).coerceIn(12f, 24f)
        for (i in 0..steps) {
            val px = i * dPx
            val ms = (px * 1.8f).toLong().coerceAtLeast(8L)
            val deltaIn = if (i == 0) 2.2f else dPx
            val sample = sampleGainCurve(
                config = config,
                velocityPxS = 720f,
                angleDeg = angleDeg,
                travelPx = px,
                elapsedMs = ms,
                isScopeShot = true,
                deltaUpPx = deltaIn,
                prevDeltaUpPx = prevStepPx,
                cumulativeOutUpPx = cumOutPx
            )
            list += px to sample.gainY
            cumOutPx += dPx * sample.gainY + sample.additiveKickPx * (dPx / lambdaPx)
            prevStepPx = deltaIn
        }
        return list
    }

    /**
     * Plots Hip-Fire continuous-fire timeline across 0..2000ms:
     * - First list: TouchSwitch effective Hip-Fire gainY(ms)
     * - Second list: Reference decay t(ms) = (1 - min(ms/1500, 1)) * 100 (%)
     */
    fun generateDecayTimelineCurve(
        config: EngineConfig,
        steps: Int = 36
    ): Pair<List<Pair<Float, Float>>, List<Pair<Float, Float>>> {
        val gainPts = mutableListOf<Pair<Float, Float>>()
        val decayPts = mutableListOf<Pair<Float, Float>>()
        for (i in 0..steps) {
            val ms = (i.toFloat() / steps) * 2000f
            val travelPx = (10f + (ms / 2000f) * 260f)
            val velPxS = (560f - (ms / 2000f) * 260f).coerceAtLeast(220f)
            val sample = sampleGainCurve(
                config = config,
                velocityPxS = velPxS,
                angleDeg = 6f,
                travelPx = travelPx,
                elapsedMs = ms.toLong(),
                deltaUpPx = 2.8f,
                prevDeltaUpPx = if (i == 0) 0f else 2.2f
            )
            gainPts += ms to sample.gainY
            decayPts += ms to (referenceHipfireDecayT(ms.toLong()) * 100f)
        }
        return gainPts to decayPts
    }

    /**
     * Generates live overlaid dual curves (Formula A solid vs Formula B dashed) for each of the 5 A/B Duels!
     */
    fun generateDuelComparisonCurves(
        config: EngineConfig,
        duelId: FormulaDuelId,
        steps: Int = 28
    ): DuelCurveComparison {
        val ptsA = mutableListOf<Pair<Float, Float>>()
        val ptsB = mutableListOf<Pair<Float, Float>>()

        when (duelId) {
            FormulaDuelId.BASE_CURVE -> {
                val cfgA = config.copy(
                    mode = EngineMode.CUSTOM,
                    activeModules = config.activeModules + CustomModuleId.SYNC_TANH,
                    formulaSelection = config.formulaSelection.copy(baseCurveAlgo = BaseCurveAlgo.SYNC_TANH)
                )
                val cfgB = cfgA.copy(
                    formulaSelection = config.formulaSelection.copy(baseCurveAlgo = BaseCurveAlgo.NATURAL_JUMP)
                )
                for (i in 0..steps) {
                    val vel = 20f + (i.toFloat() / steps) * 1400f
                    val sA = sampleGainCurve(cfgA, velocityPxS = vel, travelPx = 22f, elapsedMs = 35L)
                    val sB = sampleGainCurve(cfgB, velocityPxS = vel, travelPx = 22f, elapsedMs = 35L)
                    ptsA += vel to sA.gainY
                    ptsB += vel to sB.gainY
                }
                val peakA = ptsA.maxOf { it.second }
                val peakB = ptsB.maxOf { it.second }
                return DuelCurveComparison(
                    duelId = duelId,
                    pointsA = ptsA,
                    pointsB = ptsB,
                    labelA = "A · Sync tanh",
                    labelB = "B · Nat-Jump",
                    xAxisLabel = "Tốc độ ngón cái (20 → 1420 px/s)",
                    yUnit = "x",
                    peakA = peakA,
                    peakB = peakB,
                    deltaBadge = "Đỉnh A ${fmt(peakA, 1)}x vs B ${fmt(peakB, 1)}x"
                )
            }

            FormulaDuelId.F1_BREAK -> {
                val cfgA = config.copy(
                    closeRange = config.closeRange.copy(enabled = true),
                    formulaSelection = config.formulaSelection.copy(f1BreakAlgo = F1BreakAlgo.STRIBECK_JERK)
                )
                val cfgB = cfgA.copy(
                    formulaSelection = config.formulaSelection.copy(f1BreakAlgo = F1BreakAlgo.LUGRE_DYNAMIC)
                )
                val bristle = LuGreBristleState()
                for (i in 0..steps) {
                    val px = 2f + (i.toFloat() / steps) * 76f
                    val ms = (6f + px * 0.85f).toLong()
                    val vel = 520f + 260f * sin((i.toFloat() / steps) * PI).toFloat()
                    val zVal = bristle.step(vel, 0.008f)
                    val sA = sampleGainCurve(cfgA, velocityPxS = vel, travelPx = px, elapsedMs = ms, deltaUpPx = 2.6f, prevDeltaUpPx = if (i == 0) 0f else 1.8f)
                    val sB = sampleGainCurve(cfgB, velocityPxS = vel, travelPx = px, elapsedMs = ms, deltaUpPx = 2.6f, prevDeltaUpPx = if (i == 0) 0f else 1.8f, luGreBristleZ = zVal)
                    ptsA += px to sA.gainY
                    ptsB += px to sB.gainY
                }
                val peakA = ptsA.maxOf { it.second }
                val peakB = ptsB.maxOf { it.second }
                return DuelCurveComparison(
                    duelId = duelId,
                    pointsA = ptsA,
                    pointsB = ptsB,
                    labelA = "A · Stribeck F1",
                    labelB = "B · LuGre Bristle",
                    xAxisLabel = "Quãng kéo Viên 1 (0 → 78 px)",
                    yUnit = "x",
                    peakA = peakA,
                    peakB = peakB,
                    deltaBadge = "Đỉnh F1: A ${fmt(peakA, 1)}x vs B ${fmt(peakB, 1)}x"
                )
            }

            FormulaDuelId.SCOPE_OPTICAL -> {
                val cfgA = config.copy(
                    scopeConfig = config.scopeConfig.copy(enabled = true),
                    formulaSelection = config.formulaSelection.copy(scopeAlgo = ScopeOpticalAlgo.INVERSE_FOV_ROCKET)
                )
                val cfgB = cfgA.copy(
                    formulaSelection = config.formulaSelection.copy(scopeAlgo = ScopeOpticalAlgo.MONITOR_DIST_178)
                )
                // Compare diagonal moving-target scope drag (28 deg) so both straight lightness & edge flick shine!
                val listA = generateScopeTravelCurve(cfgA, angleDeg = 28f, steps = steps)
                val listB = generateScopeTravelCurve(cfgB, angleDeg = 28f, steps = steps)
                val peakA = listA.maxOf { it.second }
                val peakB = listB.maxOf { it.second }
                return DuelCurveComparison(
                    duelId = duelId,
                    pointsA = listA,
                    pointsB = listB,
                    labelA = "A · Inv-FOV 2X",
                    labelB = "B · MD-178% Edge",
                    xAxisLabel = "Quãng kéo Ống ngắm 2X/4X (0 → 100 px)",
                    yUnit = "x",
                    peakA = peakA,
                    peakB = peakB,
                    deltaBadge = "2X Toàn dải: A ${fmt(peakA, 1)}x vs B ${fmt(peakB, 1)}x"
                )
            }

            FormulaDuelId.SUSTAIN_CONTROL -> {
                val cfgA = config.copy(
                    formulaSelection = config.formulaSelection.copy(sustainAlgo = SustainControlAlgo.INVERSE_VELOCITY)
                )
                val cfgB = cfgA.copy(
                    formulaSelection = config.formulaSelection.copy(sustainAlgo = SustainControlAlgo.SLIDING_MODE_PD)
                )
                for (i in 0..steps) {
                    val px = 40f + (i.toFloat() / steps) * 260f
                    val vel = (520f - (i.toFloat() / steps) * 340f).coerceAtLeast(130f)
                    val ms = (80L + i * 24L)
                    val sA = sampleGainCurve(cfgA, velocityPxS = vel, travelPx = px, elapsedMs = ms)
                    val sB = sampleGainCurve(cfgB, velocityPxS = vel, travelPx = px, elapsedMs = ms, isDecelerating = i > steps * 0.65f)
                    ptsA += px to sA.gainY
                    ptsB += px to sB.gainY
                }
                val peakA = ptsA.maxOf { it.second }
                val peakB = ptsB.maxOf { it.second }
                return DuelCurveComparison(
                    duelId = duelId,
                    pointsA = ptsA,
                    pointsB = ptsB,
                    labelA = "A · Inv-Vel",
                    labelB = "B · Sliding-PD",
                    xAxisLabel = "Quãng sấy viên 2–15 (40 → 300 px)",
                    yUnit = "x",
                    peakA = peakA,
                    peakB = peakB,
                    deltaBadge = "Sấy 2–15: A ${fmt(peakA, 1)}x vs B ${fmt(peakB, 1)}x"
                )
            }

            FormulaDuelId.SIGNAL_FILTER -> {
                for (i in 0..steps) {
                    val vel = 40f + (i.toFloat() / steps) * 1460f
                    val rA = computeFilterResponsiveness(SignalFilterAlgo.ONE_EURO_ADAPTIVE, vel, config.euroMinCutoff, config.euroBeta)
                    val rB = computeFilterResponsiveness(SignalFilterAlgo.ALPHA_BETA_GAMMA, vel, config.euroMinCutoff, config.euroBeta)
                    ptsA += vel to rA
                    ptsB += vel to rB
                }
                val peakA = ptsA.maxOf { it.second }
                val peakB = ptsB.maxOf { it.second }
                return DuelCurveComparison(
                    duelId = duelId,
                    pointsA = ptsA,
                    pointsB = ptsB,
                    labelA = "A · 1€ Adaptive",
                    labelB = "B · α-β-γ Dự báo",
                    xAxisLabel = "Tốc độ vuốt (40 → 1500 px/s)",
                    yUnit = "%",
                    peakA = peakA,
                    peakB = peakB,
                    deltaBadge = "Phản hồi: A ${fmt(peakA, 0)}% vs B ${fmt(peakB, 0)}%"
                )
            }
        }
    }

    /**
     * Exact 57 numeric keys in write_tconf order supported by /data/adb/auto_touch_accel
     * and validated by /data/adb/service.d/98-auto-dpi.sh `tune` (values strictly match [0-9.-]).
     * Projects all 5 A/B Formula choices cleanly onto non-slider daemon projection keys without altering key count!
     */
    fun buildRealDaemonNumericPairs(config: EngineConfig): List<Pair<String, String>> {
        val d = config.daemon
        val sel = config.formulaSelection
        val hs = config.hipfireStabilizer
        val rp = config.rootHeadshotPro
        val bounds = computeFireBounds(config)
        val rpPower = if (rp.enabled) rp.headPowerLevel.coerceIn(0.15f, 1.00f) else 0f

        val adaptiveActive = config.enabled && hs.adaptiveDistanceCurve
        val phaseLeadActive = config.enabled && hs.phaseLead33msEnabled
        val closeGuardActive = config.enabled && hs.closeOvershootGuardEnabled

        val optDriveCap = if (d.optDriveCap || hs.enabled || (config.mode == EngineMode.CUSTOM && CustomModuleId.CAP_CORRIDOR in config.activeModules)) 1 else 0
        val optSoftBrake = if (d.optSoftBrake || hs.enabled || closeGuardActive || (rp.enabled && rp.antiChestDropLock) || (config.mode == EngineMode.CUSTOM && CustomModuleId.HEAD_BRAKE_PRO in config.activeModules)) 1 else 0
        val optVelCorridor = if (d.optVelCorridor || (rp.enabled && rp.verticalCorridorLock)) 1 else 0

        // Project Close-Range F1 + A/B Formula Duel + Hipfire Stabilizer + Root Headshot Pro cleanly onto exact 59 real daemon keys!
        val cr = config.closeRange
        val crFactor = if (cr.enabled && !(hs.enabled && hs.smoothFirstShotRamp)) {
            (((cr.boostMult - 1.0f) / 1.15f) + ((cr.f1JerkBoost - 1.0f) * 0.55f)).coerceIn(0f, 6.0f)
        } else if (cr.enabled) {
            // Gently dampened F1 projection when smoothFirstShotRamp is enabled
            ((((cr.boostMult - 1.0f) / 1.15f) + ((cr.f1JerkBoost - 1.0f) * 0.55f)) * 0.35f).coerceIn(0f, 2.0f)
        } else 0f

        val stabScale = if (hs.enabled) hs.firingGainScale.coerceIn(0.35f, 1.00f) else 1.0f
        val rootLiftMult = if (rp.enabled && !hs.enabled) 1.0f + 0.18f * rpPower else 1.0f
        val baseSlopeBonus = if (sel.baseCurveAlgo == BaseCurveAlgo.NATURAL_JUMP) 0.55f else 0f
        val luGreLeadBonus = if (sel.f1BreakAlgo == F1BreakAlgo.LUGRE_DYNAMIC) 0.42f else 0f
        val baseSlidingBrakeRatio = when {
            rp.enabled && rp.antiChestDropLock -> (d.brakeRatio * 0.90f).coerceIn(0.75f, 0.95f)
            sel.sustainAlgo == SustainControlAlgo.SLIDING_MODE_PD -> (d.brakeRatio * 0.92f).coerceIn(0.65f, 1.00f)
            else -> d.brakeRatio
        }
        val slidingBrakeRatio = if (closeGuardActive) {
            (baseSlidingBrakeRatio * 0.92f).coerceIn(0.62f, 0.94f)
        } else {
            baseSlidingBrakeRatio
        }
        val filterCutoffMult = (if (sel.filterAlgo == SignalFilterAlgo.ALPHA_BETA_GAMMA) 1.28f else 1.0f) *
            (if (rp.enabled && rp.evdevZeroSlopPoll) 1.35f else 1.0f) *
            (if (phaseLeadActive) 1.16f else 1.0f)
        val filterBetaMult = (if (sel.filterAlgo == SignalFilterAlgo.ALPHA_BETA_GAMMA) 1.35f else 1.0f) *
            (if (rp.enabled && rp.evdevZeroSlopPoll) 1.40f else 1.0f) *
            (if (phaseLeadActive) 1.18f else 1.0f)

        val effGMid = (config.gMid * stabScale * rootLiftMult).coerceIn(0.50f, 55.00f)
        val effBreakBoost = when {
            hs.enabled && hs.smoothFirstShotRamp -> (config.breakBoost * 0.45f).coerceIn(0.10f, 2.20f)
            rp.enabled -> (config.breakBoost * (1.0f + 0.24f * rpPower)).coerceIn(0.10f, 10.00f)
            else -> config.breakBoost
        }
        val effBrakeGain = (config.brakeGain * stabScale * rootLiftMult).coerceIn(0.30f, 90.00f)
        val effCushionGain = (d.cushionGain * stabScale * rootLiftMult).coerceIn(0.35f, 100.00f)
        val effSustainGain = (config.sustainUpGain * stabScale * rootLiftMult).coerceIn(0.60f, 120.00f)
        val effSustainClamp = (d.sustainUpClamp * stabScale * rootLiftMult).coerceIn(0.60f, 120.00f)
        val effGainYBase = (d.gainYBase * stabScale * rootLiftMult).coerceIn(0.50f, 55.00f)
        val effGainYMax = when {
            hs.enabled -> min(d.gainYMax * stabScale, 28.00f).coerceAtLeast(effSustainGain + 2.0f)
            rp.enabled -> max(d.gainYMax, effSustainGain * 1.45f).coerceAtMost(140.00f)
            else -> d.gainYMax
        }
        val effDriveCap = if (hs.enabled) {
            min(config.driveCapMax, effGainYMax + 4.0f)
        } else max(config.driveCapMax, effGainYMax + 2.0f)
        val effDownBoost = if (hs.enabled && hs.limitReversalWhileFiring) {
            config.downBoostMax.coerceAtMost(14.00f)
        } else config.downBoostMax
        val effGainYDown = if (hs.enabled && hs.limitReversalWhileFiring) {
            d.gainYDown.coerceAtMost(10.00f)
        } else d.gainYDown

        val effKSlope = (d.kSlope + 0.22f * crFactor + baseSlopeBonus + 0.35f * rpPower).coerceAtMost(5.00f)
        val effLeadGain = (d.leadGain + 0.55f * rpPower + if (phaseLeadActive) 0.32f else 0f).coerceAtMost(6.00f)
        val effLeadMax = (d.leadMax + 0.35f * crFactor + luGreLeadBonus + 0.50f * rpPower + if (phaseLeadActive) 0.25f else 0f).coerceAtMost(6.50f)
        val effCushionFar = if (adaptiveActive) (d.cushionPxFar * 0.78f).coerceIn(95f, 900f) else d.cushionPxFar
        val baseCushionClose = if (cr.enabled) (d.cushionPxClose + cr.snapKickPx * 0.85f).coerceAtMost(1400f) else d.cushionPxClose
        val effCushionClose = if (adaptiveActive) (baseCushionClose * 1.10f).coerceAtMost(1450f) else baseCushionClose
        val effHeadFar = if (adaptiveActive) (d.headPxFar * 0.80f).coerceIn(150f, 1200f) else d.headPxFar
        val effHeadClose = if (adaptiveActive) {
            val closeMult = if (closeGuardActive) 1.04f else 1.12f
            (d.headPxClose * closeMult).coerceAtMost(1650f)
        } else d.headPxClose
        val effVelLow = if (rp.enabled && rp.evdevZeroSlopPoll) {
            1f
        } else {
            (d.velLowPx * (1f - 0.18f * crFactor.coerceAtMost(3.0f)) *
                if (sel.f1BreakAlgo == F1BreakAlgo.LUGRE_DYNAMIC) 0.75f else 1f).coerceAtLeast(1f)
        }
        val effVelHigh = (d.velHighPx * (1f - 0.14f * crFactor.coerceAtMost(3.0f)) *
            if (rp.enabled && rp.evdevZeroSlopPoll) 0.82f else 1f).coerceAtLeast(45f)
        val effEuroCutoff = (config.euroMinCutoff * filterCutoffMult).coerceIn(1.5f, 50.0f)
        val effEuroBeta = (config.euroBeta * filterBetaMult).coerceIn(0.05f, 4.50f)
        val effAutoTilt = d.autoTilt || (rp.enabled && rp.autoTiltComp)
        val effTiltDeg = if (rp.enabled && rp.autoTiltComp) rp.tiltCompDeg.coerceIn(0f, 14f) else d.tiltDeg
        val effPressureGain = if (rp.enabled && rp.pressureBoost) {
            max(d.pressureGain, rp.pressureGainLevel).coerceIn(0f, 1.20f)
        } else d.pressureGain
        val effCorridorXDamp = if (rp.enabled && rp.verticalCorridorLock) {
            min(config.corridorXDamp, (0.58f - 0.16f * rpPower)).coerceIn(0.38f, 0.85f)
        } else config.corridorXDamp
        val effSustainDownDamp = if (rp.enabled && rp.antiChestDropLock) {
            min(d.sustainDownDamp, (0.28f - 0.08f * rpPower)).coerceIn(0.16f, 0.35f)
        } else d.sustainDownDamp
        val effConePower = if (rp.enabled) {
            min(d.conePower, 0.10f).coerceAtLeast(0.05f)
        } else d.conePower
        val effSustainDelay = if (rp.enabled && rp.evdevZeroSlopPoll) min(d.sustainDelayS, 0.01f) else d.sustainDelayS

        return listOf(
            "fire_x_min" to fmt(bounds[0], 3),
            "fire_x_max" to fmt(bounds[1], 3),
            "fire_y_min" to fmt(bounds[2], 3),
            "fire_y_max" to fmt(bounds[3], 3),
            "zone_x_min" to fmt(d.zoneXMin),
            "gain_x" to fmt(d.gainX),
            "gain_y_down" to fmt(effGainYDown),
            "down_boost_max" to fmt(effDownBoost),
            "strafe_mode" to if (config.strafeMode) "1" else "0",
            "strafe_x_boost" to fmt(config.strafeXBoost),
            "opt_drive_cap" to optDriveCap.toString(),
            "drive_cap_max" to fmt(effDriveCap),
            "opt_soft_brake" to optSoftBrake.toString(),
            "opt_vel_corridor" to optVelCorridor.toString(),
            "euro_min_cutoff" to fmt(effEuroCutoff, 1),
            "euro_beta" to fmt(effEuroBeta),
            "tilt_deg" to fmt(effTiltDeg, 1),
            "auto_tilt" to if (effAutoTilt) "1" else "0",
            "g_mid" to fmt(effGMid),
            "motivity" to fmt(config.syncMotivity),
            "k_slope" to fmt(effKSlope),
            "v_mid" to fmt(config.syncSpeed, 0),
            "lead_gain" to fmt(effLeadGain),
            "lead_max" to fmt(effLeadMax),
            "break_boost" to fmt(effBreakBoost),
            "break_px" to fmt(d.breakPx, 1),
            "j_unhook_px" to fmt(d.jUnhookPx, 1),
            "j_span_px" to fmt(d.jSpanPx, 1),
            "pressure_gain" to fmt(effPressureGain),
            "cushion_px_far" to fmt(effCushionFar, 1),
            "cushion_px_close" to fmt(effCushionClose, 1),
            "cushion_gain" to fmt(effCushionGain),
            "head_px_far" to fmt(effHeadFar, 1),
            "head_px_close" to fmt(effHeadClose, 1),
            "brake_ratio" to fmt(slidingBrakeRatio),
            "brake_gain" to fmt(effBrakeGain),
            "brake_min_out_px" to fmt(d.brakeMinOutPx, 1),
            "cone_power" to fmt(effConePower),
            "corridor_x_damp" to fmt(effCorridorXDamp),
            "sustain_delay_s" to fmt(effSustainDelay),
            "sustain_up_gain" to fmt(effSustainGain),
            "sustain_up_clamp" to fmt(effSustainClamp),
            "sustain_down_damp" to fmt(effSustainDownDamp),
            "sustain_x_micro" to fmt(d.sustainXMicro),
            "sustain_x_gain" to fmt(d.sustainXGain),
            "sustain_escape_px" to fmt(d.sustainEscapePx, 0),
            "cam_gain_low" to fmt(d.camGainLow),
            "cam_gain_high" to fmt(config.camGainHigh),
            "cam_y_low" to fmt(d.camYLow),
            "cam_y_high" to fmt(config.camGainHigh),
            "cam_v_mid" to fmt(d.camVMid, 0),
            "cam_euro_cutoff" to fmt(d.camEuroCutoff, 1),
            "cam_euro_beta" to fmt(d.camEuroBeta),
            "gain_y_base" to fmt(effGainYBase),
            "gain_y_max" to fmt(effGainYMax),
            "vel_low_px" to fmt(effVelLow, 0),
            "vel_high_px" to fmt(effVelHigh, 0)
        )
    }

    fun generateConfText(config: EngineConfig): String {
        val sb = StringBuilder()
        val sel = config.formulaSelection
        val rpTag = if (config.rootHeadshotPro.enabled) " | ROOT-APEX ${(config.rootHeadshotPro.headPowerLevel * 100f).toInt()}%" else ""
        sb.appendLine("# TouchSwitch Cockpit Pro (by @nhatday05) — /data/adb/touch_accel.conf")
        sb.appendLine("# Khớp 100% 59 khóa thật · Công Thức Thống Nhất + 2X Độc Lập$rpTag · ${sel.baseCurveAlgo.shortTag} + ${sel.f1BreakAlgo.shortTag} + ${sel.sustainAlgo.shortTag}")
        sb.appendLine("enabled=${if (config.enabled) 1 else 0}")
        sb.appendLine("mode=${config.mode.key}")
        buildRealDaemonNumericPairs(config).forEach { (k, v) ->
            sb.appendLine("$k=$v")
        }
        return sb.toString().trimEnd()
    }

    fun generateShellCommand(config: EngineConfig, isRootMode: Boolean = true): String {
        val d = config.daemon
        val numericArgs = buildRealDaemonNumericPairs(config).joinToString(" ") { (k, v) -> "$k=$v" }
        val cmds = mutableListOf(
            "sh /data/adb/service.d/98-auto-dpi.sh preset ${config.mode.key}",
            "sh /data/adb/service.d/98-auto-dpi.sh tune $numericArgs",
            "sh /data/adb/service.d/98-auto-dpi.sh accel ${if (config.enabled) "on" else "off"}"
        )
        // targetDpi == 0 means KEEP STOCK DEVICE DPI (never force high DPI!)
        if (d.targetDpi in 320..640) {
            cmds += "sh /data/adb/service.d/98-auto-dpi.sh set com.garena.ffvn ${d.targetDpi}"
        } else if (isRootMode) {
            cmds += "wm density reset"
        }
        if (d.fps120) {
            cmds += "sh /data/adb/service.d/98-auto-dpi.sh fps 120"
        }
        // Only boost Android pointer_speed if user explicitly enabled it; otherwise keep stock (0)
        if (isRootMode && config.rootHeadshotPro.enabled && config.rootHeadshotPro.boostPointerSpeed) {
            cmds += "settings put system pointer_speed 7"
        }
        return cmds.joinToString(" && ")
    }

    /**
     * Complete 1-tap rollback command returning the device to 100% factory stock touch sensitivity,
     * stock pointer speed (0), and stock physical DPI (`wm density reset`).
     */
    fun generateStockResetCommand(isRootMode: Boolean): String = if (isRootMode) {
        listOf(
            "if [ -f /data/adb/service.d/98-auto-dpi.sh ]; then sh /data/adb/service.d/98-auto-dpi.sh accel off; sh /data/adb/service.d/98-auto-dpi.sh tune g_mid=1.00 gain_y_base=1.00 gain_x=1.00 gain_y_down=1.00 down_boost_max=1.00 break_boost=0.00 cushion_gain=1.00 brake_gain=1.00 sustain_up_gain=1.00 sustain_up_clamp=1.00 cam_gain_low=1.00 cam_gain_high=1.00 cam_y_low=1.00 cam_y_high=1.00 gain_y_max=1.50; fi",
            "wm density reset",
            "settings put system pointer_speed 0"
        ).joinToString(" && ")
    } else {
        buildString {
            appendLine("# Khôi phục 100% DPI & Tốc độ con trỏ gốc của máy (ADB / Shizuku):")
            appendLine("adb shell wm density reset")
            append("adb shell settings put system pointer_speed 0")
        }
    }

    fun fmt(value: Float, decimals: Int = 2): String =
        String.format(Locale.US, "%.${decimals}f", value)
}

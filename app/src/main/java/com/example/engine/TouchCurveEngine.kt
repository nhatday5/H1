package com.example.engine

import com.example.model.ConflictSeverity
import com.example.model.ConflictWarning
import com.example.model.CustomModuleId
import com.example.model.DualGateEvaluation
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.GainSample
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

object TouchCurveEngine {

    // Redmi Turbo 3 (peridot) landscape reference resolution
    const val REF_LANDSCAPE_W = 2712
    const val REF_LANDSCAPE_H = 1220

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
                detail = "Trong auto_touch_accel, giá trị < 0.35 khóa trôi ngược xuống ngực lúc sấy liên hoàn (kéo mạnh >${d.sustainEscapePx.toInt()}px vẫn thoát đặt keo ngay)."
            )
        }

        if (config.strafeMode && d.conePower > 0.90f) {
            warnings += ConflictWarning(
                id = "daemon_cone_power_high",
                severity = ConflictSeverity.WARNING,
                title = "cone_power (${fmt(d.conePower)}) làm tụt lực kéo chéo địch chạy",
                detail = "Hạ cone_power về 0.25–0.45 để kéo chéo theo địch đang chạy không bị tụt lực lên đầu."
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
            config.driveCapMax < 16.0f
        ) {
            warnings += ConflictWarning(
                id = "close_range_cap_clip",
                severity = ConflictSeverity.WARNING,
                title = "Trần lực drive_cap_max (${fmt(config.driveCapMax)}x) đang bóp Kéo Tầm Gần",
                detail = "Khi bật Kéo Tầm Gần Vào Đầu, hãy nâng drive_cap_max >= 24.0x hoặc tắt CAP_CORRIDOR để không cắt xung phá ngực."
            )
        }

        return warnings
    }

    /**
     * Evaluates Dual Gate + Real-Combat Valley-Pivot J-Drag (DOWN/DIAG -> UP) +
     * Turbo Continuous Peak-Reversal Gloo Wall (UP -> DOWN without lifting) +
     * Scope Headshot Mode state.
     */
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

        // 1. Continuous Peak-Reversal Gloo Wall (UP first >= 22px -> reverse DOWN without lifting)
        val isContinuousReversal = config.enabled &&
            gg.glooReversalEnabled &&
            peakUpPx >= 22f &&
            dropFromPeakPx >= gg.glooReversalPx &&
            instDownVelPxS >= gg.glooReversalVelPxS

        // 2. Real-Combat Valley-Pivot J-Drag (dip DOWN/DIAG >= 6px -> hook UP >= 10px)
        val isJDragHook = !isContinuousReversal &&
            inFireZone &&
            valleyDownPx >= 6f &&
            hookUpPx >= 10f

        // Effective upward vector uses Valley Pivot for J-Drag, or raw start->curr for straight drags
        val effDx = if (isJDragHook) hookDxPx else dxPx
        val effUp = if (isJDragHook) hookUpPx else -dyPx
        val effTravel = hypot(effDx, effUp)

        // 3. Direct downward Gloo swipe (only if NOT hooking upward in a J-Drag)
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
            // Zero-Gate 1.2px Scope Trigger: bypass 16px/210px/s delay & widen cone to 68 deg for sprinting enemies!
            isZeroGateScope -> (effUp >= 1.2f && angleFromUpDeg <= max(effectiveCone, 68f)) ||
                (abs(effDx) >= 4f && effUp >= 0.8f && angleFromUpDeg <= 72f)
            else -> effTravel >= gg.minTravelPx &&
                velocityPxS >= gg.minVelocityPxS &&
                effUp > 0f &&
                angleFromUpDeg <= effectiveCone
        }

        val dualActive = config.enabled && inFireZone && gesturePassed
        val isScopeShot = dualActive && config.scopeConfig.enabled && scopeActive

        val statusLabel = when {
            !config.enabled -> "Engine đang tạm dừng"
            isContinuousReversal -> "TURBO KEO LIÊN HOÀN · Tụt ${dropFromPeakPx.toInt()}px (${instDownVelPxS.toInt()} px/s)"
            isDirectGlooDown -> "KÉO KEO XUỐNG SIÊU TỐC · Bỏ qua nhẹ tâm"
            !inFireZone -> "Trượt ĐK1: Chạm ngoài Vùng Nút Bắn (Xoay cam thường)"
            isZeroGateScope && !gesturePassed -> "ỐNG NGẮM 0-LAG: Nhích lên ≥1.2px (thẳng hoặc chéo) là xả xung phá ngực!"
            !gesturePassed && effTravel < gg.minTravelPx -> "Trượt ĐK2: Quãng vuốt ngắn hơn ${gg.minTravelPx.toInt()}px"
            !gesturePassed && velocityPxS < gg.minVelocityPxS -> "Trượt ĐK2: Tốc độ chưa đạt ${gg.minVelocityPxS.toInt()} px/s"
            !gesturePassed -> "Trượt ĐK2: Góc kéo (${angleFromUpDeg.toInt()}°) ngoài hình nón ${effectiveCone.toInt()}°"
            isScopeShot && angleFromUpDeg > 12f -> "NGẮM v6 BÁM ĐỊCH CHẠY (${angleFromUpDeg.toInt()}°) · Bù nâng Y + Mở khóa lia ngang X!"
            isScopeShot && isZeroGateScope -> "NGẮM v6 0-LAG (${config.scopeConfig.rangePreset.label}) · Xả xung Stribeck phá ngực F1!"
            isScopeShot && isJDragHook -> "ỐNG NGẮM + J-DRAG · Phá ngực F1 → Khóa ngân sách đầu"
            isScopeShot -> "CHẾ ĐỘ BẮN ỐNG NGẮM v6 · Phá ngực F1 → Giữ đầu"
            isJDragHook -> "J-DRAG THỰC CHIẾN · Dời gốc đáy chữ J (${valleyDownPx.toInt()}px) → Móc đầu"
            else -> "KÍCH HOẠT NHẸ TÂM (Đạt cả 2 điều kiện)"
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
     * TouchSwitch v6.0 unified math engine:
     * - Zero-lag Turbo Gloo Reversal
     * - Scope v6.0: Stribeck-Ballistic F1 Chest-Break + Orthogonal Anti-Cosine Lift + Moving-Target X-Lead
     * - Valley-Pivot J-Drag + Moving-Target Diagonal Preservation + Bullet Timing Sync
     * - 5 Consolidated Zero-Overlap Custom Modules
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
        turnRateDeg: Float = 0f
    ): GainSample {
        if (!config.enabled) {
            return GainSample(1.0f, 1.0f, "Tắt")
        }

        // 1. ZERO-LAG TURBO GLOO REVERSAL (Instant full boost on very first downward sample — 100% isolated from Close-Range)
        if (isContinuousReversal) {
            val revGain = (config.downBoostMax * config.gestureGate.glooReversalMult)
                .coerceIn(1.50f, 240.00f)
            return GainSample(revGain, 1.0f, "Turbo Keo (0-lag)")
        }
        if (isDownwardGloo) {
            val downFactor = (0.85f + 0.15f * (velocityPxS / 420f).coerceIn(0f, 1f))
            val dnGain = (config.downBoostMax * downFactor).coerceIn(1.20f, 160.00f)
            return GainSample(dnGain, 1.0f, "Keo nhanh (Down)")
        }

        val isCustom = config.mode == EngineMode.CUSTOM
        val hasSyncTanh = isCustom && CustomModuleId.SYNC_TANH in config.activeModules
        val hasHeadBrakePro = isCustom && CustomModuleId.HEAD_BRAKE_PRO in config.activeModules
        val hasJDragSync = isCustom && CustomModuleId.JDRAG_BULLET_SYNC in config.activeModules
        val hasCapCorridor = isCustom && CustomModuleId.CAP_CORRIDOR in config.activeModules

        val absAngle = abs(angleDeg).coerceIn(0f, 85f)
        val rad = Math.toRadians(absAngle.toDouble())
        val lateralVelPxS = velocityPxS * sin(rad).toFloat()

        // 2. SCOPE v6.0: STRIBECK-BALLISTIC F1 CHEST-BREAK + ORTHOGONAL MOVING-TARGET VECTOR TRACKING
        if (isScopeShot) {
            val sc = config.scopeConfig
            val jBoost = if (isJDragHook) (1f + (config.jdragValleyBoost - 1f) * 0.60f) else 1f
            val safeDeltaIn = deltaUpPx.coerceAtLeast(1.2f)
            val expP = sc.subLinearExp.coerceIn(0.45f, 1.00f)

            // Sub-linear micro-lift: magnifies tiny 1..4px initial thumb motion so Bullet #1 breaks chest stiction
            val subLinearRatio = (safeDeltaIn / 4.2f).pow(expP - 1f).coerceIn(0.85f, 2.35f)

            // Tight Ballistic Stribeck Kick: delivers ~75% of additive impulse in first 0..20ms (2-3 frames)
            val lambdaPx = (sc.breakPx * 0.25f).coerceIn(10f, 18f)
            val rawAdditiveKick = sc.stictionKickPx * exp((-travelPx / lambdaPx).toDouble()).toFloat()
            val f1WindowMult = if (elapsedMs <= 28L || travelPx <= 20f) {
                1.0f
            } else {
                exp((-(travelPx - 20f) / 18f).toDouble()).toFloat()
            }
            val kickGainContrib = ((rawAdditiveKick / (safeDeltaIn * 1.45f)) * f1WindowMult).coerceAtMost(7.5f)

            // Derivative phase-lead kick in first 35ms (eliminates static thumb startup lag)
            val accelJump = (safeDeltaIn - prevDeltaUpPx.coerceAtLeast(0f)).coerceAtLeast(0f)
            val derivFactor = if (elapsedMs <= 35L) {
                sc.derivKick * (accelJump / 3.2f).coerceIn(0f, 1.8f)
            } else 0f

            // Orthogonal Anti-Cosine Lift Compensation: preserves full vertical chest->head climb on diagonal drags!
            val cosTheta = cos(rad).toFloat().coerceAtLeast(0.45f)
            val diagYLift = if (absAngle <= 60f) {
                (1f / cosTheta).pow(sc.diagYComp.coerceIn(0f, 1f)).coerceIn(1.0f, 1.55f)
            } else {
                val maxLift = (1f / 0.50f).pow(sc.diagYComp.coerceIn(0f, 1f)).coerceIn(1.0f, 1.55f)
                val taper = ((absAngle - 60f) / 25f).coerceIn(0f, 1f)
                maxLift + (0.75f - maxLift) * taper
            }

            // Integrated upward output displacement (1220p budget: 215..680px)
            val estOutUpPx = if (cumulativeOutUpPx >= 0f) {
                cumulativeOutUpPx
            } else {
                val integratedKick = sc.stictionKickPx * (1f - exp((-travelPx / lambdaPx).toDouble()).toFloat())
                val climbPart = travelPx * sc.baseGain * sc.breakBoost * 0.92f
                integratedKick + climbPart
            }

            val budgetPx = sc.headBudgetPx.coerceAtLeast(120f)
            val uBudget = (estOutUpPx / budgetPx).coerceAtLeast(0f)
            val uTravel = (travelPx / sc.breakPx.coerceAtLeast(24f)).coerceAtLeast(0f)
            val uEffective = max(uBudget, uTravel * 0.80f)
            val budgetProgress = uBudget.coerceIn(0f, 1f)

            // C-infinity Logistic Sigmoid transition: ballistic F1 breakaway -> silky hydraulic head settle
            val climbWeight = (1.0 / (1.0 + exp(6.0 * (uEffective - 0.88)))).toFloat()

            val climbTorque = (sc.baseGain * sc.breakBoost * subLinearRatio + kickGainContrib + derivFactor) * jBoost * diagYLift
            // Inverse-velocity anti-heavy assist for Scope Bullets #2-#8 when thumb slows down
            val scopeSlowBoost = (320f / velocityPxS.coerceAtLeast(110f)).pow(0.30f).coerceIn(1.0f, 1.40f)
            var holdTarget = min(sc.baseGain * sc.headBrake * scopeSlowBoost, sc.afterCap).coerceAtLeast(1.35f)
            if (hasHeadBrakePro && isDecelerating) {
                holdTarget *= (1f - config.headLockStrength * 0.25f)
            }

            val blendedGain = holdTarget + (climbTorque - holdTarget) * climbWeight
            val finalGainY = if (uBudget >= 1.15f) {
                min(blendedGain, sc.afterCap).coerceIn(1.20f, 90.00f)
            } else {
                blendedGain.coerceIn(1.35f, 120.00f)
            }

            // Adaptive Moving-Target X-Lead + Curvature Arc Boost (decoupled from Y budget so X tracks freely at head height!)
            val isStraightMicro = absAngle <= 9f && lateralVelPxS < 130f
            val scopeGainX = if (isStraightMicro) {
                sc.xRailDamp.coerceIn(0.25f, 0.90f)
            } else {
                val angleDrive = (absAngle - 8f).coerceAtLeast(0f) / 18f
                val velDrive = (lateralVelPxS - 110f).coerceAtLeast(0f) / 340f
                val moveWeight = tanh((angleDrive + velDrive).toDouble()).toFloat().coerceIn(0f, 1f)
                val strafeBonus = if (config.strafeMode) (1f + (config.strafeXBoost - 1f) * 0.55f) else 1.0f
                val arcLead = 1f + 0.32f * (abs(turnRateDeg) / 28f).coerceIn(0f, 1f)
                val trackTargetX = (sc.baseGain * sc.movingTrackX * strafeBonus * arcLead).coerceIn(1.40f, 20.00f)
                sc.xRailDamp + (trackTargetX - sc.xRailDamp) * moveWeight
            }

            val effectiveKickPx = rawAdditiveKick * climbWeight
            val phaseLabel = when {
                uBudget < 0.72f && !isStraightMicro -> "Ngắm · Phá + Bám chéo"
                uBudget < 0.72f -> "Ngắm · Phá ngực F1"
                uBudget < 1.05f -> "Ngắm · Hạ êm vào đầu"
                !isStraightMicro -> "Ngắm · Giữ đầu + Lia X"
                else -> "Ngắm · Đầm tay giữ đầu"
            }

            return GainSample(
                gainY = finalGainY,
                gainX = scopeGainX,
                phaseLabel = phaseLabel,
                additiveKickPx = effectiveKickPx,
                scopeBudgetProgress = budgetProgress
            )
        }

        // 3. HIPFIRE / DAEMON KINEMATICS CURVE (synced with all real auto_touch_accel keys)
        val d = config.daemon
        val cosHip = cos(rad).toFloat().coerceAtLeast(0.45f)
        val effectiveConePower = d.conePower.coerceIn(0.05f, 2.50f)
        val coneFactor = when {
            (config.strafeMode || isJDragHook) && absAngle <= 58f -> {
                // Low cone_power (0.05..0.45) + mild secant compensation prevents diagonal chest-stall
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
        val vNorm = (vyEff / vMid).coerceIn(0.05f, 5.5f)

        val baseCurve: Float = if (hasSyncTanh) {
            val vSafe = vyEff.coerceAtLeast(15f)
            val motivity = config.syncMotivity.coerceAtLeast(1.05f)
            val smooth = config.syncSmooth.coerceIn(0.12f, 1.50f)
            val gamma = (0.5 / smooth).coerceIn(0.30, 4.20)
            val logRatio = ln((vSafe / vSyncSafe(vMid)).toDouble())
            val syncScale = exp(ln(motivity.toDouble()) * tanh(gamma * logRatio)).toFloat()
            config.gMid * syncScale
        } else {
            val kSlope = d.kSlope.coerceIn(0.60f, 5.00f)
            config.gMid * (0.76f + 0.56f * (1f / (1f + exp((-kSlope * (vNorm - 1.0f)).toDouble()))).toFloat())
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

        // 3b. CONFLICT-FREE CLOSE-RANGE FIRST-BULLET STRIKE (Stribeck-Jerk F1 · 100% Isolated from Scope 2X/4X & Gloo Down)
        val cr = config.closeRange
        val crVelGate = smoothstep(cr.velMinPxS * 0.80f, cr.velMinPxS * 1.45f, vyEff)
        val crDistGate = 1f - smoothstep(cr.punchPx * 0.45f, cr.punchPx, travelPx)
        val crTimeGate = 1f - smoothstep(70f, 130f, elapsedMs.toFloat())
        val crWeight = if (cr.enabled) (crVelGate * crDistGate * crTimeGate) else 0f

        // Frame-0/1 First-Bullet Jerk & Sub-Linear Stiction Shatter:
        // Fires inside bullet-1 release window (0..shotDelayMs, 0..32px) when thumb launches briskly (>= 0.80*velMin)
        // so Bullet #1 breaks close-range chest magnet BEFORE leaving the barrel, while staying 0% on slow far pulls!
        val f1WindowMs = config.shotDelayMs.coerceIn(32f, 80f)
        val f1TimeGate = 1f - smoothstep(f1WindowMs * 0.55f, f1WindowMs * 1.25f, elapsedMs.toFloat())
        val f1DistGate = 1f - smoothstep(14f, (cr.punchPx * 0.55f).coerceAtLeast(28f), travelPx)
        val f1AccelJump = (deltaUpPx.coerceAtLeast(0f) - prevDeltaUpPx.coerceAtLeast(0f)).coerceAtLeast(0f)
        val f1JerkSignal = if (cr.enabled && crVelGate > 0.02f) {
            max(crVelGate, smoothstep(0.8f, 3.0f, f1AccelJump) * smoothstep(cr.velMinPxS * 0.78f, cr.velMinPxS * 1.05f, vyEff))
        } else 0f
        val f1Weight = if (cr.enabled) (f1JerkSignal * f1TimeGate * f1DistGate).coerceIn(0f, 1f) else 0f
        val safeF1Delta = deltaUpPx.coerceAtLeast(1.2f)
        val f1SubLinearLift = if (f1Weight > 0.05f) {
            1f + (((safeF1Delta / 4.2f).pow(-0.26f).coerceIn(1.0f, 1.42f)) - 1f) * f1Weight
        } else 1f
        val f1JerkMult = 1f + (cr.f1JerkBoost.coerceIn(1.0f, 8.0f) - 1f) * 0.68f * f1Weight

        val crMult = (1f + (cr.boostMult - 1f) * 0.80f * crWeight) * f1JerkMult * f1SubLinearLift
        // Dominant-envelope blending with J-Drag so both NEVER double-stack into sky overshoot
        val punchEnvelope = if (isJDragHook && (crWeight > 0.05f || f1Weight > 0.05f)) {
            val dominant = max(jDragMult, crMult)
            val minor = min(jDragMult, crMult)
            dominant * (1f + (minor - 1f) * 0.25f)
        } else {
            jDragMult * crMult
        }
        val crKickPx = if (crWeight > 0.02f || f1Weight > 0.02f) {
            val lambdaCr = (cr.punchPx * 0.34f).coerceAtLeast(12f)
            val effectiveKickWeight = max(crWeight, f1Weight)
            cr.snapKickPx * effectiveKickWeight * exp((-travelPx / lambdaCr).toDouble()).toFloat()
        } else 0f
        // Immediate ballistic torque contribution on Bullet #1 micro-frames (0..26px)
        val f1KickTorqueBonus = if (f1Weight > 0.05f) {
            (crKickPx / (safeF1Delta * 3.8f)).coerceAtMost(12.0f) * f1Weight
        } else 0f

        // Gentle head settle transition right after close-range punch finishes (never affects slow-thumb sustain!)
        val crSettleWindow = if (cr.enabled && crVelGate > 0.30f && travelPx > cr.punchPx * 0.78f && travelPx < cr.punchPx * 1.45f) {
            val rise = smoothstep(cr.punchPx * 0.78f, cr.punchPx * 1.02f, travelPx)
            val fall = 1f - smoothstep(cr.punchPx * 1.15f, cr.punchPx * 1.45f, travelPx)
            (rise * fall * crVelGate).coerceIn(0f, 1f)
        } else 0f
        val crSettleMult = 1f - (1f - cr.settleDamp.coerceIn(0.55f, 1.0f)) * crSettleWindow

        val leadMult = 1f + d.leadGain.coerceIn(0f, 12.0f) * (if (inFirstBulletWindow) 0.20f else 0.09f)

        val sustainTriggerMs = (d.sustainDelayS * 1000f).toLong().coerceAtLeast(10L)
        val inSustainWindow = elapsedMs >= sustainTriggerMs && travelPx >= breakPx * 0.45f

        var phaseLabel: String
        var gainY: Float = when {
            travelPx < breakPx || (hasJDragSync && inFirstBulletWindow && travelPx < breakPx * 1.35f) -> {
                phaseLabel = when {
                    f1Weight >= 0.30f && isJDragHook -> "Viên 1 Tầm Gần + J-Drag"
                    f1Weight >= 0.30f -> "Viên 1 Tầm Gần · Phá ngực F1"
                    crWeight >= 0.25f && isJDragHook -> "Tầm Gần + J-Drag · Không chồng xung"
                    crWeight >= 0.25f -> "Tầm Gần · Phá ngực vào đầu"
                    isJDragHook -> "Pha 1 · J-Drag Bật đầu"
                    else -> "Pha 1 · Phá ngực"
                }
                val syncLead = if (hasJDragSync) 1.08f else 1.0f
                (baseCurve * (1f + config.breakBoost) * syncLead * leadMult * punchEnvelope + f1KickTorqueBonus) * coneFactor
            }
            !inSustainWindow && travelPx < d.cushionPxFar.coerceAtLeast(breakPx + 10f) -> {
                phaseLabel = if (crWeight >= 0.25f) "Tầm Gần · Nối đà lên đầu" else "Pha 2a · Cầu đẩy viên 1→2"
                // Zero-drop bridge: cushion_gain >= 1.5 acts as an anti-heavy booster so Bullet #2 never stalls!
                val bridgeGain = max(baseCurve, d.cushionGain.coerceIn(0.35f, 120.0f) * 1.30f)
                bridgeGain * crMult * crSettleMult * coneFactor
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
                max(baseCurve, brakeMult * 1.25f) * crSettleMult * coneFactor
            }
            else -> {
                phaseLabel = "Pha 3 · Bù lực nghịch đảo viên 2–15"
                // Inverse-Velocity Constant-Output Torque:
                // When thumb slows from 540 px/s -> 95 px/s mid-spray, gain automatically scales UP inversely
                // so actual crosshair climb velocity (v_thumb * gainY) stays ultra-light on Bullets #2-#15!
                val invVelBoost = (540f / vyEff.coerceAtLeast(95f)).pow(0.46f).coerceIn(1.0f, 2.35f)
                val rawSustain = config.sustainUpGain * invVelBoost
                val clampCeiling = max(d.sustainUpClamp.coerceAtLeast(0.50f) * 1.75f, config.sustainUpGain * 1.30f)
                val boostedSustain = min(rawSustain, clampCeiling)
                max(baseCurve, boostedSustain) * crSettleMult * coneFactor
            }
        }

        if (hasCapCorridor) {
            gainY = min(gainY, max(config.driveCapMax, d.gainYMax))
        }

        val hipStraightMicro = absAngle < 10f && lateralVelPxS < 130f
        val gainX = if (hipStraightMicro) {
            if (hasCapCorridor && d.optVelCorridor) config.corridorXDamp else d.gainX.coerceIn(0.50f, 12.00f)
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

        return GainSample(
            gainY = gainY.coerceIn(0.40f, 5000.0f),
            gainX = gainX.coerceIn(0.35f, 20.00f),
            phaseLabel = phaseLabel,
            additiveKickPx = crKickPx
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
     * Plots Scope v6 Stribeck-Ballistic F1 Breakaway -> Smooth Sigmoid Hold across 0..100px drag travel.
     * Supports plotting both straight (0 deg) and moving-target diagonal (e.g. 38 deg) curves.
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
        val lambdaPx = (config.scopeConfig.breakPx * 0.25f).coerceIn(10f, 18f)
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
     * Exact 57 numeric keys in write_tconf order supported by /data/adb/auto_touch_accel
     * and validated by /data/adb/service.d/98-auto-dpi.sh `tune` (values strictly match [0-9.-]).
     */
    fun buildRealDaemonNumericPairs(config: EngineConfig): List<Pair<String, String>> {
        val d = config.daemon
        val bounds = computeFireBounds(config)
        val optDriveCap = if (d.optDriveCap || (config.mode == EngineMode.CUSTOM && CustomModuleId.CAP_CORRIDOR in config.activeModules)) 1 else 0
        val optSoftBrake = if (d.optSoftBrake || (config.mode == EngineMode.CUSTOM && CustomModuleId.HEAD_BRAKE_PRO in config.activeModules)) 1 else 0
        val optVelCorridor = if (d.optVelCorridor) 1 else 0

        // Conflict-free Close-Range F1 modulation mapped ONLY onto non-slider daemon keys (preserves 100% 1:1 slider values & exact 59 keys)
        val cr = config.closeRange
        val crFactor = if (cr.enabled) {
            (((cr.boostMult - 1.0f) / 1.15f) + ((cr.f1JerkBoost - 1.0f) * 0.55f)).coerceIn(0f, 6.0f)
        } else 0f
        val effKSlope = (d.kSlope + 0.22f * crFactor).coerceAtMost(5.00f)
        val effLeadMax = (d.leadMax + 0.35f * crFactor).coerceAtMost(6.50f)
        val effCushionClose = if (cr.enabled) (d.cushionPxClose + cr.snapKickPx * 0.85f).coerceAtMost(1400f) else d.cushionPxClose
        val effVelLow = (d.velLowPx * (1f - 0.18f * crFactor.coerceAtMost(3.0f))).coerceAtLeast(1f)
        val effVelHigh = (d.velHighPx * (1f - 0.14f * crFactor.coerceAtMost(3.0f))).coerceAtLeast(45f)

        return listOf(
            "fire_x_min" to fmt(bounds[0], 3),
            "fire_x_max" to fmt(bounds[1], 3),
            "fire_y_min" to fmt(bounds[2], 3),
            "fire_y_max" to fmt(bounds[3], 3),
            "zone_x_min" to fmt(d.zoneXMin),
            "gain_x" to fmt(d.gainX),
            "gain_y_down" to fmt(d.gainYDown),
            "down_boost_max" to fmt(config.downBoostMax),
            "strafe_mode" to if (config.strafeMode) "1" else "0",
            "strafe_x_boost" to fmt(config.strafeXBoost),
            "opt_drive_cap" to optDriveCap.toString(),
            "drive_cap_max" to fmt(config.driveCapMax),
            "opt_soft_brake" to optSoftBrake.toString(),
            "opt_vel_corridor" to optVelCorridor.toString(),
            "euro_min_cutoff" to fmt(config.euroMinCutoff, 1),
            "euro_beta" to fmt(config.euroBeta),
            "tilt_deg" to fmt(d.tiltDeg, 1),
            "auto_tilt" to if (d.autoTilt) "1" else "0",
            "g_mid" to fmt(config.gMid),
            "motivity" to fmt(config.syncMotivity),
            "k_slope" to fmt(effKSlope),
            "v_mid" to fmt(config.syncSpeed, 0),
            "lead_gain" to fmt(d.leadGain),
            "lead_max" to fmt(effLeadMax),
            "break_boost" to fmt(config.breakBoost),
            "break_px" to fmt(d.breakPx, 1),
            "j_unhook_px" to fmt(d.jUnhookPx, 1),
            "j_span_px" to fmt(d.jSpanPx, 1),
            "pressure_gain" to fmt(d.pressureGain),
            "cushion_px_far" to fmt(d.cushionPxFar, 1),
            "cushion_px_close" to fmt(effCushionClose, 1),
            "cushion_gain" to fmt(d.cushionGain),
            "head_px_far" to fmt(d.headPxFar, 1),
            "head_px_close" to fmt(d.headPxClose, 1),
            "brake_ratio" to fmt(d.brakeRatio),
            "brake_gain" to fmt(config.brakeGain),
            "brake_min_out_px" to fmt(d.brakeMinOutPx, 1),
            "cone_power" to fmt(d.conePower),
            "corridor_x_damp" to fmt(config.corridorXDamp),
            "sustain_delay_s" to fmt(d.sustainDelayS),
            "sustain_up_gain" to fmt(config.sustainUpGain),
            "sustain_up_clamp" to fmt(d.sustainUpClamp),
            "sustain_down_damp" to fmt(d.sustainDownDamp),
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
            "gain_y_base" to fmt(d.gainYBase),
            "gain_y_max" to fmt(d.gainYMax),
            "vel_low_px" to fmt(effVelLow, 0),
            "vel_high_px" to fmt(effVelHigh, 0)
        )
    }

    /**
     * Generates /data/adb/touch_accel.conf with 100% EXACT 59 keys supported by
     * /data/adb/auto_touch_accel & /data/adb/service.d/98-auto-dpi.sh (write_tconf).
     */
    fun generateConfText(config: EngineConfig): String {
        val sb = StringBuilder()
        sb.appendLine("# TouchSwitch (bynhatday05) — /data/adb/touch_accel.conf")
        sb.appendLine("# Khớp 100% 59 khóa thật của auto_touch_accel (${config.daemon.activePreset.label})")
        sb.appendLine("enabled=${if (config.enabled) 1 else 0}")
        sb.appendLine("mode=${config.mode.key}")
        buildRealDaemonNumericPairs(config).forEach { (k, v) ->
            sb.appendLine("$k=$v")
        }
        return sb.toString().trimEnd()
    }

    /**
     * Generates the exact 1-line KernelSU root command for /data/adb/service.d/98-auto-dpi.sh:
     * 1. preset core|custom
     * 2. tune <57 strictly numeric k=v pairs matching [0-9.-]>
     * 3. accel on|off (starts/stops /data/adb/auto_touch_accel!)
     * 4. Optional DPI (set com.garena.ffvn <120..640>) & FPS (fps 120)
     */
    fun generateShellCommand(config: EngineConfig): String {
        val d = config.daemon
        val numericArgs = buildRealDaemonNumericPairs(config).joinToString(" ") { (k, v) -> "$k=$v" }
        val cmds = mutableListOf(
            "sh /data/adb/service.d/98-auto-dpi.sh preset ${config.mode.key}",
            "sh /data/adb/service.d/98-auto-dpi.sh tune $numericArgs",
            "sh /data/adb/service.d/98-auto-dpi.sh accel ${if (config.enabled) "on" else "off"}"
        )
        if (d.targetDpi in 120..640 && d.targetDpi != 480) {
            cmds += "sh /data/adb/service.d/98-auto-dpi.sh set com.garena.ffvn ${d.targetDpi}"
        }
        if (d.fps120) {
            cmds += "sh /data/adb/service.d/98-auto-dpi.sh fps 120"
        }
        return cmds.joinToString(" && ")
    }

    fun fmt(value: Float, decimals: Int = 2): String =
        String.format(Locale.US, "%.${decimals}f", value)
}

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

    fun evaluateConflicts(config: EngineConfig): List<ConflictWarning> {
        val warnings = mutableListOf<ConflictWarning>()
        val isCustom = config.mode == EngineMode.CUSTOM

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

        if (isCustom && config.strafeMode && CustomModuleId.CAP_CORRIDOR in config.activeModules) {
            warnings += ConflictWarning(
                id = "corridor_vs_strafe",
                severity = ConflictSeverity.INFO,
                title = "Corridor tự nới trục X khi bật Strafe Lead",
                detail = "Hành lang giữ trục X chỉ siết khi vuốt thẳng < 16°, còn kéo chéo địch chạy vẫn mở rộng theo strafe_x_boost."
            )
        }

        if (config.scopeConfig.enabled && config.scopeConfig.afterCap < config.scopeConfig.headBrake * 0.8f) {
            warnings += ConflictWarning(
                id = "scope_cap_tight",
                severity = ConflictSeverity.INFO,
                title = "Trần viên sau ống ngắm đang khóa rất chặt",
                detail = "scope_after_cap (${fmt(config.scopeConfig.afterCap)}x) sẽ kìm chặt viên 2–4 chống bay quá đầu."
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

        if (config.gestureGate.enabled && config.strafeMode && config.gestureGate.maxConeAngleDeg < 45f) {
            warnings += ConflictWarning(
                id = "narrow_cone_strafe",
                severity = ConflictSeverity.WARNING,
                title = "Góc lọc cử chỉ hơi hẹp cho Strafe Lead",
                detail = "Đang bật Kéo Chéo Địch Chạy nhưng góc lọc là ${config.gestureGate.maxConeAngleDeg.toInt()}°. Gợi ý >= 50°."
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
            // Zero-Gate 1px Scope Trigger: bypass 16px/210px/s delay so Bullet #1 breaks chest immediately!
            isZeroGateScope -> effUp >= 1.5f && angleFromUpDeg <= max(effectiveCone, 64f)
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
            isZeroGateScope && !gesturePassed -> "ỐNG NGẮM 0-LAG: Chỉ cần nhích lên ≥1.5px là xả xung phá ngực!"
            !gesturePassed && effTravel < gg.minTravelPx -> "Trượt ĐK2: Quãng vuốt ngắn hơn ${gg.minTravelPx.toInt()}px"
            !gesturePassed && velocityPxS < gg.minVelocityPxS -> "Trượt ĐK2: Tốc độ chưa đạt ${gg.minVelocityPxS.toInt()} px/s"
            !gesturePassed -> "Trượt ĐK2: Góc kéo (${angleFromUpDeg.toInt()}°) ngoài hình nón ${effectiveCone.toInt()}°"
            isScopeShot && isZeroGateScope -> "NGẮM 0-LAG (${config.scopeConfig.rangePreset.label}) · Xả xung phá ma sát ngực F1!"
            isScopeShot && isJDragHook -> "ỐNG NGẮM + J-DRAG · Phá ma sát ngực → Khóa ngân sách đầu"
            isScopeShot -> "CHẾ ĐỘ BẮN ỐNG NGẮM · Phá ngực F1 → Khóa ngân sách đầu"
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
     * TouchSwitch v5.0 unified math engine:
     * - Zero-lag Turbo Gloo Reversal
     * - 2-Stage Scope Headshot Formula (Chest-Break -> Anti-Overshoot Head-Clamp)
     * - Valley-Pivot J-Drag + Bullet Timing Window Sync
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
        cumulativeOutUpPx: Float = -1f
    ): GainSample {
        if (!config.enabled) {
            return GainSample(1.0f, 1.0f, "Tắt")
        }

        // 1. ZERO-LAG TURBO GLOO REVERSAL (Instant full boost on very first downward sample)
        if (isContinuousReversal) {
            val revGain = (config.downBoostMax * config.gestureGate.glooReversalMult)
                .coerceIn(1.50f, 8.00f)
            return GainSample(revGain, 1.0f, "Turbo Keo (0-lag)")
        }
        if (isDownwardGloo) {
            val downFactor = (0.85f + 0.15f * (velocityPxS / 420f).coerceIn(0f, 1f))
            val dnGain = (config.downBoostMax * downFactor).coerceIn(1.20f, 6.00f)
            return GainSample(dnGain, 1.0f, "Keo nhanh (Down)")
        }

        val isCustom = config.mode == EngineMode.CUSTOM
        val hasSyncTanh = isCustom && CustomModuleId.SYNC_TANH in config.activeModules
        val hasHeadBrakePro = isCustom && CustomModuleId.HEAD_BRAKE_PRO in config.activeModules
        val hasJDragSync = isCustom && CustomModuleId.JDRAG_BULLET_SYNC in config.activeModules
        val hasCapCorridor = isCustom && CustomModuleId.CAP_CORRIDOR in config.activeModules

        val absAngle = abs(angleDeg).coerceIn(0f, 85f)
        val rad = Math.toRadians(absAngle.toDouble())
        val conePower = if (config.strafeMode || isJDragHook) 0.72f else 1.55f
        val coneFactor = cos(rad).toFloat().coerceAtLeast(0.25f).pow(conePower)

        // 2. SCOPE RAIL-CLIMB + SMOOTH SIGMOID HOLD (1220p calibrated: NO early brake, NO cliff drop, X-Rail Lock)
        if (isScopeShot) {
            val sc = config.scopeConfig
            val jBoost = if (isJDragHook) (1f + (config.jdragValleyBoost - 1f) * 0.55f) else 1f
            val safeDeltaIn = deltaUpPx.coerceAtLeast(1.0f)
            val expP = sc.subLinearExp.coerceIn(0.50f, 1.00f)

            // Gentle sub-linear micro-lift: lightens tiny 1..5px initial drag without feeling twitchy
            val subLinearRatio = (safeDeltaIn / 4.5f).pow(expP - 1f).coerceIn(0.82f, 1.95f)

            // Smoothly distributed additive stiction kick over first ~26px (4-5 frames) to power through heavy chest magnet
            val lambdaPx = (sc.breakPx * 0.45f).coerceAtLeast(14f)
            val rawAdditiveKick = sc.stictionKickPx * exp((-travelPx / lambdaPx).toDouble()).toFloat()

            // Derivative phase-lead kick in first 35ms (bypasses 1€ filter lag)
            val accelJump = (safeDeltaIn - prevDeltaUpPx.coerceAtLeast(0f)).coerceAtLeast(0f)
            val derivFactor = if (elapsedMs <= 35L) {
                sc.derivKick * (accelJump / 4.0f).coerceIn(0f, 1.4f)
            } else 0f

            // Integrated upward output displacement (1220p budget: 165..310px)
            val estOutUpPx = if (cumulativeOutUpPx >= 0f) {
                cumulativeOutUpPx
            } else {
                val integratedKick = sc.stictionKickPx * (1f - exp((-travelPx / lambdaPx).toDouble()).toFloat())
                val climbPart = travelPx * sc.baseGain * sc.breakBoost * 0.85f
                integratedKick + climbPart
            }

            val budgetPx = sc.headBudgetPx.coerceAtLeast(100f)
            val uBudget = (estOutUpPx / budgetPx).coerceAtLeast(0f)
            val uTravel = (travelPx / sc.breakPx.coerceAtLeast(24f)).coerceAtLeast(0f)
            val uEffective = max(uBudget, uTravel * 0.85f)
            val budgetProgress = uBudget.coerceIn(0f, 1f)

            // C-infinity Logistic Sigmoid transition: steady climb through chest -> silky hydraulic settle on head!
            val climbWeight = (1.0 / (1.0 + exp(6.5 * (uEffective - 0.85)))).toFloat()

            val kickGainContrib = (rawAdditiveKick / (safeDeltaIn * 3.2f)).coerceAtMost(2.6f)
            val climbTorque = (sc.baseGain * sc.breakBoost * subLinearRatio + kickGainContrib + derivFactor) * jBoost * coneFactor
            var holdTarget = min(sc.baseGain * sc.headBrake, sc.afterCap).coerceAtLeast(0.85f)
            if (hasHeadBrakePro && isDecelerating) {
                holdTarget *= (1f - config.headLockStrength * 0.35f)
            }

            val blendedGain = holdTarget + (climbTorque - holdTarget) * climbWeight
            val finalGainY = if (uBudget >= 1.15f) {
                min(blendedGain, sc.afterCap).coerceIn(0.65f, 3.50f)
            } else {
                blendedGain.coerceIn(0.85f, 7.50f)
            }

            val effectiveKickPx = rawAdditiveKick * climbWeight
            val phaseLabel = when {
                uBudget < 0.72f -> "Ngắm · Leo ngực→đầu"
                uBudget < 1.05f -> "Ngắm · Hạ êm vào đầu"
                else -> "Ngắm · Đầm tay giữ đầu"
            }

            // Scope Vertical Rail Lock: strongly damp horizontal thumb wobble within ±20° so drag climbs dead-straight!
            val scopeGainX = if (absAngle <= 20f) {
                sc.xRailDamp.coerceIn(0.20f, 0.90f)
            } else {
                val diagMix = ((absAngle - 20f) / 35f).coerceIn(0f, 1f)
                val targetX = if (config.strafeMode) {
                    (sc.baseGain * 0.65f * config.strafeXBoost).coerceAtMost(3.0f)
                } else {
                    (sc.xRailDamp + 0.45f).coerceAtMost(1.20f)
                }
                sc.xRailDamp + (targetX - sc.xRailDamp) * diagMix
            }

            return GainSample(
                gainY = finalGainY,
                gainX = scopeGainX,
                phaseLabel = phaseLabel,
                additiveKickPx = effectiveKickPx,
                scopeBudgetProgress = budgetProgress
            )
        }

        // 3. HIPFIRE / STANDARD CURVE + 5 CONSOLIDATED MODULES
        val vyEff = if (config.strafeMode || isJDragHook) {
            velocityPxS * (0.86f + 0.14f * cos(rad).toFloat())
        } else {
            velocityPxS * cos(rad).toFloat().coerceAtLeast(0.25f)
        }

        val vMid = 760f
        val vNorm = (vyEff / vMid).coerceIn(0.05f, 3.2f)

        val baseCurve: Float = if (hasSyncTanh) {
            val vSafe = vyEff.coerceAtLeast(40f)
            val vSync = config.syncSpeed.coerceAtLeast(150f)
            val motivity = config.syncMotivity.coerceAtLeast(1.05f)
            val smooth = config.syncSmooth.coerceIn(0.15f, 1.50f)
            val gamma = (0.5 / smooth).coerceIn(0.30, 3.50)
            val logRatio = ln((vSafe / vSync).toDouble())
            val syncScale = exp(ln(motivity.toDouble()) * tanh(gamma * logRatio)).toFloat()
            config.gMid * syncScale
        } else {
            config.gMid * (0.72f + 0.56f * (1f / (1f + exp(-1.35 * (vNorm - 1.0f).toDouble()))).toFloat())
        }

        val headBandPx = if (hasHeadBrakePro) config.headBandWidth else 195f
        val breakPx = 32f
        val inFirstBulletWindow = elapsedMs <= config.shotDelayMs.toLong()
        val inHeadHoldWindow = elapsedMs > config.shotDelayMs.toLong() &&
            elapsedMs <= (config.shotDelayMs + config.headHoldMs).toLong()

        val jDragMult = if (isJDragHook) {
            if (hasJDragSync) config.jdragValleyBoost else (1f + (config.jdragValleyBoost - 1f) * 0.5f)
        } else 1f

        val phaseLabel: String
        var gainY: Float = when {
            travelPx < breakPx || (hasJDragSync && inFirstBulletWindow && travelPx < breakPx * 1.45f) -> {
                phaseLabel = if (isJDragHook) "Pha 1 · J-Drag Bật đầu" else "Pha 1 · Bật tâm"
                val syncLead = if (hasJDragSync) 1.12f else 1.0f
                baseCurve * (1f + config.breakBoost) * syncLead * jDragMult * coneFactor
            }
            travelPx < headBandPx * 0.65f || (hasJDragSync && inHeadHoldWindow) -> {
                phaseLabel = "Pha 2 · Ghìm vùng đầu"
                var brakeMult = config.brakeGain
                if (hasHeadBrakePro) {
                    // Consolidated Soft Brake + Decel Brake + Gaussian Head Viscous Band
                    val softBlend = brakeMult * 0.72f + 0.28f
                    val yHead = headBandPx * 0.48f
                    val sigma = (headBandPx * 0.22f).coerceAtLeast(24f)
                    val diff = (travelPx - yHead) / sigma
                    val gaussianBell = exp((-0.5 * diff * diff)).toFloat()
                    val decelFactor = if (isDecelerating) 1.0f else 0.45f
                    brakeMult = softBlend * (1f - config.headLockStrength * (0.55f * gaussianBell + 0.45f * decelFactor))
                }
                baseCurve * brakeMult * coneFactor
            }
            else -> {
                phaseLabel = "Pha 3 · Giữ bám"
                val sustainBoost = config.sustainUpGain * (0.82f + 0.18f * vNorm.coerceAtMost(1.5f))
                (baseCurve * 0.45f + sustainBoost * 0.55f) * coneFactor
            }
        }

        if (hasCapCorridor) {
            gainY = min(gainY, config.driveCapMax)
        }

        var gainX = 1.0f
        if (config.strafeMode && absAngle >= 16f) {
            val diagMix = ((absAngle - 16f) / 34f).coerceIn(0f, 1f)
            gainX = 1.0f + (config.strafeXBoost - 1.0f) * diagMix
        } else if (absAngle < 16f) {
            gainX = if (hasCapCorridor) config.corridorXDamp else 0.72f
        }

        return GainSample(
            gainY = gainY.coerceIn(0.40f, 5.80f),
            gainX = gainX.coerceIn(0.35f, 3.50f),
            phaseLabel = phaseLabel
        )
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
     * Plots Scope Headshot Frame-1 Stiction-Break -> Head-Budget Clamp across drag travel (0..100px):
     * integrates cumulative output displacement step-by-step to show the exact budget cutoff point.
     */
    fun generateScopeTravelCurve(config: EngineConfig, steps: Int = 32): List<Pair<Float, Float>> {
        val list = mutableListOf<Pair<Float, Float>>()
        var cumOutPx = 0f
        var prevStepPx = 0f
        val dPx = 100f / steps
        for (i in 0..steps) {
            val px = i * dPx
            val ms = (px * 1.9f).toLong().coerceAtLeast(8L)
            val deltaIn = if (i == 0) 2.0f else dPx
            val sample = sampleGainCurve(
                config = config,
                velocityPxS = 680f,
                angleDeg = 0f,
                travelPx = px,
                elapsedMs = ms,
                isScopeShot = true,
                deltaUpPx = deltaIn,
                prevDeltaUpPx = prevStepPx,
                cumulativeOutUpPx = cumOutPx
            )
            list += px to sample.gainY
            cumOutPx += dPx * sample.gainY
            prevStepPx = deltaIn
        }
        return list
    }

    fun generateConfText(config: EngineConfig): String {
        val sb = StringBuilder()
        sb.appendLine("# TouchSwitch v5.0 (bynhatday05) — touch_accel.conf")
        sb.appendLine("# 100% OS-level evdev->uinput + Dual Zone (Fire + 2X Scope) + Turbo Gloo + J-Drag")
        sb.appendLine("enabled=${if (config.enabled) 1 else 0}")
        sb.appendLine("mode=${config.mode.key}")
        sb.appendLine("weapon_preset=${config.weaponPreset.key}")
        sb.appendLine()
        sb.appendLine("# --- Core Baseline (13:57) + Turbo Down ---")
        sb.appendLine("g_mid=${fmt(config.gMid)}")
        sb.appendLine("break_boost=${fmt(config.breakBoost)}")
        sb.appendLine("brake_gain=${fmt(config.brakeGain)}")
        sb.appendLine("sustain_up_gain=${fmt(config.sustainUpGain)}")
        sb.appendLine("cam_gain_high=${fmt(config.camGainHigh)}")
        sb.appendLine("cam_y_high=${fmt(config.camGainHigh)}")
        sb.appendLine("down_boost_max=${fmt(config.downBoostMax)}")
        sb.appendLine()
        sb.appendLine("# --- Strafe / Diagonal Lead ---")
        sb.appendLine("strafe_mode=${if (config.strafeMode) 1 else 0}")
        sb.appendLine("strafe_x_boost=${fmt(config.strafeXBoost)}")
        sb.appendLine()
        sb.appendLine("# --- Fire Zone, Gesture Gate & Turbo Gloo Reversal (0-lag) ---")
        sb.appendLine("fire_zone_enabled=${if (config.fireZone.enabled) 1 else 0}")
        sb.appendLine("fire_zone_nx=${fmt(config.fireZone.centerX, 3)}")
        sb.appendLine("fire_zone_ny=${fmt(config.fireZone.centerY, 3)}")
        sb.appendLine("fire_zone_radius=${fmt(config.fireZone.radius, 3)}")
        sb.appendLine("fire_zone_rot=${config.fireZone.rotationDeg}")
        sb.appendLine("gate_enabled=${if (config.gestureGate.enabled) 1 else 0}")
        sb.appendLine("gate_min_vel=${config.gestureGate.minVelocityPxS.toInt()}")
        sb.appendLine("gate_min_travel=${config.gestureGate.minTravelPx.toInt()}")
        sb.appendLine("gate_max_cone_deg=${config.gestureGate.maxConeAngleDeg.toInt()}")
        sb.appendLine("gate_gloo_bypass=${if (config.gestureGate.glooDownBypass) 1 else 0}")
        sb.appendLine("gloo_reversal_enabled=${if (config.gestureGate.glooReversalEnabled) 1 else 0}")
        sb.appendLine("gloo_reversal_px=${config.gestureGate.glooReversalPx.toInt()}")
        sb.appendLine("gloo_reversal_vel=${config.gestureGate.glooReversalVelPxS.toInt()}")
        sb.appendLine("gloo_reversal_mult=${fmt(config.gestureGate.glooReversalMult)}")
        sb.appendLine()
        sb.appendLine("# --- Scope Headshot Mode (Frame-1 Stiction-Break -> Head-Budget Clamp) ---")
        sb.appendLine("scope_mode_enabled=${if (config.scopeConfig.enabled) 1 else 0}")
        sb.appendLine("scope_range_preset=${config.scopeConfig.rangePreset.key}")
        sb.appendLine("scope_zero_gate=${if (config.scopeConfig.zeroGateTrigger) 1 else 0}")
        sb.appendLine("scope_bypass_euro_ms=35")
        sb.appendLine("scope_zone_nx=${fmt(config.scopeConfig.zoneCenterX, 3)}")
        sb.appendLine("scope_zone_ny=${fmt(config.scopeConfig.zoneCenterY, 3)}")
        sb.appendLine("scope_zone_radius=${fmt(config.scopeConfig.zoneRadius, 3)}")
        sb.appendLine("scope_auto_off_on_gloo=${if (config.scopeConfig.autoOffOnGloo) 1 else 0}")
        sb.appendLine("scope_stiction_kick=${config.scopeConfig.stictionKickPx.toInt()}")
        sb.appendLine("scope_sublinear_exp=${fmt(config.scopeConfig.subLinearExp)}")
        sb.appendLine("scope_deriv_kick=${fmt(config.scopeConfig.derivKick)}")
        sb.appendLine("scope_head_budget_px=${config.scopeConfig.headBudgetPx.toInt()}")
        sb.appendLine("scope_x_rail=${fmt(config.scopeConfig.xRailDamp)}")
        sb.appendLine("scope_base_gain=${fmt(config.scopeConfig.baseGain)}")
        sb.appendLine("scope_break_boost=${fmt(config.scopeConfig.breakBoost)}")
        sb.appendLine("scope_break_px=${config.scopeConfig.breakPx.toInt()}")
        sb.appendLine("scope_head_brake=${fmt(config.scopeConfig.headBrake)}")
        sb.appendLine("scope_after_cap=${fmt(config.scopeConfig.afterCap)}")
        sb.appendLine("shot_delay_ms=${config.shotDelayMs.toInt()}")
        sb.appendLine("head_hold_ms=${config.headHoldMs.toInt()}")
        sb.appendLine("jdrag_valley_boost=${fmt(config.jdragValleyBoost)}")

        if (config.mode == EngineMode.CUSTOM && config.activeModules.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("# --- Custom Build Modules (5 Consolidated v5.0) ---")
            if (CustomModuleId.SYNC_TANH in config.activeModules) {
                sb.appendLine("opt_sync_tanh=1")
                sb.appendLine("sync_speed=${config.syncSpeed.toInt()}")
                sb.appendLine("sync_motivity=${fmt(config.syncMotivity)}")
                sb.appendLine("sync_smooth=${fmt(config.syncSmooth)}")
            }
            if (CustomModuleId.HEAD_BRAKE_PRO in config.activeModules) {
                sb.appendLine("opt_head_brake_pro=1")
                sb.appendLine("head_lock_strength=${fmt(config.headLockStrength)}")
                sb.appendLine("head_band_width=${config.headBandWidth.toInt()}")
            }
            if (CustomModuleId.JDRAG_BULLET_SYNC in config.activeModules) {
                sb.appendLine("opt_jdrag_sync=1")
            }
            if (CustomModuleId.CAP_CORRIDOR in config.activeModules) {
                sb.appendLine("opt_cap_corridor=1")
                sb.appendLine("drive_cap_max=${fmt(config.driveCapMax)}")
                sb.appendLine("corridor_x_damp=${fmt(config.corridorXDamp)}")
            }
            if (CustomModuleId.EURO_FILTER in config.activeModules) {
                sb.appendLine("opt_euro_tune=1")
                sb.appendLine("euro_min_cutoff=${fmt(config.euroMinCutoff, 1)}")
                sb.appendLine("euro_beta=${fmt(config.euroBeta)}")
            }
        }
        return sb.toString().trimEnd()
    }

    fun generateShellCommand(config: EngineConfig): String {
        val pairs = mutableListOf(
            "enabled=${if (config.enabled) 1 else 0}",
            "weapon_preset=${config.weaponPreset.key}",
            "g_mid=${fmt(config.gMid)}",
            "break_boost=${fmt(config.breakBoost)}",
            "brake_gain=${fmt(config.brakeGain)}",
            "sustain_up_gain=${fmt(config.sustainUpGain)}",
            "cam_gain_high=${fmt(config.camGainHigh)}",
            "down_boost_max=${fmt(config.downBoostMax)}",
            "strafe_mode=${if (config.strafeMode) 1 else 0}",
            "strafe_x_boost=${fmt(config.strafeXBoost)}",
            "fire_zone_enabled=${if (config.fireZone.enabled) 1 else 0}",
            "fire_zone_nx=${fmt(config.fireZone.centerX, 3)}",
            "fire_zone_ny=${fmt(config.fireZone.centerY, 3)}",
            "fire_zone_radius=${fmt(config.fireZone.radius, 3)}",
            "gloo_reversal_enabled=${if (config.gestureGate.glooReversalEnabled) 1 else 0}",
            "gloo_reversal_px=${config.gestureGate.glooReversalPx.toInt()}",
            "gloo_reversal_vel=${config.gestureGate.glooReversalVelPxS.toInt()}",
            "gloo_reversal_mult=${fmt(config.gestureGate.glooReversalMult)}",
            "scope_mode_enabled=${if (config.scopeConfig.enabled) 1 else 0}",
            "scope_range_preset=${config.scopeConfig.rangePreset.key}",
            "scope_zero_gate=${if (config.scopeConfig.zeroGateTrigger) 1 else 0}",
            "scope_bypass_euro_ms=35",
            "scope_zone_nx=${fmt(config.scopeConfig.zoneCenterX, 3)}",
            "scope_zone_ny=${fmt(config.scopeConfig.zoneCenterY, 3)}",
            "scope_zone_radius=${fmt(config.scopeConfig.zoneRadius, 3)}",
            "scope_auto_off_on_gloo=${if (config.scopeConfig.autoOffOnGloo) 1 else 0}",
            "scope_stiction_kick=${config.scopeConfig.stictionKickPx.toInt()}",
            "scope_sublinear_exp=${fmt(config.scopeConfig.subLinearExp)}",
            "scope_deriv_kick=${fmt(config.scopeConfig.derivKick)}",
            "scope_head_budget_px=${config.scopeConfig.headBudgetPx.toInt()}",
            "scope_x_rail=${fmt(config.scopeConfig.xRailDamp)}",
            "scope_base_gain=${fmt(config.scopeConfig.baseGain)}",
            "scope_break_boost=${fmt(config.scopeConfig.breakBoost)}",
            "scope_break_px=${config.scopeConfig.breakPx.toInt()}",
            "scope_head_brake=${fmt(config.scopeConfig.headBrake)}",
            "scope_after_cap=${fmt(config.scopeConfig.afterCap)}",
            "shot_delay_ms=${config.shotDelayMs.toInt()}",
            "jdrag_valley_boost=${fmt(config.jdragValleyBoost)}"
        )
        if (config.mode == EngineMode.CUSTOM) {
            if (CustomModuleId.SYNC_TANH in config.activeModules) {
                pairs += "opt_sync_tanh=1"
                pairs += "sync_speed=${config.syncSpeed.toInt()}"
                pairs += "sync_motivity=${fmt(config.syncMotivity)}"
                pairs += "sync_smooth=${fmt(config.syncSmooth)}"
            }
            if (CustomModuleId.HEAD_BRAKE_PRO in config.activeModules) {
                pairs += "opt_head_brake_pro=1"
                pairs += "head_lock_strength=${fmt(config.headLockStrength)}"
                pairs += "head_band_width=${config.headBandWidth.toInt()}"
            }
            if (CustomModuleId.JDRAG_BULLET_SYNC in config.activeModules) {
                pairs += "opt_jdrag_sync=1"
            }
            if (CustomModuleId.CAP_CORRIDOR in config.activeModules) {
                pairs += "opt_cap_corridor=1"
                pairs += "drive_cap_max=${fmt(config.driveCapMax)}"
                pairs += "corridor_x_damp=${fmt(config.corridorXDamp)}"
            }
            if (CustomModuleId.EURO_FILTER in config.activeModules) {
                pairs += "opt_euro_tune=1"
                pairs += "euro_min_cutoff=${fmt(config.euroMinCutoff, 1)}"
                pairs += "euro_beta=${fmt(config.euroBeta)}"
            }
        }
        return "sh /data/adb/service.d/98-auto-dpi.sh preset ${config.mode.key} && " +
            "sh /data/adb/service.d/98-auto-dpi.sh tune ${pairs.joinToString(" ")}"
    }

    fun fmt(value: Float, decimals: Int = 2): String =
        String.format(Locale.US, "%.${decimals}f", value)
}

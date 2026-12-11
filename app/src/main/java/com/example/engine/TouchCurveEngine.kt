package com.example.engine

import com.example.model.ConflictSeverity
import com.example.model.ConflictWarning
import com.example.model.CustomModuleId
import com.example.model.DualGateEvaluation
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.GainSample
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object TouchCurveEngine {

    // Redmi Turbo 3 (peridot) landscape reference resolution
    const val REF_LANDSCAPE_W = 2712
    const val REF_LANDSCAPE_H = 1220

    fun evaluateConflicts(config: EngineConfig): List<ConflictWarning> {
        val warnings = mutableListOf<ConflictWarning>()
        val isCustom = config.mode == EngineMode.CUSTOM

        if (isCustom && config.strafeMode && CustomModuleId.V8_TILT_COMP in config.activeModules) {
            warnings += ConflictWarning(
                id = "strafe_vs_tilt",
                severity = ConflictSeverity.WARNING,
                title = "Strafe Lead xung đột với Auto Tilt",
                detail = "Khi bật Kéo Chéo Địch Chạy, Auto Tilt tự động bị vô hiệu hóa ở engine để tránh bù nghiêng ngược chiều kéo ngang."
            )
        }

        if (isCustom && CustomModuleId.V8_DRIVE_CAP in config.activeModules &&
            config.driveCapMax < 2.20f && config.breakBoost > 0.65f
        ) {
            warnings += ConflictWarning(
                id = "cap_vs_break",
                severity = ConflictSeverity.WARNING,
                title = "Drive Cap đang cắt bớt Break Boost",
                detail = "drive_cap_max (${fmt(config.driveCapMax)}x) thấp hơn đỉnh bật tâm đầu. Hãy nâng trần >= 2.40x hoặc giảm break_boost."
            )
        }

        if (isCustom && CustomModuleId.V8_SOFT_BRAKE in config.activeModules && config.brakeGain > 1.05f) {
            warnings += ConflictWarning(
                id = "soft_brake_high",
                severity = ConflictSeverity.INFO,
                title = "Soft Brake kết hợp Brake Gain cao",
                detail = "brake_gain (${fmt(config.brakeGain)}x) lớn hơn 1.05x làm giảm hiệu lực phanh vùng đầu khi dùng Soft Brake."
            )
        }

        if (isCustom && config.strafeMode && CustomModuleId.V8_VEL_CORRIDOR in config.activeModules) {
            warnings += ConflictWarning(
                id = "corridor_vs_strafe",
                severity = ConflictSeverity.INFO,
                title = "Vel Corridor tự nới trên góc > 16°",
                detail = "Strafe Lead vẫn ưu tiên bám ngang khi kéo chéo rộng, còn Vel Corridor chỉ giữ trục X khi vuốt thẳng."
            )
        }

        if (config.fireZone.enabled && config.fireZone.radius < 0.065f) {
            warnings += ConflictWarning(
                id = "small_fire_zone",
                severity = ConflictSeverity.WARNING,
                title = "Bán kính Vùng Nút Bắn khá hẹp",
                detail = "Bán kính ${fmt(config.fireZone.radius * 100f, 1)}% dễ làm trượt điều kiện 1 khi thao tác nhanh. Gợi ý từ 9% đến 14%."
            )
        }

        if (config.gestureGate.enabled && config.strafeMode && config.gestureGate.maxConeAngleDeg < 42f) {
            warnings += ConflictWarning(
                id = "narrow_cone_strafe",
                severity = ConflictSeverity.WARNING,
                title = "Góc lọc cử chỉ quá hẹp cho Strafe Lead",
                detail = "Bạn đang bật Kéo Chéo Địch Chạy nhưng góc lọc chỉ ${config.gestureGate.maxConeAngleDeg.toInt()}°. Nên mở >= 48°."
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
        config: EngineConfig
    ): DualGateEvaluation {
        val fz = config.fireZone
        val gg = config.gestureGate

        // Normalized circular hit check corrected by canvas aspect ratio so the zone is a true circle
        val normDx = (startNormX - fz.centerX) * aspectRatio
        val normDy = (startNormY - fz.centerY)
        val dist = hypot(normDx, normDy)
        val inFireZone = if (!fz.enabled) true else dist <= fz.radius

        val travelPx = hypot(dxPx, dyPx)
        // Upward on screen is negative dyPx
        val upPx = -dyPx
        val downPx = dyPx
        val isDownward = downPx > 12f && abs(downPx) > abs(dxPx) * 0.85f
        val isGlooDown = gg.glooDownBypass && isDownward && velocityPxS >= 180f

        val angleFromUpDeg = if (travelPx > 1f) {
            Math.toDegrees(atan2(abs(dxPx).toDouble(), upPx.toDouble())).toFloat()
        } else {
            90f
        }

        val effectiveCone = if (config.strafeMode) {
            max(gg.maxConeAngleDeg, 58f)
        } else {
            gg.maxConeAngleDeg
        }

        val gesturePassed = if (!gg.enabled) {
            !isGlooDown
        } else {
            !isGlooDown &&
                travelPx >= gg.minTravelPx &&
                velocityPxS >= gg.minVelocityPxS &&
                upPx > 0f &&
                angleFromUpDeg <= effectiveCone
        }

        val dualActive = config.enabled && inFireZone && gesturePassed

        val statusLabel = when {
            !config.enabled -> "Engine đang tạm dừng"
            isGlooDown -> "Phát hiện kéo xuống đặt keo — Bỏ qua nhẹ tâm (Sạch)"
            !inFireZone -> "Trượt ĐK1: Chạm ngoài Vùng Nút Bắn (Xoay cam thường)"
            !gesturePassed && travelPx < gg.minTravelPx -> "Trượt ĐK2: Quãng vuốt ngắn hơn ngưỡng lọc (${gg.minTravelPx.toInt()}px)"
            !gesturePassed && velocityPxS < gg.minVelocityPxS -> "Trượt ĐK2: Tốc độ chưa đạt ngưỡng (${gg.minVelocityPxS.toInt()} px/s)"
            !gesturePassed -> "Trượt ĐK2: Góc vuốt (${angleFromUpDeg.toInt()}°) ngoài hình nón ${effectiveCone.toInt()}°"
            else -> "KÍCH HOẠT NHẸ TÂM (Đạt cả 2 điều kiện)"
        }

        return DualGateEvaluation(
            condition1FireZone = inFireZone,
            condition2GestureGate = gesturePassed,
            dualGateActive = dualActive,
            isGlooDownBypass = isGlooDown,
            statusLabel = statusLabel,
            effectiveConeDeg = effectiveCone
        )
    }

    /**
     * Pure Kotlin mirror of the TouchSwitch Core + Strafe + Custom curve model
     * used for live curve plotting and interactive sandbox telemetry.
     */
    fun sampleGainCurve(
        config: EngineConfig,
        velocityPxS: Float,
        angleDeg: Float = 0f,
        travelPx: Float = 45f,
        isDownwardGloo: Boolean = false
    ): GainSample {
        if (!config.enabled) {
            return GainSample(1.0f, 1.0f, "Tắt")
        }
        if (isDownwardGloo) {
            val downFactor = (velocityPxS / 900f).coerceIn(0f, 1f)
            val dnGain = 1.0f + (config.downBoostMax - 1.0f) * downFactor
            return GainSample(dnGain, 1.0f, "Đặt keo (Down)")
        }

        val isCustom = config.mode == EngineMode.CUSTOM
        val hasDriveCap = isCustom && CustomModuleId.V8_DRIVE_CAP in config.activeModules
        val hasSoftBrake = isCustom && CustomModuleId.V8_SOFT_BRAKE in config.activeModules
        val hasVelCurve = isCustom && CustomModuleId.V8_VEL_CURVE in config.activeModules
        val hasVelCorridor = isCustom && CustomModuleId.V8_VEL_CORRIDOR in config.activeModules
        val hasLeadBoost = isCustom && CustomModuleId.V8_LEAD_BOOST in config.activeModules
        val hasP3Tune = isCustom && CustomModuleId.V8_P3_TUNE in config.activeModules

        val absAngle = abs(angleDeg).coerceIn(0f, 85f)
        val rad = Math.toRadians(absAngle.toDouble())
        val vMid = 760f
        val kSlope = if (hasVelCurve) 1.15f else 1.35f

        // Vector velocity compensation when Strafe Lead is enabled
        val vyEff = if (config.strafeMode) {
            velocityPxS * (0.85f + 0.15f * cos(rad).toFloat())
        } else {
            velocityPxS * cos(rad).toFloat().coerceAtLeast(0.25f)
        }

        val vNorm = (vyEff / vMid).coerceIn(0.05f, 3.2f)
        val baseCurve = config.gMid * (0.72f + 0.56f * (1f / (1f + kotlin.math.exp(-kSlope * (vNorm - 1.0f).toDouble()))).toFloat())

        // Polar cone factor softened under Strafe Lead
        val conePower = if (config.strafeMode) 0.72f else 1.60f
        val coneFactor = cos(rad).toFloat().coerceAtLeast(0.2f).pow(conePower)

        val headClosePx = if (hasP3Tune) config.headPxClose else 195f
        val leadAmt = if (hasLeadBoost) config.leadGain else 0.45f
        val breakPx = 32f

        val phaseLabel: String
        var gainY: Float = when {
            travelPx < breakPx -> {
                phaseLabel = "Pha 1 · Bật tâm"
                baseCurve * (1f + config.breakBoost + (leadAmt * 0.28f)) * coneFactor
            }
            travelPx < headClosePx * 0.65f -> {
                phaseLabel = "Pha 2 · Hãm vùng đầu"
                val brakeMult = if (hasSoftBrake) {
                    (config.brakeGain * 0.65f + 0.35f)
                } else {
                    config.brakeGain
                }
                baseCurve * brakeMult * coneFactor
            }
            else -> {
                phaseLabel = "Pha 3 · Giữ bám"
                val sustainBoost = config.sustainUpGain * (0.82f + 0.18f * vNorm.coerceAtMost(1.5f))
                (baseCurve * 0.45f + sustainBoost * 0.55f) * coneFactor
            }
        }

        if (hasDriveCap) {
            gainY = min(gainY, config.driveCapMax)
        }

        // Horizontal X gain (corridor damping vs Strafe Lead horizontal boost)
        var gainX = 1.0f
        if (config.strafeMode && absAngle >= 16f) {
            val diagMix = ((absAngle - 16f) / 34f).coerceIn(0f, 1f)
            gainX = 1.0f + (config.strafeXBoost - 1.0f) * diagMix
        } else if (absAngle < 16f) {
            gainX = if (hasVelCorridor) 0.56f else 0.72f
        }

        return GainSample(
            gainY = gainY.coerceIn(0.40f, 5.50f),
            gainX = gainX.coerceIn(0.45f, 3.50f),
            phaseLabel = phaseLabel
        )
    }

    fun generateCurvePoints(config: EngineConfig, angleDeg: Float, steps: Int = 24): List<Pair<Float, Float>> {
        val list = mutableListOf<Pair<Float, Float>>()
        for (i in 0..steps) {
            val vel = 100f + (i.toFloat() / steps) * 1900f
            val sample = sampleGainCurve(
                config = config,
                velocityPxS = vel,
                angleDeg = angleDeg,
                travelPx = 24f // Launch phase curve
            )
            list += vel to sample.gainY
        }
        return list
    }

    fun generateConfText(config: EngineConfig): String {
        val sb = StringBuilder()
        sb.appendLine("# TouchSwitch v4.0 (bynhatday05) — touch_accel.conf")
        sb.appendLine("# 100% OS-level evdev->uinput + Dual Condition Gate (0ms)")
        sb.appendLine("enabled=${if (config.enabled) 1 else 0}")
        sb.appendLine("mode=${config.mode.key}")
        sb.appendLine()
        sb.appendLine("# --- Core Baseline (13:57) ---")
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
        sb.appendLine("# --- Dual Condition Gate (Fire Zone + Gesture Gate) ---")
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

        if (config.mode == EngineMode.CUSTOM && config.activeModules.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("# --- Custom Build Modules ---")
            if (CustomModuleId.V8_DRIVE_CAP in config.activeModules) {
                sb.appendLine("opt_drive_cap=1")
                sb.appendLine("drive_cap_max=${fmt(config.driveCapMax)}")
            }
            if (CustomModuleId.V8_SOFT_BRAKE in config.activeModules) {
                sb.appendLine("opt_soft_brake=1")
            }
            if (CustomModuleId.V8_VEL_CURVE in config.activeModules) {
                sb.appendLine("opt_vel_curve=1")
            }
            if (CustomModuleId.V8_VEL_CORRIDOR in config.activeModules) {
                sb.appendLine("opt_vel_corridor=1")
            }
            if (CustomModuleId.V8_LEAD_BOOST in config.activeModules) {
                sb.appendLine("opt_lead_boost=1")
                sb.appendLine("lead_gain=${fmt(config.leadGain)}")
            }
            if (CustomModuleId.V8_TILT_COMP in config.activeModules && !config.strafeMode) {
                sb.appendLine("auto_tilt=1")
            }
            if (CustomModuleId.V8_P3_TUNE in config.activeModules) {
                sb.appendLine("opt_p3_tune=1")
                sb.appendLine("head_px_close=${config.headPxClose.toInt()}")
                sb.appendLine("sustain_delay_s=${fmt(config.sustainDelayS)}")
            }
        }
        return sb.toString().trimEnd()
    }

    fun generateShellCommand(config: EngineConfig): String {
        val pairs = mutableListOf(
            "enabled=${if (config.enabled) 1 else 0}",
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
            "gate_enabled=${if (config.gestureGate.enabled) 1 else 0}",
            "gate_min_vel=${config.gestureGate.minVelocityPxS.toInt()}",
            "gate_min_travel=${config.gestureGate.minTravelPx.toInt()}",
            "gate_max_cone_deg=${config.gestureGate.maxConeAngleDeg.toInt()}"
        )
        if (config.mode == EngineMode.CUSTOM) {
            if (CustomModuleId.V8_DRIVE_CAP in config.activeModules) {
                pairs += "opt_drive_cap=1"
                pairs += "drive_cap_max=${fmt(config.driveCapMax)}"
            }
            if (CustomModuleId.V8_SOFT_BRAKE in config.activeModules) pairs += "opt_soft_brake=1"
            if (CustomModuleId.V8_VEL_CURVE in config.activeModules) pairs += "opt_vel_curve=1"
            if (CustomModuleId.V8_VEL_CORRIDOR in config.activeModules) pairs += "opt_vel_corridor=1"
            if (CustomModuleId.V8_LEAD_BOOST in config.activeModules) {
                pairs += "opt_lead_boost=1"
                pairs += "lead_gain=${fmt(config.leadGain)}"
            }
            if (CustomModuleId.V8_TILT_COMP in config.activeModules && !config.strafeMode) {
                pairs += "auto_tilt=1"
            }
            if (CustomModuleId.V8_P3_TUNE in config.activeModules) {
                pairs += "opt_p3_tune=1"
                pairs += "head_px_close=${config.headPxClose.toInt()}"
                pairs += "sustain_delay_s=${fmt(config.sustainDelayS)}"
            }
        }
        return "sh /data/adb/service.d/98-auto-dpi.sh preset ${config.mode.key} && " +
            "sh /data/adb/service.d/98-auto-dpi.sh tune ${pairs.joinToString(" ")}"
    }

    fun fmt(value: Float, decimals: Int = 2): String =
        String.format(Locale.US, "%.${decimals}f", value)
}

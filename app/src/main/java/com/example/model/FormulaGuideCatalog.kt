package com.example.model

import kotlin.math.roundToInt

/**
 * Execution mode selected by the user (or auto-suggested when Root is unavailable).
 * - ROOT: Full KernelSU/Magisk integration (`98-auto-dpi.sh` 59-key daemon + low-level evdev/IInputManager macro).
 * - NO_ROOT: Maximum capabilities on stock unrooted Android (AccessibilityService gesture macro,
 *   Floating Crosshair + Drag-Pace Guide overlay, live Free Fire in-game sensitivity & DPI advisor,
 *   No-Root ADB/Shizuku commands, and Interactive Drag Sandbox).
 */
enum class DeviceExecutionMode(
    val key: String,
    val shortLabel: String,
    val label: String,
    val summary: String
) {
    ROOT(
        key = "root",
        shortLabel = "Root",
        label = "Chế độ Root",
        summary = "Tự nạp thẳng 59 khóa vào 98-auto-dpi.sh + Macro cảm ứng nền 100Hz"
    ),
    NO_ROOT(
        key = "no_root",
        shortLabel = "Không Root",
        label = "Chế độ Không Root",
        summary = "Trợ năng chạm/kéo tự động + Tâm ngắm nổi + Quy đổi Độ nhạy & DPI chuẩn máy"
    )
}

enum class TuneSubTab(val key: String, val label: String) {
    BASIC("basic", "Cơ bản"),
    DETAIL("detail", "Chi tiết"),
    GUIDE("guide", "Giải thích")
}

enum class CrosshairStyle(val key: String, val label: String) {
    DOT("dot", "Chấm tâm"),
    CROSS("cross", "Chữ thập"),
    RING_DOT("ring_dot", "Vòng + Chấm")
}

data class NoRootToolkitConfig(
    val crosshairEnabled: Boolean = false,
    val crosshairStyle: CrosshairStyle = CrosshairStyle.RING_DOT,
    val crosshairSizeDp: Int = 18,
    val dragGuideEnabled: Boolean = false
)

/**
 * Snapshot of the 4 strictly orthogonal Smart Master Sliders derived from the active EngineConfig.
 * Each slider owns a disjoint set of coupled sub-formulas (ZERO parameter collision between sliders),
 * so users only need to drag 1–4 sliders in "Cơ bản" and all underlying formulas stay mathematically balanced.
 */
data class MasterControlsSnapshot(
    val f1CloseHeadPct: Int,
    val liftAndSustainPct: Int,
    val strafeTrackPct: Int,
    val glooReflexPct: Int
)

object UnifiedTuningMapper {

    fun snapshot(cfg: EngineConfig): MasterControlsSnapshot {
        // 1. Thanh 1 · Bật Đầu Viên 1 & Tầm Gần (Stribeck-Jerk F1 + Phá ngực)
        val f1CloseHead = if (!cfg.closeRange.enabled) {
            0
        } else {
            val boostNorm = ((cfg.closeRange.boostMult - 1.60f) / (6.50f - 1.60f)).coerceIn(0f, 1f)
            val jerkNorm = ((cfg.closeRange.f1JerkBoost - 1.25f) / (5.00f - 1.25f)).coerceIn(0f, 1f)
            ((boostNorm * 0.55f + jerkNorm * 0.45f) * 100f).roundToInt().coerceIn(0, 100)
        }

        // 2. Thanh 2 · Độ Nhạy Kéo Tổng & Sấy Viên 2–15
        val gMidNorm = ((cfg.gMid - 6.00f) / (42.00f - 6.00f)).coerceIn(0f, 1f)
        val sustainNorm = ((cfg.sustainUpGain - 16.00f) / (95.00f - 16.00f)).coerceIn(0f, 1f)
        val liftAndSustain = ((gMidNorm * 0.50f + sustainNorm * 0.50f) * 100f).roundToInt().coerceIn(0, 100)

        // 3. Thanh 3 · Bám Địch Chạy Ngang & Kéo Chéo
        val strafe = ((cfg.strafeXBoost - 2.40f) / (12.00f - 2.40f) * 100f).roundToInt().coerceIn(0, 100)

        // 4. Thanh 4 · Đặt Keo Ngược & Phản Xạ 2X
        val gloo = ((cfg.downBoostMax - 15.00f) / (85.00f - 15.00f) * 100f).roundToInt().coerceIn(0, 100)

        return MasterControlsSnapshot(
            f1CloseHeadPct = f1CloseHead,
            liftAndSustainPct = liftAndSustain,
            strafeTrackPct = strafe,
            glooReflexPct = gloo
        )
    }

    /**
     * Thanh 1: Bật Đầu Viên 1 & Phá Ngực Tầm Gần (Stribeck-Jerk F1 · Hyper v9 Extreme).
     * Disjoint ownership: closeRange.*, breakBoost, daemon.{breakPx, leadGain, leadMax, kSlope, velLowPx},
     * scopeConfig.{stictionKickPx, derivKick}.
     */
    fun applyMasterF1CloseHead(cfg: EngineConfig, pct: Int): EngineConfig {
        val clamped = pct.coerceIn(0, 100)
        val t = clamped / 100f
        val newBoost = round2(1.60f + t * 4.90f)                      // 1.60 -> 6.50
        val newF1Jerk = round2(1.25f + t * 3.75f)                     // 1.25 -> 5.00
        val newSnapKick = (24f + t * 156f).roundToInt().toFloat()     // 24 -> 180 px
        val newPunchPx = (52f + t * 72f).roundToInt().toFloat()       // 52 -> 124 px
        val newVelMin = (280f - t * 180f).roundToInt().toFloat()      // 280 -> 100 px/s
        val newSettleDamp = round2(0.94f - t * 0.06f)                 // 0.94 -> 0.88 (minimal drag braking)
        val newBreakBoost = round2(1.50f + t * 6.50f)                 // 1.50 -> 8.00
        val newBreakPx = (42f + t * 34f).roundToInt().toFloat()       // 42 -> 76 px
        val newLeadGain = round2(1.50f + t * 5.50f)                   // 1.50 -> 7.00
        val newLeadMax = round2(1.20f + t * 3.30f)                    // 1.20 -> 4.50 (true multiplier)
        val newKSlope = round2(1.80f + t * 2.40f)                     // 1.80 -> 4.20 (steeper snap)
        val newVelLow = (12f - t * 10f).roundToInt().toFloat()        // 12 -> 2 px (instant lock)
        val newScopeKick = (90f + t * 190f).roundToInt().toFloat()    // 90 -> 280 px
        val newScopeDeriv = round2(0.70f + t * 2.10f)                 // 0.70 -> 2.80

        return cfg.copy(
            breakBoost = newBreakBoost,
            closeRange = cfg.closeRange.copy(
                enabled = clamped > 0,
                boostMult = newBoost,
                f1JerkBoost = newF1Jerk,
                snapKickPx = newSnapKick,
                punchPx = newPunchPx,
                velMinPxS = newVelMin,
                settleDamp = newSettleDamp,
                scopeBypass = true
            ),
            scopeConfig = cfg.scopeConfig.copy(
                stictionKickPx = newScopeKick,
                derivKick = newScopeDeriv
            ),
            daemon = cfg.daemon.copy(
                breakPx = newBreakPx,
                leadGain = newLeadGain,
                leadMax = newLeadMax,
                kSlope = newKSlope,
                velLowPx = newVelLow
            )
        )
    }

    /**
     * Thanh 2: Độ Nhạy Kéo Tổng & Sấy Viên 2–15 (RawAccel + Bù Lực Nghịch Đảo + Macro 100Hz · Hyper v9 Extreme).
     * Disjoint ownership: gMid, brakeGain, sustainUpGain, syncSpeed, syncMotivity, driveCapMax,
     * daemon.{gainYBase, cushionGain, brakeRatio, brakeMinOutPx, sustainUpClamp, sustainDelayS,
     * sustainDownDamp, velHighPx, gainYMax, optDriveCap}, scopeConfig.{baseGain, afterCap},
     * steadyClimb.{speedPxS, durationMs, delayMs, decelTriggerPxS}.
     */
    fun applyMasterLiftAndSustain(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newGMid = round2(6.00f + t * 36.00f)                       // 6.00 -> 42.00
        val newCushion = round2(12.00f + t * 60.00f)                   // 12.00 -> 72.00
        val newBrakeGain = round2(12.00f + t * 56.00f)                 // 12.00 -> 68.00
        val newBrakeMinOut = (600f + t * 1600f).roundToInt().toFloat() // 600 -> 2200 px
        val newSustainUp = round2(16.00f + t * 79.00f)                 // 16.00 -> 95.00
        val newSustainDelay = round2(0.05f - t * 0.04f)                // 0.05s -> 0.01s
        val newDownDamp = round2(0.42f - t * 0.18f)                    // 0.42 -> 0.24
        val newVMid = (120f - t * 100f).roundToInt().toFloat()         // 120 -> 20 px/s
        val newVelHigh = (260f - t * 195f).roundToInt().toFloat()      // 260 -> 65 px/s
        val newMotivity = round2(1.80f + t * 3.70f)                    // 1.80 -> 5.50
        val newGainYMax = round2(30.00f + t * 110.00f)                 // 30.00 -> 140.00
        val newDriveCap = round2((newGainYMax + 10.00f).coerceAtMost(220.00f))
        val newScopeBase = round2(5.50f + t * 22.50f)                  // 5.50 -> 28.00
        val newScopeAfterCap = round2(8.00f + t * 40.00f)              // 8.00 -> 48.00
        val newMacroSpeed = (900 + (t * 3900f).roundToInt()).coerceIn(900, 4800)
        val newMacroDuration = (950 + (t * 1050f).roundToInt()).coerceIn(950, 2000)
        val newMacroDelay = (40 - (t * 25f).roundToInt()).coerceIn(15, 40)

        return cfg.copy(
            gMid = newGMid,
            brakeGain = newBrakeGain,
            sustainUpGain = newSustainUp,
            syncSpeed = newVMid,
            syncMotivity = newMotivity,
            driveCapMax = newDriveCap,
            scopeConfig = cfg.scopeConfig.copy(
                baseGain = newScopeBase,
                afterCap = newScopeAfterCap
            ),
            steadyClimb = cfg.steadyClimb.copy(
                speedPxS = newMacroSpeed,
                durationMs = newMacroDuration,
                delayMs = newMacroDelay,
                decelTriggerPxS = 0
            ),
            daemon = cfg.daemon.copy(
                optDriveCap = false,
                gainYBase = round2(newGMid + 1.00f),
                cushionGain = newCushion,
                brakeRatio = 1.00f,
                brakeMinOutPx = newBrakeMinOut,
                sustainUpClamp = newSustainUp,
                sustainDelayS = newSustainDelay,
                sustainDownDamp = newDownDamp,
                velHighPx = newVelHigh,
                gainYMax = newGainYMax
            )
        )
    }

    /**
     * Thanh 3: Bám Địch Chạy Ngang & Kéo Chéo (Strafe + J-Drag + 2X Moving Track · Hyper v9 Extreme).
     * Disjoint ownership: strafeMode, strafeXBoost, jdragValleyBoost,
     * daemon.{sustainXGain, gainX, conePower, jUnhookPx}, scopeConfig.{movingTrackX, diagYComp}.
     */
    fun applyMasterStrafe(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newStrafeX = round2(2.40f + t * 9.60f)                    // 2.40 -> 12.00
        val newSustainX = round2(2.60f + t * 9.90f)                   // 2.60 -> 12.50
        val newGainX = round2(2.00f + t * 6.50f)                      // 2.00 -> 8.50
        val newConePower = round2(0.45f - t * 0.40f)                  // 0.45 -> 0.05
        val newJValley = round2(1.30f + t * 2.50f)                    // 1.30 -> 3.80
        val newJUnhook = (14f - t * 9f).roundToInt().toFloat()        // 14 -> 5 px
        val newScopeMovingX = round2(1.40f + t * 2.80f)               // 1.40 -> 4.20
        val newScopeDiagY = round2(0.45f + t * 0.53f)                 // 0.45 -> 0.98

        return cfg.copy(
            strafeMode = pct >= 15,
            strafeXBoost = newStrafeX,
            jdragValleyBoost = newJValley,
            scopeConfig = cfg.scopeConfig.copy(
                movingTrackX = newScopeMovingX,
                diagYComp = newScopeDiagY
            ),
            daemon = cfg.daemon.copy(
                gainX = newGainX,
                sustainXGain = newSustainX,
                conePower = newConePower,
                jUnhookPx = newJUnhook
            )
        )
    }

    /**
     * Thanh 4: Đặt Keo Ngược Siêu Tốc & Phản Xạ Bật Ngắm 2X + Lọc Rung 1€ Không Trễ (Hyper v9 Extreme).
     * Disjoint ownership: downBoostMax, camGainHigh, euroMinCutoff, euroBeta,
     * daemon.{gainYDown, sustainEscapePx}, gestureGate.{glooDownBypass, glooReversalEnabled, glooReversalMult},
     * quickScope.{triggerDelayMs, tapHoldMs}.
     */
    fun applyMasterGlooReflex(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newDownBoost = round2(15.00f + t * 70.00f)                // 15.00 -> 85.00
        val newGainYDown = round2(10.00f + t * 50.00f)                // 10.00 -> 60.00
        val newRevMult = round2(3.00f + t * 9.00f)                    // 3.00 -> 12.00
        val newEscapePx = (14f - t * 8f).roundToInt().toFloat()       // 14 -> 6 px
        val newCamHigh = round2(2.00f + t * 5.50f)                    // 2.00 -> 7.50
        val newEuroCutoff = round2(10.0f + t * 26.0f)                 // 10.0 -> 36.0 Hz (ZERO-LAG!)
        val newEuroBeta = round2(0.55f + t * 2.25f)                   // 0.55 -> 2.80 (INSTANT SNAP!)
        val newQsDelay = (10 - (t * 10f).roundToInt()).coerceIn(0, 10)
        val newQsHold = (32 - (t * 8f).roundToInt()).coerceIn(24, 32)

        return cfg.copy(
            downBoostMax = newDownBoost,
            camGainHigh = newCamHigh,
            euroMinCutoff = newEuroCutoff,
            euroBeta = newEuroBeta,
            gestureGate = cfg.gestureGate.copy(
                glooDownBypass = true,
                glooReversalEnabled = true,
                glooReversalMult = newRevMult
            ),
            quickScope = cfg.quickScope.copy(
                triggerDelayMs = newQsDelay,
                tapHoldMs = newQsHold
            ),
            daemon = cfg.daemon.copy(
                gainYDown = newGainYDown,
                sustainEscapePx = newEscapePx
            )
        )
    }

    private fun round2(v: Float): Float = (v * 100f).roundToInt() / 100f
}

/**
 * Converts the user's TouchSwitch formula configuration into actionable Free Fire In-Game
 * Sensitivity & Android Stock DPI/Pointer recommendations for No-Root phones.
 */
data class NoRootSensitivityRecommendation(
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniper: Int,
    val freeLook: Int,
    val fireButtonPct: Int,
    val recommendedSmallestWidthDp: Int,
    val pointerSpeedText: String,
    val playStyleTip: String
)

object NoRootSensitivityAdvisor {

    fun compute(cfg: EngineConfig): NoRootSensitivityRecommendation {
        val m = UnifiedTuningMapper.snapshot(cfg)
        // Free Fire OB44+ uses 0..200 sensitivity scale!
        val general = (158 + (m.liftAndSustainPct * 0.24f) + (m.f1CloseHeadPct * 0.16f)).roundToInt().coerceIn(145, 200)
        val redDot = (154 + (m.f1CloseHeadPct * 0.22f) + (m.liftAndSustainPct * 0.22f)).roundToInt().coerceIn(140, 200)
        val scope2x = (148 + (m.liftAndSustainPct * 0.30f) + (m.strafeTrackPct * 0.16f)).roundToInt().coerceIn(135, 200)
        val scope4x = (138 + (m.liftAndSustainPct * 0.28f) + (m.strafeTrackPct * 0.14f)).roundToInt().coerceIn(125, 195)
        val sniper = (85 + (m.strafeTrackPct * 0.30f)).roundToInt().coerceIn(75, 130)
        val freeLook = (120 + (m.glooReflexPct * 0.50f)).roundToInt().coerceIn(110, 180)

        // Smaller fire button = faster vertical drag ratio for close-range Bullet #1 headshots
        val fireButtonPct = (56 - (m.f1CloseHeadPct * 0.08f) - (m.liftAndSustainPct * 0.08f)).roundToInt().coerceIn(40, 58)
        // Safe Android Developer Options "Smallest width" (dp) for stock non-root phones
        val smallestWidthDp = (460 + (m.liftAndSustainPct * 0.9f) + (m.f1CloseHeadPct * 0.5f)).roundToInt().coerceIn(440, 600)

        val tip = when (cfg.daemon.activePreset) {
            DaemonCombatPreset.SMG_STEADY_SPRAY ->
                "Vào game đặt Nút Bắn $fireButtonPct%, hất dứt khoát ngay khung hình đầu khi áp sát để Viên 1 thoát ngực, rồi giữ tay kéo đều suốt băng đạn MP40/UMP."
            DaemonCombatPreset.SCOPE_2X_4X ->
                "Bật dịch vụ Trợ năng Không Root để dùng nút nổi 2X nhanh, đặt Ống ngắm 2X = $scope2x để nhịp đầu thoát ngực nhẹ."
            DaemonCombatPreset.SHOTGUN_JDRAG ->
                "Đặt Nút Bắn $fireButtonPct%, vuốt nhẹ chữ J hướng theo chiều địch chạy để viên M1887 ăn ngay đầu ở cự ly gần."
            else ->
                "Chỉnh Độ rộng nhỏ nhất (Smallest Width) = ${smallestWidthDp}dp trong Tùy chọn nhà phát triển và kéo Tốc độ con trỏ lên tối đa."
        }

        return NoRootSensitivityRecommendation(
            general = general,
            redDot = redDot,
            scope2x = scope2x,
            scope4x = scope4x,
            sniper = sniper,
            freeLook = freeLook,
            fireButtonPct = fireButtonPct,
            recommendedSmallestWidthDp = smallestWidthDp,
            pointerSpeedText = "Tối đa (100% / +7)",
            playStyleTip = tip
        )
    }

    fun generateNoRootAdbCommand(cfg: EngineConfig): String {
        val rec = compute(cfg)
        val dpi = cfg.daemon.targetDpi.coerceIn(320, 640)
        return buildString {
            appendLine("# Lệnh Không Root (chạy qua ADB PC hoặc Shizuku/Brevent — KHÔNG cần su)")
            appendLine("adb shell settings put system pointer_speed 7")
            appendLine("adb shell wm density $dpi")
            appendLine("# Khôi phục mật độ màn hình gốc khi chơi xong:")
            append("adb shell wm density reset")
            appendLine()
            append("# Hoặc đặt Độ rộng nhỏ nhất (Smallest Width) thủ công: ${rec.recommendedSmallestWidthDp} dp")
        }
    }
}

data class FormulaKeyExplainer(
    val keyLabel: String,
    val simpleMeaning: String
)

data class FormulaGuideItem(
    val id: String,
    val numberTag: String,
    val title: String,
    val subtitle: String,
    val formulaCode: String,
    val rootOnlyNote: String,
    val plainExplanation: String,
    val exampleScenario: String,
    val exampleOutcome: String,
    val increaseWhen: String,
    val decreaseWhen: String,
    val keyBreakdown: List<FormulaKeyExplainer>
)

object FormulaGuideCatalog {
    val guides: List<FormulaGuideItem> = listOf(
        FormulaGuideItem(
            id = "f1_close_head",
            numberTag = "01",
            title = "Bật Đầu Viên 1 & Phá Ngực Tầm Gần (Stribeck-Jerk F1)",
            subtitle = "Chỉnh bằng Thanh 1 · Phá nam châm dính ngực ngay 10–35ms đầu trước khi viên 1 rời nòng",
            formulaCode = "Viên 1 (0..32px · ≤shot_delay): Giật gia tốc F1 (1.58x) × Nâng vi mô (Δy^0.68) × Bứt tầm gần (2.25x) + Xung +44px",
            rootOnlyNote = "Root: Tự đồng bộ qua k_slope, lead_max, break_boost, vel_low_px (giữ nguyên 59 khóa) · Tách 100% 2X & Keo",
            plainExplanation = "Lý do bắn gần 2–10m viên đầu tiên rất dễ dính ngực là vì góc từ ngực lên đầu rất lớn, lực hút ngực của game mạnh nhất ở cự ly gần, trong khi viên đạn đầu tiên đã bắn ra chỉ sau 25–45ms lúc ngón cái bạn mới đi được 6–20px. Công thức Stribeck-Jerk F1 bắt ngay cú giật gia tốc ở khung hình 0–1 (trước khi viên 1 thoát nòng) kết hợp nâng vi mô cho bước nhích đầu tiên và xung bật +44px để hất tâm vượt qua cổ lên đúng đầu ngay viên đầu, rồi êm dịu bàn giao cho lực sấy viên 2. Hoàn toàn tắt (0%) khi vuốt chậm tầm xa (≤185 px/s), tắt 100% khi mở 2X hoặc vuốt xuống đặt keo.",
            exampleScenario = "Ví dụ: Địch áp sát 4m. Bạn chạm nút bắn và hất nhanh ngón cái lên 12px trong 18ms đầu (tốc 420 px/s). Nhờ Giật F1 (1.58x) + Bứt tầm gần (2.25x) + Xung +44px, tâm lập tức tách khóa ngực và ăn ngay đầu ở viên đạn số 1.",
            exampleOutcome = "Khi bắn địch đứng xa 40m (kéo chậm 160 px/s), bật Ống ngắm 2X hay vuốt xuống đặt keo, công thức F1 tự động đóng về 0% nên không bao giờ làm bay tâm hay xung đột với J-Drag.",
            increaseWhen = "Kéo Thanh 1 lên (hoặc chọn 'Phá Ngực MAX') nếu áp sát 2–6m viên đầu tiên vẫn còn dính cổ/ngực.",
            decreaseWhen = "Hạ Thanh 1 xuống (hoặc chọn 'Vừa Tay') nếu bắn gần viên đầu tiên bị vọt nhẹ qua đỉnh đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("cr_f1_jerk_boost (1.58x · Giật phá ngực Viên 1)", "Nhân thêm lực tức thì trong đúng cửa sổ 0..32px trước khi viên đạn đầu tiên kịp chạm ngực địch."),
                FormulaKeyExplainer("cr_boost_mult (2.25x) & cr_snap_kick_px (+44px)", "Độ bứt tổng và cú hích cộng thẳng cho 0–68px đầu của pha cận chiến."),
                FormulaKeyExplainer("cr_vel_min_pxs (240 px/s)", "Cổng tách tầm xa/gần: vuốt chậm bắn xa tự động bỏ qua 100%, vuốt nhanh tầm gần mở ngay."),
                FormulaKeyExplainer("Tự tính khi kéo Thanh 1", "Kéo 1 thanh tự đồng bộ toàn bộ 6 khóa Tầm Gần + break_boost + break_px + lead_gain + phá ngực 2X.")
            )
        ),
        FormulaGuideItem(
            id = "lift_sustain",
            numberTag = "02",
            title = "Độ Nhạy Kéo Tổng & Sấy Viên 2–15 (RawAccel + Bù Nghịch Đảo)",
            subtitle = "Chỉnh bằng Thanh 2 · Kéo nhẹ cả băng đạn MP40/UMP/AR không bao giờ bị khựng nặng viên 2+",
            formulaCode = "Nền = g_mid × motivity^tanh(...) · Viên 2–15: sustain_up × (480 / v_ngón)^0.42 · opt_drive_cap = 0",
            rootOnlyNote = "Root: Tắt trần cắt ngọn (opt_drive_cap=0) + mở cầu nối cushion/brake · Không Root: Red Dot & DPI",
            plainExplanation = "Sau khi Viên 1 đã lên đầu, lý do các viên 2–15 hay bị rớt xuống ngực là vì ngón cái tự chậm lại giữa băng đạn và daemon gốc bị bóp bởi trần opt_drive_cap. Thanh 2 đồng bộ toàn bộ Đường cong nền RawAccel (g_mid, v_mid, motivity), Cầu nối viên 1→2 (cushion_gain, brake_gain), Tầng Sấy nghịch đảo (tay càng chậm lực càng tự bù lên), Độ nhạy nền 2X và Tốc độ Macro 100Hz — kéo 1 thanh là cả hệ thống tăng/giảm đều tay.",
            exampleScenario = "Ví dụ: Bạn sấy nguyên băng MP40/UMP. Đúng 20ms sau viên đầu, tầng Bù Lực Nghịch Đảo kích hoạt: dù ngón cái chậm xuống còn 150 px/s, tâm vẫn trượt lên cực nhẹ giúp chuỗi đạn bám đầu liên tiếp.",
            exampleOutcome = "Nếu thấy tổng thể hơi nhanh hoặc hơi nặng tay, chỉ cần kéo duy nhất Thanh 2 xuống/lên vài phần trăm — không cần mở chỉnh tay từng khóa nhỏ.",
            increaseWhen = "Kéo Thanh 2 lên khi cảm giác kéo tổng thể nặng tay hoặc viên 2–15 hay rớt xuống thân địch.",
            decreaseWhen = "Hạ Thanh 2 xuống khi mới nhích nhẹ tâm đã bay vút qua đỉnh đầu hoặc sấy dài bị quá đà.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("g_mid (9.6x) & v_mid (65 px/s)", "Độ nhạy nền và ngưỡng tốc độ giữa: v_mid thấp giúp kéo nhẹ tay vẫn bung lực chuẩn."),
                FormulaKeyExplainer("cushion_gain (18.5x) & brake_gain (17.5x)", "Xóa sạch bức tường nặng khi chuyển từ viên 1 sang viên 2."),
                FormulaKeyExplainer("sustain_up_gain / clamp (26.0x) & trễ 20ms", "Lực sấy chính viên 2–15 kết hợp Bù Nghịch Đảo chống tụt ngực."),
                FormulaKeyExplainer("Tự tính khi kéo Thanh 2", "Đồng bộ g_mid, cushion, brake, sustain, v_mid, trần Y, nền 2X và tốc độ Macro 100Hz cùng lúc.")
            )
        ),
        FormulaGuideItem(
            id = "strafe_jdrag",
            numberTag = "03",
            title = "Bám Địch Chạy Ngang & Móc Chữ J (Strafe + J-Drag)",
            subtitle = "Chỉnh bằng Thanh 3 · Giữ trọn lực lên đầu khi kéo chéo và bứt tốc đúng đáy móc chữ J",
            formulaCode = "Mất lực góc chéo = cos(góc)^cone_power · Đáy chữ J tự dời mốc kéo + Bám X chủ động",
            rootOnlyNote = "Root: Tự nhận đáy chữ J + bù trục X · Không Root: Luyện góc vuốt trực tiếp ở tab Vùng nút",
            plainExplanation = "Khi địch chạy cắt ngang màn hình, tay bạn buộc phải kéo chéo 35–45 độ. Thanh 3 tự động hạ suy hao góc chéo (cone_power) xuống cực thấp để kéo chéo mạnh ngang kéo thẳng, đồng thời nâng lực bám ngang X cho cả bắn thường lẫn Ống ngắm 2X và tinh chỉnh độ nhạy móc đáy chữ J (Shotgun/One-Tap).",
            exampleScenario = "Ví dụ: Địch chạy ngang từ trái sang phải. Kéo chéo góc 40 độ với cone_power = 0.14 và strafe_x_boost = 3.80x → tâm vừa bắt kịp đầu địch đang chạy vừa giữ gần 96% lực nâng lên đầu.",
            exampleOutcome = "Khi cầm M1887 móc chữ J xuống 10px rồi hất lên, app không nhận nhầm thành đặt keo và tự hòa hợp êm với lực Tầm Gần F1 (không bao giờ nhân đôi quá tay).",
            increaseWhen = "Kéo Thanh 3 lên nếu bắn địch đứng yên thì vào đầu nhưng bắn địch đang chạy toàn hụt phía sau hoặc dính thân.",
            decreaseWhen = "Hạ Thanh 3 xuống nếu kéo chéo bị lia ngang vượt quá trước mặt địch.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("strafe_x_boost & sustain_x_gain", "Tăng tốc độ lia ngang khi tay vuốt chéo theo địch đang chạy nhanh."),
                FormulaKeyExplainer("cone_power (Suy hao góc chéo)", "Số càng NHỎ (0.10–0.20) thì kéo chéo càng giữ trọn lực kéo lên đầu."),
                FormulaKeyExplainer("jdrag_valley_boost & j_unhook_px", "Độ nhạy móc đáy chữ J cho Shotgun / One-Tap.")
            )
        ),
        FormulaGuideItem(
            id = "scope_stribeck",
            numberTag = "04",
            title = "Bắn Ống Ngắm 2X / 4X (Phá Ngực F1 & Ngân Sách Đầu)",
            subtitle = "Tách biệt hoàn toàn với bắn thường · Mở 2X kéo cực nhẹ ở nhịp 1, khóa êm vùng đầu ở nhịp 2",
            formulaCode = "Cổng 0-Lag (1.5px) → Nhịp 1: Phá ngực F1 (+110px) → Nhịp 2: Hãm mượt theo Ngân sách đầu (580px)",
            rootOnlyNote = "Root: Tự đổi preset 2X/4X + ép lực ngắm · Không Root: Quy đổi độ nhạy 2X/4X + Nút Trợ năng",
            plainExplanation = "Khi bật ống ngắm 2X/4X, độ nhạy trong game bị bóp lại rất nặng. Công thức Ngắm 2X tách riêng khỏi công thức bắn gần và chia làm 2 nhịp: Nhịp 1 tung xung phá ngực ngay từ 1.5px đầu tiên; Nhịp 2 khi tổng quãng kéo đủ tầm đầu thì tự hạ êm xuống mức giữ đầu, đồng thời vẫn mở trục X nếu địch đang chạy ngang.",
            exampleScenario = "Ví dụ: Địch đứng tầm trung, bạn bật 2X và nhích tay lên 6px. Nhịp 1 cộng lực phá F1 +110px đưa tâm thẳng từ ngực lên trán ngay viên đầu, rồi hãm mượt ở đỉnh đầu.",
            exampleOutcome = "Bật 2X kéo thẳng thì Ray X giữ tâm không rung trái/phải; kéo chéo theo địch chạy thì trục X tự mở khóa bám theo đầu địch.",
            increaseWhen = "Chọn preset Tầm Gần trong mục Chi tiết → 04 hoặc tăng Thanh 1 & 2 nếu mở 2X kéo vẫn bị dính thân.",
            decreaseWhen = "Chọn preset Tầm Xa trong mục Chi tiết → 04 nếu ngắm xa bị rung hoặc nhích nhẹ đã quá đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Cổng Ngắm 0-Lag (1.5px)", "Bỏ độ trễ 16px thông thường để nhích nhẹ ngón cái là lực ngắm 2X chạy ngay."),
                FormulaKeyExplainer("scope_stiction_kick_px & head_budget_px", "Xung phá ngực nhịp 1 và tổng quãng đường từ ngực lên đầu để tự hãm."),
                FormulaKeyExplainer("scope_moving_track_x & x_rail_damp", "Đứng yên thì chống rung X; địch chạy thì tự mở X bám ngang theo đầu.")
            )
        ),
        FormulaGuideItem(
            id = "macro_overlay",
            numberTag = "05",
            title = "Macro Icon Nổi · Bật Ngắm 2X & Bù Kéo Đều 100Hz",
            subtitle = "Tự bấm 2X khi lia bắn + Kéo bù 100Hz tự động theo Thanh 2 & Thanh 4",
            formulaCode = "Lia 3px → Tự bấm 2X (4ms) · Sau 28ms → Kéo bù 2-pha 1350 px/s (Tự cuốn lại · Vuốt keo >10px ngắt <1ms)",
            rootOnlyNote = "Root: Kênh Slot-8/9 chạy song song không đụng ngón tay · Không Root: Trợ năng + Tâm Ngắm Nổi",
            plainExplanation = "Ở chế độ Root, Icon Nổi nghe trực tiếp cảm ứng nút Bắn: vừa nhích lên là tự bấm 2X, và ngay từ viên 2 Macro Bù Kéo Đều chạy song song ở tần số 100Hz giúp viên 2–15 luôn nhẹ bẫng ngay cả khi tay bạn chậm lại. Vuốt xuống đặt keo >10px hoặc nhả tay là ngắt tức thì trong chưa tới 1ms.",
            exampleScenario = "Ví dụ (Root): Sấy MP40/UMP ở mục Cơ bản, tốc độ Macro tự tính theo Thanh 2. Đúng 28ms sau khi lia nút bắn, Slot-8 trợ lực kéo đều xuyên suốt cả băng đạn.",
            exampleOutcome = "Ví dụ (Không Root): Bật Tâm Ngắm Nổi căn sẵn ngang cổ và dùng nút Trợ năng trên Icon Nổi để hỗ trợ nhịp kéo mà không cần Root.",
            increaseWhen = "Tăng Thanh 2 (hoặc vào Chi tiết → 04 tăng sc_speed_pxs) nếu muốn lực đẩy Macro mạnh hơn nữa.",
            decreaseWhen = "Hạ Thanh 2 (hoặc tắt nhanh nút 'Bù kéo đều 100Hz' trên màn hình Cơ bản) nếu thấy sấy dài bị đẩy quá đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("qs_delay_ms (4ms) & qs_hold_ms (28ms)", "Độ trễ và thời gian giữ chạm 2X — tự đồng bộ khi kéo Thanh 4."),
                FormulaKeyExplainer("sc_speed_pxs (1350 px/s) & Tự cuốn lại", "Tốc độ kéo bù 100Hz — tự đồng bộ khi kéo Thanh 2."),
                FormulaKeyExplainer("Ngắt tức thì khi đặt keo >10px", "Đảm bảo Macro không bao giờ cản trở pha kéo ngược đặt bom keo.")
            )
        ),
        FormulaGuideItem(
            id = "gloo_euro",
            numberTag = "06",
            title = "Đặt Keo Ngược Siêu Tốc & Lọc Rung Tay 1€",
            subtitle = "Chỉnh bằng Thanh 4 · Kéo keo xuống cực nhẹ (thoát sau 10px) + Lọc mượt đường vuốt",
            formulaCode = "sustain_escape_px = 10px · gain_y_down = 15.5x · down_boost_max = 24.0x · đảo chiều 4.2x · 1€ Filter",
            rootOnlyNote = "Root: Thoát sấy sau 10px + nhân lực vuốt xuống siêu tốc · Không Root: Độ nhạy Nhìn quanh",
            plainExplanation = "Đang sấy đầu lên trời mà kéo ngược tay xuống đặt bom keo bị nặng là do daemon giữ chế độ kéo lên quá lâu. Thanh 4 tự động rút ngắn quãng thoát kéo đầu xuống chỉ 8–14px, tăng lực vuốt xuống đặt keo và đảo chiều tức thì, đồng thời tối ưu tốc độ phản xạ bật ngắm 2X và độ mượt bộ lọc rung tay 1€.",
            exampleScenario = "Ví dụ: Bạn vừa kéo đầu xong, thấy địch phản công → đảo ngược ngón cái xuống chỉ 10px không cần nhấc tay. Hệ thống lập tức ngắt kéo lên và nhân lực vuốt xuống 15.5x–24x đặt keo ngồi ngay dưới chân.",
            exampleOutcome = "Lực kéo keo xuống hoàn toàn tách biệt với lực kéo đầu lên — tăng Thanh 4 không bao giờ làm thay đổi cảm giác kéo đầu ở Thanh 1 và Thanh 2.",
            increaseWhen = "Kéo Thanh 4 lên nếu muốn vẩy keo ngồi nhanh hơn nữa hoặc bật 2X nhanh hơn.",
            decreaseWhen = "Hạ Thanh 4 xuống nếu kéo keo bị quay xuống chân quá nhanh hoặc muốn lọc rung tay đầm hơn.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("sustain_escape_px (10px)", "Chìa khóa thoát keo tức thì: chỉ cần nhích tay ngược xuống 10px là thả ngay chế độ sấy đầu."),
                FormulaKeyExplainer("gain_y_down & down_boost_max & gloo_reversal_mult", "Lực khuếch đại riêng cho chiều vuốt xuống đặt bom keo, 0% ảnh hưởng kéo lên."),
                FormulaKeyExplainer("euro_min_cutoff & euro_beta (Lọc 1€)", "Khử rung tay khi giữ tâm chậm mà không gây trễ lúc vuốt nhanh.")
            )
        )
    )
}


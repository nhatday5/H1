package com.example.model

import kotlin.math.roundToInt

/**
 * Execution mode selected by the user (or auto-suggested when Root is unavailable).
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
        summary = "Nạp thẳng 59 khóa tầng Kernel + Auto-Tilt · Áp lực evdev · Hành lang đầu · pointer_speed=7 (chỉ mở khi uid=0)"
    ),
    NO_ROOT(
        key = "no_root",
        shortLabel = "Không Root",
        label = "Chế độ Không Root",
        summary = "An toàn không dùng Trợ năng hay Icon nổi · Quy đổi Độ nhạy Free Fire, DPI & luyện vuốt chuẩn"
    )
}

enum class TuneSubTab(val key: String, val label: String) {
    BASIC("basic", "Cơ bản"),
    DUEL("duel", "Đấu A/B"),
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
 * Snapshot of the 5 strictly orthogonal Smart Master Sliders derived from the active EngineConfig.
 * Each slider owns a 100% DISJOINT set of sub-formulas (ZERO parameter collision between sliders):
 *  1. f1CloseHeadPct   -> Close-Range F1 & break_boost/lead_gain (Hipfire only)
 *  2. liftAndSustainPct-> Hipfire v8 g_mid, cushion, brake, sustain, Macro 100Hz (Hipfire only)
 *  3. strafeTrackPct   -> Hipfire Strafe X, J-Drag, cone_power (Hipfire only)
 *  4. glooReflexPct    -> Gloo Reversal, cam_gain_high, Filter 1€/α-β-γ, Quick-Scope timing
 *  5. scopeUltraLightPct -> ALL Scope 2X/4X Ultra-Light Full-Range parameters (100% isolated from Hipfire!)
 */
data class MasterControlsSnapshot(
    val f1CloseHeadPct: Int,
    val liftAndSustainPct: Int,
    val strafeTrackPct: Int,
    val glooReflexPct: Int,
    val scopeUltraLightPct: Int
)

object UnifiedTuningMapper {

    fun snapshot(cfg: EngineConfig): MasterControlsSnapshot {
        // 1. Thanh 1 · Bật Đầu Viên 1 & Tầm Gần (v8 baseline centered ~45-55%)
        val f1CloseHead = if (!cfg.closeRange.enabled) {
            0
        } else {
            val boostNorm = ((cfg.closeRange.boostMult - 1.35f) / (4.40f - 1.35f)).coerceIn(0f, 1f)
            val jerkNorm = ((cfg.closeRange.f1JerkBoost - 1.15f) / (3.30f - 1.15f)).coerceIn(0f, 1f)
            ((boostNorm * 0.55f + jerkNorm * 0.45f) * 100f).roundToInt().coerceIn(0, 100)
        }

        // 2. Thanh 2 · Độ Nhạy Kéo Tổng & Sấy Viên 2–15 (v8 baseline: g_mid 9.6x, sustain 26x)
        val gMidNorm = ((cfg.gMid - 4.50f) / (26.00f - 4.50f)).coerceIn(0f, 1f)
        val sustainNorm = ((cfg.sustainUpGain - 10.00f) / (60.00f - 10.00f)).coerceIn(0f, 1f)
        val liftAndSustain = ((gMidNorm * 0.50f + sustainNorm * 0.50f) * 100f).roundToInt().coerceIn(0, 100)

        // 3. Thanh 3 · Bám Địch Chạy Ngang & Móc Chữ J (Hipfire only)
        val strafe = ((cfg.strafeXBoost - 2.00f) / (8.50f - 2.00f) * 100f).roundToInt().coerceIn(0, 100)

        // 4. Thanh 4 · Đặt Keo Ngược & Phản Xạ + Lọc Rung
        val gloo = ((cfg.downBoostMax - 12.00f) / (56.00f - 12.00f) * 100f).roundToInt().coerceIn(0, 100)

        // 5. Thanh 5 · Ống Ngắm 2X/4X Siêu Nhạy Toàn Dải (100% độc lập khỏi Bắn thường!)
        val scBaseNorm = ((cfg.scopeConfig.baseGain - 10.00f) / (42.00f - 10.00f)).coerceIn(0f, 1f)
        val scAfterNorm = ((cfg.scopeConfig.afterCap - 18.00f) / (90.00f - 18.00f)).coerceIn(0f, 1f)
        val scopePct = ((scBaseNorm * 0.55f + scAfterNorm * 0.45f) * 100f).roundToInt().coerceIn(0, 100)

        return MasterControlsSnapshot(
            f1CloseHeadPct = f1CloseHead,
            liftAndSustainPct = liftAndSustain,
            strafeTrackPct = strafe,
            glooReflexPct = gloo,
            scopeUltraLightPct = scopePct
        )
    }

    /**
     * Thanh 1: Bật Đầu Viên 1 & Phá Ngực Tầm Gần (Chuẩn v8).
     * Disjoint ownership: closeRange.*, breakBoost, daemon.{breakPx, leadGain, leadMax, kSlope, velLowPx}.
     * ZERO overlap with scopeConfig.*!
     */
    fun applyMasterF1CloseHead(cfg: EngineConfig, pct: Int): EngineConfig {
        val clamped = pct.coerceIn(0, 100)
        val t = clamped / 100f
        val newBoost = round2(1.35f + t * 3.05f)                      // 1.35 -> 4.40 (v8 ~2.25)
        val newF1Jerk = round2(1.15f + t * 2.15f)                     // 1.15 -> 3.30 (v8 ~1.58)
        val newSnapKick = (16f + t * 114f).roundToInt().toFloat()     // 16 -> 130 px (v8 ~44)
        val newPunchPx = (48f + t * 56f).roundToInt().toFloat()       // 48 -> 104 px (v8 ~68)
        val newVelMin = (320f - t * 185f).roundToInt().toFloat()      // 320 -> 135 px/s (v8 ~240)
        val newSettleDamp = round2(0.94f - t * 0.07f)                 // 0.94 -> 0.87
        val newBreakBoost = round2(1.10f + t * 3.90f)                 // 1.10 -> 5.00 (v8 ~1.85)
        val newBreakPx = (40f + t * 32f).roundToInt().toFloat()       // 40 -> 72 px (v8 ~50)
        val newLeadGain = round2(1.20f + t * 3.80f)                   // 1.20 -> 5.00 (v8 ~2.20)
        val newLeadMax = round2(1.10f + t * 2.40f)                    // 1.10 -> 3.50 (v8 ~1.80)
        val newKSlope = round2(1.65f + t * 1.85f)                     // 1.65 -> 3.50 (v8 ~2.15)
        val newVelLow = (12f - t * 10f).roundToInt().toFloat()        // 12 -> 2 px (v8 ~6)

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
     * Thanh 2: Độ Nhạy Kéo Tổng & Sấy Viên 2–15 (Chuẩn bản cũ v8).
     * Disjoint ownership: gMid, brakeGain, sustainUpGain, syncSpeed, syncMotivity, driveCapMax,
     * daemon.{gainYBase, cushionGain, brakeRatio, brakeMinOutPx, sustainUpClamp, sustainDelayS,
     * sustainDownDamp, velHighPx, gainYMax, optDriveCap}, steadyClimb.{speedPxS, durationMs, delayMs, decelTriggerPxS}.
     * ZERO overlap with scopeConfig.*!
     */
    fun applyMasterLiftAndSustain(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newGMid = round2(4.50f + t * 21.50f)                       // 4.50 -> 26.00 (v8 ~9.60)
        val newCushion = round2(8.00f + t * 42.00f)                    // 8.00 -> 50.00 (v8 ~18.50)
        val newBrakeGain = round2(8.00f + t * 38.00f)                  // 8.00 -> 46.00 (v8 ~17.50)
        val newBrakeMinOut = (560f + t * 1340f).roundToInt().toFloat() // 560 -> 1900 px
        val newSustainUp = round2(10.00f + t * 50.00f)                 // 10.00 -> 60.00 (v8 ~26.00)
        val newSustainDelay = round2(0.05f - t * 0.04f)                // 0.05s -> 0.01s
        val newDownDamp = round2(0.42f - t * 0.16f)                    // 0.42 -> 0.26
        val newVMid = (125f - t * 95f).roundToInt().toFloat()          // 125 -> 30 px/s (v8 ~65)
        val newVelHigh = (240f - t * 155f).roundToInt().toFloat()      // 240 -> 85 px/s (v8 ~140)
        val newMotivity = round2(1.70f + t * 2.50f)                    // 1.70 -> 4.20 (v8 ~2.40)
        val newGainYMax = round2(24.00f + t * 86.00f)                  // 24.00 -> 110.00 (v8 ~48)
        val newDriveCap = round2((newGainYMax + 6.00f).coerceAtMost(200.00f))
        val newMacroSpeed = (800 + (t * 2400f).roundToInt()).coerceIn(800, 3200)
        val newMacroDuration = (900 + (t * 900f).roundToInt()).coerceIn(900, 1800)
        val newMacroDelay = (40 - (t * 24f).roundToInt()).coerceIn(16, 40)

        return cfg.copy(
            gMid = newGMid,
            brakeGain = newBrakeGain,
            sustainUpGain = newSustainUp,
            syncSpeed = newVMid,
            syncMotivity = newMotivity,
            driveCapMax = newDriveCap,
            steadyClimb = cfg.steadyClimb.copy(
                speedPxS = newMacroSpeed,
                durationMs = newMacroDuration,
                delayMs = newMacroDelay,
                decelTriggerPxS = 0
            ),
            daemon = cfg.daemon.copy(
                optDriveCap = false,
                gainYBase = round2(newGMid + 0.60f),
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
     * Thanh 3: Bám Địch Chạy Ngang & Móc Chữ J (Chuẩn v8 · Hipfire only).
     * Disjoint ownership: strafeMode, strafeXBoost, jdragValleyBoost,
     * daemon.{sustainXGain, gainX, conePower, jUnhookPx}.
     * ZERO overlap with scopeConfig.*!
     */
    fun applyMasterStrafe(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newStrafeX = round2(2.00f + t * 6.50f)                     // 2.00 -> 8.50 (v8 ~3.80)
        val newSustainX = round2(2.20f + t * 7.00f)                    // 2.20 -> 9.20 (v8 ~4.00)
        val newGainX = round2(1.80f + t * 4.70f)                       // 1.80 -> 6.50 (v8 ~3.00)
        val newConePower = round2(0.45f - t * 0.40f)                   // 0.45 -> 0.05 (v8 ~0.14)
        val newJValley = round2(1.25f + t * 1.95f)                     // 1.25 -> 3.20 (v8 ~1.65)
        val newJUnhook = (14f - t * 9f).roundToInt().toFloat()         // 14 -> 5 px (v8 ~9)

        return cfg.copy(
            strafeMode = pct >= 15,
            strafeXBoost = newStrafeX,
            jdragValleyBoost = newJValley,
            daemon = cfg.daemon.copy(
                gainX = newGainX,
                sustainXGain = newSustainX,
                conePower = newConePower,
                jUnhookPx = newJUnhook
            )
        )
    }

    /**
     * Thanh 4: Đặt Keo Ngược Siêu Tốc & Phản Xạ Bật Ngắm + Lọc Rung 1€ / α-β-γ.
     * Disjoint ownership: downBoostMax, camGainHigh, euroMinCutoff, euroBeta,
     * daemon.{gainYDown, sustainEscapePx}, gestureGate.{glooDownBypass, glooReversalEnabled, glooReversalMult},
     * quickScope.{triggerDelayMs, tapHoldMs}.
     */
    fun applyMasterGlooReflex(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newDownBoost = round2(12.00f + t * 44.00f)                 // 12.00 -> 56.00 (v8 ~24.00)
        val newGainYDown = round2(8.00f + t * 32.00f)                  // 8.00 -> 40.00 (v8 ~15.50)
        val newRevMult = round2(2.40f + t * 7.10f)                     // 2.40 -> 9.50 (v8 ~4.20)
        val newEscapePx = (14f - t * 8f).roundToInt().toFloat()        // 14 -> 6 px (v8 ~10)
        val newCamHigh = round2(1.80f + t * 4.20f)                     // 1.80 -> 6.00 (v8 ~2.60)
        val newEuroCutoff = round2(6.5f + t * 25.5f)                   // 6.5 -> 32.0 Hz (higher = lower lag!)
        val newEuroBeta = round2(0.20f + t * 2.20f)                    // 0.20 -> 2.40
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

    /**
     * Thanh 5 (ĐỘC LẬP 100%): Ống Ngắm 2X / 4X Siêu Nhạy Toàn Dải.
     * Disjoint ownership: scopeConfig.{baseGain, breakBoost, stictionKickPx, headBrake,
     * afterCap, movingTrackX, diagYComp, derivKick}.
     * Dragging Slider #5 NEVER alters a single Hipfire parameter!
     */
    fun applyMasterScopeUltraLight(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newBaseGain = round2(10.00f + t * 32.00f)                  // 10.0 -> 42.0x (default ~22x)
        val newBreakBoost = round2(2.40f + t * 7.60f)                  // 2.40 -> 10.0x (default ~5.4x)
        val newStictionKick = (100f + t * 320f).roundToInt().toFloat() // 100 -> 420px (default ~260px)
        val newHeadBrake = round2(1.30f + t * 2.50f)                   // 1.30 -> 3.80x (default ~2.25x)
        val newAfterCap = round2(18.00f + t * 72.00f)                  // 18.0 -> 90.0x (default ~48x)
        val newMovingX = round2(1.60f + t * 4.90f)                     // 1.60 -> 6.50x (default ~3.6x)
        val newDiagYComp = round2(0.60f + t * 0.40f)                   // 0.60 -> 1.00 (default ~0.90)
        val newDerivKick = round2(0.90f + t * 3.10f)                   // 0.90 -> 4.00 (default ~2.10)

        return cfg.copy(
            scopeConfig = cfg.scopeConfig.copy(
                enabled = true,
                baseGain = newBaseGain,
                breakBoost = newBreakBoost,
                stictionKickPx = newStictionKick,
                headBrake = newHeadBrake,
                afterCap = newAfterCap,
                movingTrackX = newMovingX,
                diagYComp = newDiagYComp,
                derivKick = newDerivKick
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
        // Free Fire OB44+ uses 0..200 sensitivity scale — balanced so it never overspins!
        val general = (128 + (m.liftAndSustainPct * 0.34f) + (m.f1CloseHeadPct * 0.12f)).roundToInt().coerceIn(115, 195)
        val redDot = (126 + (m.f1CloseHeadPct * 0.24f) + (m.liftAndSustainPct * 0.26f)).roundToInt().coerceIn(115, 195)
        val scope2x = (135 + (m.scopeUltraLightPct * 0.45f)).roundToInt().coerceIn(125, 198)
        val scope4x = (130 + (m.scopeUltraLightPct * 0.48f)).roundToInt().coerceIn(120, 198)
        val sniper = (82 + (m.scopeUltraLightPct * 0.28f) + (m.strafeTrackPct * 0.14f)).roundToInt().coerceIn(75, 140)
        val freeLook = (105 + (m.glooReflexPct * 0.45f)).roundToInt().coerceIn(95, 165)

        val fireButtonPct = (55 - (m.f1CloseHeadPct * 0.06f) - (m.liftAndSustainPct * 0.05f)).roundToInt().coerceIn(44, 58)
        // Conservative Smallest Width close to stock phone DPI (392..448dp — never absurdly high!)
        val smallestWidthDp = (392 + (m.liftAndSustainPct * 0.36f) + (m.scopeUltraLightPct * 0.18f)).roundToInt().coerceIn(392, 448)

        val tip = when (cfg.daemon.activePreset) {
            DaemonCombatPreset.MEDIUM_BALANCED ->
                "Chế độ Nhạy Trung Bình: GIỮ NGUYÊN DPI gốc của máy (không cần tăng DPI), chỉ chỉnh độ nhạy trong game khoảng $general / $redDot để bắn êm chắc tay."
            DaemonCombatPreset.DEVICE_STOCK ->
                "Mặc Định Gốc Máy: giữ nguyên 100% DPI gốc & tốc độ con trỏ mặc định (0) của điện thoại."
            DaemonCombatPreset.ROOT_HEADSHOT_APEX ->
                "Root Kéo Đầu Chuẩn · Apex chỉ mở khóa khi có Root (uid=0), giữ nguyên DPI gốc máy & tự hoàn nguyên nếu xóa app."
            DaemonCombatPreset.SMG_STEADY_SPRAY ->
                "Nhạy cao v8: đặt Nút Bắn $fireButtonPct%, hất dứt khoát ngay khung hình đầu để Viên 1 tách ngực."
            DaemonCombatPreset.SCOPE_2X_4X ->
                "Ống Ngắm 2X/4X: đặt Ống ngắm 2X = $scope2x · 4X = $scope4x trong game để bật ống lên kéo mượt toàn dải."
            DaemonCombatPreset.SHOTGUN_JDRAG ->
                "Đặt Nút Bắn $fireButtonPct%, vuốt nhẹ chữ J hướng theo chiều địch chạy để viên M1887 ăn ngay đầu ở cự ly gần."
            DaemonCombatPreset.PURE_STABILIZER ->
                "Ổn Định 1.5s: đo cảm giác xoay cam chuẩn trong tab Vùng nút (chế độ KHÔNG bắn) rồi giữ nhịp loạt ngắn ${cfg.hipfireStabilizer.burstTargetMs}ms."
            else ->
                "Ưu tiên giữ nguyên DPI gốc của máy; chỉ đổi Smallest Width nhẹ lên ${smallestWidthDp}dp nếu thấy quá chậm."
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
            pointerSpeedText = "Mặc định máy (0) · Không ép Max",
            playStyleTip = tip
        )
    }

    fun generateNoRootAdbCommand(cfg: EngineConfig): String {
        val dpi = cfg.daemon.targetDpi
        return buildString {
            appendLine("# Khôi phục 100% DPI & Tốc độ con trỏ gốc của máy (ADB / Shizuku):")
            appendLine("adb shell wm density reset")
            appendLine("adb shell settings put system pointer_speed 0")
            if (dpi in 320..640) {
                appendLine("# Nếu muốn thử DPI tùy chọn ($dpi):")
                append("adb shell wm density $dpi")
            } else {
                append("# Đang chọn GIỮ NGUYÊN DPI GỐC CỦA MÁY (không ép tăng DPI)")
            }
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
            title = "Phá Ngực Viên 1 & Tầm Gần (Stribeck-Jerk vs LuGre)",
            subtitle = "Chỉnh bằng Thanh 1 · Chọn A/B tại tab Đấu A/B · Tách 100% Ống ngắm & Keo",
            formulaCode = "A: Stribeck-Jerk (1.58x · +44px)  |  B: LuGre Bristle (ż = v − |v|z/g(v), xóa khựng 0–8px)",
            rootOnlyNote = "Root: Tự đồng bộ qua k_slope, lead_max, break_boost, vel_low_px (giữ đúng 59 khóa thật)",
            plainExplanation = "Lý do bắn gần 2–10m viên đầu tiên rất dễ dính ngực là vì góc từ ngực lên đầu rất lớn và lực hút ngực của game mạnh nhất ở cự ly gần, trong khi viên 1 rời nòng chỉ sau 25–45ms. Bạn có thể chọn giữa Công thức A (Stribeck-Jerk bùng xung theo cú giật tay) hoặc Công thức B (LuGre Dynamic Bristle — mô hình lò xo vi mô chuyên dụng triệt tiêu hoàn toàn hiện tượng khựng-giật ở 0–8px đầu). Cả hai đều tự động đóng về 0% khi bắn xa kéo chậm, mở 2X hoặc vuốt xuống đặt keo.",
            exampleScenario = "Ví dụ: Địch áp sát 4m. Bạn chạm nút bắn và hất ngón cái lên 12px trong 18ms đầu. Stribeck tung xung bứt tức thì; còn LuGre nạp ứng suất lò xo đẩy tâm trượt mượt qua cổ lên thẳng trán ngay viên số 1.",
            exampleOutcome = "Bắn địch đứng xa 40m (kéo chậm) hoặc vuốt xuống đặt keo thì tầng F1 hoàn toàn nghỉ — không bao giờ làm bay tâm hay chồng xung với J-Drag.",
            increaseWhen = "Kéo Thanh 1 lên (hoặc đổi sang B · LuGre tại tab Đấu A/B) nếu áp sát 2–6m viên đầu vẫn dính cổ/ngực.",
            decreaseWhen = "Hạ Thanh 1 xuống (hoặc chọn 'Vừa Tay') nếu bắn gần viên đầu tiên vọt nhẹ qua đỉnh đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("cr_f1_jerk_boost (1.58x) & cr_boost_mult (2.25x)", "Lực giật tức thì trong đúng cửa sổ ra đạn viên 1 chuẩn bản cũ v8."),
                FormulaKeyExplainer("cr_snap_kick_px (+44px) & cr_punch_px (68px)", "Xung đẩy rời ngực và độ dài quãng kéo tầm gần trước khi bàn giao sang sấy viên 2."),
                FormulaKeyExplainer("cr_vel_min_pxs (240 px/s)", "Cổng tách tầm xa/gần: vuốt chậm tầm xa bỏ qua 100%, hất nhanh tầm gần bật ngay."),
                FormulaKeyExplainer("Đấu A/B: Stribeck vs LuGre", "Stribeck hợp kiểu hất tay mạnh dứt khoát; LuGre hợp kiểu kéo gọn liên tục chống khựng 0–8px.")
            )
        ),
        FormulaGuideItem(
            id = "lift_sustain",
            numberTag = "02",
            title = "Nền Bắn Thường v8 & Sấy Viên 2–15 (Sync vs Nat-Jump · Inv-Vel vs Sliding-PD)",
            subtitle = "Chỉnh bằng Thanh 2 · Cảm giác bén gọn đúng bản cũ v8, không bay tâm lỏng tay",
            formulaCode = "Nền v8: g_mid 9.6x · Sấy 26.0x · Đệm 18.5x  |  A: Inv-Vel (480/v)^0.42  vs  B: Sliding-Mode PD",
            rootOnlyNote = "Root: Tắt trần cắt ngọn (opt_drive_cap=0) + chiếu thẳng 59 khóa · Không Root: Red Dot & DPI",
            plainExplanation = "Khôi phục toàn bộ độ cân bằng bén tay của bản cũ v8 (g_mid 9.6x, cushion 18.5x, brake 17.5x, sustain 26x, Macro 1350 px/s) để bạn giữ được độ chắc tay tối đa. Ở tab Đấu A/B, bạn còn có thể thử Đường cong nền B (Natural-Jump: vi mô cực đầm, vượt ngưỡng là nhảy vọt lên lực đỉnh) và Tầng sấy B (Sliding Mode Nonlinear PD: tăng tốc gắt ở thân rồi hãm hữu hạn tại đỉnh đầu với 0% vượt lố).",
            exampleScenario = "Ví dụ: Sấy nguyên băng MP40/UMP. Đúng 20ms sau viên đầu, tầng Sấy kích hoạt — dù ngón cái bạn chậm xuống, tâm vẫn bám đầu nhẹ bẫng thay vì rớt xuống ngực.",
            exampleOutcome = "Cảm giác kéo bắn thường gọn, đầm, bén đúng bản v8, hoàn toàn tách biệt với Thanh 5 của Ống ngắm 2X/4X.",
            increaseWhen = "Kéo Thanh 2 lên nếu thấy tổng thể bắn thường hơi nặng tay hoặc sấy viên 2–15 bị tụt ngực.",
            decreaseWhen = "Hạ Thanh 2 xuống nếu kéo bắn thường bị vượt quá đỉnh đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("g_mid (9.60x) & v_mid (65 px/s)", "Độ nhạy nền chuẩn bản cũ v8 và điểm giữa chuyển tầng tốc độ."),
                FormulaKeyExplainer("cushion_gain (18.5x) & brake_gain (17.5x)", "Cầu đẩy phá tường nặng giữa viên 1 và viên 2."),
                FormulaKeyExplainer("sustain_up_gain / clamp (26.0x) & trễ 20ms", "Lực sấy chính viên 2–15 kèm tùy chọn Bù Nghịch Đảo hoặc Sliding-PD."),
                FormulaKeyExplainer("Macro 100Hz (1350 px/s)", "Tự động đồng bộ theo Thanh 2, ngắt <1ms khi nhả tay hoặc đặt keo.")
            )
        ),
        FormulaGuideItem(
            id = "scope_ultra_light",
            numberTag = "03",
            title = "Ống Ngắm 2X / 4X Siêu Nhạy Toàn Dải (Inverse-FOV vs Monitor-Distance 178%)",
            subtitle = "Chỉnh độc lập bằng Thanh 5 · Bật ống lên là kéo vút đầu từ viên 1 tới hết băng",
            formulaCode = "Nền 22.0x · Phá F1 +260px · Sấy 2+ 48.0x  |  A: Inv-FOV tan(θ_hip)/tan(θ_ads)  vs  B: MD-178% Edge",
            rootOnlyNote = "Tách riêng 100% khỏi Bắn thường (kéo Thanh 5 không làm lệch bắn thường)",
            plainExplanation = "Free Fire bóp độ nhạy rất nặng khi bật ống ngắm 2X/4X vì thu hẹp góc nhìn (FOV). Thanh 5 độc lập nâng mạnh toàn dải Ống ngắm (nền 22x, phá ngực +260px, trần sấy 48x, bám ngang 3.6x). Công thức A (Inverse-FOV Optical Rocket) nhân bù nghịch đảo góc nhìn xuyên suốt cả dải để bật 2X/4X nhẹ tênh như không có lực cản; Công thức B (Monitor-Distance 178%) đồng bộ quãng lia chéo viền màn hình cực lợi khi đuổi địch chạy lúc mở ngắm.",
            exampleScenario = "Ví dụ: Địch đứng tầm trung hoặc đang chạy ngang, bạn bật 2X và chỉ nhích nhẹ ngón cái 4–6px. Nhờ nền 22x + xung +260px + bù Inverse-FOV, tâm vút thẳng từ ngực lên trán ngay viên đầu và viên 2–10 vẫn nhẹ tênh.",
            exampleOutcome = "Bạn có thể đẩy Thanh 5 lên 80–100% cho ống ngắm siêu nhẹ mà cảm giác bắn thường (Thanh 1–4) vẫn giữ nguyên 100% chuẩn v8!",
            increaseWhen = "Kéo Thanh 5 lên (hoặc chọn tầm Gần 2X) nếu muốn bật 2X/4X kéo nhẹ bẫng hơn nữa.",
            decreaseWhen = "Hạ Thanh 5 xuống (hoặc chọn tầm Xa 4X) nếu mở 4X tầm xa bị quá nhẹ.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("scope_base_gain (22.0x) & scope_after_cap (48.0x)", "Lực nền và trần sấy viên 2+ cực cao giúp 2X/4X nhẹ toàn dải."),
                FormulaKeyExplainer("scope_stiction_kick (+260px) & break_boost (5.4x)", "Xung đạn đạo phá ngực tức thì ngay 0–20ms đầu khi mở ống ngắm."),
                FormulaKeyExplainer("scope_moving_x (3.60x) & diag_y_comp (0.90)", "Bám ngang siêu nhẹ và bù gần 100% lực nâng đầu khi kéo chéo."),
                FormulaKeyExplainer("Đấu A/B: Inverse-FOV vs MD-178%", "A cho cảm giác siêu nhẹ toàn dải kéo thẳng; B cực mạnh khi flick chéo địch chạy ngang.")
            )
        ),
        FormulaGuideItem(
            id = "strafe_jdrag",
            numberTag = "04",
            title = "Bám Địch Chạy Ngang & Móc Chữ J (Strafe + J-Drag)",
            subtitle = "Chỉnh bằng Thanh 3 · Giữ trọn lực lên đầu khi kéo chéo và bứt tốc đúng đáy chữ J",
            formulaCode = "Suy hao góc chéo = cos(θ)^cone_power (0.14) · Đáy chữ J (9px) tự dời mốc kéo + Bám X 3.8x",
            rootOnlyNote = "Root: Tự nhận đáy chữ J + bù trục X · Không Root: Luyện góc vuốt trực tiếp ở tab Vùng nút",
            plainExplanation = "Khi địch chạy cắt ngang, tay bạn buộc phải kéo chéo 35–45°. Thanh 3 hạ suy hao góc chéo (cone_power = 0.14) để kéo chéo mạnh ngang kéo thẳng, nâng lực bám ngang X (3.8x–4.0x) và tinh chỉnh móc đáy chữ J (j_unhook_px = 9px) cho Shotgun/One-Tap mà không bao giờ nhận nhầm thành đặt keo.",
            exampleScenario = "Ví dụ: Địch chạy ngang từ trái sang phải, bạn kéo chéo 40°. Nhờ cone_power = 0.14 và strafe_x_boost = 3.80x, tâm vừa kịp đầu địch chạy vừa không bị sụt lực Y.",
            exampleOutcome = "Móc chữ J bằng M1887 tự động hòa hợp theo đường bao trội với Kéo Tầm Gần F1 (không bao giờ nhân đôi quá tay).",
            increaseWhen = "Kéo Thanh 3 lên nếu bắn địch chạy ngang hay bị tụt tâm phía sau hoặc dính thân.",
            decreaseWhen = "Hạ Thanh 3 xuống nếu kéo chéo bị lia ngang vượt quá trước mặt địch.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("strafe_x_boost (3.80x) & sustain_x_gain (4.00x)", "Lực bám ngang theo địch chạy khi đang kéo đầu và giữ sấy."),
                FormulaKeyExplainer("cone_power (0.14)", "Càng gần 0 thì kéo chéo càng giữ trọn 100% lực kéo lên đầu."),
                FormulaKeyExplainer("jdrag_valley_boost (1.65x) & j_unhook_px (9px)", "Lực bật và độ nhạy nhận diện đáy chữ J cho Shotgun / One-Tap.")
            )
        ),
        FormulaGuideItem(
            id = "gloo_filter",
            numberTag = "05",
            title = "Đặt Keo Ngược 0-Lag & Lọc Tín Hiệu (1€ Adaptive vs α-β-γ Kalman)",
            subtitle = "Chỉnh bằng Thanh 4 · Chọn A/B tại Đấu A/B · Thoát sấy sau 10px đặt keo tức thì",
            formulaCode = "Thoát keo 10px · gain_y_down 15.5x · down_boost 24x  |  A: 1€ (fc = fmin+β|v|)  vs  B: α-β-γ Dự báo 8ms",
            rootOnlyNote = "Root: Thoát sấy tức thì + chiếu hệ số lọc sang euro_min_cutoff/euro_beta · Không Root: Free Look",
            plainExplanation = "Thanh 4 quản lý riêng chiều vuốt xuống đặt bom keo (thoát sau 10px, không chạm vào kéo đầu), tốc độ bật ngắm nhanh Quick-Scope (4ms) và bộ lọc tín hiệu cảm ứng. Ở tab Đấu A/B, Công thức A (1€ Filter CHI 2012) cho độ mượt chuẩn xác không rung tay; còn Công thức B (Alpha-Beta-Gamma Predictive Kalman) dự báo trước vị trí ngón cái 6–12ms dựa trên tốc độ & gia tốc để triệt tiêu độ trễ hiển thị màn hình!",
            exampleScenario = "Ví dụ: Đang sấy lên đầu, bạn gạt ngược ngón cái xuống 10px không cần nhấc tay → ngắt kéo đầu trong <1ms, xả 24x × 4.2x đặt keo ngồi ngay dưới chân. Với bộ lọc α-β-γ, cú đảo chiều còn phản hồi sớm hơn ~8ms.",
            exampleOutcome = "Tăng Thanh 4 giúp vẩy keo siêu nhanh và giảm độ trễ cảm ứng mà 0% làm thay đổi cảm giác kéo đầu.",
            increaseWhen = "Kéo Thanh 4 lên nếu muốn vẩy keo ngồi nhanh hơn nữa hoặc cảm ứng phản hồi tức thì hơn.",
            decreaseWhen = "Hạ Thanh 4 xuống nếu đặt keo bị quay quá nhanh xuống chân hoặc muốn lọc rung tay đầm hơn.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("sustain_escape_px (10px) & gloo_reversal_mult (4.2x)", "Quãng thoát sấy để đảo chiều đặt keo lập tức mà không cần nhấc tay."),
                FormulaKeyExplainer("gain_y_down (15.5x) & down_boost_max (24.0x)", "Lực kéo riêng chiều đi xuống đặt bom keo."),
                FormulaKeyExplainer("Đấu A/B: 1€ Adaptive vs α-β-γ Predictive", "1€ ưu tiên độ đầm sạch nhiễu; α-β-γ dự báo gia tốc bù trễ màn hình 6–12ms.")
            )
        ),
        FormulaGuideItem(
            id = "stabilizer_1500",
            numberTag = "06",
            title = "Ổn Định Input Thuần & Nhịp Giữ Cò 1.5s (Hip-Fire vs 2X/4X)",
            subtitle = "Preset #6 · Mượt nhịp đầu, liên tục qua mốc 1.5s, đo chuẩn KHÔNG bắn & tách riêng Ống ngắm",
            formulaCode = "t(ms) = 1 − min(ms / 1500, 1)  ·  Đo chuẩn không bắn: 0.4345°/đv · Deadzone 12px · FOV 60°",
            rootOnlyNote = "Thuần input cảm ứng 100% — tự chiếu gọn sang đúng 59 khóa chuẩn của daemon Root, không đụng 2X/4X",
            plainExplanation = "Trong thực chiến hip-fire, lực bám mục tiêu mạnh nhất ở khung hình đầu tiên của loạt bắn (t = 100%) rồi giảm tuyến tính về 0% sau đúng 1.5 giây giữ cò liên tục, và reset về đầu mỗi khi nhả cò. Vì vậy TouchSwitch cung cấp Bộ Ổn Định Input Thuần gồm 4 nguyên tắc thực chiến: (1) làm êm xung mở màn ở 0–120ms đầu để tránh nổ gain vọt ngược khi lực bám giảm; (2) chuyển lực liên tục C¹ dọc 0→1500ms để không hẫng tay tại mốc 1.5s; (3) giới hạn trần đảo chiều trong lúc đang bắn để chống khựng rồi văng đột ngột; và (4) hướng dẫn nhịp bắn ngắn 350–650ms giúp reset cò gọn. Toàn bộ cơ chế này CHỈ áp dụng cho Hip-Fire, tách biệt 100% khỏi Ống ngắm 2X/4X.",
            exampleScenario = "Ví dụ: Trước khi vào trận, mở tab Vùng nút → chế độ 'Đo Chuẩn KHÔNG Bắn' để căn đúng độ nhạy xoay cam thật (chuẩn tham chiếu 0.4345°/đv, deadzone 12px, FOV 60°). Khi giao tranh, bật Preset 'Ổn Định Thực Chiến · 1.5s' và giữ nhịp loạt ngắn ~450ms rồi nhả cò reset.",
            exampleOutcome = "Tâm đi mượt từ viên đầu tới quá 1.5s không bị văng ngược hay hẫng bậc; xoay cam ngoài lúc bắn vẫn sạch chuẩn; Ống ngắm 2X/4X giữ nguyên cài đặt độc lập.",
            increaseWhen = "Tăng Hệ số vùng bắn (75–100%) hoặc chọn nhịp 650–900ms nếu bạn hay sấy băng dài và muốn tay kéo nhẹ hơn.",
            decreaseWhen = "Hạ Hệ số vùng bắn (45–65%) và bật đủ 3 khóa (Chống nổ F1 · Mượt 1.5s · Giảm văng) nếu hay bị văng tâm ngược lúc sấy hoặc vừa thả cò.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Chống nổ nhịp đầu (0–120ms)", "Giảm bớt xung đột biến ở khung hình 0 để tránh tâm bật văng ngay khi lực bám giảm ở khung hình tiếp theo."),
                FormulaKeyExplainer("Chuyển mượt C¹ qua 1.5s", "Hòa chuyển êm theo đường cong liên tục dọc 0→1500ms, tuyệt đối không tạo bước nhảy gắt tại mốc 1.5 giây."),
                FormulaKeyExplainer("Giảm văng đảo chiều (≤22x)", "Giới hạn hệ số đảo chiều cực đoan trong lúc đang bắn liên tục để tránh hiện tượng bị đè rồi văng quá tay."),
                FormulaKeyExplainer("Đo chuẩn KHÔNG bắn & tách 2X/4X", "Đo cảm giác xoay cam thuần khi không bắn trong tab Vùng nút; không bao giờ suy diễn nhịp 1.5s sang Ống ngắm 2X/4X.")
            )
        ),
        FormulaGuideItem(
            id = "root_headshot_apex",
            numberTag = "07",
            title = "Bộ Công Thức Độc Quyền ROOT (Evdev 1px · Auto-Tilt · Áp Lực F1 · Hành Lang Đầu)",
            subtitle = "Preset #7 & Thẻ Root Pro · Chỉ mở khóa khi xác thực thành công su (uid=0) · Thuần tầng input Kernel",
            formulaCode = "auto_tilt=1 (6.5°) · pressure_gain=0.55 · vel_low_px=1 · opt_vel_corridor=1 · opt_soft_brake=1 · pointer_speed=7",
            rootOnlyNote = "Độc quyền Root (uid=0): can thiệp trực tiếp cảm ứng tầng kernel /dev/input/eventX & 98-auto-dpi.sh, không cần Trợ năng hay Icon nổi",
            plainExplanation = "Máy Không Root bị Android giới hạn ở tầng ứng dụng nên không thể đọc áp lực chạm thô, không thể xóa vùng chết 6–12px của hệ điều hành và không thể xoay trục cung ngón cái trước khi sự kiện vào game. Khi app được cấp quyền Root thật (su / uid=0), bộ công thức Root Siêu Kéo Đầu mở khóa đồng thời 5 vũ khí tầng input mà Không Root không bao giờ làm được: (1) Auto-Tilt 6.5° tự nắn quỹ đạo vòng cung tự nhiên của ngón cái thành đường kéo thẳng đứng 100% lực lên đầu; (2) Áp Lực Evdev F1 đọc lực nhấn ngón cái (ABS_MT_PRESSURE) để kích nổ xung phá ngực ngay viên đầu; (3) Evdev Zero-Slop hạ ngưỡng nhận diện xuống 1px kèm đẩy pointer_speed=7 toàn hệ thống; (4) Hành Lang Đầu siết rung ngang khi vuốt thẳng (<14°) mà vẫn tự mở thoáng khi kéo chéo bám địch chạy; (5) Phanh Êm Đầu & Khóa Tụt Ngực giúp tâm đậu gọn vùng đầu suốt băng đạn.",
            exampleScenario = "Ví dụ: Khi cấp quyền su (uid=0) và chọn Preset 'Root Siêu Kéo Đầu · Apex', bạn chỉ cần chạm nhẹ 1–2px và ấn nhẹ ngón cái vuốt lên theo quán tính tự nhiên. Auto-Tilt tự bù góc lệch cung ngón cái, áp lực chạm kích nổ phá ngực F1, Hành Lang Đầu giữ đường đạn thẳng tắp vào trán rồi Soft-Brake khóa êm không tụt xuống ngực.",
            exampleOutcome = "Cảm giác kéo đầu nhẹ, thẳng, dính ngay từ pixel đầu tiên, tách biệt 100% khỏi Ống ngắm 2X/4X và hoàn toàn không cần bật Trợ năng hay Icon nổi rườm rà.",
            increaseWhen = "Tăng thanh Cường độ Root (75–100%) nếu muốn lực bứt viên 1 theo áp lực nhấn và độ siết Hành Lang Đầu mạnh hơn nữa.",
            decreaseWhen = "Hạ thanh Cường độ Root (40–65%) hoặc tắt Hành Lang Đầu nếu bạn hay vừa kéo thẳng vừa lắc ngang liên tục.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("auto_tilt=1 & tilt_deg=6.5°", "Tự động xoay trục tọa độ cảm ứng tầng kernel để chuyển cung ngón cái tự nhiên thành đường kéo thẳng lên đầu."),
                FormulaKeyExplainer("pressure_gain=0.55 (ABS_MT_PRESSURE)", "Đọc lực ấn thô từ chip cảm ứng evdev: ấn chắc tay ở viên 1 lập tức cộng xung bứt phá ngực."),
                FormulaKeyExplainer("vel_low_px=1 & settings put system pointer_speed 7", "Xóa gần như toàn bộ vùng chết (touch slop) về 1px và mở trần tốc độ con trỏ hệ thống Android."),
                FormulaKeyExplainer("opt_vel_corridor=1 & opt_soft_brake=1", "Khóa rung lệch trái/phải trong hành lang kéo đầu (<14°) và hãm tụt ngực êm (sustain_down_damp ≤ 0.24) khi sấy dài.")
            )
        )
    )
}

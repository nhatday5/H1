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
        // Optical ratio-aware 0..200 in-game recommendations:
        // General stays calm & controllable (~120..185), Red Dot/2X/4X sit high for effortless lift (~155..200),
        // while high-zoom 8X Sniper stays steady (~55..115) for micro-flick precision.
        val general = (122 + (m.liftAndSustainPct * 0.42f) + (m.f1CloseHeadPct * 0.14f)).roundToInt().coerceIn(115, 190)
        val redDot = (145 + (m.f1CloseHeadPct * 0.28f) + (m.liftAndSustainPct * 0.24f)).roundToInt().coerceIn(135, 200)
        val scope2x = (158 + (m.scopeUltraLightPct * 0.42f)).roundToInt().coerceIn(150, 200)
        val scope4x = (152 + (m.scopeUltraLightPct * 0.46f)).roundToInt().coerceIn(145, 200)
        val sniper = (58 + (m.scopeUltraLightPct * 0.44f) + (m.strafeTrackPct * 0.12f)).roundToInt().coerceIn(55, 118)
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
            id = "unified_3d_hipfire",
            numberTag = "01",
            title = "Công Thức Thống Nhất · Bắn Thường 3D (1 Viên & Sấy · Đứng/Chạy/Nhảy)",
            subtitle = "Gộp toàn bộ tinh hoa mạnh nhất (Sync tanh + LuGre Bristle + Sliding-PD + 1€ + Bù Nhảy 3D)",
            formulaCode = "Hip-Fire 3D = SyncTanh × LuGre(F1) × SlidingPD(2–15) × K_3D(Nhảy Lên/Rơi/Chạm Đất + Di Chuyển)",
            rootOnlyNote = "Độc quyền Root (uid=0): Đọc đồng thời 4 nút HUD evdev (Bắn · 2X · Di Chuyển · Nhảy) + Auto-Tilt + Áp Lực F1",
            plainExplanation = "Thay vì tách nhiều công thức nhỏ rườm rà hay phải đấu A/B, bản mới hợp nhất bộ công thức mạnh nhất thành 1 động cơ duy nhất cho cả súng 1 viên (Shotgun/Tap) lẫn súng sấy (SMG/AR). Đặc biệt, động cơ kết hợp vị trí Nút Di Chuyển và Nút Nhảy để mô phỏng vật lý không gian 3D: khi vừa nhảy lên (0–260ms, nút nhảy vàng) nhân vật đang nâng cao nên tự hãm nhẹ trục Y & bù lệch ngang để đạn không bay quá đầu hay văng ngang; khi bắt đầu rơi xuống (260–540ms) trọng lực kéo tâm nặng hơn nên tự bù nâng lực lên đầu; khi chân vừa chạm đất (540–720ms) giữ nhịp gọn cực dễ vào đầu. Đồng thời vectơ nút Di Chuyển (tiến/lùi/trái/phải) tự bù chiều sâu và thị sai 3D giúp nhảy bắn ở mọi hướng, mọi cự ly đều dễ kéo như đứng yên!",
            exampleScenario = "Ví dụ: Bạn bấm Di Chuyển sang phải + bấm Nút Nhảy (sáng vàng) rồi kéo Nút Bắn. Khi đang lên cao ở tầm trung, công thức tự hãm 0.80x trục Y và triệt thị sai ngang để đạn không vọt qua đầu; lúc rơi xuống tự bù 1.24x để tâm không bị nặng dính ngực; vừa chạm đất là vút thẳng đầu.",
            exampleOutcome = "Nhảy ngang, nhảy tiến gần hay nhảy bắn tầm hơi xa đều gom về cùng 1 cảm giác kéo mượt như đang đứng im bắn, dùng chung cho cả 1 viên lẫn sấy băng dài.",
            increaseWhen = "Tăng thanh Bù Nhảy 3D hoặc Độ Nhạy Tổng nếu thấy lúc rơi xuống vẫn hơi nặng tay hoặc cần kéo đầu nhanh hơn.",
            decreaseWhen = "Giảm nhẹ nếu thấy nhảy bắn tầm xa hơi vọt qua đỉnh đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Pha 1 · Nhảy Lên (0–260ms · ×0.80)", "Hãm nhẹ lực kéo dọc và triệt văng ngang khi nhảy ngang để không bị vọt quá đầu ở tầm trung/xa."),
                FormulaKeyExplainer("Pha 2 · Rơi Xuống (260–540ms · ×1.24)", "Tự bù lực nâng chống cảm giác tâm nặng khi nhân vật rơi xuống theo trọng lực."),
                FormulaKeyExplainer("Pha 3 · Vừa Chạm Đất (540–720ms · ×0.94)", "Khung vàng dễ kéo đầu nhất: giữ đường cong sạch và êm để chốt headshot không bị lố."),
                FormulaKeyExplainer("Quán Tính Hướng Nhảy & Thả Di Chuyển", "Trên mặt đất thả nút di chuyển = đứng im ngay (0,0); nếu thả khi nhảy chưa kết thúc thì giữ đúng hướng thả cuối đến lúc chạm đất."),
                FormulaKeyExplainer("Nhịp Mở Màn 33ms & Reset ~175ms", "Làm mượt khung mở đầu 33ms tránh nổ tâm, chuyển tiếp êm suốt 0–1.5s và khuyên nghỉ ~175ms giữa các loạt ngắn.")
            )
        ),
        FormulaGuideItem(
            id = "scope_independent_first_shot",
            numberTag = "02",
            title = "Công Thức Độc Lập · Ống Ngắm 2X/4X & Viên 1 Vào Đầu (Nút Tròn Đỏ/Xanh)",
            subtitle = "Tách riêng 100% khỏi Di Chuyển & Nhảy · Nhạy 2X/4X cực nhẹ · Kéo Bắn Trước → Tự Bật Ngắm",
            formulaCode = "Scope 2X/4X = InvFOV × (Base 16.5–21x + Kick +190–235px)  |  Root Flow: Kéo Bắn 10px (18ms) → Tự Bấm 2X → Lia Địch",
            rootOnlyNote = "Root: Nút tròn nổi Đỏ (Tắt) / Xanh (Bật) gọn nhẹ — khi Xanh, vuốt Nút Bắn trước là Root tự bấm Nút 2X <1ms đúng nhịp phá khóa ngực viên 1!",
            plainExplanation = "Công thức Ống Ngắm 2X/4X được tách riêng 100% khỏi Bắn Thường và KHÔNG dùng Nút Di Chuyển / Nút Nhảy vì khi bật ngắm hầu như đứng yên. Độ nhạy ống ngắm đã được nâng mạnh hơn hẳn để xóa cảm giác nặng tay đặc trưng của 2X/4X. Đặc biệt, vì trong game cứ bật ngắm trước là viên đạn đầu tiên gần như bị ghim vào ngực, chế độ 'Viên 1 Vào Đầu (Kéo trước → Bật ngắm)' đi kèm 1 nút tròn nổi cực gọn (Đỏ = Tắt, Xanh = Bật): khi bật Xanh, bạn chỉ cần kéo nút bắn lên theo hướng địch di chuyển, máy Root chờ bạn kéo mồi trước 10px (~18ms) rồi lập tức tự bấm nút 2X siêu nhanh để viên đầu tiên thoát khóa ngực bay thẳng lên đầu!",
            exampleScenario = "Ví dụ: Gặp địch tầm trung/xa, chạm nút tròn nổi chuyển sang màu XANH. Bạn đặt ngón lên Nút Bắn và kéo lên hướng địch chạy → vừa nhích 10px, Root tự bấm Nút 2X trong <1ms → tâm mở ngắm ngay khi đang có đà kéo nên viên 1 bay thẳng vào đầu thay vì dính ngực. Giao tranh tầm gần chỉ cần chạm nút tròn chuyển lại màu ĐỎ để không tự bật ngắm.",
            exampleOutcome = "Ống ngắm 2X/4X nhẹ tênh toàn dải, không bao giờ bị lẫn với công thức nhảy/di chuyển, và chủ động bật/tắt tự ngắm viên 1 chỉ bằng 1 chạm Đỏ/Xanh.",
            increaseWhen = "Kéo Thanh Ống Ngắm 2X/4X lên nếu muốn mở ngắm kéo nhẹ bẫng hơn nữa.",
            decreaseWhen = "Hạ Thanh Ống Ngắm nếu bật 4X tầm quá xa bị hơi lướt quá đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Tách biệt 100% khỏi Nhảy & Di Chuyển", "Mở ống ngắm đứng yên nên bỏ qua hoàn toàn mô hình nhảy/di chuyển, giữ lực 2X/4X thuần nhất."),
                FormulaKeyExplainer("Nâng nhạy 2X/4X mạnh (16.5x–21x · +190–235px)", "Triệt tiêu hoàn toàn cảm giác nặng tâm khi bật ống ngắm từ viên 1 tới hết băng."),
                FormulaKeyExplainer("Kéo Bắn Trước (10px / 18ms) → Tự Bấm 2X", "Đảo thứ tự ghim ngực của game: tạo đà kéo lên theo hướng địch trước rồi mới bật ngắm tức thì."),
                FormulaKeyExplainer("Nút tròn nổi Đỏ / Xanh siêu đơn giản", "Đỏ = Tắt (bắn thường không tự bật ngắm), Xanh = Bật (tự ngắm viên 1 vào đầu qua Root).")
            )
        ),
        FormulaGuideItem(
            id = "root_kernel_exclusive",
            numberTag = "03",
            title = "Đặc Quyền Máy Đã Root (uid=0) & Bảo Vệ Tự Hoàn Nguyên",
            subtitle = "Evdev 4 Vùng · Auto-Tilt · Áp Lực F1 · Hành Lang Đầu · Tự Reset về Gốc Khi Gỡ App",
            formulaCode = "auto_tilt=1 (6.5°) · pressure_gain=0.55 · vel_low_px=1 · opt_vel_corridor=1 · target_dpi=0 (DPI Gốc)",
            rootOnlyNote = "Chỉ mở khóa khi xác thực thật su (uid=0) · Tự cài guard gỡ app trả nguyên độ nhạy & DPI gốc máy",
            plainExplanation = "Máy đã Root có thể đọc thẳng dữ liệu cảm ứng thô (/dev/input/eventX) và bơm chạm <1ms mà máy Không Root không làm được: nhận biết đồng thời 4 nút (Bắn, 2X, Di Chuyển, Nhảy), tự xoay góc cung ngón cái (Auto-Tilt 6.5°), đọc lực nhấn ngón cái ở viên đầu (ABS_MT_PRESSURE), hạ vùng chết về 1px và khóa hành lang chống lệch ngang. Toàn bộ giữ nguyên DPI gốc của máy và đi kèm cơ chế tự hoàn nguyên về 100% độ nhạy gốc ngay khi bạn gỡ app hoặc bấm Reset Gốc Máy.",
            exampleScenario = "Ví dụ: Bật chế độ Root Thống Nhất 3D · Apex, cân 4 nút HUD đúng màn hình của bạn. Mọi cấu hình được nạp thẳng xuống tầng kernel mà không làm hỏng DPI hệ thống và tự dọn sạch nếu bạn xóa app.",
            exampleOutcome = "Tối đa hóa tỉ lệ headshot cho cả 1 viên lẫn sấy, có nút Reset Gốc Máy 1 chạm cực an toàn.",
            increaseWhen = "Tăng thanh Cường độ Root (65–95%) nếu muốn lực phá ngực theo áp lực nhấn và giữ đầu mạnh hơn.",
            decreaseWhen = "Hạ Cường độ Root hoặc bấm 'Nhạy Trung Bình' / 'Reset Gốc Máy' bất cứ lúc nào.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Đọc đồng thời 4 vùng HUD evdev", "Theo dõi thực thời Nút Bắn, Nút 2X, Di Chuyển và Nút Nhảy để tính 3D & kích hoạt Drag-Before-Scope."),
                FormulaKeyExplainer("Auto-Tilt 6.5° + Áp Lực F1 + Evdev 1px", "Bù cong ngón cái tự nhiên và tận dụng lực nhấn thật ở viên đầu cho cả Shotgun 1 viên lẫn SMG sấy."),
                FormulaKeyExplainer("Giữ nguyên DPI gốc (0) & Reset 1 chạm", "Không bao giờ ép DPI quá cao; bấm Reset Gốc Máy trả 100% cảm ứng và DPI nguyên bản."),
                FormulaKeyExplainer("Tự hoàn nguyên khi gỡ app (App Guard)", "Chỉ áp dụng khi app còn cài đặt — gỡ app là daemon tự tắt và khôi phục hệ thống gốc.")
            )
        )
    )
}

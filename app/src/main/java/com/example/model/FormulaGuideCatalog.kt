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
 * Snapshot of the 4 consolidated "Basic / Master" controls derived from the active EngineConfig.
 * Each slider harmonizes multiple underlying formula keys so users do not get overwhelmed.
 */
data class MasterControlsSnapshot(
    val liftPowerPct: Int,
    val steadyAntiDropPct: Int,
    val strafeTrackPct: Int,
    val glooReflexPct: Int
)

object UnifiedTuningMapper {

    fun snapshot(cfg: EngineConfig): MasterControlsSnapshot {
        // 1. Master Lift (g_mid 1.40..5.60)
        val lift = ((cfg.gMid - 1.40f) / (5.60f - 1.40f) * 100f).roundToInt().coerceIn(0, 100)

        // 2. Steady Anti-Drop & Bullet #2+ Zero-Heavy Torque (sustain_up_gain 2.50..10.50 + low v_mid 360..95)
        val sustainNorm = ((cfg.sustainUpGain - 2.50f) / (10.50f - 2.50f)).coerceIn(0f, 1f)
        val vMidNorm = ((360f - cfg.syncSpeed) / (360f - 95f)).coerceIn(0f, 1f)
        val steady = ((sustainNorm * 0.68f + vMidNorm * 0.32f) * 100f).roundToInt().coerceIn(0, 100)

        // 3. Strafe & Diagonal Track (strafe_x_boost 1.00..3.20)
        val strafe = ((cfg.strafeXBoost - 1.00f) / (3.20f - 1.00f) * 100f).roundToInt().coerceIn(0, 100)

        // 4. Gloo & Quick-Scope Reflex (down_boost_max 1.80..4.80)
        val gloo = ((cfg.downBoostMax - 1.80f) / (4.80f - 1.80f) * 100f).roundToInt().coerceIn(0, 100)

        return MasterControlsSnapshot(
            liftPowerPct = lift,
            steadyAntiDropPct = steady,
            strafeTrackPct = strafe,
            glooReflexPct = gloo
        )
    }

    fun applyMasterLift(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newGMid = round2(1.40f + t * 4.20f)                  // 1.40 -> 5.60
        val newCushion = round2(2.20f + t * 4.20f)               // 2.20 -> 6.40 (always >= gMid to prevent Bullet #2 drop!)
        val newBreak = round2(1.10f + t * 0.55f)                 // 1.10 -> 1.65 (smooth transition from Bullet #1 -> #2)
        val newScopeBase = round2(2.30f + t * 2.30f)             // 2.30 -> 4.60
        val newScopeAfterCap = round2(2.40f + t * 2.80f)         // 2.40 -> 5.20
        val newGainYMax = round2(5.80f + t * 7.20f)              // 5.80 -> 13.00
        val newDriveCap = round2((newGainYMax + 0.50f).coerceAtMost(13.80f))
        return cfg.copy(
            gMid = newGMid,
            breakBoost = newBreak,
            driveCapMax = newDriveCap,
            scopeConfig = cfg.scopeConfig.copy(
                baseGain = newScopeBase,
                afterCap = newScopeAfterCap
            ),
            daemon = cfg.daemon.copy(
                gainYBase = round2(newGMid + 0.15f),
                cushionGain = newCushion,
                gainYMax = newGainYMax
            )
        )
    }

    fun applyMasterSteady(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newVMid = (340f - t * 245f).roundToInt().toFloat()   // 340 -> 95 px/s (locks slow thumb onto upper plateau!)
        val newVelHigh = (640f - t * 340f).roundToInt().toFloat()// 640 -> 300 px/s
        val newMotivity = round2(1.22f + t * 0.28f)              // 1.22 -> 1.50
        val newSustainDelay = round2(0.14f - t * 0.10f)          // 0.14s -> 0.04s (50ms kicks in right on Bullet #2!)
        val newSustainUp = round2(3.20f + t * 7.30f)             // 3.20 -> 10.50
        val newSustainClamp = round2(3.10f + t * 7.10f)          // 3.10 -> 10.20
        val newCushion = round2(2.60f + t * 3.80f)               // 2.60 -> 6.40
        val newBrakeGain = round2(2.40f + t * 3.60f)             // 2.40 -> 6.00
        val newBrakeMinOut = (220f + t * 280f).roundToInt().toFloat() // 220 -> 500 px (removes premature Bullet #2 brake!)
        val newDownDamp = round2(0.55f - t * 0.45f)              // 0.55 -> 0.10 (blocks 90% downward chest-drop!)
        val newMacroSpeed = (220 + (t * 540f).roundToInt()).coerceIn(200, 760)
        val newMacroDelay = (95 - (t * 55f).roundToInt()).coerceIn(35, 110)
        val newMacroDecel = (320 + (t * 420f).roundToInt()).coerceIn(280, 740)
        return cfg.copy(
            syncSpeed = newVMid,
            syncMotivity = newMotivity,
            sustainUpGain = newSustainUp,
            brakeGain = newBrakeGain,
            steadyClimb = cfg.steadyClimb.copy(
                speedPxS = newMacroSpeed,
                durationMs = (600 + (t * 500f).roundToInt()).coerceIn(550, 1150),
                delayMs = newMacroDelay,
                decelTriggerPxS = newMacroDecel
            ),
            daemon = cfg.daemon.copy(
                cushionGain = newCushion,
                brakeRatio = 1.00f,
                brakeMinOutPx = newBrakeMinOut,
                velHighPx = newVelHigh,
                sustainDelayS = newSustainDelay,
                sustainUpClamp = newSustainClamp,
                sustainDownDamp = newDownDamp
            )
        )
    }

    fun applyMasterStrafe(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newStrafeX = round2(1.05f + t * 2.15f)               // 1.05 -> 3.20
        val newSustainX = round2(1.10f + t * 2.10f)              // 1.10 -> 3.20
        val newConePower = round2(0.85f - t * 0.73f)             // 0.85 -> 0.12 (thấp = kéo chéo không mất lực lên)
        val newScopeMovingX = round2(0.95f + t * 0.45f)          // 0.95 -> 1.40
        return cfg.copy(
            strafeMode = pct >= 20,
            strafeXBoost = newStrafeX,
            scopeConfig = cfg.scopeConfig.copy(movingTrackX = newScopeMovingX),
            daemon = cfg.daemon.copy(
                sustainXGain = newSustainX,
                conePower = newConePower
            )
        )
    }

    fun applyMasterGlooReflex(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newDownBoost = round2(1.90f + t * 2.90f)             // 1.90 -> 4.80
        val newGainYDown = round2(1.50f + t * 2.10f)             // 1.50 -> 3.60
        val newRevMult = round2(1.25f + t * 1.15f)               // 1.25 -> 2.40
        val newQsDelay = (14 - (t * 14f).roundToInt()).coerceIn(0, 16)
        val newQsHold = (34 - (t * 10f).roundToInt()).coerceIn(24, 36)
        return cfg.copy(
            downBoostMax = newDownBoost,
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
                gainYDown = newGainYDown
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
        val general = (158 + (m.liftPowerPct * 0.36f)).roundToInt().coerceIn(145, 200)
        val redDot = (152 + (m.steadyAntiDropPct * 0.42f)).roundToInt().coerceIn(140, 200)
        val scope2x = (148 + (m.liftPowerPct * 0.30f) + (m.strafeTrackPct * 0.16f)).roundToInt().coerceIn(135, 200)
        val scope4x = (138 + (m.liftPowerPct * 0.28f) + (m.strafeTrackPct * 0.14f)).roundToInt().coerceIn(125, 195)
        val sniper = (85 + (m.strafeTrackPct * 0.30f)).roundToInt().coerceIn(75, 130)
        val freeLook = (120 + (m.glooReflexPct * 0.50f)).roundToInt().coerceIn(110, 180)

        // Smaller fire button = faster vertical drag ratio for headshots
        val fireButtonPct = (56 - (m.liftPowerPct * 0.14f)).roundToInt().coerceIn(40, 58)
        // Safe Android Developer Options "Smallest width" (dp) for stock non-root phones
        val smallestWidthDp = (460 + (m.liftPowerPct * 1.4f)).roundToInt().coerceIn(440, 600)

        val tip = when (cfg.daemon.activePreset) {
            DaemonCombatPreset.SMG_STEADY_SPRAY ->
                "Vào game đặt Nút Bắn $fireButtonPct%, giữ ngón cái kéo lên đều tay suốt băng đạn MP40/UMP; bật Tâm ngắm nổi để căn sẵn ngang cổ trước khi bắn."
            DaemonCombatPreset.SCOPE_2X_4X ->
                "Bật dịch vụ Trợ năng Không Root để dùng nút nổi 2X nhanh, đặt Ống ngắm 2X = $scope2x để nhịp đầu thoát ngực nhẹ."
            DaemonCombatPreset.SHOTGUN_JDRAG ->
                "Đặt Nút Bắn $fireButtonPct%, vuốt nhẹ chữ J hướng theo chiều địch chạy để viên M1887 ăn ngay đầu."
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
            id = "rawaccel_curve",
            numberTag = "01",
            title = "Đường Cong Lực Kéo Nền (RawAccel Tanh)",
            subtitle = "Biến lực vuốt ngón cái thành độ nhạy lên đầu mượt mà",
            formulaCode = "Lực kéo = g_mid × motivity ^ tanh(độ_dốc × ln(v / v_mid))",
            rootOnlyNote = "Root: Áp trực tiếp vào cảm ứng · Không Root: Quy đổi sang Độ nhạy + DPI",
            plainExplanation = "Thay vì tăng độ nhạy đều chằn chặn khiến xoay màn hình bị chóng mặt, công thức này hoạt động như hộp số tự động: vuốt chậm thì tâm đầm để ngắm chuẩn, vuốt nhanh lên từ nút bắn thì lực tăng vọt giúp tâm vượt qua ngực lên đầu.",
            exampleScenario = "Ví dụ: Bạn đang cầm SCAR, đặt tâm gần ngực địch và vuốt lên với tốc độ 600 px/s. Nhờ g_mid = 3.45 và v_mid = 195, lực kéo tự động nhân lên khoảng 4.1x giúp viên đầu bật thẳng lên đầu.",
            exampleOutcome = "Trong khi đó lúc bạn quay camera quan sát xung quanh (ngoài nút bắn), công thức KHÔNG kích hoạt nên màn hình vẫn êm, không bị xoay lố.",
            increaseWhen = "Tăng g_mid hoặc hạ v_mid khi cảm giác kéo nặng tay, vuốt hết cỡ mà tâm vẫn kẹt ở cổ/ngực.",
            decreaseWhen = "Giảm g_mid hoặc tăng v_mid khi mới nhích nhẹ tâm đã bay vút qua đầu địch.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("g_mid (Lực kéo nền)", "Độ mạnh tổng thể của cú kéo. Số càng lớn, vuốt 1cm màn hình càng ngước lên nhiều."),
                FormulaKeyExplainer("v_mid (Ngưỡng tốc độ giữa)", "Tốc độ tay để đạt lực chuẩn. Hạ thấp (180–210) giúp vuốt chậm vẫn mạnh, không bị hụt lực."),
                FormulaKeyExplainer("motivity (Độ nở lực)", "Độ chênh giữa vuốt chậm và vuốt nhanh. Để thấp (1.20–1.30) giúp lực kéo đều tay, khó bị lố."),
                FormulaKeyExplainer("break_boost (Bật phá ngực)", "Cú hích mạnh ngay vài mili-giây đầu để tách khóa tâm dính ngực trong Free Fire.")
            )
        ),
        FormulaGuideItem(
            id = "anti_decay_sustain",
            numberTag = "02",
            title = "Bù Lực Nghịch Đảo & Xóa Nặng Viên 2–15 (Zero-Heavy Torque)",
            subtitle = "Triệt tiêu hoàn toàn tường phanh viên 2 · Tay càng chậm lực càng tự bù tăng",
            formulaCode = "Lực viên 2+ = sustain_up_gain × (480 / v_tay)^0.42 · cushion 4.85x · v_mid 125 · clamp 7.60x",
            rootOnlyNote = "Root: Mở khóa 59 khóa (xóa tường phanh 110px) · Không Root: Quy đổi Red Dot cao + Trợ năng kéo đều",
            plainExplanation = "Lý do kéo từ viên thứ 2 bị nặng ở bản cũ có 3 nguyên nhân: (1) Vùng đệm cushion_gain & phanh đầu brake_min_out_px kích hoạt quá sớm sau 16px, làm lực rớt đột ngột từ 7x xuống 2.2x ngay viên số 2; (2) Khi ngón cái chậm lại từ 600 xuống 160 px/s, công thức cũ giảm thêm lực; (3) Trần sustain_up_clamp cũ bị bóp ở 4.4x. Công thức mới đẩy cushion_gain (4.85x) & brake_gain (4.60x) CAO HƠN g_mid để xóa phanh, hạ v_mid = 125 px/s để kéo chậm vẫn nằm ở tầng lực cao nhất, và áp dụng Bù Lực Nghịch Đảo: tay càng chậm lực càng tự nhân bù lên tới 7.8–9.6x!",
            exampleScenario = "Ví dụ: Bạn sấy 12 viên MP40. Viên 1 tay vuốt 600 px/s vào đầu. Tới viên 2–12 tay chậm lại còn 150 px/s (chỉ bằng 1/4 tốc độ đầu) → nhờ v_mid = 125, sustain_delay = 50ms, sustain_up_gain = 7.80x & hệ số bù nghịch đảo (480/150)^0.42 = 1.63x, tâm vẫn leo nhẹ bẫng lên đầu liên tục!",
            exampleOutcome = "Đồng thời khóa tụt ngực (0.14) chặn 86% rung tay đi xuống, giúp sấy nguyên băng không rớt về ngực.",
            increaseWhen = "Chọn mức 'Siêu Kéo Đầu' (sustain 9.60x · macro 640 px/s) hoặc tăng thanh 'Giữ đầu khi sấy' nếu viên 2–5 vẫn hơi nặng tay.",
            decreaseWhen = "Chọn mức 'Đầm Tay' (sustain 6.20x) hoặc giảm nhẹ sustain_up_clamp nếu sấy dài tâm bị bay cao quá đỉnh đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("cushion_gain & brake_gain (4.85x / 4.60x)", "Đặt CAO HƠN g_mid và dời brake_min_out_px lên 420px để xóa hoàn toàn cảm giác khựng nặng khi chuyển từ viên 1 sang viên 2."),
                FormulaKeyExplainer("sustain_delay_s = 0.05s (50ms)", "Kích hoạt lực giữ sấy ngay khoảnh khắc viên số 2 rời nòng, không chờ tâm kịp tụt."),
                FormulaKeyExplainer("sustain_up_gain & clamp (7.80x / 7.60x)", "Mức lực kéo chính cho viên 2–15, kết hợp Bù Lực Nghịch Đảo khi tay kéo chậm."),
                FormulaKeyExplainer("v_mid = 125 px/s & sustain_down_damp = 0.14", "Giữ ngón cái chậm vẫn ở tầng lực cao nhất và triệt tiêu 86% lực tụt ngược xuống ngực.")
            )
        ),
        FormulaGuideItem(
            id = "scope_stribeck",
            numberTag = "03",
            title = "Bắn Ống Ngắm 2X / 4X (Phá Ngực F1 & Ngân Sách Đầu)",
            subtitle = "Giải quyết lỗi bật ống ngắm kéo rất nặng và khó tách khỏi ngực",
            formulaCode = "Nhịp 1: Đẩy F1 (+68px) → Nhịp 2: Hãm mượt theo Ngân sách đầu (300px) · Ray thẳng X",
            rootOnlyNote = "Root: Tự đổi preset + ép lực 2X · Không Root: Quy đổi độ nhạy 2X/4X + Nút Trợ năng",
            plainExplanation = "Khi bật ống ngắm 2X/4X, độ nhạy trong game bị giảm nặng và tâm hút dính vào ngực địch. Công thức chia cú kéo thành 2 nhịp rõ ràng: Nhịp 1 tung một lực phá ngắn ngay khung hình đầu tiên để giật tâm khỏi ngực; Nhịp 2 khi tâm đã chạm tầm đầu thì tự hạ lực xuống mức đầm để khóa đầu, không bay qua trời.",
            exampleScenario = "Ví dụ: Địch đứng tầm trung, bạn bật 2X và nhích tay lên chỉ 6px. Nhịp 1 cộng thêm lực phá F1 +68px đưa tâm thẳng từ ngực lên trán ngay viên đạn đầu. Sau đó khi tổng quãng kéo đủ 300px (đúng tầm đầu), lực tự hạ về 2.05x để sấy êm.",
            exampleOutcome = "Nếu địch chạy ngang khi đang bật 2X, cảm biến góc chéo tự mở khóa trục X giúp bạn lia ngang theo đầu địch mà không mất lực nâng Y.",
            increaseWhen = "Tăng Lực phá F1 hoặc chuyển preset sang Tầm Gần nếu bật 2X kéo mãi tâm vẫn dính ở thân địch.",
            decreaseWhen = "Giảm Lực nền ngắm hoặc chọn Tầm Xa nếu ngắm xa bị rung hoặc nhích nhẹ đã quá đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Cổng Ngắm 0-Lag", "Bỏ độ trễ 16px thông thường, chỉ cần tay nhích 1.5px là lực ngắm bật ngay lập tức."),
                FormulaKeyExplainer("Ngân sách đầu (head_budget_px)", "Tổng quãng đường cần đi từ ngực lên đầu. Đủ quãng này tâm tự hãm êm lại."),
                FormulaKeyExplainer("Ray thẳng X (x_rail)", "Chống rung tay trái/phải khi kéo thẳng lên bắn địch đứng yên hoặc núp sau vật cản.")
            )
        ),
        FormulaGuideItem(
            id = "strafe_jdrag",
            numberTag = "04",
            title = "Kéo Chéo Địch Chạy & Móc Chữ J (Strafe + J-Drag)",
            subtitle = "Giữ nguyên lực lên đầu khi phải vuốt chéo theo địch đang chạy",
            formulaCode = "Hệ số mất lực chéo = cos(góc) ^ cone_power · Đáy chữ J tự dời mốc kéo",
            rootOnlyNote = "Root: Tự nhận đáy chữ J + bù trục X · Không Root: Luyện góc vuốt trực tiếp ở tab Vùng nút",
            plainExplanation = "Khi địch chạy sang phải, tay bạn buộc phải kéo chéo 35–45 độ. Các bản cũ tính góc chéo quá gắt nên khi vuốt chéo bị mất tới 40% lực kéo lên (bắn địch chạy toàn vào bụng). Hạ cone_power xuống thấp giúp kéo chéo mạnh ngang kéo thẳng. Còn J-Drag tự nhận diện cú móc chữ J (hơi nhún xuống rồi hất lên) để dồn lực đúng lúc viên Shotgun thoát nòng.",
            exampleScenario = "Ví dụ: Địch chạy cắt mặt từ trái sang phải. Bạn kéo chéo góc 40 độ với cone_power = 0.18 và strafe_x_boost = 2.45x → tâm vừa đuổi kịp tốc độ chạy ngang của địch, vừa giữ nguyên 95% lực nâng lên đầu.",
            exampleOutcome = "Với M1887, khi bạn móc đáy chữ J xuống 10px rồi hất lên, app KHÔNG nhận nhầm thành đặt keo mà dồn lực tăng tốc ngay đáy móc để One-Tap.",
            increaseWhen = "Tăng strafe_x_boost và hạ cone_power nếu bắn địch đứng yên thì vào đầu nhưng bắn địch đang chạy toàn hụt phía sau hoặc dính thân.",
            decreaseWhen = "Giảm strafe_x_boost nếu lia ngang bị quá đà, tâm chạy vượt qua trước mặt địch.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("cone_power (Suy hao góc chéo)", "Số càng NHỎ (0.15–0.25) thì kéo chéo càng giữ được trọn vẹn lực kéo lên đầu."),
                FormulaKeyExplainer("strafe_x_boost (Bám ngang X)", "Tăng tốc độ lia ngang khi tay vuốt chéo để tâm theo kịp địch đang chạy tốc độ cao."),
                FormulaKeyExplainer("j_unhook_px (Móc đáy chữ J)", "Độ sâu tối thiểu để nhận biết bạn đang kéo chữ J (Shotgun/One-Tap).")
            )
        ),
        FormulaGuideItem(
            id = "macro_overlay",
            numberTag = "05",
            title = "Macro Icon Nổi · Bật Ngắm Nhanh & Bù Kéo Đều 2 Giai Đoạn 100Hz",
            subtitle = "Tự bấm 2X khi lia bắn + Kéo bù 2 giai đoạn 480 px/s tự cuốn lại xuyên suốt băng đạn",
            formulaCode = "55ms (viên 2) → 220ms đầu bứt tốc 1.28x (phá lực hút ngực) → Kéo đều + Tự cuốn lại (Ratchet)",
            rootOnlyNote = "Root: Kênh Slot-8/9 không đụng ngón tay · Không Root: Trợ năng 1 chạm + Tâm Ngắm Nổi",
            plainExplanation = "Ở chế độ Root, app nghe trực tiếp cảm ứng nút Bắn: nhích lên 3px là tự bấm 2X sau 4ms; sau đúng 55ms (ngay viên thứ 2) nếu tốc tay tụt dưới 520 px/s, Macro Bù Kéo Đều 2 Giai Đoạn sẽ phóng lực 1.28x trong 220ms đầu để đẩy viên 2–5 vượt qua nam châm ngực, rồi kéo đều 480 px/s và TỰ CUỐN LẠI (ratchet) nếu chạm mép màn hình — không bao giờ bị khựng giữa băng đạn! Thả tay hoặc vuốt đặt keo là ngắt tức thì <1ms.",
            exampleScenario = "Ví dụ (Root): Bạn sấy MP40/UMP. Viên 1 tay lia lên đầu, đúng 55ms sau khi viên 2 ra nòng, Macro Slot-8 tự bật 480 px/s (220ms đầu bứt 615 px/s) kéo mượt xuyên suốt 850ms (~14 viên) dù ngón cái bạn giữ gần như đứng yên.",
            exampleOutcome = "Ví dụ (Không Root): Bật Tâm Ngắm Nổi căn sẵn ngang cổ và dùng nút Kéo Đều Trợ năng trên Icon Nổi để hỗ trợ nhịp kéo dài tới 48% chiều cao màn hình mà không cần Root.",
            increaseWhen = "Tăng tốc độ Bù Kéo Đều lên 560–720 px/s và hạ độ trễ xuống 40–45ms nếu viên 2–5 vẫn cảm giác hơi nặng.",
            decreaseWhen = "Giảm tốc độ Bù Kéo Đều về 320–400 px/s nếu sấy dài tâm bị đẩy vượt qua đỉnh đầu địch.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Độ trễ kích hoạt từ viên 2 (55ms)", "Bắt nhịp đúng khoảnh khắc viên 2 thoát nòng để bù lực tức thì, không để tâm kịp trĩu."),
                FormulaKeyExplainer("Tốc độ Bù Kéo Đều 2-Pha (480 px/s)", "220ms đầu tăng 1.28x đánh bật lực hút ngực viên 2–5, sau đó giữ tốc đều ổn định."),
                FormulaKeyExplainer("Tự cuốn lại (Ratchet) & Thời lượng (850ms)", "Chạm mép trên màn hình tự nhấc 4ms cuốn về kéo tiếp, tự ngắt <1ms khi thả tay hoặc đặt keo."),
                FormulaKeyExplainer("Ngưỡng tốc tay vào hỗ trợ (520 px/s)", "Bắt được cả lúc kéo trung bình lẫn kéo chậm (đặt 0 = luôn hỗ trợ sau 55ms).")
            )
        ),
        FormulaGuideItem(
            id = "gloo_euro",
            numberTag = "06",
            title = "Đặt Keo Ngược Siêu Tốc & Bộ Lọc Rung Tay 1€",
            subtitle = "Ngắt toàn bộ lực kéo đầu để vuốt xuống đặt keo tức thì + triệt rung ngón tay",
            formulaCode = "Vuốt ngược xuống > 8px → Thoát kéo đầu + Nhân lực xuống (3.80x) · Lọc 1€ tự thích ứng",
            rootOnlyNote = "Root: Áp dụng trực tiếp trong daemon · Không Root: Quy đổi sang Độ nhạy Tổng quát",
            plainExplanation = "Ai kéo tâm mạnh cũng sợ nhất là lúc cần đặt bom keo gấp thì tâm bị kẹt trên trời không kéo xuống được. Cơ chế Đặt Keo Ngược phát hiện bạn đảo chiều tay xuống chỉ 8px (không cần nhấc ngón cái!) lập tức ngắt phanh đầu và phóng đại lực kéo xuống gấp 3.8x để đặt keo ngồi ngay dưới chân. Song song đó, bộ lọc 1€ (One-Euro) khử độ rung nhỏ của ngón tay nhưng vẫn giữ độ trễ bằng 0 khi vẩy nhanh.",
            exampleScenario = "Ví dụ: Bạn vừa kéo lên 110px hạ 1 địch, thấy địch thứ 2 bắn tới → lập tức kéo ngược ngón cái xuống chỉ 10px mà không nhấc tay. App tự nhận diện đảo chiều đặt keo, ngắt chế độ giữ đầu và đẩy tâm xuống đất tức thì trong < 15ms.",
            exampleOutcome = "Kết quả: Kéo đầu gắt bao nhiêu thì lúc vuốt xuống đặt keo vẫn nhanh và dính chân bấy nhiêu.",
            increaseWhen = "Tăng Lực kéo keo (down_boost_max) nếu cảm thấy vuốt xuống đặt keo chưa đủ nhanh.",
            decreaseWhen = "Giảm Hệ số lọc 1€ (euro_min_cutoff) xuống 6–8 Hz nếu tay hay run khi ngắm xa; tăng lên 11–14 Hz nếu muốn phản hồi sắc bén nhất.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("gain_y_down & down_boost_max", "Lực tăng tốc riêng cho chiều vuốt xuống. Hoàn toàn độc lập với lực kéo đầu đi lên."),
                FormulaKeyExplainer("Đảo chiều keo (gloo_reversal)", "Cho phép kéo lên bắn xong đảo tay xuống đặt keo liền mạch trong 1 cú vuốt duy nhất."),
                FormulaKeyExplainer("Bộ lọc 1€ (cutoff & beta)", "Làm mượt đường vuốt để tâm không bị giật răng cưa khi kéo đều.")
            )
        )
    )
}

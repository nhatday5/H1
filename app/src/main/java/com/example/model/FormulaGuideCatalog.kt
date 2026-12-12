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
        // 1. Master Lift (g_mid 1.60..9.00)
        val lift = ((cfg.gMid - 1.60f) / (9.00f - 1.60f) * 100f).roundToInt().coerceIn(0, 100)

        // 2. Steady Anti-Drop & Bullet #2+ Overdrive v7 Torque (sustain_up_gain 4.00..24.00 + low v_mid 240..60)
        val sustainNorm = ((cfg.sustainUpGain - 4.00f) / (24.00f - 4.00f)).coerceIn(0f, 1f)
        val vMidNorm = ((240f - cfg.syncSpeed) / (240f - 60f)).coerceIn(0f, 1f)
        val steady = ((sustainNorm * 0.72f + vMidNorm * 0.28f) * 100f).roundToInt().coerceIn(0, 100)

        // 3. Strafe & Diagonal Track (strafe_x_boost 1.00..3.60)
        val strafe = ((cfg.strafeXBoost - 1.00f) / (3.60f - 1.00f) * 100f).roundToInt().coerceIn(0, 100)

        // 4. Gloo Pull-Down & Quick-Scope Reflex (down_boost_max 4.50..24.00)
        val gloo = ((cfg.downBoostMax - 4.50f) / (24.00f - 4.50f) * 100f).roundToInt().coerceIn(0, 100)

        return MasterControlsSnapshot(
            liftPowerPct = lift,
            steadyAntiDropPct = steady,
            strafeTrackPct = strafe,
            glooReflexPct = gloo
        )
    }

    fun applyMasterLift(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newGMid = round2(1.60f + t * 7.40f)                   // 1.60 -> 9.00
        val newCushion = round2(3.00f + t * 15.00f)               // 3.00 -> 18.00 (always >> gMid so Bullet #2 never drops!)
        val newBreak = round2(0.90f + t * 0.60f)                  // 0.90 -> 1.50
        val newScopeBase = round2(2.40f + t * 5.20f)              // 2.40 -> 7.60
        val newScopeAfterCap = round2(2.60f + t * 8.90f)          // 2.60 -> 11.50
        val newGainYMax = round2(8.00f + t * 26.00f)              // 8.00 -> 34.00
        val newDriveCap = round2((newGainYMax + 2.00f).coerceAtMost(38.00f))
        return cfg.copy(
            gMid = newGMid,
            breakBoost = newBreak,
            driveCapMax = newDriveCap,
            scopeConfig = cfg.scopeConfig.copy(
                baseGain = newScopeBase,
                afterCap = newScopeAfterCap
            ),
            daemon = cfg.daemon.copy(
                optDriveCap = false,
                gainYBase = round2(newGMid + 0.30f),
                cushionGain = newCushion,
                gainYMax = newGainYMax
            )
        )
    }

    fun applyMasterSteady(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newVMid = (240f - t * 180f).roundToInt().toFloat()    // 240 -> 60 px/s
        val newVelHigh = (540f - t * 360f).roundToInt().toFloat() // 540 -> 180 px/s
        val newMotivity = round2(1.25f + t * 0.55f)               // 1.25 -> 1.80
        val newSustainDelay = round2(0.10f - t * 0.08f)           // 0.10s -> 0.02s (30ms kicks in right on Bullet #2!)
        val newSustainUp = round2(4.00f + t * 20.00f)             // 4.00 -> 24.00
        val newSustainClamp = round2(4.00f + t * 20.00f)          // 4.00 -> 24.00
        val newCushion = round2(3.50f + t * 14.50f)               // 3.50 -> 18.00
        val newBrakeGain = round2(3.50f + t * 13.50f)             // 3.50 -> 17.00
        val newBrakeMinOut = (300f + t * 800f).roundToInt().toFloat() // 300 -> 1100 px
        val newDownDamp = round2(0.50f - t * 0.16f)               // 0.50 -> 0.34 (keeps Gloo escape snappy!)
        val newMacroSpeed = (300 + (t * 1000f).roundToInt()).coerceIn(260, 1300)
        val newMacroDuration = (700 + (t * 800f).roundToInt()).coerceIn(650, 1500)
        val newMacroDelay = (70 - (t * 45f).roundToInt()).coerceIn(20, 80)
        return cfg.copy(
            syncSpeed = newVMid,
            syncMotivity = newMotivity,
            sustainUpGain = newSustainUp,
            brakeGain = newBrakeGain,
            steadyClimb = cfg.steadyClimb.copy(
                speedPxS = newMacroSpeed,
                durationMs = newMacroDuration,
                delayMs = newMacroDelay,
                decelTriggerPxS = 0
            ),
            daemon = cfg.daemon.copy(
                optDriveCap = false,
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
        val newStrafeX = round2(1.05f + t * 2.55f)                // 1.05 -> 3.60
        val newSustainX = round2(1.10f + t * 2.70f)               // 1.10 -> 3.80
        val newConePower = round2(0.85f - t * 0.75f)              // 0.85 -> 0.10 (thấp = kéo chéo không mất lực lên)
        val newScopeMovingX = round2(0.95f + t * 0.55f)           // 0.95 -> 1.50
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
        val newDownBoost = round2(4.50f + t * 19.50f)             // 4.50 -> 24.00
        val newGainYDown = round2(3.00f + t * 13.00f)             // 3.00 -> 16.00
        val newRevMult = round2(1.60f + t * 3.20f)                // 1.60 -> 4.80
        val newEscapePx = (28f - t * 18f).roundToInt().toFloat()  // 28 -> 10 px (thoát khóa đầu xuống keo tức thì!)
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
            title = "Overdrive v7 Viên 2–15 (Bỏ Phanh + Mở Trần 28x)",
            subtitle = "Đẩy lực viên 2+ lên rất cao (16.5x · đệm 11.5x) để bạn cảm nhận siêu nhẹ rồi tự hạ dần",
            formulaCode = "sustain_up 16.5x · cushion 11.5x · brake 11.0x · v_mid 85 · opt_drive_cap=0 · trần 28x",
            rootOnlyNote = "Root: Bỏ hoàn toàn trần cắt ngọn (opt_drive_cap=0) · Không Root: Red Dot cao + Trợ năng",
            plainExplanation = "Ở bản Overdrive v7, app tắt hoàn toàn trần cắt lực (opt_drive_cap=0), đẩy cầu nối viên 1→2 (cushion_gain) lên 11.5x, phanh vùng đầu (brake_gain) lên 11.0x và lực kéo viên 2–15 (sustain_up_gain / clamp) lên 16.5x ngay sau 30ms (0.03s), hạ v_mid xuống 85 px/s để kéo cực chậm vẫn bung hết lực. Nếu thấy quá nhạy hoặc bay quá đầu, bạn chỉ cần bấm mức 'Đầm Tay' hoặc kéo thanh 'Giữ đầu khi sấy' xuống dần cho vừa tay!",
            exampleScenario = "Ví dụ: Bạn sấy nguyên băng MP40/UMP. Viên 1 vừa rời ngực, đúng 30ms sau toàn bộ tầng lực 11.5x–16.5x mở toang kết hợp Bù Lực Nghịch Đảo: dù tay kéo chậm lại chỉ còn 150 px/s, tâm vẫn trượt lên cực nhẹ như không có lực cản.",
            exampleOutcome = "Bạn hoàn toàn chủ động: thấy bay lố đầu chỉ việc hạ thanh Cơ bản xuống hoặc chọn mức 'Đầm Tay' (11.0x).",
            increaseWhen = "Chọn mức 'Siêu Kéo Đầu' (sustain 22.0x · macro 1150 px/s) nếu muốn cực nhẹ trên máy DPI thấp.",
            decreaseWhen = "Chọn mức 'Đầm Tay' (sustain 11.0x) hoặc kéo thanh 'Giữ đầu khi sấy' ở mục Cơ bản xuống dần nếu sấy dài bị lố đỉnh đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("cushion_gain 11.5x & brake_gain 11.0x", "Xóa sạch bức tường nặng khi chuyển từ viên 1 sang viên 2 (dời brake_min_out_px lên 850px)."),
                FormulaKeyExplainer("sustain_delay_s = 0.03s (30ms)", "Kích hoạt tầng Overdrive viên 2 tức thì ngay khi đạn thứ 2 rời nòng."),
                FormulaKeyExplainer("sustain_up_gain & clamp (16.5x / tối đa 36x)", "Lực kéo chính cho viên 2–15 ở mức rất cao để bạn dễ dàng chỉnh giảm xuống theo tay."),
                FormulaKeyExplainer("opt_drive_cap = 0 & gain_y_max = 26.0x", "Tắt hoàn toàn bộ cắt ngọn của daemon để không bóp nghẹt lực kéo.")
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
            title = "Macro Icon Nổi · Bật Ngắm Nhanh & Bù Kéo Đều 820 px/s 100Hz",
            subtitle = "Tự bấm 2X khi lia bắn + Kéo bù 2 giai đoạn 820 px/s luôn kích hoạt sau 35ms",
            formulaCode = "35ms (viên 2) → 220ms đầu bứt 1.28x (≈1050 px/s) → Kéo đều 820 px/s + Tự cuốn lại",
            rootOnlyNote = "Root: Kênh Slot-8/9 chạy song song không đụng ngón tay · Không Root: Trợ năng + Tâm Ngắm Nổi",
            plainExplanation = "Ở chế độ Root, app nghe trực tiếp cảm ứng nút Bắn: nhích lên 3px là tự bấm 2X sau 4ms; sau đúng 35ms (ngay viên 2), Macro Bù Kéo Đều 2 Giai Đoạn LUÔN kích hoạt (ngưỡng tốc = 0) với lực bứt 1.28x (≈1050 px/s) trong 220ms đầu rồi kéo đều 820 px/s và tự cuốn lại (ratchet) xuyên suốt 1100ms! Kéo xuống đặt keo >10px hoặc nhả tay là ngắt tức thì <1ms.",
            exampleScenario = "Ví dụ (Root): Bạn sấy MP40/UMP. Đúng 35ms sau khi lia nút bắn, Macro Slot-8 tự đẩy đều 820 px/s xuyên suốt cả băng đạn, đảm bảo viên 2–15 nhẹ bẫng ngay cả khi ngón cái bạn giữ gần như yên.",
            exampleOutcome = "Ví dụ (Không Root): Bật Tâm Ngắm Nổi căn sẵn ngang cổ và dùng nút Kéo Đều Trợ năng trên Icon Nổi để hỗ trợ nhịp kéo dài tới 48% chiều cao màn hình mà không cần Root.",
            increaseWhen = "Chọn mức 'Siêu Kéo Đầu' (1150 px/s) hoặc tăng sc_speed_pxs tới 2200 px/s nếu vẫn muốn nhanh hơn.",
            decreaseWhen = "Giảm tốc độ Bù Kéo Đều về 450–600 px/s (hoặc chọn Đầm Tay) nếu sấy dài tâm bị đẩy quá đỉnh đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Độ trễ kích hoạt từ viên 2 (35ms)", "Bắt nhịp ngay lập tức trước khi viên 2 kịp nặng tay."),
                FormulaKeyExplainer("Tốc độ Bù Kéo Đều 2-Pha (820 px/s)", "220ms đầu bứt tốc 1.28x đánh bật nam châm ngực, sau đó kéo đều ổn định."),
                FormulaKeyExplainer("Tự cuốn lại (Ratchet) & Ngắt keo >10px", "Chạm mép trên tự cuốn lại kéo tiếp; vuốt xuống đặt keo >10px ngắt ngay trong <1ms."),
                FormulaKeyExplainer("Ngưỡng tốc tay = 0 (Luôn hỗ trợ)", "Đảm bảo 100% cú sấy đều được trợ lực viên 2+ không bao giờ bỏ sót.")
            )
        ),
        FormulaGuideItem(
            id = "gloo_euro",
            numberTag = "06",
            title = "Kéo Keo Xuống Overdrive (15x · Thoát 14px) & Lọc 1€",
            subtitle = "Phá hoàn toàn lỗi kéo keo xuống bị nặng · Đẩy lực vuốt xuống rất cao để dễ chỉnh giảm",
            formulaCode = "sustain_escape_px = 14px · gain_y_down = 9.5x · down_boost_max = 15.0x · đảo chiều 3.2x",
            rootOnlyNote = "Root: Thoát sustain sau 14px + nhân lực kéo xuống 9.5x–15x · Không Root: Độ nhạy Tổng quát",
            plainExplanation = "Nguyên nhân bản cũ kéo keo xuống quá nặng là do khóa ẩn sustain_escape_px = 135px (bắt bạn phải kéo xuống tới 135px ở tốc độ bị bóp 14% rồi daemon mới chịu thả lực đặt keo!). Bản Overdrive v7 hạ sustain_escape_px xuống chỉ còn 14px, nâng sustain_down_damp lên 0.40 và đẩy thẳng gain_y_down = 9.5x, down_boost_max = 15.0x (tối đa 36x). Chỉ cần nhích tay xuống 14px là tâm lao thẳng xuống chân đặt bom keo ngồi cực nhẹ!",
            exampleScenario = "Ví dụ: Bạn vừa sấy kéo đầu lên trời, thấy địch bắn tới → kéo ngược tay xuống chỉ 14px không cần nhấc ngón cái. Daemon lập tức thoát chế độ giữ đầu và phóng đại lực kéo xuống 9.5x–15.0x giúp đặt keo ngồi ngay dưới chân trong tích tắc.",
            exampleOutcome = "Nếu cảm thấy kéo keo xuống quá nhanh, bạn chỉ cần kéo thanh 'Đặt keo & 2X' ở mục Cơ bản xuống dần cho vừa tay.",
            increaseWhen = "Tăng thanh 'Đặt keo & 2X' hoặc nâng gain_y_down / down_boost_max lên 18–24x nếu muốn vẩy keo 1 nhích là chạm đất.",
            decreaseWhen = "Hạ thanh 'Đặt keo & 2X' (hoặc giảm gain_y_down về 5–7x) nếu kéo keo xuống bị quay lố xuống chân quá nhanh.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("sustain_escape_px = 14px (Chìa khóa thoát keo)", "Hạ từ 135px xuống 14px: nhích tay xuống nhẹ là thoát ngay chế độ kéo đầu, không còn bị khựng nặng!"),
                FormulaKeyExplainer("gain_y_down (9.5x) & down_boost_max (15.0x)", "Lực tăng tốc cực mạnh riêng cho chiều vuốt xuống đặt bom keo, hoàn toàn độc lập với lực kéo đầu."),
                FormulaKeyExplainer("Đảo chiều keo (gloo_reversal_mult = 3.2x)", "Cho phép kéo lên bắn xong đảo tay xuống đặt keo liền mạch trong 1 cú vuốt duy nhất.")
            )
        )
    )
}

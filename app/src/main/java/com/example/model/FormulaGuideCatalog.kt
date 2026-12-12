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
        // 1. Master Lift (g_mid 1.10..4.50)
        val lift = ((cfg.gMid - 1.10f) / (4.50f - 1.10f) * 100f).roundToInt().coerceIn(0, 100)

        // 2. Steady Anti-Drop (sustain_up_gain 1.50..5.80 + low v_mid + low sustain_down_damp)
        val sustainNorm = ((cfg.sustainUpGain - 1.50f) / (5.80f - 1.50f)).coerceIn(0f, 1f)
        val vMidNorm = ((480f - cfg.syncSpeed) / (480f - 150f)).coerceIn(0f, 1f)
        val steady = ((sustainNorm * 0.65f + vMidNorm * 0.35f) * 100f).roundToInt().coerceIn(0, 100)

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
        val newGMid = round2(1.10f + t * 3.40f)                  // 1.10 -> 4.50
        val newCushion = round2(1.10f + t * 1.95f)               // 1.10 -> 3.05
        val newBreak = round2(1.25f + t * 0.70f)                 // 1.25 -> 1.95
        val newScopeBase = round2(2.10f + t * 2.10f)             // 2.10 -> 4.20
        val newGainYMax = round2(4.20f + t * 4.20f)              // 4.20 -> 8.40
        val newDriveCap = round2((newGainYMax + 0.60f).coerceAtMost(9.20f))
        return cfg.copy(
            gMid = newGMid,
            breakBoost = newBreak,
            driveCapMax = newDriveCap,
            scopeConfig = cfg.scopeConfig.copy(baseGain = newScopeBase),
            daemon = cfg.daemon.copy(
                gainYBase = newGMid,
                cushionGain = newCushion,
                gainYMax = newGainYMax
            )
        )
    }

    fun applyMasterSteady(cfg: EngineConfig, pct: Int): EngineConfig {
        val t = pct.coerceIn(0, 100) / 100f
        val newVMid = (440f - t * 280f).roundToInt().toFloat()   // 440 -> 160 px/s
        val newSustainDelay = round2(0.24f - t * 0.19f)          // 0.24s -> 0.05s
        val newSustainUp = round2(1.80f + t * 4.00f)             // 1.80 -> 5.80
        val newSustainClamp = round2(1.75f + t * 3.75f)          // 1.75 -> 5.50
        val newDownDamp = round2(0.95f - t * 0.79f)              // 0.95 -> 0.16 (thấp = khóa tụt ngực mạnh)
        val newBrakeGain = round2(1.30f + t * 1.40f)             // 1.30 -> 2.70
        val newMacroSpeed = (120 + (t * 240f).roundToInt()).coerceIn(100, 420)
        return cfg.copy(
            syncSpeed = newVMid,
            sustainUpGain = newSustainUp,
            brakeGain = newBrakeGain,
            steadyClimb = cfg.steadyClimb.copy(
                speedPxS = newMacroSpeed,
                delayMs = (130 - (t * 70f).roundToInt()).coerceIn(55, 160)
            ),
            daemon = cfg.daemon.copy(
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
            title = "Cao Nguyên Chống Tụt Ngực (Sấy Liên Hoàn Viên 2–15)",
            subtitle = "Giữ lực kéo đều khi ngón cái bắt đầu chậm lại giữa băng đạn",
            formulaCode = "Sau sustain_delay (70ms): Lực giữ ≥ sustain_up_clamp · Tụt xuống × sustain_down_damp (0.22)",
            rootOnlyNote = "Root: Khóa thẳng trong daemon 59 khóa · Không Root: Kết hợp luyện nhịp kéo đều",
            plainExplanation = "Khi bạn sấy MP40 hoặc UMP, tay thường kéo nhanh ở 0.05 giây đầu (viên 1 vào đầu), nhưng sau đó ngón cái sắp hết chỗ vuốt nên bắt đầu chậm lại. Công thức cũ thấy tay chậm liền giảm lực xuống khiến viên 4–15 tụt về ngực. Công thức mới mở chế độ Giữ Sấy cực sớm (70ms), giữ lực kéo phẳng đều ngay cả khi tay đi chậm và chặn gần như hoàn toàn lực kéo tụt xuống.",
            exampleScenario = "Ví dụ: Bạn sấy 12 viên MP40. Viên 1–2 tay vuốt 700 px/s → lực 4.4x vào đầu. Đến viên 5–12 tay mỏi chậm xuống còn 160 px/s → nhờ v_mid = 195 và sustain_up_clamp = 4.40, lực vẫn giữ ~3.7x nên đầu địch vẫn nổ liên tiếp!",
            exampleOutcome = "Ngoài ra, hệ số khóa tụt ngực (0.22) triệt tiêu rung tay đi xuống 78%, ngăn tâm bị rơi ngược về thân giữa lúc sấy.",
            increaseWhen = "Tăng sustain_up_gain / sustain_up_clamp và hạ sustain_down_damp (xuống 0.16–0.22) nếu viên 1 đỏ nhưng viên 3–10 rơi lại vàng.",
            decreaseWhen = "Giảm sustain_up_clamp hoặc tăng nhẹ sustain_delay_s (0.10–0.14s) nếu sấy dài tâm bị nhổng cao hơn đỉnh đầu.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("sustain_delay_s (Độ trễ giữ sấy)", "Thời gian chờ trước khi bật chế độ giữ tâm đầu. 0.07s = 70ms, vừa khớp ngay viên đạn thứ 2."),
                FormulaKeyExplainer("sustain_up_gain & clamp", "Mức lực duy trì khi sấy dài. Trần clamp phải mở cao (>= 4.2x) nếu không sẽ bị bóp nghẹt lực."),
                FormulaKeyExplainer("sustain_down_damp (Khóa tụt ngực)", "Số càng NHỎ (0.18–0.25) càng chặn chặt hiện tượng tâm tụt ngược xuống ngực. (Cũ để 1.45 là sai, càng làm tụt mạnh!)"),
                FormulaKeyExplainer("cushion_gain (Đệm vùng ngực)", "Lực đẩy xuyên qua vùng vai–cổ để tâm không bị khựng lại trước khi tới đầu.")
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
            title = "Macro Icon Nổi · Bật Ngắm Nhanh & Bù Kéo Đều 100Hz",
            subtitle = "Tự bấm nút 2X khi lia bắn và tự kéo đều mượt khi ngón cái chậm lại",
            formulaCode = "Root: Kênh Slot-8/9 không đụng ngón tay · Không Root: Trợ năng dispatchGesture + Tâm nổi",
            rootOnlyNote = "Root: Tự nghe cảm ứng + Slot-8/9 · Không Root: Trợ năng 1 chạm + Tâm Ngắm Nổi",
            plainExplanation = "Đây là trợ lý thao tác trên màn hình. Ở chế độ Root, app nghe trực tiếp cảm ứng tại nút Bắn: bạn vừa nhích tay lên vài pixel là tự bấm nút Ngắm 2X sau 4ms, và sau 85ms nếu tay bạn kéo chậm lại thì kênh cảm ứng ảo 100Hz tự kéo lên đều giúp giữ đầu liên tục (thả tay hoặc vuốt đặt keo là tự ngắt ngay dưới 1ms). Ở chế độ Không Root, app dùng Dịch vụ Trợ năng Android chính chủ để bấm ngắm / kéo đều qua nút nổi và hiển thị Tâm Ngắm Nổi giúp căn sẵn tầm đầu.",
            exampleScenario = "Ví dụ (Root): Bạn bật Icon Nổi, lia nút bắn lên 3px → sau 4ms nút 2X tự bật đúng tọa độ đã căn ở tab Vùng nút → viên 1 lên đầu ngay. Khi sấy MP40 sang giây thứ 0.1 và tay chậm xuống < 280 px/s → Macro Bù Kéo Đều tự kéo lên 240 px/s giữ tâm trên đầu.",
            exampleOutcome = "Ví dụ (Không Root): Bật Tâm Ngắm Nổi (vòng + chấm giữa màn hình) để luôn đặt tâm ngang cổ địch trước khi nổ súng, kết hợp nút Trợ năng hỗ trợ bấm 2X hoặc kéo đều một chạm mà không cần Root máy.",
            increaseWhen = "Tăng tốc độ Bù Kéo Đều (260–320 px/s) nếu sấy dài tâm vẫn hơi trĩu xuống; giảm độ trễ 2X về 0–4ms nếu muốn mở ngắm tức thì.",
            decreaseWhen = "Giảm tốc độ Bù Kéo Đều (160–200 px/s) nếu tâm bị đẩy vượt lên trời khi sấy lâu; tăng độ giữ nút 2X lên 30–34ms nếu game 60FPS đôi lúc không nhận chạm.",
            keyBreakdown = listOf(
                FormulaKeyExplainer("Độ trễ bật ngắm (ms)", "Thời gian chờ từ lúc bạn lia nút bắn đến lúc tự bấm nút 2X. 4ms là nhịp vàng cho viên 1."),
                FormulaKeyExplainer("Độ giữ chạm 2X (ms)", "Thời gian giữ ngón ảo trên nút 2X. Nên để 26–32ms để game 60FPS luôn nhận 100%."),
                FormulaKeyExplainer("Tốc độ Bù Kéo Đều (px/s)", "Tốc độ trượt lên đều đặn của kênh hỗ trợ 100Hz khi tay bạn bắt đầu mỏi/chậm giữa băng đạn."),
                FormulaKeyExplainer("Ngưỡng tay chậm (px/s)", "Tốc độ tay dưới mức này thì Macro Bù Kéo Đều mới vào hỗ trợ (để không cộng lố khi bạn đang vuốt cực nhanh).")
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

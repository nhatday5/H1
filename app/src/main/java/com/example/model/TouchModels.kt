package com.example.model

enum class EngineMode(val key: String, val label: String) {
    CORE("core", "Bản Chính"),
    CUSTOM("custom", "Tự Build")
}

enum class AccentTheme(val key: String, val label: String, val hex: Long) {
    SKY("sky", "Electric Cyan", 0xFF00E5FF),
    PURPLE("purple", "Hyper Violet", 0xFFB366FF),
    EMERALD("emerald", "Neon Matrix", 0xFF14F195),
    AMBER("amber", "Tactical Amber", 0xFFFFB020),
    INDIGO("indigo", "Cyber Indigo", 0xFF6C63FF),
    CRIMSON("crimson", "Combat Crimson", 0xFFFF3B5C),
    ORANGE("orange", "Blaze Orange", 0xFFFF7A29)
}

enum class BackgroundStyle(val key: String, val label: String) {
    AMOLED("amoled", "OLED Đen Tuyền"),
    NAVY("navy", "Carbon Xanh"),
    GRAPHITE("graphite", "Carbon Xám")
}

enum class MainTab(val label: String) {
    TUNE("Tinh chỉnh"),
    ZONE("Vùng nút"),
    EXPORT("Xuất file")
}

enum class CalibrationTarget(val label: String) {
    FIRE_BUTTON("Nút Bắn"),
    SCOPE_BUTTON("Nút Ngắm 2X"),
    MOVE_JOYSTICK("Di Chuyển"),
    JUMP_BUTTON("Nút Nhảy")
}

/**
 * 5 World-Class A/B Formula Duels selectable live with side-by-side comparison graphs.
 */
enum class FormulaDuelId(
    val key: String,
    val numberTag: String,
    val title: String
) {
    BASE_CURVE("base_curve", "01", "Đường Cong Nền"),
    F1_BREAK("f1_break", "02", "Phá Ngực Viên 1"),
    SCOPE_OPTICAL("scope_optical", "03", "Ống Ngắm 2X/4X"),
    SUSTAIN_CONTROL("sustain_control", "04", "Giữ Đầu & Sấy 2–15"),
    SIGNAL_FILTER("signal_filter", "05", "Lọc Rung & Dự Báo")
}

enum class BaseCurveAlgo(
    val key: String,
    val label: String,
    val shortTag: String
) {
    SYNC_TANH("sync_tanh", "A · RawAccel Sync (tanh)", "Sync tanh"),
    NATURAL_JUMP("natural_jump", "B · Natural-Jump Sigmoid", "Nat-Jump");

    companion object {
        fun fromKey(key: String?): BaseCurveAlgo =
            entries.find { it.key == key } ?: SYNC_TANH
    }
}

enum class F1BreakAlgo(
    val key: String,
    val label: String,
    val shortTag: String
) {
    STRIBECK_JERK("stribeck_jerk", "A · Stribeck-Jerk Ballistic", "Stribeck F1"),
    LUGRE_DYNAMIC("lugre_dynamic", "B · LuGre Dynamic Bristle", "LuGre Bristle");

    companion object {
        fun fromKey(key: String?): F1BreakAlgo =
            entries.find { it.key == key } ?: STRIBECK_JERK
    }
}

enum class ScopeOpticalAlgo(
    val key: String,
    val label: String,
    val shortTag: String
) {
    INVERSE_FOV_ROCKET("inverse_fov", "A · Bù Nghịch Đảo FOV", "Inv-FOV 2X"),
    MONITOR_DIST_178("monitor_178", "B · Monitor Distance 178%", "MD-178%");

    companion object {
        fun fromKey(key: String?): ScopeOpticalAlgo =
            entries.find { it.key == key } ?: INVERSE_FOV_ROCKET
    }
}

enum class SustainControlAlgo(
    val key: String,
    val label: String,
    val shortTag: String
) {
    INVERSE_VELOCITY("inverse_vel", "A · Bù Lực Nghịch Đảo", "Inv-Vel"),
    SLIDING_MODE_PD("sliding_mode_pd", "B · Sliding Mode PD Phi Tuyến", "Sliding-PD");

    companion object {
        fun fromKey(key: String?): SustainControlAlgo =
            entries.find { it.key == key } ?: INVERSE_VELOCITY
    }
}

enum class SignalFilterAlgo(
    val key: String,
    val label: String,
    val shortTag: String
) {
    ONE_EURO_ADAPTIVE("one_euro", "A · 1€ Adaptive (CHI 2012)", "1€ Filter"),
    ALPHA_BETA_GAMMA("alpha_beta_gamma", "B · Dự Báo α-β-γ Kalman", "α-β-γ");

    companion object {
        fun fromKey(key: String?): SignalFilterAlgo =
            entries.find { it.key == key } ?: ONE_EURO_ADAPTIVE
    }
}

data class FormulaSelectionConfig(
    val baseCurveAlgo: BaseCurveAlgo = BaseCurveAlgo.SYNC_TANH,
    val f1BreakAlgo: F1BreakAlgo = F1BreakAlgo.LUGRE_DYNAMIC,
    val scopeAlgo: ScopeOpticalAlgo = ScopeOpticalAlgo.INVERSE_FOV_ROCKET,
    val sustainAlgo: SustainControlAlgo = SustainControlAlgo.SLIDING_MODE_PD,
    val filterAlgo: SignalFilterAlgo = SignalFilterAlgo.ONE_EURO_ADAPTIVE
) {
    fun isOptionB(duel: FormulaDuelId): Boolean = when (duel) {
        FormulaDuelId.BASE_CURVE -> baseCurveAlgo == BaseCurveAlgo.NATURAL_JUMP
        FormulaDuelId.F1_BREAK -> f1BreakAlgo == F1BreakAlgo.LUGRE_DYNAMIC
        FormulaDuelId.SCOPE_OPTICAL -> scopeAlgo == ScopeOpticalAlgo.MONITOR_DIST_178
        FormulaDuelId.SUSTAIN_CONTROL -> sustainAlgo == SustainControlAlgo.SLIDING_MODE_PD
        FormulaDuelId.SIGNAL_FILTER -> filterAlgo == SignalFilterAlgo.ALPHA_BETA_GAMMA
    }

    fun activeShortTag(duel: FormulaDuelId): String = when (duel) {
        FormulaDuelId.BASE_CURVE -> baseCurveAlgo.shortTag
        FormulaDuelId.F1_BREAK -> f1BreakAlgo.shortTag
        FormulaDuelId.SCOPE_OPTICAL -> scopeAlgo.shortTag
        FormulaDuelId.SUSTAIN_CONTROL -> sustainAlgo.shortTag
        FormulaDuelId.SIGNAL_FILTER -> filterAlgo.shortTag
    }

    fun withSelection(duel: FormulaDuelId, useOptionB: Boolean): FormulaSelectionConfig = when (duel) {
        FormulaDuelId.BASE_CURVE -> copy(baseCurveAlgo = if (useOptionB) BaseCurveAlgo.NATURAL_JUMP else BaseCurveAlgo.SYNC_TANH)
        FormulaDuelId.F1_BREAK -> copy(f1BreakAlgo = if (useOptionB) F1BreakAlgo.LUGRE_DYNAMIC else F1BreakAlgo.STRIBECK_JERK)
        FormulaDuelId.SCOPE_OPTICAL -> copy(scopeAlgo = if (useOptionB) ScopeOpticalAlgo.MONITOR_DIST_178 else ScopeOpticalAlgo.INVERSE_FOV_ROCKET)
        FormulaDuelId.SUSTAIN_CONTROL -> copy(sustainAlgo = if (useOptionB) SustainControlAlgo.SLIDING_MODE_PD else SustainControlAlgo.INVERSE_VELOCITY)
        FormulaDuelId.SIGNAL_FILTER -> copy(filterAlgo = if (useOptionB) SignalFilterAlgo.ALPHA_BETA_GAMMA else SignalFilterAlgo.ONE_EURO_ADAPTIVE)
    }
}

enum class WeaponPreset(
    val key: String,
    val label: String,
    val shortDesc: String,
    val shotDelayMs: Float,
    val headHoldMs: Float,
    val jdragValleyBoost: Float
) {
    AR(
        key = "ar",
        label = "AR · Sấy/Tap",
        shortDesc = "AK / SCAR / M4 · Cân bằng viên 1 lên đầu & ghìm sấy 2–4",
        shotDelayMs = 65f,
        headHoldMs = 150f,
        jdragValleyBoost = 1.55f
    ),
    SMG(
        key = "smg",
        label = "SMG · MP40",
        shortDesc = "MP40 / UMP · Mở lực sớm 48ms cho tốc độ bắn cao",
        shotDelayMs = 48f,
        headHoldMs = 135f,
        jdragValleyBoost = 1.65f
    ),
    SHOTGUN(
        key = "shotgun",
        label = "Shotgun · M1887",
        shortDesc = "M1887 / M1014 · Bật tốc tức thì đúng tick ra đạn viên duy nhất",
        shotDelayMs = 55f,
        headHoldMs = 90f,
        jdragValleyBoost = 1.95f
    ),
    TAP(
        key = "tap",
        label = "Tap · Woodpecker",
        shortDesc = "Woodpecker / Lục Bạc · Khớp nhịp one-tap không bay quá đầu",
        shotDelayMs = 75f,
        headHoldMs = 110f,
        jdragValleyBoost = 1.70f
    )
}

/**
 * 1-tap battle presets built 100% on the 59 real keys parsed by /data/adb/auto_touch_accel & 98-auto-dpi.sh.
 * Hipfire restored to proven v8 baseline; Scope 2X/4X supercharged to ultra-light full-range!
 */
enum class DaemonCombatPreset(
    val key: String,
    val label: String,
    val badge: String,
    val shortDesc: String
) {
    MEDIUM_BALANCED(
        key = "medium_balanced",
        label = "Thống Nhất 3D · Vừa Nhẹ",
        badge = "Khuyên dùng · g_mid 3.45x · 2X 16.5x · DPI Gốc",
        shortDesc = "Công thức thống nhất cho 1 viên & sấy: nhẹ mượt vừa tay (g_mid 3.45x · sấy 7.8x · 2X độc lập 16.5x) + Bù nhảy 3D & Di chuyển · GIỮ DPI GỐC"
    ),
    DEVICE_STOCK(
        key = "device_stock",
        label = "Mặc Định Gốc Máy · 1.0x",
        badge = "Tắt Can Thiệp · 100% Gốc Máy",
        shortDesc = "Khôi phục nguyên bản độ nhạy 1.0x, tốc độ con trỏ 0 và DPI gốc của điện thoại — không khuếch đại cảm ứng"
    ),
    SMG_STEADY_SPRAY(
        key = "smg_steady_spray",
        label = "Tiểu Liên Chuẩn v8",
        badge = "Nhạy Cao · Sấy 26x + 2X Siêu Nhẹ",
        shortDesc = "Nhạy cao chuẩn bản cũ v8 (g_mid 9.6x · sấy 26.0x · đệm 18.5x · F1 gần 2.25x/+44px · keo 24x · Macro 1350 px/s)"
    ),
    SCOPE_2X_4X(
        key = "scope_2x_4x",
        label = "Ống Ngắm 2X/4X Siêu Nhẹ",
        badge = "2X Toàn Dải 24x→54x + Phá +280px",
        shortDesc = "Bắn thường chuẩn v8 (9.2x) nhưng bật 2X/4X lên siêu nhẹ toàn dải (nền 24x · trần 54x · bám X 4.0x)"
    ),
    MOVING_ALLROUND(
        key = "moving_allround",
        label = "Toàn Diện · Địch Chạy",
        badge = "Nền v8 · Bám Chéo 4.4x",
        shortDesc = "Cân bằng chuẩn v8 bắn thẳng + kéo chéo (Strafe X 4.4x · Sấy X 4.6x · cone 0.12) & 2X bám địch chạy"
    ),
    SHOTGUN_JDRAG(
        key = "shotgun_jdrag",
        label = "Shotgun · Tầm Gần & J-Drag",
        badge = "Nền v8 · One-Tap Cận Chiến",
        shortDesc = "Bật mạnh Kéo Tầm Gần F1 (2.85x · +66px phá ngực) + móc đáy chữ J 10px không chồng xung cho M1887/M1014"
    ),
    STOCK_1357(
        key = "stock_1357",
        label = "Gốc 13:57 Đầm Tay",
        badge = "Core ổn định + Keo nhanh",
        shortDesc = "Giữ cấu trúc Core 13:57 cực đầm tay (g_mid 6.2x · sấy 14.5x) kết hợp đặt keo nhanh 18x"
    ),
    PURE_STABILIZER(
        key = "pure_stabilizer",
        label = "Ổn Định Thực Chiến · 1.5s",
        badge = "Input Thuần · Chống nổ F1 · Mượt 1.5s",
        shortDesc = "Thiết kế theo cơ chế thực tế: đường cong mượt không nổ viên đầu, chuyển tiếp êm qua mốc 1.5s giữ cò, lọc rung 1€ & hạn chế văng khi đảo chiều"
    ),
    ROOT_HEADSHOT_APEX(
        key = "root_headshot_apex",
        label = "Root Thống Nhất 3D · Apex",
        badge = "ĐỘC QUYỀN ROOT · 4.6x · 2X 21x · DPI Gốc",
        shortDesc = "Công thức mạnh nhất độc quyền Root (g_mid 4.6x · sấy 11.2x · 2X độc lập 21x): hợp nhất Bù nhảy 3D (lên/rơi/chạm đất), 4 nút evdev, Auto-Tilt, Áp lực F1 & tự hoàn nguyên khi gỡ app"
    )
}

enum class SteadySprayTier(
    val key: String,
    val label: String,
    val desc: String
) {
    TRUNG_BINH(
        key = "trung_binh",
        label = "Vừa Nhẹ",
        desc = "Nhẹ vừa tay cho mọi máy (nền 3.45x · sấy 7.8x · 2X 16.5x · giữ DPI gốc)"
    ),
    DAM(
        key = "dam",
        label = "Nhạy Tốt",
        desc = "Kéo đầu dễ hơn rõ rệt (nền 5.8x · sấy 13.5x · đệm 9.8x · giữ DPI gốc)"
    ),
    CAN_BANG(
        key = "can_bang",
        label = "Nhạy Cao",
        desc = "Nhẹ bẫng cho 1 viên & sấy (nền 8.6x · sấy 21.5x · đệm 15.5x · keo 20x)"
    ),
    SIEU_MANH(
        key = "sieu_manh",
        label = "Siêu Mạnh",
        desc = "Đẩy lực cực cao (nền 13.5x · sấy 34.0x · đệm 24.0x · keo 30x)"
    )
}

enum class CloseRangeTier(
    val key: String,
    val label: String,
    val boostMult: Float,
    val f1JerkBoost: Float,
    val snapKickPx: Float,
    val punchPx: Float,
    val velMinPxS: Float,
    val settleDamp: Float
) {
    VUA_TAY("vua_tay", "Vừa Tay", 1.65f, 1.32f, 26f, 56f, 300f, 0.92f),
    MANH("manh", "Chuẩn v8 · F1", 2.25f, 1.58f, 44f, 68f, 240f, 0.90f),
    CUC_DAI("cuc_dai", "Phá Ngực MAX", 3.40f, 2.35f, 88f, 88f, 165f, 0.88f)
}

/**
 * Ultra-Light Full-Range Scope 2X/4X Presets ("bật ống lên là kéo vút đầu toàn dải").
 */
enum class ScopeRangePreset(
    val key: String,
    val label: String,
    val shortDesc: String,
    val stictionKickPx: Float,
    val subLinearExp: Float,
    val derivKick: Float,
    val headBudgetPx: Float,
    val baseGain: Float,
    val breakBoost: Float,
    val headBrake: Float,
    val afterCap: Float,
    val breakPx: Float,
    val xRailDamp: Float,
    val movingTrackX: Float,
    val diagYComp: Float
) {
    CLOSE(
        key = "close",
        label = "Tầm Gần 2X",
        shortDesc = "Siêu bốc cận chiến · Nền 28.0x · Phá F1 +320px · Viên 2+ 64.0x · Bám X 4.40x",
        stictionKickPx = 320f,
        subLinearExp = 0.50f,
        derivKick = 2.55f,
        headBudgetPx = 880f,
        baseGain = 28.00f,
        breakBoost = 6.40f,
        headBrake = 2.65f,
        afterCap = 64.00f,
        breakPx = 84f,
        xRailDamp = 0.65f,
        movingTrackX = 4.40f,
        diagYComp = 0.94f
    ),
    MID(
        key = "mid",
        label = "Tầm Trung 2X/4X",
        shortDesc = "Siêu nhẹ toàn dải · Nền 22.0x · Phá F1 +260px · Viên 2+ 48.0x · Bám X 3.60x",
        stictionKickPx = 260f,
        subLinearExp = 0.54f,
        derivKick = 2.10f,
        headBudgetPx = 780f,
        baseGain = 22.00f,
        breakBoost = 5.40f,
        headBrake = 2.25f,
        afterCap = 48.00f,
        breakPx = 72f,
        xRailDamp = 0.62f,
        movingTrackX = 3.60f,
        diagYComp = 0.90f
    ),
    FAR(
        key = "far",
        label = "Tầm Xa 4X",
        shortDesc = "Nhẹ tênh tầm xa · Nền 17.5x · Phá F1 +200px · Viên 2+ 36.0x · Bám X 2.90x",
        stictionKickPx = 200f,
        subLinearExp = 0.58f,
        derivKick = 1.65f,
        headBudgetPx = 640f,
        baseGain = 17.50f,
        breakBoost = 4.40f,
        headBrake = 1.95f,
        afterCap = 36.00f,
        breakPx = 58f,
        xRailDamp = 0.55f,
        movingTrackX = 2.90f,
        diagYComp = 0.84f
    )
}

/**
 * Consolidated 5 zero-overlap high-impact modules in Tự Build.
 */
enum class CustomModuleId(
    val key: String,
    val title: String,
    val shortDesc: String,
    val isRecommended: Boolean = false,
    val conflictHint: String? = null
) {
    SYNC_TANH(
        key = "opt_sync_tanh",
        title = "RawAccel Sync Curve (tanh)",
        shortDesc = "Đường cong đối xứng logarit tanh(γ·ln(v/v_sync)) cho độ nhạy mượt liên tục C¹, chống giật bậc vọt đầu.",
        isRecommended = true
    ),
    HEAD_BRAKE_PRO(
        key = "opt_head_brake_pro",
        title = "Head-Lock Brake Pro",
        shortDesc = "Hợp nhất Soft Brake + Phanh giảm tốc tự nhiên (dv/dt < 0) + Dải nhớt Gaussian trục Y chống vọt qua đầu.",
        isRecommended = true,
        conflictHint = "Không đặt brake_gain quá thấp (< 0.65x) để tránh nặng ngực."
    ),
    JDRAG_BULLET_SYNC(
        key = "opt_jdrag_sync",
        title = "J-Drag & Bullet Sync",
        shortDesc = "Dời mốc kéo về đáy chữ J khi kéo xuống/chéo lấy đà rồi móc lên, canh đúng nhịp ra đạn viên đầu.",
        isRecommended = true
    ),
    CAP_CORRIDOR(
        key = "opt_cap_corridor",
        title = "Drive Cap & Corridor",
        shortDesc = "Hợp nhất trần lực tối đa chống vọt trời và hành lang giữ trục X (tự nới lỏng khi bật Strafe Lead).",
        conflictHint = "Tránh đặt drive_cap_max dưới 2.2x khi break_boost cao."
    ),
    EURO_FILTER(
        key = "opt_euro_tune",
        title = "1€ / α-β-γ Signal Filter",
        shortDesc = "Lọc rung đầu ngón cái thích nghi CHI 2012 (hoặc Dự báo Kalman α-β-γ chọn tại Đấu A/B): ghìm chậm đầm, vuốt nhanh 0ms trễ."
    );

    companion object {
        fun fromLegacyKey(rawKey: String): CustomModuleId? = when (rawKey) {
            "opt_sync_tanh", "opt_vel_curve" -> SYNC_TANH
            "opt_head_brake_pro", "opt_soft_brake", "opt_decel_brake", "opt_head_viscous" -> HEAD_BRAKE_PRO
            "opt_jdrag_sync", "opt_lead_boost", "opt_p3_tune" -> JDRAG_BULLET_SYNC
            "opt_cap_corridor", "opt_drive_cap", "opt_vel_corridor" -> CAP_CORRIDOR
            "opt_euro_tune" -> EURO_FILTER
            else -> entries.find { it.key == rawKey }
        }
    }
}

data class SliderSpec(
    val key: String,
    val label: String,
    val description: String,
    val unit: String = "x",
    val defaultValue: Float,
    val minValue: Float,
    val defaultMax: Float,
    val hardMax: Float,
    val step: Float,
    val decimals: Int = 2
)

object SliderCatalog {
    val coreSpecs: List<SliderSpec> = listOf(
        SliderSpec(
            key = "g_mid",
            label = "Độ nhạy nền (g_mid)",
            description = "Hệ số nhân cơ bản của bắn thường (chuẩn v8: 9.60x cân bằng bén tay, mở trần tới 55x).",
            defaultValue = 9.60f,
            minValue = 0.50f,
            defaultMax = 30.00f,
            hardMax = 55.00f,
            step = 0.20f
        ),
        SliderSpec(
            key = "break_boost",
            label = "Bật tâm phá ngực (break_boost)",
            description = "Lực cộng thêm cho viên 1 trong quãng break_px (chuẩn v8: 1.85x, trần 12x).",
            defaultValue = 1.85f,
            minValue = 0.00f,
            defaultMax = 6.00f,
            hardMax = 12.00f,
            step = 0.05f
        ),
        SliderSpec(
            key = "brake_gain",
            label = "Giữ lực vùng đầu (brake_gain)",
            description = "Lực duy trì khi tâm đi qua vùng đầu (chuẩn v8: 17.50x giúp không khựng từ viên 2).",
            defaultValue = 17.50f,
            minValue = 0.30f,
            defaultMax = 50.00f,
            hardMax = 90.00f,
            step = 0.50f
        ),
        SliderSpec(
            key = "sustain_up_gain",
            label = "Lực kéo viên 2–15 (sustain_up_gain)",
            description = "Lực đẩy chính từ viên số 2 trở đi khi sấy liên hoàn (chuẩn v8: 26.00x, trần 120x).",
            defaultValue = 26.00f,
            minValue = 0.60f,
            defaultMax = 65.00f,
            hardMax = 120.00f,
            step = 0.50f
        ),
        SliderSpec(
            key = "cam_gain_high",
            label = "Xoay cam nhanh (cam_gain_high)",
            description = "Độ nhạy xoay góc nhìn ngoài vùng nút bắn (chuẩn v8: 2.60x, trần 12x).",
            defaultValue = 2.60f,
            minValue = 0.60f,
            defaultMax = 6.50f,
            hardMax = 12.00f,
            step = 0.10f
        ),
        SliderSpec(
            key = "down_boost_max",
            label = "Trần kéo keo xuống (down_boost_max)",
            description = "Lực kéo ngược xuống đặt bom keo (chuẩn v8: 24.00x siêu nhanh, tách biệt 100% kéo đầu).",
            defaultValue = 24.00f,
            minValue = 1.00f,
            defaultMax = 60.00f,
            hardMax = 110.00f,
            step = 0.50f
        )
    )

    val strafeSpec = SliderSpec(
        key = "strafe_x_boost",
        label = "Bù kéo ngang X (strafe_x_boost)",
        description = "Tăng độ bám ngang theo hướng địch chạy khi kéo chéo (chuẩn v8: 3.80x, trần 15x).",
        defaultValue = 3.80f,
        minValue = 1.00f,
        defaultMax = 9.00f,
        hardMax = 15.00f,
        step = 0.10f
    )

    val glooReversalMultSpec = SliderSpec(
        key = "gloo_reversal_mult",
        label = "Hệ số bứt tốc keo (gloo_reversal_mult)",
        description = "Nhân tức thì ngay mẫu đảo chiều đầu tiên khi đang sấy mà vuốt xuống đặt keo (chuẩn v8: 4.20x).",
        defaultValue = 4.20f,
        minValue = 1.00f,
        defaultMax = 10.00f,
        hardMax = 18.00f,
        step = 0.10f
    )

    // Close-Range First-Bullet Headshot Pull specs (v8 proven baseline)
    val crBoostMultSpec = SliderSpec(
        key = "cr_boost_mult",
        label = "Lực bứt tầm gần phá ngực (cr_boost_mult)",
        description = "Tăng lực hất trong 0–68px đầu khi áp sát tầm gần (chuẩn v8: 2.25x, tách 100% 2X & Keo).",
        defaultValue = 2.25f,
        minValue = 1.00f,
        defaultMax = 5.00f,
        hardMax = 8.00f,
        step = 0.05f
    )

    val crF1JerkBoostSpec = SliderSpec(
        key = "cr_f1_jerk_boost",
        label = "Xung giật Viên 1 tức thì (cr_f1_jerk_boost)",
        description = "Bắt gia tốc khởi kéo trong 0–35ms đầu để tách khóa ngực ngay trước khi viên 1 rời nòng (chuẩn v8: 1.58x).",
        defaultValue = 1.58f,
        minValue = 1.00f,
        defaultMax = 3.80f,
        hardMax = 6.50f,
        step = 0.05f
    )

    val crSnapKickPxSpec = SliderSpec(
        key = "cr_snap_kick_px",
        label = "Xung cộng thêm phá ngực F1 (cr_snap_kick_px)",
        description = "Xung đẩy thẳng tức thì giúp giật tâm rời ngực lên trán ở cự ly 2–10m (chuẩn v8: +44px).",
        unit = "px",
        defaultValue = 44f,
        minValue = 0f,
        defaultMax = 140f,
        hardMax = 240f,
        step = 2f,
        decimals = 0
    )

    val crPunchPxSpec = SliderSpec(
        key = "cr_punch_px",
        label = "Quãng bung tầm gần (cr_punch_px)",
        description = "Độ dài quãng kéo tầm gần rồi bàn giao mượt sang sấy viên 2 (chuẩn v8: 68px).",
        unit = "px",
        defaultValue = 68f,
        minValue = 24f,
        defaultMax = 140f,
        hardMax = 200f,
        step = 2f,
        decimals = 0
    )

    val crVelMinPxSSpec = SliderSpec(
        key = "cr_vel_min_pxs",
        label = "Ngưỡng tốc tay tầm gần (px/s)",
        description = "Vuốt chậm tầm xa tự đóng về 0%; hất nhanh vượt ngưỡng này mới mở lực tầm gần (chuẩn v8: 240 px/s).",
        unit = "px/s",
        defaultValue = 240f,
        minValue = 80f,
        defaultMax = 900f,
        hardMax = 1400f,
        step = 10f,
        decimals = 0
    )

    val crSettleDampSpec = SliderSpec(
        key = "cr_settle_damp",
        label = "Độ đầm hạ tâm lên đầu (cr_settle_damp)",
        description = "Hãm êm nhẹ cuối quãng tầm gần giúp tâm đậu đúng đỉnh đầu không vượt lố (chuẩn v8: 0.90x).",
        defaultValue = 0.90f,
        minValue = 0.50f,
        defaultMax = 1.15f,
        hardMax = 1.35f,
        step = 0.02f
    )

    val closeRangeSpecs: List<SliderSpec> = listOf(
        crBoostMultSpec,
        crF1JerkBoostSpec,
        crSnapKickPxSpec,
        crPunchPxSpec,
        crVelMinPxSSpec,
        crSettleDampSpec
    )

    // Ultra-Light Full-Range Scope 2X/4X Specs (Massively Boosted!)
    val scopeBaseGainSpec = SliderSpec(
        key = "scope_base_gain",
        label = "Lực nền ống ngắm 2X/4X (scope_base_gain)",
        description = "Bù cực mạnh độ nặng quang học của 2X/4X để bật ống lên là kéo siêu nhẹ toàn dải (mặc định 22.0x, trần 65x).",
        defaultValue = 22.00f,
        minValue = 4.00f,
        defaultMax = 42.00f,
        hardMax = 65.00f,
        step = 0.50f
    )

    val scopeBreakBoostSpec = SliderSpec(
        key = "scope_break_boost",
        label = "Hệ số phá ngực 2X/4X (scope_break_boost)",
        description = "Nhân xung bung khỏi nam châm ngực ngay viên đầu khi mở ống ngắm (mặc định 5.40x, trần 16x).",
        defaultValue = 5.40f,
        minValue = 1.40f,
        defaultMax = 10.00f,
        hardMax = 16.00f,
        step = 0.10f
    )

    val scopeHeadBrakeSpec = SliderSpec(
        key = "scope_head_brake",
        label = "Giữ lực viên 2+ ống ngắm (scope_head_brake)",
        description = "Mở cao 2.25x (trần 6x) giúp viên 2–15 khi bật 2X/4X vẫn nhẹ tênh không bị nặng tay.",
        defaultValue = 2.25f,
        minValue = 0.50f,
        defaultMax = 3.80f,
        hardMax = 6.00f,
        step = 0.05f
    )

    val scopeAfterCapSpec = SliderSpec(
        key = "scope_after_cap",
        label = "Trần sấy viên 2+ ống ngắm (scope_after_cap)",
        description = "Trần lực trục Y từ viên 2 trở đi khi bật 2X/4X (mặc định 48.0x siêu nhẹ toàn dải, trần 140x).",
        defaultValue = 48.00f,
        minValue = 4.00f,
        defaultMax = 90.00f,
        hardMax = 140.00f,
        step = 1.00f
    )

    val scopeBreakPxSpec = SliderSpec(
        key = "scope_break_px",
        label = "Quãng leo thoát ngực 2X (scope_break_px)",
        description = "Quãng kéo tay chuẩn khi bật ống ngắm để đẩy hết xung phá ngực rồi chuyển mượt sang sấy đầu (72px).",
        unit = "px",
        defaultValue = 72f,
        minValue = 24f,
        defaultMax = 150f,
        hardMax = 220f,
        step = 2f,
        decimals = 0
    )

    val scopeStictionKickSpec = SliderSpec(
        key = "scope_stiction_kick",
        label = "Xung đạn đạo phá ngực 2X (scope_stiction_kick)",
        description = "Xung cộng xả cực gắt trong 0–20ms đầu giúp bật 2X nhích nhẹ là vút đầu ngay viên 1 (mặc định +260px, trần 520px).",
        unit = "px",
        defaultValue = 260f,
        minValue = 0f,
        defaultMax = 420f,
        hardMax = 520f,
        step = 5f,
        decimals = 0
    )

    val scopeSubLinearExpSpec = SliderSpec(
        key = "scope_sublinear_exp",
        label = "Lũy thừa nhạy vi chạm |Δy|^p (scope_sublinear_exp)",
        description = "Số càng nhỏ (0.50–0.58) khuếch đại cú nhích 1–3px đầu tiên càng mạnh khi mở ống ngắm.",
        unit = "",
        defaultValue = 0.54f,
        minValue = 0.42f,
        defaultMax = 1.00f,
        hardMax = 1.00f,
        step = 0.01f
    )

    val scopeDerivKickSpec = SliderSpec(
        key = "scope_deriv_kick",
        label = "Bù pha gia tốc 35ms đầu 2X (scope_deriv_kick)",
        description = "Nhận diện gia tốc khởi kéo khi vừa mở ống ngắm để triệt tiêu độ trễ tay (mặc định 2.10, trần 6.5).",
        unit = "",
        defaultValue = 2.10f,
        minValue = 0.00f,
        defaultMax = 4.00f,
        hardMax = 6.50f,
        step = 0.05f
    )

    val scopeHeadBudgetSpec = SliderSpec(
        key = "scope_head_budget_px",
        label = "Ngân sách quãng lên đầu 2X (scope_head_budget_px)",
        description = "Tổng quãng đầu ra trục Y đưa tâm từ ngực lên đúng đỉnh đầu khi bật 2X/4X (780px).",
        unit = "px",
        defaultValue = 780f,
        minValue = 160f,
        defaultMax = 1200f,
        hardMax = 1600f,
        step = 10f,
        decimals = 0
    )

    val scopeXRailSpec = SliderSpec(
        key = "scope_x_rail",
        label = "Giữ trục X khi kéo thẳng 2X (scope_x_rail)",
        description = "Ổn định nhẹ rung trái/phải khi kéo thẳng <9°; tự động mở khóa ngay khi địch chạy ngang.",
        defaultValue = 0.62f,
        minValue = 0.25f,
        defaultMax = 0.95f,
        hardMax = 1.00f,
        step = 0.02f
    )

    val scopeMovingXSpec = SliderSpec(
        key = "scope_moving_x",
        label = "Bám ngang địch chạy 2X/4X (scope_moving_x)",
        description = "Lực lia ngang siêu nhẹ đuổi kịp địch chạy cắt ngang lúc mở ống ngắm (mặc định 3.60x, trần 10x).",
        defaultValue = 3.60f,
        minValue = 0.80f,
        defaultMax = 6.50f,
        hardMax = 10.00f,
        step = 0.10f
    )

    val scopeDiagYCompSpec = SliderSpec(
        key = "scope_diag_y_comp",
        label = "Bù nâng đầu kéo chéo 2X (scope_diag_y_comp)",
        description = "Bù ngược cos(θ) tới 90% giúp kéo chéo đuổi địch chạy khi bật 2X không bị sụt lực lên đầu.",
        unit = "",
        defaultValue = 0.90f,
        minValue = 0.00f,
        defaultMax = 1.00f,
        hardMax = 1.00f,
        step = 0.02f
    )

    // Consolidated 5 Module Specs (v8 baseline)
    val syncSpeedSpec = SliderSpec(
        key = "sync_speed",
        label = "Ngưỡng tốc độ cao nguyên (v_mid)",
        description = "Tốc độ điểm giữa đường cong nền (chuẩn v8: 65 px/s giúp kéo nhẹ vẫn vào lực chuẩn).",
        unit = "px/s",
        defaultValue = 65f,
        minValue = 15f,
        defaultMax = 1400f,
        hardMax = 2200f,
        step = 5f,
        decimals = 0
    )

    val syncMotivitySpec = SliderSpec(
        key = "sync_motivity",
        label = "Biên độ tầng cao (motivity)",
        description = "Tỷ lệ tăng lực giữa vuốt chậm và vuốt nhanh (chuẩn v8: 2.40x gọn tay, không lỏng).",
        defaultValue = 2.40f,
        minValue = 1.08f,
        defaultMax = 5.50f,
        hardMax = 9.00f,
        step = 0.05f
    )

    val syncSmoothSpec = SliderSpec(
        key = "sync_smooth",
        label = "Độ mượt đường cong (sync_smooth)",
        description = "0.28 là chuẩn chuyển tầng mượt RawAccel; giảm thấp hơn sẽ nhảy nhạy gắt hơn.",
        unit = "",
        defaultValue = 0.28f,
        minValue = 0.12f,
        defaultMax = 1.00f,
        hardMax = 1.50f,
        step = 0.02f
    )

    val headLockStrengthSpec = SliderSpec(
        key = "head_lock_strength",
        label = "Cường độ khóa đầu (head_lock_strength)",
        description = "Lực phanh hãm khi tay giảm tốc trong vùng đầu giúp tâm bám chặt đỉnh đầu.",
        unit = "",
        defaultValue = 0.10f,
        minValue = 0.05f,
        defaultMax = 0.55f,
        hardMax = 0.75f,
        step = 0.02f
    )

    val headBandWidthSpec = SliderSpec(
        key = "head_band_width",
        label = "Độ rộng vùng giữ đầu (head_band_width)",
        description = "Bề rộng dải giảm chấn vùng đầu theo quãng kéo (chuẩn v8: 960px).",
        unit = "px",
        defaultValue = 960f,
        minValue = 90f,
        defaultMax = 1400f,
        hardMax = 1800f,
        step = 10f,
        decimals = 0
    )

    val shotDelayMsSpec = SliderSpec(
        key = "shot_delay_ms",
        label = "Cửa sổ ra đạn viên 1 (shot_delay_ms)",
        description = "Khung thời gian tung xung phá ngực khớp đúng lúc viên 1 rời nòng (SMG: 48ms · AR: 65ms).",
        unit = "ms",
        defaultValue = 48f,
        minValue = 20f,
        defaultMax = 130f,
        hardMax = 200f,
        step = 5f,
        decimals = 0
    )

    val jdragValleyBoostSpec = SliderSpec(
        key = "jdrag_valley_boost",
        label = "Lực móc từ đáy chữ J (jdrag_valley_boost)",
        description = "Nhân lực khi kéo xuống/chéo lấy đà rồi móc ngược lên đầu (chuẩn v8: 1.65x).",
        defaultValue = 1.65f,
        minValue = 1.00f,
        defaultMax = 3.50f,
        hardMax = 5.50f,
        step = 0.05f
    )

    val driveCapSpec = SliderSpec(
        key = "drive_cap_max",
        label = "Trần lực tối đa (drive_cap_max)",
        description = "Giới hạn trên khi bật module Drive Cap (chuẩn v8: 52.0x để không cắt xung F1).",
        defaultValue = 52.00f,
        minValue = 1.60f,
        defaultMax = 120.00f,
        hardMax = 200.00f,
        step = 1.00f
    )

    val corridorXDampSpec = SliderSpec(
        key = "corridor_x_damp",
        label = "Độ giữ trục thẳng X (corridor_x_damp)",
        description = "Giảm lệch ngang trong góc thẳng 0°–16° (tự mở khóa khi Strafe bật).",
        defaultValue = 0.85f,
        minValue = 0.30f,
        defaultMax = 0.98f,
        hardMax = 1.00f,
        step = 0.02f
    )

    val euroMinCutoffSpec = SliderSpec(
        key = "euro_min_cutoff",
        label = "Tần số cắt lọc rung (euro_min_cutoff)",
        description = "Cao hơn = giảm trễ tức thì; thấp hơn = lọc rung tay êm hơn (chuẩn v8: 11.0Hz).",
        unit = "Hz",
        defaultValue = 11.0f,
        minValue = 1.5f,
        defaultMax = 36.0f,
        hardMax = 50.0f,
        step = 0.5f,
        decimals = 1
    )

    val euroBetaSpec = SliderSpec(
        key = "euro_beta",
        label = "Độ nhạy tốc độ lọc (euro_beta)",
        description = "Cao hơn = mở khóa tức thì khi vuốt nhanh hoặc tăng tầm dự báo α-β-γ (chuẩn v8: 0.45).",
        unit = "",
        defaultValue = 0.45f,
        minValue = 0.05f,
        defaultMax = 2.80f,
        hardMax = 4.50f,
        step = 0.05f
    )

    // Real /data/adb/auto_touch_accel daemon critical sliders (v8 proven baseline)
    val daemonGainYMaxSpec = SliderSpec(
        key = "gain_y_max",
        label = "Trần lực kéo Y daemon (gain_y_max)",
        description = "Trần lực tổng trục Y của daemon (chuẩn v8: 48.0x đủ bung lực không bóp trần).",
        defaultValue = 48.00f,
        minValue = 1.20f,
        defaultMax = 120.00f,
        hardMax = 200.00f,
        step = 1.00f
    )

    val daemonBreakPxSpec = SliderSpec(
        key = "break_px",
        label = "Quãng bung phá ngực (break_px)",
        description = "Độ dài quãng kéo giữ lực viên 1 rồi chuyển êm sang tầng sấy (chuẩn v8: 50px).",
        unit = "px",
        defaultValue = 50f,
        minValue = 16f,
        defaultMax = 140f,
        hardMax = 220f,
        step = 2f,
        decimals = 0
    )

    val daemonLeadGainSpec = SliderSpec(
        key = "lead_gain",
        label = "Bù pha khởi kéo sớm (lead_gain)",
        description = "Đẩy lực ngay những ms đầu của cú kéo (chuẩn v8: 2.20x giúp viên 1 rời ngực gọn).",
        unit = "",
        defaultValue = 2.20f,
        minValue = 0.00f,
        defaultMax = 6.00f,
        hardMax = 10.00f,
        step = 0.10f
    )

    val daemonCushionGainSpec = SliderSpec(
        key = "cushion_gain",
        label = "Cầu đẩy viên 1→2 (cushion_gain)",
        description = "Lực cầu nối xóa bức tường nặng khi chuyển từ viên 1 sang viên 2 (chuẩn v8: 18.50x).",
        defaultValue = 18.50f,
        minValue = 0.35f,
        defaultMax = 55.00f,
        hardMax = 100.00f,
        step = 0.50f
    )

    val daemonSustainDelaySpec = SliderSpec(
        key = "sustain_delay_s",
        label = "Độ trễ mở sấy viên 2 (sustain_delay_s)",
        description = "Thời gian chờ trước khi kích hoạt lực sấy viên 2+ (chuẩn v8: 0.02s = 20ms).",
        unit = "s",
        defaultValue = 0.02f,
        minValue = 0.01f,
        defaultMax = 0.45f,
        hardMax = 0.80f,
        step = 0.01f,
        decimals = 2
    )

    val daemonSustainUpClampSpec = SliderSpec(
        key = "sustain_up_clamp",
        label = "Trần lực sấy viên 2–15 (sustain_up_clamp)",
        description = "Giới hạn trên của lực kéo viên 2–15 trong daemon (chuẩn v8: 26.00x).",
        defaultValue = 26.00f,
        minValue = 0.50f,
        defaultMax = 65.00f,
        hardMax = 120.00f,
        step = 0.50f
    )

    val daemonConePowerSpec = SliderSpec(
        key = "cone_power",
        label = "Suy hao góc kéo chéo (cone_power)",
        description = "Số càng nhỏ (chuẩn v8: 0.14) thì kéo chéo đuổi địch chạy càng giữ trọn lực nâng đầu.",
        unit = "",
        defaultValue = 0.14f,
        minValue = 0.05f,
        defaultMax = 1.80f,
        hardMax = 2.50f,
        step = 0.01f
    )

    val daemonSustainXGainSpec = SliderSpec(
        key = "sustain_x_gain",
        label = "Lực lia ngang khi sấy (sustain_x_gain)",
        description = "Độ nhạy trục ngang X khi đang giữ sấy theo địch di chuyển (chuẩn v8: 4.00x).",
        defaultValue = 4.00f,
        minValue = 0.80f,
        defaultMax = 10.00f,
        hardMax = 16.00f,
        step = 0.10f
    )

    val daemonSustainDownDampSpec = SliderSpec(
        key = "sustain_down_damp",
        label = "Chống tụt ngực khi sấy (sustain_down_damp)",
        description = "Giữ tâm không trôi ngược xuống ngực lúc sấy liên hoàn (chuẩn v8: 0.34).",
        defaultValue = 0.34f,
        minValue = 0.08f,
        defaultMax = 2.40f,
        hardMax = 3.60f,
        step = 0.02f
    )

    val daemonGainYDownSpec = SliderSpec(
        key = "gain_y_down",
        label = "Lực kéo keo xuống nền (gain_y_down)",
        description = "Độ nhạy nền cho chiều vuốt xuống đặt bom keo (chuẩn v8: 15.50x, không ảnh hưởng kéo lên).",
        defaultValue = 15.50f,
        minValue = 1.00f,
        defaultMax = 45.00f,
        hardMax = 80.00f,
        step = 0.50f
    )

    val daemonJUnhookPxSpec = SliderSpec(
        key = "j_unhook_px",
        label = "Độ nhạy móc đáy chữ J (j_unhook_px)",
        description = "Quãng nhúng xuống để nhận diện móc chữ J thay vì đặt keo (chuẩn v8: 9px).",
        unit = "px",
        defaultValue = 9f,
        minValue = 0f,
        defaultMax = 30f,
        hardMax = 50f,
        step = 1f,
        decimals = 0
    )

    // Floating Quick-Scope Macro timing specs (v8 baseline)
    val qsDelayMsSpec = SliderSpec(
        key = "qs_delay_ms",
        label = "Độ trễ bật ngắm sau khi lia bắn (ms)",
        description = "Thời gian trễ trước khi tự bấm nút 2X sau khi lia nút bắn (chuẩn v8: 4ms).",
        unit = "ms",
        defaultValue = 4f,
        minValue = 0f,
        defaultMax = 50f,
        hardMax = 120f,
        step = 1f,
        decimals = 0
    )

    val qsHoldMsSpec = SliderSpec(
        key = "qs_hold_ms",
        label = "Thời gian giữ chạm nút 2X (ms)",
        description = "Thời gian giữ ngón ảo trên nút 2X để game nhận chắc chắn 100% (chuẩn v8: 28ms).",
        unit = "ms",
        defaultValue = 28f,
        minValue = 8f,
        defaultMax = 60f,
        hardMax = 100f,
        step = 1f,
        decimals = 0
    )

    val qsTriggerPxSpec = SliderSpec(
        key = "qs_trigger_px",
        label = "Quãng nhích lia bắn bật ngắm (px)",
        description = "Chỉ tự bật 2X khi ngón cái nhích vượt quãng này (chuẩn v8: 3px).",
        unit = "px",
        defaultValue = 3f,
        minValue = 0f,
        defaultMax = 24f,
        hardMax = 48f,
        step = 1f,
        decimals = 0
    )

    val qsCooldownMsSpec = SliderSpec(
        key = "qs_cooldown_ms",
        label = "Khoảng nghỉ chống bấm đúp 2X (ms)",
        description = "Chống tự bấm tắt ống ngắm khi nhấp nút bắn liên tiếp (chuẩn v8: 220ms).",
        unit = "ms",
        defaultValue = 220f,
        minValue = 80f,
        defaultMax = 500f,
        hardMax = 800f,
        step = 10f,
        decimals = 0
    )

    // Active 100Hz 2-Stage Ratcheting Steady-Climb Macro specs (v8 baseline, preserves 7200 hardMax)
    val scSpeedPxSSpec = SliderSpec(
        key = "sc_speed_pxs",
        label = "Tốc độ bù kéo đều viên 2+ (px/s)",
        description = "Tốc độ bơm lực kéo đều 100Hz từ viên 2 (chuẩn v8: 1350 px/s, mở trần tới 7200 px/s).",
        unit = "px/s",
        defaultValue = 1350f,
        minValue = 80f,
        defaultMax = 3600f,
        hardMax = 7200f,
        step = 50f,
        decimals = 0
    )

    val scDurationMsSpec = SliderSpec(
        key = "sc_duration_ms",
        label = "Thời lượng kéo đều tối đa (ms)",
        description = "Tự cuốn lại (ratchet) xuyên suốt băng đạn; tự ngắt <1ms khi nhả tay hoặc đặt keo.",
        unit = "ms",
        defaultValue = 1200f,
        minValue = 150f,
        defaultMax = 2200f,
        hardMax = 3000f,
        step = 50f,
        decimals = 0
    )

    val scDelayMsSpec = SliderSpec(
        key = "sc_delay_ms",
        label = "Độ trễ kích hoạt từ viên 2 (ms)",
        description = "Chờ 28ms cho viên 1 thoát nòng rồi tự kích hoạt bù lực kéo đều viên 2+.",
        unit = "ms",
        defaultValue = 28f,
        minValue = 15f,
        defaultMax = 220f,
        hardMax = 400f,
        step = 5f,
        decimals = 0
    )

    val scDecelPxSSpec = SliderSpec(
        key = "sc_decel_pxs",
        label = "Ngưỡng tốc tay vào hỗ trợ (px/s)",
        description = "0 = luôn tự bơm lực kéo đều sau độ trễ mỗi lần lia bắn.",
        unit = "px/s",
        defaultValue = 0f,
        minValue = 0f,
        defaultMax = 1000f,
        hardMax = 1600f,
        step = 20f,
        decimals = 0
    )

    val steadyClimbSpecs: List<SliderSpec> = listOf(
        scSpeedPxSSpec,
        scDurationMsSpec,
        scDelayMsSpec,
        scDecelPxSSpec
    )

    val quickScopeSpecs: List<SliderSpec> = listOf(
        qsDelayMsSpec,
        qsHoldMsSpec,
        qsTriggerPxSpec,
        qsCooldownMsSpec
    )

    val daemonCriticalSpecs: List<SliderSpec> = listOf(
        daemonSustainDelaySpec,
        daemonSustainDownDampSpec,
        daemonCushionGainSpec,
        daemonSustainUpClampSpec,
        daemonGainYMaxSpec,
        daemonConePowerSpec,
        daemonSustainXGainSpec,
        daemonLeadGainSpec,
        daemonBreakPxSpec,
        daemonGainYDownSpec,
        daemonJUnhookPxSpec
    )

    val scopeSpecs: List<SliderSpec> = listOf(
        scopeBaseGainSpec,
        scopeBreakBoostSpec,
        scopeStictionKickSpec,
        scopeMovingXSpec,
        scopeDiagYCompSpec,
        scopeHeadBudgetSpec,
        scopeAfterCapSpec,
        scopeXRailSpec,
        scopeHeadBrakeSpec,
        scopeBreakPxSpec,
        scopeSubLinearExpSpec,
        scopeDerivKickSpec
    )

    val allSpecs: List<SliderSpec> = coreSpecs + closeRangeSpecs + daemonCriticalSpecs + quickScopeSpecs + steadyClimbSpecs + scopeSpecs + listOf(
        strafeSpec,
        glooReversalMultSpec,
        syncSpeedSpec,
        syncMotivitySpec,
        syncSmoothSpec,
        headLockStrengthSpec,
        headBandWidthSpec,
        shotDelayMsSpec,
        jdragValleyBoostSpec,
        driveCapSpec,
        corridorXDampSpec,
        euroMinCutoffSpec,
        euroBetaSpec
    )

    fun byKey(key: String): SliderSpec? = allSpecs.find { it.key == key }
}

data class FireZoneConfig(
    val enabled: Boolean = true,
    val centerX: Float = 0.815f,
    val centerY: Float = 0.915f,
    val radius: Float = 0.115f,
    val rotationDeg: Int = 90
)

/**
 * Calibratable HUD zone for Move Joystick and Jump Button (measured from landscape Free Fire HUD).
 */
data class HudButtonZone(
    val enabled: Boolean = true,
    val centerX: Float,
    val centerY: Float,
    val radius: Float
)

/**
 * 3D Jump & Movement spatial state for Hip-Fire compensation (100% bypassed when Scope 2X/4X is active).
 */
enum class JumpPhase(val label: String, val shortTag: String) {
    GROUNDED("Đứng / Chạy mặt đất", "Mặt đất"),
    ASCENT("Đang nhảy lên (Chống quá đầu)", "Nhảy lên"),
    DESCENT("Đang rơi xuống (Bù tâm nặng)", "Rơi xuống"),
    LANDING("Chân vừa chạm đất (Vào đầu chuẩn)", "Chạm đất")
}

data class Kinematic3DState(
    val jumpPhase: JumpPhase = JumpPhase.GROUNDED,
    val jumpElapsedMs: Long = 0L,
    val moveDirX: Float = 0f,
    val moveDirY: Float = 0f,
    val isMoveHeld: Boolean = true,
    val latchedJumpDirX: Float = 0f,
    val latchedJumpDirY: Float = 0f
)

/**
 * Unified 3D Spatial Jump + Movement Compensation (Hip-Fire ONLY — never affects Scope 2X/4X):
 * - ASCENT (0..260ms): damps vertical overshoot & sideways jump bullet throw at mid/far range.
 * - DESCENT (260..540ms): lifts vertical gain to counteract heavier falling gravity aim.
 * - LANDING (540..720ms): controlled precision window right as feet touch ground.
 * - MOVE VECTOR (moveX, moveY): normalizes forward/backward depth momentum and lateral 3D parallax
 *   so jumping/moving shots feel as consistent and effortless as standing still.
 */
data class Kinematic3DConfig(
    val enabled: Boolean = true,
    val ascentDamp: Float = 0.80f,
    val descentLiftBoost: Float = 1.24f,
    val landingPrecisionScale: Float = 0.94f,
    val strafeParallaxComp: Float = 0.35f,
    val forwardBackComp: Float = 0.16f,
    val ascentWindowMs: Int = 260,
    val descentWindowMs: Int = 540,
    val landingWindowMs: Int = 720
)

/**
 * Scope Headshot Mode (Ultra-Light Full-Range 2X/4X):
 * Activated by tapping Scope Zone, deactivated by tapping again OR fast gloo-wall pull-down.
 */
data class ScopeModeConfig(
    val enabled: Boolean = true,
    val rangePreset: ScopeRangePreset = ScopeRangePreset.MID,
    val zeroGateTrigger: Boolean = true,
    val zoneCenterX: Float = 0.245f,
    val zoneCenterY: Float = 0.165f,
    val zoneRadius: Float = 0.135f,
    val autoOffOnGloo: Boolean = true,
    val stictionKickPx: Float = 260f,
    val subLinearExp: Float = 0.54f,
    val derivKick: Float = 2.10f,
    val headBudgetPx: Float = 780f,
    val baseGain: Float = 22.00f,
    val breakBoost: Float = 5.40f,
    val headBrake: Float = 2.25f,
    val afterCap: Float = 48.00f,
    val breakPx: Float = 72f,
    val xRailDamp: Float = 0.62f,
    val movingTrackX: Float = 3.60f,
    val diagYComp: Float = 0.90f
)

data class GestureGateConfig(
    val enabled: Boolean = true,
    val minVelocityPxS: Float = 155f,
    val minTravelPx: Float = 11f,
    val maxConeAngleDeg: Float = 60f,
    val glooDownBypass: Boolean = true,
    val glooReversalEnabled: Boolean = true,
    val glooReversalPx: Float = 5f,
    val glooReversalVelPxS: Float = 60f,
    val glooReversalMult: Float = 4.20f
)

/**
 * Conflict-Free Close-Range Headshot Pull logic (v8 baseline).
 */
data class CloseRangeHeadConfig(
    val enabled: Boolean = true,
    val boostMult: Float = 2.25f,
    val f1JerkBoost: Float = 1.58f,
    val snapKickPx: Float = 44f,
    val punchPx: Float = 68f,
    val velMinPxS: Float = 240f,
    val settleDamp: Float = 0.90f,
    val scopeBypass: Boolean = true
)

enum class QuickScopeInjectionMode(
    val key: String,
    val label: String,
    val shortLabel: String
) {
    AUTO("auto", "Tự động (Input <1ms)", "Tự động"),
    INPUT_TOUCH("input_touch", "Root Input Touch (<1ms)", "Input 1ms"),
    INPUT_STYLUS("input_stylus", "Root Input Stylus (<1ms)", "Stylus 1ms"),
    EVDEV_SLOT("evdev_slot", "Evdev Đa Ngón (Slot phụ)", "Evdev Slot");

    companion object {
        fun fromKey(key: String?): QuickScopeInjectionMode =
            entries.find { it.key == key } ?: AUTO
    }
}

data class QuickScopeMacroConfig(
    val quickScopeArmed: Boolean = false,
    val floatingCircleEnabled: Boolean = false,
    val triggerDelayMs: Int = 18,
    val tapHoldMs: Int = 26,
    val triggerDragPx: Int = 10,
    val cooldownMs: Int = 220,
    val autoSwitchDaemonPreset: Boolean = true,
    val injectionMode: QuickScopeInjectionMode = QuickScopeInjectionMode.AUTO,
    val showTapFlash: Boolean = true
)

data class SteadyClimbMacroConfig(
    val enabled: Boolean = true,
    val speedPxS: Int = 1350,
    val durationMs: Int = 1200,
    val delayMs: Int = 28,
    val decelTriggerPxS: Int = 0
)

/**
 * Pure-Input Hip-Fire Stabilizer derived from real-world continuous-fire timing behavior:
 * - Separates firing-zone input scaling from clean non-firing camera rotation.
 * - Eliminates opening first-shot gain explosions right after frame 0.
 * - Keeps gain transition C¹-continuous across the 0 -> 1500ms continuous-fire decay window.
 * - Bounds extreme reversal spikes while holding fire to avoid stick-then-fling whiplash.
 * - Guides short burst/tap cadence (< 1500ms) and pure non-firing calibration (0.4345°/unit, 12px deadzone, 60° hip FOV).
 * Strictly isolated from Scope 2X/4X (never extrapolates hip-fire decay logic to ADS/Scope).
 */
data class HipfireStabilizerConfig(
    val enabled: Boolean = false,
    val firingGainScale: Float = 0.72f,
    val smoothFirstShotRamp: Boolean = true,
    val smooth1500msTransition: Boolean = true,
    val limitReversalWhileFiring: Boolean = true,
    val burstTargetMs: Int = 450,
    val nonFiringCalibrationMode: Boolean = false
)

/**
 * Root-Exclusive Kernel/Evdev Headshot Suite (unlocked ONLY when real `su -c id` verifies uid=0):
 * Projects hardware-level evdev capabilities that Non-Root Android cannot access:
 * 1. Evdev Zero-Slop 1px Breakaway (vel_low_px=1..2, high-bandwidth 1€/α-β-γ filter)
 * 2. Natural Thumb-Arc Auto-Tilt Vector Rotation (auto_tilt=1, tilt_deg=4..10°)
 * 3. Touch-Pressure / Contact-Area F1 Trigger (pressure_gain=0.35..0.85)
 * 4. Vertical Headshot Corridor Stabilization (opt_vel_corridor=1, corridor_x_damp=0.42..0.60)
 * 5. Soft-Brake Head-Band Landing + Anti-Chest-Drop Lock (opt_soft_brake=1, sustain_down_damp=0.18..0.26)
 * Strictly pure input-layer configuration — ZERO game memory access, ZERO hooking, exact 59 real daemon keys!
 */
data class RootHeadshotProConfig(
    val enabled: Boolean = false,
    val headPowerLevel: Float = 0.55f,
    val autoTiltComp: Boolean = true,
    val tiltCompDeg: Float = 6.5f,
    val pressureBoost: Boolean = true,
    val pressureGainLevel: Float = 0.50f,
    val verticalCorridorLock: Boolean = true,
    val evdevZeroSlopPoll: Boolean = true,
    val antiChestDropLock: Boolean = true,
    val boostPointerSpeed: Boolean = false
)

/**
 * Exact 1:1 mirror of all additional real keys parsed by /data/adb/auto_touch_accel & 98-auto-dpi.sh (write_tconf).
 * targetDpi = 0 means KEEP STOCK DEVICE DPI (never force high DPI!).
 */
data class DaemonSyncConfig(
    val activePreset: DaemonCombatPreset = DaemonCombatPreset.SMG_STEADY_SPRAY,
    val autoApplyDaemonRoot: Boolean = true,
    val zoneXMin: Float = 0.45f,
    val gainX: Float = 3.00f,
    val gainYDown: Float = 15.50f,
    val optDriveCap: Boolean = false,
    val optSoftBrake: Boolean = false,
    val optVelCorridor: Boolean = false,
    val tiltDeg: Float = 0.0f,
    val autoTilt: Boolean = false,
    val kSlope: Float = 2.15f,
    val leadGain: Float = 2.20f,
    val leadMax: Float = 1.80f,
    val breakPx: Float = 50.0f,
    val jUnhookPx: Float = 9.0f,
    val jSpanPx: Float = 34.0f,
    val pressureGain: Float = 0.0f,
    val cushionPxFar: Float = 240.0f,
    val cushionPxClose: Float = 520.0f,
    val cushionGain: Float = 18.50f,
    val headPxFar: Float = 480.0f,
    val headPxClose: Float = 960.0f,
    val brakeRatio: Float = 1.00f,
    val brakeMinOutPx: Float = 1050.0f,
    val conePower: Float = 0.14f,
    val sustainDelayS: Float = 0.02f,
    val sustainUpClamp: Float = 26.00f,
    val sustainDownDamp: Float = 0.34f,
    val sustainXMicro: Float = 1.85f,
    val sustainXGain: Float = 4.00f,
    val sustainEscapePx: Float = 10f,
    val camGainLow: Float = 1.65f,
    val camYLow: Float = 1.65f,
    val camVMid: Float = 480f,
    val camEuroCutoff: Float = 10.5f,
    val camEuroBeta: Float = 0.55f,
    val gainYBase: Float = 10.20f,
    val gainYMax: Float = 48.00f,
    val velLowPx: Float = 6f,
    val velHighPx: Float = 140f,
    val targetDpi: Int = 0,
    val fps120: Boolean = false
)

data class EngineConfig(
    val enabled: Boolean = true,
    val mode: EngineMode = EngineMode.CUSTOM,
    val weaponPreset: WeaponPreset = WeaponPreset.SMG,
    val strafeMode: Boolean = true,
    val gMid: Float = 9.60f,
    val breakBoost: Float = 1.85f,
    val brakeGain: Float = 17.50f,
    val sustainUpGain: Float = 26.00f,
    val camGainHigh: Float = 2.60f,
    val downBoostMax: Float = 24.00f,
    val strafeXBoost: Float = 3.80f,
    val activeModules: Set<CustomModuleId> = setOf(
        CustomModuleId.SYNC_TANH,
        CustomModuleId.JDRAG_BULLET_SYNC,
        CustomModuleId.EURO_FILTER
    ),
    val syncSpeed: Float = 65f,
    val syncMotivity: Float = 2.40f,
    val syncSmooth: Float = 0.28f,
    val headLockStrength: Float = 0.10f,
    val headBandWidth: Float = 960f,
    val shotDelayMs: Float = 48f,
    val headHoldMs: Float = 135f,
    val jdragValleyBoost: Float = 1.65f,
    val driveCapMax: Float = 52.00f,
    val corridorXDamp: Float = 0.85f,
    val euroMinCutoff: Float = 11.0f,
    val euroBeta: Float = 0.45f,
    val fireZone: FireZoneConfig = FireZoneConfig(),
    val scopeConfig: ScopeModeConfig = ScopeModeConfig(),
    val moveZone: HudButtonZone = HudButtonZone(enabled = true, centerX = 0.155f, centerY = 0.725f, radius = 0.145f),
    val jumpZone: HudButtonZone = HudButtonZone(enabled = true, centerX = 0.085f, centerY = 0.165f, radius = 0.115f),
    val kinematic3D: Kinematic3DConfig = Kinematic3DConfig(),
    val gestureGate: GestureGateConfig = GestureGateConfig(),
    val closeRange: CloseRangeHeadConfig = CloseRangeHeadConfig(),
    val daemon: DaemonSyncConfig = DaemonSyncConfig(),
    val quickScope: QuickScopeMacroConfig = QuickScopeMacroConfig(),
    val steadyClimb: SteadyClimbMacroConfig = SteadyClimbMacroConfig(),
    val formulaSelection: FormulaSelectionConfig = FormulaSelectionConfig(),
    val hipfireStabilizer: HipfireStabilizerConfig = HipfireStabilizerConfig(),
    val rootHeadshotPro: RootHeadshotProConfig = RootHeadshotProConfig()
) {
    fun valueFor(key: String): Float = when (key) {
        "g_mid" -> gMid
        "break_boost" -> breakBoost
        "brake_gain" -> brakeGain
        "sustain_up_gain" -> sustainUpGain
        "cam_gain_high" -> camGainHigh
        "down_boost_max" -> downBoostMax
        "strafe_x_boost" -> strafeXBoost
        "gloo_reversal_mult" -> gestureGate.glooReversalMult
        "cr_boost_mult" -> closeRange.boostMult
        "cr_f1_jerk_boost" -> closeRange.f1JerkBoost
        "cr_snap_kick_px" -> closeRange.snapKickPx
        "cr_punch_px" -> closeRange.punchPx
        "cr_vel_min_pxs" -> closeRange.velMinPxS
        "cr_settle_damp" -> closeRange.settleDamp
        "gain_y_max" -> daemon.gainYMax
        "break_px" -> daemon.breakPx
        "lead_gain" -> daemon.leadGain
        "cushion_gain" -> daemon.cushionGain
        "sustain_delay_s" -> daemon.sustainDelayS
        "sustain_up_clamp" -> daemon.sustainUpClamp
        "cone_power" -> daemon.conePower
        "sustain_x_gain" -> daemon.sustainXGain
        "sustain_down_damp" -> daemon.sustainDownDamp
        "gain_y_down" -> daemon.gainYDown
        "j_unhook_px" -> daemon.jUnhookPx
        "qs_delay_ms" -> quickScope.triggerDelayMs.toFloat()
        "qs_hold_ms" -> quickScope.tapHoldMs.toFloat()
        "qs_trigger_px" -> quickScope.triggerDragPx.toFloat()
        "qs_cooldown_ms" -> quickScope.cooldownMs.toFloat()
        "sc_speed_pxs" -> steadyClimb.speedPxS.toFloat()
        "sc_duration_ms" -> steadyClimb.durationMs.toFloat()
        "sc_delay_ms" -> steadyClimb.delayMs.toFloat()
        "sc_decel_pxs" -> steadyClimb.decelTriggerPxS.toFloat()
        "scope_base_gain" -> scopeConfig.baseGain
        "scope_break_boost" -> scopeConfig.breakBoost
        "scope_head_brake" -> scopeConfig.headBrake
        "scope_after_cap" -> scopeConfig.afterCap
        "scope_break_px" -> scopeConfig.breakPx
        "scope_stiction_kick" -> scopeConfig.stictionKickPx
        "scope_sublinear_exp" -> scopeConfig.subLinearExp
        "scope_deriv_kick" -> scopeConfig.derivKick
        "scope_head_budget_px" -> scopeConfig.headBudgetPx
        "scope_x_rail" -> scopeConfig.xRailDamp
        "scope_moving_x" -> scopeConfig.movingTrackX
        "scope_diag_y_comp" -> scopeConfig.diagYComp
        "sync_speed" -> syncSpeed
        "sync_motivity" -> syncMotivity
        "sync_smooth" -> syncSmooth
        "head_lock_strength" -> headLockStrength
        "head_band_width" -> headBandWidth
        "shot_delay_ms" -> shotDelayMs
        "jdrag_valley_boost" -> jdragValleyBoost
        "drive_cap_max" -> driveCapMax
        "corridor_x_damp" -> corridorXDamp
        "euro_min_cutoff" -> euroMinCutoff
        "euro_beta" -> euroBeta
        else -> SliderCatalog.byKey(key)?.defaultValue ?: 1.0f
    }

    fun withValue(key: String, value: Float): EngineConfig = when (key) {
        "g_mid" -> copy(gMid = value, daemon = daemon.copy(gainYBase = value))
        "break_boost" -> copy(breakBoost = value)
        "brake_gain" -> copy(brakeGain = value)
        "sustain_up_gain" -> copy(sustainUpGain = value)
        "cam_gain_high" -> copy(camGainHigh = value)
        "down_boost_max" -> copy(downBoostMax = value)
        "strafe_x_boost" -> copy(strafeXBoost = value)
        "gloo_reversal_mult" -> copy(gestureGate = gestureGate.copy(glooReversalMult = value))
        "cr_boost_mult" -> copy(closeRange = closeRange.copy(boostMult = value.coerceIn(1.00f, 8.00f)))
        "cr_f1_jerk_boost" -> copy(closeRange = closeRange.copy(f1JerkBoost = value.coerceIn(1.00f, 6.50f)))
        "cr_snap_kick_px" -> copy(closeRange = closeRange.copy(snapKickPx = value.coerceIn(0f, 240f)))
        "cr_punch_px" -> copy(closeRange = closeRange.copy(punchPx = value.coerceIn(24f, 200f)))
        "cr_vel_min_pxs" -> copy(closeRange = closeRange.copy(velMinPxS = value.coerceIn(80f, 1400f)))
        "cr_settle_damp" -> copy(closeRange = closeRange.copy(settleDamp = value.coerceIn(0.50f, 1.35f)))
        "gain_y_max" -> copy(daemon = daemon.copy(gainYMax = value))
        "break_px" -> copy(daemon = daemon.copy(breakPx = value))
        "lead_gain" -> copy(daemon = daemon.copy(leadGain = value))
        "cushion_gain" -> copy(daemon = daemon.copy(cushionGain = value))
        "sustain_delay_s" -> copy(daemon = daemon.copy(sustainDelayS = value.coerceIn(0.01f, 0.80f)))
        "sustain_up_clamp" -> copy(daemon = daemon.copy(sustainUpClamp = value))
        "cone_power" -> copy(daemon = daemon.copy(conePower = value))
        "sustain_x_gain" -> copy(daemon = daemon.copy(sustainXGain = value))
        "sustain_down_damp" -> copy(daemon = daemon.copy(sustainDownDamp = value))
        "gain_y_down" -> copy(daemon = daemon.copy(gainYDown = value))
        "j_unhook_px" -> copy(daemon = daemon.copy(jUnhookPx = value))
        "qs_delay_ms" -> copy(quickScope = quickScope.copy(triggerDelayMs = value.toInt().coerceIn(0, 120)))
        "qs_hold_ms" -> copy(quickScope = quickScope.copy(tapHoldMs = value.toInt().coerceIn(8, 100)))
        "qs_trigger_px" -> copy(quickScope = quickScope.copy(triggerDragPx = value.toInt().coerceIn(0, 48)))
        "qs_cooldown_ms" -> copy(quickScope = quickScope.copy(cooldownMs = value.toInt().coerceIn(80, 800)))
        "sc_speed_pxs" -> copy(steadyClimb = steadyClimb.copy(speedPxS = value.toInt().coerceIn(80, 7200)))
        "sc_duration_ms" -> copy(steadyClimb = steadyClimb.copy(durationMs = value.toInt().coerceIn(150, 3000)))
        "sc_delay_ms" -> copy(steadyClimb = steadyClimb.copy(delayMs = value.toInt().coerceIn(15, 400)))
        "sc_decel_pxs" -> copy(steadyClimb = steadyClimb.copy(decelTriggerPxS = value.toInt().coerceIn(0, 1600)))
        "scope_base_gain" -> copy(scopeConfig = scopeConfig.copy(baseGain = value))
        "scope_break_boost" -> copy(scopeConfig = scopeConfig.copy(breakBoost = value))
        "scope_head_brake" -> copy(scopeConfig = scopeConfig.copy(headBrake = value))
        "scope_after_cap" -> copy(scopeConfig = scopeConfig.copy(afterCap = value))
        "scope_break_px" -> copy(scopeConfig = scopeConfig.copy(breakPx = value))
        "scope_stiction_kick" -> copy(scopeConfig = scopeConfig.copy(stictionKickPx = value))
        "scope_sublinear_exp" -> copy(scopeConfig = scopeConfig.copy(subLinearExp = value))
        "scope_deriv_kick" -> copy(scopeConfig = scopeConfig.copy(derivKick = value))
        "scope_head_budget_px" -> copy(scopeConfig = scopeConfig.copy(headBudgetPx = value))
        "scope_x_rail" -> copy(scopeConfig = scopeConfig.copy(xRailDamp = value))
        "scope_moving_x" -> copy(scopeConfig = scopeConfig.copy(movingTrackX = value))
        "scope_diag_y_comp" -> copy(scopeConfig = scopeConfig.copy(diagYComp = value))
        "sync_speed" -> copy(syncSpeed = value)
        "sync_motivity" -> copy(syncMotivity = value)
        "sync_smooth" -> copy(syncSmooth = value)
        "head_lock_strength" -> copy(headLockStrength = value)
        "head_band_width" -> copy(headBandWidth = value, daemon = daemon.copy(headPxClose = value))
        "shot_delay_ms" -> copy(shotDelayMs = value)
        "jdrag_valley_boost" -> copy(jdragValleyBoost = value)
        "drive_cap_max" -> copy(driveCapMax = value)
        "corridor_x_damp" -> copy(corridorXDamp = value)
        "euro_min_cutoff" -> copy(euroMinCutoff = value)
        "euro_beta" -> copy(euroBeta = value)
        else -> this
    }
}

data class UiSettings(
    val accentTheme: AccentTheme = AccentTheme.SKY,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.AMOLED,
    val compactSliders: Boolean = false,
    val showCommandLog: Boolean = false,
    val showDefaultHudBackground: Boolean = true,
    val executionMode: DeviceExecutionMode = DeviceExecutionMode.NO_ROOT,
    val hasExplicitModeChoice: Boolean = false,
    val noRootToolkit: NoRootToolkitConfig = NoRootToolkitConfig()
)

enum class ConflictSeverity {
    WARNING,
    INFO
}

data class ConflictWarning(
    val id: String,
    val severity: ConflictSeverity,
    val title: String,
    val detail: String
)

data class SavedProfile(
    val id: String,
    val name: String,
    val timestamp: String,
    val config: EngineConfig
)

data class DualGateEvaluation(
    val condition1FireZone: Boolean,
    val condition2GestureGate: Boolean,
    val dualGateActive: Boolean,
    val isGlooDownBypass: Boolean,
    val isContinuousGlooReversal: Boolean = false,
    val isJDragHook: Boolean = false,
    val isScopeShotActive: Boolean = false,
    val statusLabel: String,
    val effectiveConeDeg: Float
)

data class GainSample(
    val gainY: Float,
    val gainX: Float,
    val phaseLabel: String,
    val additiveKickPx: Float = 0f,
    val scopeBudgetProgress: Float = 0f
)

data class SandboxPoint(
    val normX: Float,
    val normY: Float,
    val timestampMs: Long = 0L
)

data class SandboxTelemetry(
    val hasData: Boolean = false,
    val startX: Float = 0.815f,
    val startY: Float = 0.915f,
    val path: List<SandboxPoint> = emptyList(),
    val peakIndex: Int = -1,
    val valleyIndex: Int = -1,
    val velocityPxS: Float = 0f,
    val reversalVelPxS: Float = 0f,
    val dropFromPeakPx: Float = 0f,
    val travelPx: Float = 0f,
    val angleDeg: Float = 0f,
    val durationMs: Long = 0L,
    val estimatedTurnDeg: Float = 0f,
    val isNonFiringCalibration: Boolean = false,
    val referenceDecayT: Float = 1.0f,
    val burstCoachLabel: String = "",
    val gateEval: DualGateEvaluation = DualGateEvaluation(
        condition1FireZone = false,
        condition2GestureGate = false,
        dualGateActive = false,
        isGlooDownBypass = false,
        isContinuousGlooReversal = false,
        isJDragHook = false,
        isScopeShotActive = false,
        statusLabel = "Chạm nút 2X (Tím) để thử Ống Ngắm Siêu Nhẹ · Hoặc bật Đo chuẩn KHÔNG bắn",
        effectiveConeDeg = 52f
    ),
    val gainSample: GainSample = GainSample(1.0f, 1.0f, "Chờ thao tác")
)

object DaemonPresetFactory {
    fun buildConfig(
        preset: DaemonCombatPreset,
        preserveFireZone: FireZoneConfig = FireZoneConfig(),
        preserveScopeConfig: ScopeModeConfig = ScopeModeConfig(),
        preserveMoveZone: HudButtonZone = HudButtonZone(enabled = true, centerX = 0.155f, centerY = 0.725f, radius = 0.145f),
        preserveJumpZone: HudButtonZone = HudButtonZone(enabled = true, centerX = 0.085f, centerY = 0.165f, radius = 0.115f),
        preserveKinematic3D: Kinematic3DConfig = Kinematic3DConfig(),
        preserveGestureGate: GestureGateConfig = GestureGateConfig(),
        preserveCloseRange: CloseRangeHeadConfig = CloseRangeHeadConfig(),
        preserveQuickScope: QuickScopeMacroConfig = QuickScopeMacroConfig(),
        preserveSteadyClimb: SteadyClimbMacroConfig = SteadyClimbMacroConfig(),
        preserveFormulaSelection: FormulaSelectionConfig = FormulaSelectionConfig(),
        preserveHipfireStabilizer: HipfireStabilizerConfig = HipfireStabilizerConfig(),
        preserveRootHeadshotPro: RootHeadshotProConfig = RootHeadshotProConfig(),
        preserveAutoApplyRoot: Boolean = true,
        preserveDpi: Int = 0,
        preserveFps120: Boolean = false
    ): EngineConfig = when (preset) {
        DaemonCombatPreset.MEDIUM_BALANCED -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.SMG,
            shotDelayMs = 46f,
            headHoldMs = 145f,
            jdragValleyBoost = 1.40f,
            strafeMode = true,
            gMid = 3.45f,
            breakBoost = 1.05f,
            brakeGain = 5.60f,
            sustainUpGain = 7.80f,
            camGainHigh = 1.45f,
            downBoostMax = 9.50f,
            strafeXBoost = 2.15f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.HEAD_BRAKE_PRO,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 112f,
            syncMotivity = 1.72f,
            syncSmooth = 0.36f,
            headLockStrength = 0.16f,
            headBandWidth = 680f,
            driveCapMax = 19.00f,
            corridorXDamp = 0.70f,
            euroMinCutoff = 10.0f,
            euroBeta = 0.35f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D,
            scopeConfig = preserveScopeConfig.copy(
                enabled = true,
                baseGain = 16.50f,
                breakBoost = 3.80f,
                stictionKickPx = 190f,
                headBrake = 1.85f,
                afterCap = 32.00f,
                movingTrackX = 2.85f,
                diagYComp = 0.86f,
                derivKick = 1.65f
            ),
            gestureGate = preserveGestureGate.copy(
                minTravelPx = 9f,
                minVelocityPxS = 145f,
                glooReversalMult = 2.50f
            ),
            closeRange = CloseRangeHeadConfig(
                enabled = true,
                boostMult = 1.72f,
                f1JerkBoost = 1.38f,
                snapKickPx = 28f,
                punchPx = 60f,
                velMinPxS = 245f,
                settleDamp = 0.90f,
                scopeBypass = true
            ),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb.copy(
                enabled = false,
                speedPxS = 780,
                durationMs = 900,
                delayMs = 34
            ),
            formulaSelection = FormulaSelectionConfig(),
            hipfireStabilizer = preserveHipfireStabilizer.copy(enabled = false),
            rootHeadshotPro = preserveRootHeadshotPro.copy(
                enabled = false,
                headPowerLevel = 0.55f,
                boostPointerSpeed = false
            ),
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.65f,
                gainYDown = 6.20f,
                optDriveCap = true,
                optSoftBrake = true,
                optVelCorridor = true,
                kSlope = 1.68f,
                leadGain = 1.15f,
                leadMax = 1.38f,
                breakPx = 44.0f,
                jUnhookPx = 9.0f,
                jSpanPx = 30.0f,
                cushionPxFar = 220.0f,
                cushionPxClose = 440.0f,
                cushionGain = 5.80f,
                headPxFar = 360.0f,
                headPxClose = 680.0f,
                brakeRatio = 0.92f,
                brakeMinOutPx = 640.0f,
                conePower = 0.16f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 7.80f,
                sustainDownDamp = 0.34f,
                sustainXMicro = 1.30f,
                sustainXGain = 2.25f,
                sustainEscapePx = 11f,
                camGainLow = 1.05f,
                camYLow = 1.05f,
                camVMid = 540f,
                camEuroCutoff = 9.5f,
                camEuroBeta = 0.32f,
                gainYBase = 3.65f,
                gainYMax = 16.50f,
                velLowPx = 8f,
                velHighPx = 195f,
                targetDpi = 0,
                fps120 = false
            )
        )

        DaemonCombatPreset.DEVICE_STOCK -> EngineConfig(
            enabled = false,
            mode = EngineMode.CORE,
            weaponPreset = WeaponPreset.AR,
            shotDelayMs = 48f,
            headHoldMs = 120f,
            jdragValleyBoost = 1.00f,
            strafeMode = false,
            gMid = 1.00f,
            breakBoost = 0.00f,
            brakeGain = 1.00f,
            sustainUpGain = 1.00f,
            camGainHigh = 1.00f,
            downBoostMax = 1.00f,
            strafeXBoost = 1.00f,
            activeModules = emptySet(),
            syncSpeed = 160f,
            syncMotivity = 1.00f,
            syncSmooth = 0.50f,
            headLockStrength = 0.00f,
            headBandWidth = 480f,
            driveCapMax = 2.00f,
            corridorXDamp = 1.00f,
            euroMinCutoff = 10.0f,
            euroBeta = 0.00f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D.copy(enabled = false),
            scopeConfig = preserveScopeConfig.copy(enabled = false),
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(enabled = false),
            quickScope = preserveQuickScope.copy(quickScopeArmed = false),
            steadyClimb = preserveSteadyClimb.copy(enabled = false),
            formulaSelection = preserveFormulaSelection,
            hipfireStabilizer = preserveHipfireStabilizer.copy(enabled = false),
            rootHeadshotPro = RootHeadshotProConfig(enabled = false, boostPointerSpeed = false),
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.00f,
                gainYDown = 1.00f,
                optDriveCap = true,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.00f,
                leadGain = 0.00f,
                leadMax = 1.00f,
                breakPx = 40.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 30.0f,
                cushionPxFar = 200.0f,
                cushionPxClose = 400.0f,
                cushionGain = 1.00f,
                headPxFar = 300.0f,
                headPxClose = 480.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 400.0f,
                conePower = 0.25f,
                sustainDelayS = 0.05f,
                sustainUpClamp = 1.00f,
                sustainDownDamp = 0.50f,
                sustainXMicro = 1.00f,
                sustainXGain = 1.00f,
                sustainEscapePx = 12f,
                camGainLow = 1.00f,
                camYLow = 1.00f,
                camVMid = 560f,
                camEuroCutoff = 10.0f,
                camEuroBeta = 0.00f,
                gainYBase = 1.00f,
                gainYMax = 1.50f,
                velLowPx = 12f,
                velHighPx = 260f,
                targetDpi = 0,
                fps120 = false
            )
        )

        DaemonCombatPreset.SMG_STEADY_SPRAY -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.SMG,
            shotDelayMs = WeaponPreset.SMG.shotDelayMs,
            headHoldMs = WeaponPreset.SMG.headHoldMs,
            jdragValleyBoost = 1.65f,
            strafeMode = true,
            gMid = 9.60f,
            breakBoost = 1.85f,
            brakeGain = 17.50f,
            sustainUpGain = 26.00f,
            camGainHigh = 2.60f,
            downBoostMax = 24.00f,
            strafeXBoost = 3.80f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 65f,
            syncMotivity = 2.40f,
            syncSmooth = 0.28f,
            headLockStrength = 0.10f,
            headBandWidth = 960f,
            driveCapMax = 52.00f,
            corridorXDamp = 0.85f,
            euroMinCutoff = 11.0f,
            euroBeta = 0.45f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(enabled = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            formulaSelection = preserveFormulaSelection,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 3.00f,
                gainYDown = 15.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.15f,
                leadGain = 2.20f,
                leadMax = 1.80f,
                breakPx = 50.0f,
                jUnhookPx = 9.0f,
                jSpanPx = 34.0f,
                cushionPxFar = 240.0f,
                cushionPxClose = 520.0f,
                cushionGain = 18.50f,
                headPxFar = 480.0f,
                headPxClose = 960.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1050.0f,
                conePower = 0.14f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 26.00f,
                sustainDownDamp = 0.34f,
                sustainXMicro = 1.85f,
                sustainXGain = 4.00f,
                sustainEscapePx = 10f,
                camGainLow = 1.65f,
                camYLow = 1.65f,
                camVMid = 480f,
                camEuroCutoff = 10.5f,
                camEuroBeta = 0.55f,
                gainYBase = 10.20f,
                gainYMax = 48.00f,
                velLowPx = 6f,
                velHighPx = 140f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.SCOPE_2X_4X -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            shotDelayMs = WeaponPreset.AR.shotDelayMs,
            headHoldMs = WeaponPreset.AR.headHoldMs,
            jdragValleyBoost = 1.60f,
            strafeMode = true,
            gMid = 9.20f,
            breakBoost = 1.95f,
            brakeGain = 17.00f,
            sustainUpGain = 25.00f,
            camGainHigh = 2.55f,
            downBoostMax = 24.00f,
            strafeXBoost = 3.90f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 68f,
            syncMotivity = 2.35f,
            syncSmooth = 0.28f,
            headLockStrength = 0.10f,
            headBandWidth = 940f,
            driveCapMax = 52.00f,
            corridorXDamp = 0.84f,
            euroMinCutoff = 11.5f,
            euroBeta = 0.50f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D,
            scopeConfig = preserveScopeConfig.copy(
                enabled = true,
                zeroGateTrigger = true,
                baseGain = maxOf(preserveScopeConfig.baseGain, 24.00f),
                breakBoost = maxOf(preserveScopeConfig.breakBoost, 5.80f),
                stictionKickPx = maxOf(preserveScopeConfig.stictionKickPx, 280f),
                headBrake = maxOf(preserveScopeConfig.headBrake, 2.40f),
                afterCap = maxOf(preserveScopeConfig.afterCap, 54.00f),
                movingTrackX = maxOf(preserveScopeConfig.movingTrackX, 4.00f),
                diagYComp = maxOf(preserveScopeConfig.diagYComp, 0.92f),
                derivKick = maxOf(preserveScopeConfig.derivKick, 2.30f)
            ),
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(scopeBypass = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            formulaSelection = preserveFormulaSelection,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 3.10f,
                gainYDown = 15.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.15f,
                leadGain = 2.25f,
                leadMax = 1.85f,
                breakPx = 52.0f,
                jUnhookPx = 9.0f,
                jSpanPx = 34.0f,
                cushionPxFar = 240.0f,
                cushionPxClose = 520.0f,
                cushionGain = 18.00f,
                headPxFar = 480.0f,
                headPxClose = 940.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1020.0f,
                conePower = 0.13f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 25.00f,
                sustainDownDamp = 0.34f,
                sustainXMicro = 1.90f,
                sustainXGain = 4.10f,
                sustainEscapePx = 10f,
                camGainLow = 1.65f,
                camYLow = 1.65f,
                camVMid = 480f,
                camEuroCutoff = 10.5f,
                camEuroBeta = 0.55f,
                gainYBase = 9.80f,
                gainYMax = 48.00f,
                velLowPx = 6f,
                velHighPx = 145f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.MOVING_ALLROUND -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            shotDelayMs = WeaponPreset.AR.shotDelayMs,
            headHoldMs = WeaponPreset.AR.headHoldMs,
            jdragValleyBoost = 1.75f,
            strafeMode = true,
            gMid = 9.40f,
            breakBoost = 1.80f,
            brakeGain = 16.50f,
            sustainUpGain = 24.50f,
            camGainHigh = 2.75f,
            downBoostMax = 24.00f,
            strafeXBoost = 4.40f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 68f,
            syncMotivity = 2.35f,
            syncSmooth = 0.28f,
            headLockStrength = 0.10f,
            headBandWidth = 920f,
            driveCapMax = 50.00f,
            corridorXDamp = 0.80f,
            euroMinCutoff = 11.5f,
            euroBeta = 0.50f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(enabled = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            formulaSelection = preserveFormulaSelection,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 3.45f,
                gainYDown = 15.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.10f,
                leadGain = 2.15f,
                leadMax = 1.75f,
                breakPx = 50.0f,
                jUnhookPx = 8.0f,
                jSpanPx = 32.0f,
                cushionPxFar = 230.0f,
                cushionPxClose = 500.0f,
                cushionGain = 17.50f,
                headPxFar = 460.0f,
                headPxClose = 920.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 980.0f,
                conePower = 0.12f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 24.50f,
                sustainDownDamp = 0.34f,
                sustainXMicro = 2.00f,
                sustainXGain = 4.60f,
                sustainEscapePx = 10f,
                camGainLow = 1.70f,
                camYLow = 1.70f,
                camVMid = 460f,
                camEuroCutoff = 10.5f,
                camEuroBeta = 0.55f,
                gainYBase = 10.00f,
                gainYMax = 46.00f,
                velLowPx = 6f,
                velHighPx = 145f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.SHOTGUN_JDRAG -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.SHOTGUN,
            shotDelayMs = WeaponPreset.SHOTGUN.shotDelayMs,
            headHoldMs = WeaponPreset.SHOTGUN.headHoldMs,
            jdragValleyBoost = 1.95f,
            strafeMode = true,
            gMid = 10.50f,
            breakBoost = 2.45f,
            brakeGain = 18.00f,
            sustainUpGain = 25.00f,
            camGainHigh = 2.85f,
            downBoostMax = 28.00f,
            strafeXBoost = 4.10f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 58f,
            syncMotivity = 2.55f,
            syncSmooth = 0.26f,
            headLockStrength = 0.10f,
            headBandWidth = 860f,
            driveCapMax = 56.00f,
            corridorXDamp = 0.78f,
            euroMinCutoff = 12.5f,
            euroBeta = 0.60f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = CloseRangeHeadConfig(
                enabled = true,
                boostMult = 2.85f,
                f1JerkBoost = 2.05f,
                snapKickPx = 66f,
                punchPx = 80f,
                velMinPxS = 195f,
                settleDamp = 0.89f,
                scopeBypass = true
            ),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            formulaSelection = preserveFormulaSelection,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 3.25f,
                gainYDown = 18.00f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.35f,
                leadGain = 2.65f,
                leadMax = 2.10f,
                breakPx = 56.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 38.0f,
                cushionPxFar = 240.0f,
                cushionPxClose = 540.0f,
                cushionGain = 19.00f,
                headPxFar = 450.0f,
                headPxClose = 860.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1020.0f,
                conePower = 0.12f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 25.00f,
                sustainDownDamp = 0.34f,
                sustainXMicro = 1.90f,
                sustainXGain = 4.20f,
                sustainEscapePx = 9f,
                camGainLow = 1.75f,
                camYLow = 1.75f,
                camVMid = 440f,
                camEuroCutoff = 11.5f,
                camEuroBeta = 0.65f,
                gainYBase = 11.00f,
                gainYMax = 52.00f,
                velLowPx = 5f,
                velHighPx = 130f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.STOCK_1357 -> EngineConfig(
            enabled = true,
            mode = EngineMode.CORE,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 6.20f,
            breakBoost = 1.35f,
            brakeGain = 9.50f,
            sustainUpGain = 14.50f,
            camGainHigh = 2.00f,
            downBoostMax = 18.00f,
            strafeXBoost = 2.90f,
            activeModules = emptySet(),
            syncSpeed = 105f,
            syncMotivity = 1.95f,
            syncSmooth = 0.35f,
            headBandWidth = 560f,
            driveCapMax = 34.00f,
            corridorXDamp = 0.75f,
            euroMinCutoff = 9.0f,
            euroBeta = 0.35f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            formulaSelection = preserveFormulaSelection,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 2.40f,
                gainYDown = 12.00f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.85f,
                leadGain = 1.50f,
                leadMax = 1.25f,
                breakPx = 44.0f,
                jUnhookPx = 7.0f,
                jSpanPx = 28.0f,
                cushionPxFar = 180.0f,
                cushionPxClose = 400.0f,
                cushionGain = 11.00f,
                headPxFar = 320.0f,
                headPxClose = 560.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 620.0f,
                conePower = 0.18f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 14.50f,
                sustainDownDamp = 0.38f,
                sustainXMicro = 1.55f,
                sustainXGain = 3.10f,
                sustainEscapePx = 12f,
                camGainLow = 1.40f,
                camYLow = 1.40f,
                camVMid = 540f,
                camEuroCutoff = 9.0f,
                camEuroBeta = 0.40f,
                gainYBase = 6.60f,
                gainYMax = 32.00f,
                velLowPx = 10f,
                velHighPx = 220f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.PURE_STABILIZER -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            shotDelayMs = WeaponPreset.AR.shotDelayMs,
            headHoldMs = WeaponPreset.AR.headHoldMs,
            jdragValleyBoost = 1.25f,
            strafeMode = true,
            gMid = 4.80f,
            breakBoost = 0.65f,
            brakeGain = 7.20f,
            sustainUpGain = 8.50f,
            camGainHigh = 2.15f,
            downBoostMax = 12.00f,
            strafeXBoost = 2.40f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.CAP_CORRIDOR,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 115f,
            syncMotivity = 1.75f,
            syncSmooth = 0.42f,
            headLockStrength = 0.12f,
            headBandWidth = 640f,
            driveCapMax = 18.00f,
            corridorXDamp = 0.85f,
            euroMinCutoff = 8.5f,
            euroBeta = 0.30f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate.copy(
                glooReversalMult = 2.10f
            ),
            closeRange = preserveCloseRange.copy(
                enabled = false,
                scopeBypass = true
            ),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb.copy(
                enabled = false
            ),
            formulaSelection = FormulaSelectionConfig(
                baseCurveAlgo = BaseCurveAlgo.SYNC_TANH,
                f1BreakAlgo = F1BreakAlgo.LUGRE_DYNAMIC,
                scopeAlgo = preserveFormulaSelection.scopeAlgo,
                sustainAlgo = SustainControlAlgo.SLIDING_MODE_PD,
                filterAlgo = SignalFilterAlgo.ONE_EURO_ADAPTIVE
            ),
            hipfireStabilizer = HipfireStabilizerConfig(
                enabled = true,
                firingGainScale = 0.72f,
                smoothFirstShotRamp = true,
                smooth1500msTransition = true,
                limitReversalWhileFiring = true,
                burstTargetMs = preserveHipfireStabilizer.burstTargetMs,
                nonFiringCalibrationMode = preserveHipfireStabilizer.nonFiringCalibrationMode
            ),
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 2.10f,
                gainYDown = 9.00f,
                optDriveCap = true,
                optSoftBrake = true,
                optVelCorridor = false,
                kSlope = 1.55f,
                leadGain = 0.90f,
                leadMax = 1.15f,
                breakPx = 42.0f,
                jUnhookPx = 8.0f,
                jSpanPx = 30.0f,
                cushionPxFar = 220.0f,
                cushionPxClose = 420.0f,
                cushionGain = 7.50f,
                headPxFar = 360.0f,
                headPxClose = 640.0f,
                brakeRatio = 0.92f,
                brakeMinOutPx = 680.0f,
                conePower = 0.16f,
                sustainDelayS = 0.04f,
                sustainUpClamp = 8.50f,
                sustainDownDamp = 0.42f,
                sustainXMicro = 1.40f,
                sustainXGain = 2.60f,
                sustainEscapePx = 12f,
                camGainLow = 1.45f,
                camYLow = 1.45f,
                camVMid = 520f,
                camEuroCutoff = 8.5f,
                camEuroBeta = 0.35f,
                gainYBase = 4.80f,
                gainYMax = 18.00f,
                velLowPx = 12f,
                velHighPx = 240f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.ROOT_HEADSHOT_APEX -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.SMG,
            shotDelayMs = 44f,
            headHoldMs = 148f,
            jdragValleyBoost = 1.55f,
            strafeMode = true,
            gMid = 4.60f,
            breakBoost = 1.45f,
            brakeGain = 7.60f,
            sustainUpGain = 11.20f,
            camGainHigh = 1.55f,
            downBoostMax = 12.50f,
            strafeXBoost = 2.45f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.HEAD_BRAKE_PRO,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 96f,
            syncMotivity = 1.92f,
            syncSmooth = 0.34f,
            headLockStrength = 0.20f,
            headBandWidth = 760f,
            driveCapMax = 26.00f,
            corridorXDamp = 0.50f,
            euroMinCutoff = 13.0f,
            euroBeta = 0.60f,
            fireZone = preserveFireZone,
            moveZone = preserveMoveZone,
            jumpZone = preserveJumpZone,
            kinematic3D = preserveKinematic3D.copy(enabled = true),
            scopeConfig = preserveScopeConfig.copy(
                enabled = true,
                baseGain = 21.00f,
                breakBoost = 4.50f,
                stictionKickPx = 235f,
                headBrake = 2.10f,
                afterCap = 42.00f,
                movingTrackX = 3.30f,
                diagYComp = 0.90f,
                derivKick = 1.95f
            ),
            gestureGate = preserveGestureGate.copy(
                minTravelPx = 4.0f,
                minVelocityPxS = 115f,
                glooReversalMult = 2.90f
            ),
            closeRange = CloseRangeHeadConfig(
                enabled = true,
                boostMult = 2.05f,
                f1JerkBoost = 1.55f,
                snapKickPx = 36f,
                punchPx = 66f,
                velMinPxS = 215f,
                settleDamp = 0.88f,
                scopeBypass = true
            ),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb.copy(
                enabled = false,
                speedPxS = 960,
                durationMs = 1000,
                delayMs = 28
            ),
            formulaSelection = FormulaSelectionConfig(),
            hipfireStabilizer = preserveHipfireStabilizer.copy(enabled = false),
            rootHeadshotPro = RootHeadshotProConfig(
                enabled = true,
                headPowerLevel = 0.65f,
                autoTiltComp = true,
                tiltCompDeg = 6.5f,
                pressureBoost = true,
                pressureGainLevel = 0.55f,
                verticalCorridorLock = true,
                evdevZeroSlopPoll = true,
                antiChestDropLock = true,
                boostPointerSpeed = false
            ),
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.85f,
                gainYDown = 8.20f,
                optDriveCap = true,
                optSoftBrake = true,
                optVelCorridor = true,
                tiltDeg = 6.5f,
                autoTilt = true,
                kSlope = 1.92f,
                leadGain = 1.55f,
                leadMax = 1.65f,
                breakPx = 48.0f,
                jUnhookPx = 9.0f,
                jSpanPx = 30.0f,
                pressureGain = 0.55f,
                cushionPxFar = 220.0f,
                cushionPxClose = 480.0f,
                cushionGain = 8.20f,
                headPxFar = 400.0f,
                headPxClose = 760.0f,
                brakeRatio = 0.90f,
                brakeMinOutPx = 740.0f,
                conePower = 0.13f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 11.20f,
                sustainDownDamp = 0.24f,
                sustainXMicro = 1.38f,
                sustainXGain = 2.55f,
                sustainEscapePx = 11f,
                camGainLow = 1.08f,
                camYLow = 1.08f,
                camVMid = 500f,
                camEuroCutoff = 11.5f,
                camEuroBeta = 0.45f,
                gainYBase = 4.85f,
                gainYMax = 24.00f,
                velLowPx = 1f,
                velHighPx = 165f,
                targetDpi = 0,
                fps120 = false
            )
        )
    }

    fun applySteadySprayTier(config: EngineConfig, tier: SteadySprayTier): EngineConfig = when (tier) {
        SteadySprayTier.TRUNG_BINH -> config.copy(
            enabled = true,
            gMid = 3.45f,
            breakBoost = 1.05f,
            brakeGain = 5.60f,
            sustainUpGain = 7.80f,
            downBoostMax = 9.50f,
            camGainHigh = 1.45f,
            strafeXBoost = 2.15f,
            syncSpeed = 112f,
            syncMotivity = 1.72f,
            driveCapMax = 19.00f,
            euroMinCutoff = 10.0f,
            euroBeta = 0.35f,
            closeRange = config.closeRange.copy(
                enabled = true,
                boostMult = 1.72f,
                f1JerkBoost = 1.38f,
                snapKickPx = 28f,
                punchPx = 60f,
                velMinPxS = 245f,
                settleDamp = 0.90f
            ),
            daemon = config.daemon.copy(
                optDriveCap = true,
                optSoftBrake = true,
                gainX = 1.65f,
                gainYBase = 3.65f,
                gainYMax = 16.50f,
                gainYDown = 6.20f,
                cushionGain = 5.80f,
                brakeRatio = 0.92f,
                brakeMinOutPx = 640.0f,
                velLowPx = 8f,
                velHighPx = 195f,
                kSlope = 1.68f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 7.80f,
                sustainDownDamp = 0.34f,
                sustainXGain = 2.25f,
                sustainEscapePx = 11f,
                camGainLow = 1.05f,
                camYLow = 1.05f,
                targetDpi = 0
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 780,
                durationMs = 900,
                delayMs = 34,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.DAM -> config.copy(
            enabled = true,
            gMid = 5.80f,
            breakBoost = 1.40f,
            brakeGain = 9.80f,
            sustainUpGain = 13.50f,
            downBoostMax = 15.00f,
            camGainHigh = 1.75f,
            strafeXBoost = 2.70f,
            syncSpeed = 94f,
            syncMotivity = 2.00f,
            driveCapMax = 30.00f,
            euroMinCutoff = 10.5f,
            euroBeta = 0.40f,
            daemon = config.daemon.copy(
                optDriveCap = true,
                gainX = 2.20f,
                gainYBase = 6.10f,
                gainYMax = 28.00f,
                gainYDown = 10.50f,
                cushionGain = 10.20f,
                brakeRatio = 0.96f,
                brakeMinOutPx = 800.0f,
                velLowPx = 6f,
                velHighPx = 175f,
                kSlope = 1.90f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 13.50f,
                sustainDownDamp = 0.34f,
                sustainXGain = 2.90f,
                sustainEscapePx = 11f,
                camGainLow = 1.20f,
                camYLow = 1.20f,
                targetDpi = 0
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 980,
                durationMs = 1050,
                delayMs = 30,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.CAN_BANG -> config.copy(
            enabled = true,
            gMid = 8.60f,
            breakBoost = 1.80f,
            brakeGain = 15.50f,
            sustainUpGain = 21.50f,
            downBoostMax = 20.00f,
            camGainHigh = 2.25f,
            strafeXBoost = 3.55f,
            syncSpeed = 74f,
            syncMotivity = 2.30f,
            driveCapMax = 44.00f,
            euroMinCutoff = 11.5f,
            euroBeta = 0.50f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = 2.50f,
                gainYBase = 7.60f,
                gainYMax = 36.00f,
                gainYDown = 12.00f,
                cushionGain = 13.50f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 900.0f,
                velLowPx = 6f,
                velHighPx = 160f,
                kSlope = 2.00f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 18.50f,
                sustainDownDamp = 0.34f,
                sustainXGain = 3.30f,
                sustainEscapePx = 10f,
                camGainLow = 1.35f,
                camYLow = 1.35f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 1150,
                durationMs = 1150,
                delayMs = 28,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.SIEU_MANH -> config.copy(
            enabled = true,
            gMid = 12.50f,
            breakBoost = 2.35f,
            brakeGain = 21.50f,
            sustainUpGain = 32.00f,
            downBoostMax = 28.00f,
            camGainHigh = 2.65f,
            strafeXBoost = 4.40f,
            syncSpeed = 55f,
            syncMotivity = 2.60f,
            driveCapMax = 64.00f,
            euroMinCutoff = 14.5f,
            euroBeta = 0.75f,
            closeRange = config.closeRange.copy(
                enabled = true,
                boostMult = 2.60f,
                f1JerkBoost = 1.85f,
                snapKickPx = 58f,
                punchPx = 76f,
                velMinPxS = 195f,
                settleDamp = 0.89f
            ),
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = 3.40f,
                gainYBase = 13.10f,
                gainYMax = 60.00f,
                gainYDown = 18.50f,
                cushionGain = 22.00f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1180.0f,
                velLowPx = 4f,
                velHighPx = 120f,
                kSlope = 2.40f,
                leadGain = 2.60f,
                leadMax = 2.10f,
                sustainDelayS = 0.01f,
                sustainUpClamp = 32.00f,
                sustainDownDamp = 0.30f,
                sustainXGain = 4.60f,
                sustainEscapePx = 9f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 1700,
                durationMs = 1350,
                delayMs = 22,
                decelTriggerPxS = 0
            )
        )
    }

    /**
     * 1-tap global Sensitivity Booster (+30% default, smoothly respecting v8 hipfire & ultra-light Scope hardMax).
     */
    fun applyHyperSensitivityBoost(config: EngineConfig, factor: Float = 1.30f): EngineConfig {
        val newGMid = (config.gMid * factor).coerceAtMost(55.0f)
        val newBreak = (config.breakBoost * factor).coerceAtMost(12.0f)
        val newBrake = (config.brakeGain * factor).coerceAtMost(90.0f)
        val newSustain = (config.sustainUpGain * factor).coerceAtMost(120.0f)
        val newCushion = (config.daemon.cushionGain * factor).coerceAtMost(100.0f)
        val newDownMax = (config.downBoostMax * factor).coerceAtMost(110.0f)
        val newDownBase = (config.daemon.gainYDown * factor).coerceAtMost(80.0f)
        val newGainYMax = (config.daemon.gainYMax * factor).coerceAtMost(200.0f)
        val newDriveCap = (config.driveCapMax * factor).coerceAtMost(200.0f)
        val newStrafeX = (config.strafeXBoost * factor).coerceAtMost(15.0f)
        val newSustainX = (config.daemon.sustainXGain * factor).coerceAtMost(16.0f)
        val newGainX = (config.daemon.gainX * factor).coerceAtMost(12.0f)
        val newCamHigh = (config.camGainHigh * factor).coerceAtMost(12.0f)
        val newMotivity = (config.syncMotivity * (1f + (factor - 1f) * 0.55f)).coerceAtMost(9.0f)
        val newVMid = (config.syncSpeed * 0.85f).coerceAtLeast(15f)
        val newMacroSpeed = (config.steadyClimb.speedPxS * factor).toInt().coerceIn(80, 7200)
        val newEuroCutoff = (config.euroMinCutoff * 1.18f).coerceIn(8.0f, 50.0f)
        val newEuroBeta = (config.euroBeta * 1.25f).coerceIn(0.35f, 4.50f)
        return config.copy(
            gMid = round2(newGMid),
            breakBoost = round2(newBreak),
            brakeGain = round2(newBrake),
            sustainUpGain = round2(newSustain),
            camGainHigh = round2(newCamHigh),
            downBoostMax = round2(newDownMax),
            strafeXBoost = round2(newStrafeX),
            syncSpeed = newVMid.toInt().toFloat(),
            syncMotivity = round2(newMotivity),
            driveCapMax = round2(newDriveCap),
            euroMinCutoff = round2(newEuroCutoff),
            euroBeta = round2(newEuroBeta),
            scopeConfig = config.scopeConfig.copy(
                baseGain = round2((config.scopeConfig.baseGain * factor).coerceAtMost(65.0f)),
                breakBoost = round2((config.scopeConfig.breakBoost * (1f + (factor - 1f) * 0.55f)).coerceAtMost(16.0f)),
                headBrake = round2((config.scopeConfig.headBrake * (1f + (factor - 1f) * 0.45f)).coerceAtMost(6.0f)),
                afterCap = round2((config.scopeConfig.afterCap * factor).coerceAtMost(140.0f)),
                stictionKickPx = (config.scopeConfig.stictionKickPx * (1f + (factor - 1f) * 0.50f)).coerceAtMost(520f),
                derivKick = round2((config.scopeConfig.derivKick * (1f + (factor - 1f) * 0.50f)).coerceAtMost(6.5f)),
                movingTrackX = round2((config.scopeConfig.movingTrackX * factor).coerceAtMost(10.0f))
            ),
            closeRange = config.closeRange.copy(
                enabled = true,
                boostMult = round2((config.closeRange.boostMult * (1f + (factor - 1f) * 0.55f)).coerceAtMost(8.0f)),
                f1JerkBoost = round2((config.closeRange.f1JerkBoost * (1f + (factor - 1f) * 0.50f)).coerceAtMost(6.5f)),
                snapKickPx = (config.closeRange.snapKickPx * (1f + (factor - 1f) * 0.55f)).coerceAtMost(240f),
                velMinPxS = (config.closeRange.velMinPxS * 0.88f).coerceAtLeast(80f)
            ),
            steadyClimb = config.steadyClimb.copy(speedPxS = newMacroSpeed),
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = round2(newGainX),
                gainYBase = round2((newGMid + 0.60f).coerceAtMost(55.0f)),
                gainYMax = round2(newGainYMax),
                gainYDown = round2(newDownBase),
                cushionGain = round2(newCushion),
                sustainUpClamp = round2(newSustain),
                sustainXGain = round2(newSustainX),
                leadGain = round2((config.daemon.leadGain * (1f + (factor - 1f) * 0.50f)).coerceAtMost(10.0f)),
                leadMax = round2((config.daemon.leadMax * (1f + (factor - 1f) * 0.40f)).coerceAtMost(6.0f)),
                kSlope = round2((config.daemon.kSlope * 1.12f).coerceAtMost(4.80f)),
                velLowPx = (config.daemon.velLowPx * 0.80f).coerceAtLeast(1f),
                velHighPx = (config.daemon.velHighPx * 0.85f).coerceAtLeast(50f),
                camGainLow = round2((config.daemon.camGainLow * (1f + (factor - 1f) * 0.45f)).coerceAtMost(6.0f)),
                camYLow = round2((config.daemon.camYLow * (1f + (factor - 1f) * 0.45f)).coerceAtMost(6.0f))
            )
        )
    }

    private fun round2(v: Float): Float = kotlin.math.round(v * 100f) / 100f
}

package com.example.model

enum class EngineMode(val key: String, val label: String) {
    CORE("core", "Bản Chính"),
    CUSTOM("custom", "Tự Build")
}

enum class AccentTheme(val key: String, val label: String, val hex: Long) {
    AMBER("amber", "Amber Gold", 0xFFF59E0B),
    SKY("sky", "Cyber Sky", 0xFF38BDF8),
    EMERALD("emerald", "Emerald", 0xFF10B981),
    PURPLE("purple", "Ultraviolet", 0xFFA855F7),
    CRIMSON("crimson", "Crimson", 0xFFF43F5E),
    ORANGE("orange", "Blaze Orange", 0xFFFB923C)
}

enum class BackgroundStyle(val key: String, val label: String) {
    NAVY("navy", "Navy"),
    AMOLED("amoled", "AMOLED"),
    GRAPHITE("graphite", "Graphite")
}

enum class MainTab(val label: String) {
    TUNE("Tinh chỉnh"),
    ZONE("Vùng nút"),
    POSE("Quét xương"),
    EXPORT("Xuất file")
}

enum class CalibrationTarget(val label: String) {
    FIRE_BUTTON("Nút Bắn"),
    SCOPE_BUTTON("Nút Ngắm 2X")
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
        jdragValleyBoost = 1.24f
    ),
    SMG(
        key = "smg",
        label = "SMG · MP40",
        shortDesc = "MP40 / UMP · Mở lực sớm 48ms cho tốc độ bắn cao",
        shotDelayMs = 48f,
        headHoldMs = 135f,
        jdragValleyBoost = 1.28f
    ),
    SHOTGUN(
        key = "shotgun",
        label = "Shotgun · M1887",
        shortDesc = "M1887 / M1014 · Bật tốc tức thì đúng tick ra đạn viên duy nhất",
        shotDelayMs = 55f,
        headHoldMs = 90f,
        jdragValleyBoost = 1.38f
    ),
    TAP(
        key = "tap",
        label = "Tap · Woodpecker",
        shortDesc = "Woodpecker / Lục Bạc · Khớp nhịp one-tap không bay quá đầu",
        shotDelayMs = 75f,
        headHoldMs = 110f,
        jdragValleyBoost = 1.30f
    )
}

/**
 * 1-tap battle presets built 100% on the 59 real keys parsed by /data/adb/auto_touch_accel & 98-auto-dpi.sh.
 */
enum class DaemonCombatPreset(
    val key: String,
    val label: String,
    val badge: String,
    val shortDesc: String
) {
    SMG_STEADY_SPRAY(
        key = "smg_steady_spray",
        label = "Tiểu Liên Sấy Đầu",
        badge = "Overdrive v7 · Viên 2+ & Keo cực mạnh",
        shortDesc = "Sấy viên 2+: 16.5x · Đệm 11.5x · Trần 26x · Keo xuống 9.5x/15x (thoát 14px) · Macro 820 px/s (tự chỉnh xuống dễ dàng)"
    ),
    SCOPE_2X_4X(
        key = "scope_2x_4x",
        label = "Ống Ngắm 2X/4X Sấy Đều",
        badge = "Overdrive v7 · Ngắm nhẹ + Keo nhanh",
        shortDesc = "Nền 5.8x, đệm 10.5x, giữ sấy 30ms (15.0x), trần 24x, kéo keo 9.5x/15x — kéo từ viên 2 siêu nhẹ"
    ),
    MOVING_ALLROUND(
        key = "moving_allround",
        label = "Toàn Diện · Địch Chạy",
        badge = "Thẳng + Chéo mượt",
        shortDesc = "Cân bằng bắn thường + ngắm gần, kéo chéo địch chạy không tụt lực Y + kéo keo xuống mạnh 8.5x"
    ),
    SHOTGUN_JDRAG(
        key = "shotgun_jdrag",
        label = "Shotgun · J-Drag",
        badge = "Móc đáy chữ J",
        shortDesc = "Kích hoạt j_unhook 14px + lead bật tâm one-tap M1887 & kéo keo xuống siêu tốc 9.5x/15x"
    ),
    STOCK_1357(
        key = "stock_1357",
        label = "Gốc 13:57 + Keo",
        badge = "Core gốc an toàn",
        shortDesc = "Giữ chuẩn 13:57 nhưng mở khóa kéo keo xuống 6.5x/10.5x để đặt keo siêu nhanh"
    )
}

enum class SteadySprayTier(
    val key: String,
    val label: String,
    val desc: String
) {
    DAM(
        key = "dam",
        label = "Đầm Tay",
        desc = "Hạ nhẹ nếu quá đầu (sấy 11.0x · đệm 7.5x · keo 7.0x/11x · macro 580 px/s)"
    ),
    CAN_BANG(
        key = "can_bang",
        label = "Cân Bằng",
        desc = "Overdrive chuẩn (sấy 16.5x · đệm 11.5x · keo 9.5x/15x · macro 820 px/s)"
    ),
    SIEU_MANH(
        key = "sieu_manh",
        label = "Siêu Kéo Đầu",
        desc = "Mức cực đại (sấy 22.0x · đệm 16.0x · keo 13.0x/20x · macro 1150 px/s)"
    )
}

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
        label = "Tầm Gần",
        shortDesc = "Phá ngực F1 (+96px) · Nền 5.40x · Viên 2+ siêu nhẹ 9.00x · Ngân sách 600px",
        stictionKickPx = 96f,
        subLinearExp = 0.62f,
        derivKick = 0.72f,
        headBudgetPx = 600f,
        baseGain = 5.40f,
        breakBoost = 2.35f,
        headBrake = 1.25f,
        afterCap = 9.00f,
        breakPx = 68f,
        xRailDamp = 0.46f,
        movingTrackX = 1.24f,
        diagYComp = 0.52f
    ),
    MID(
        key = "mid",
        label = "Tầm Trung",
        shortDesc = "Phá ngực F1 (+76px) · Viên 2+ nhẹ bẫng (7.50x) · Bù kéo chéo · Ngân sách 520px",
        stictionKickPx = 76f,
        subLinearExp = 0.66f,
        derivKick = 0.62f,
        headBudgetPx = 520f,
        baseGain = 4.80f,
        breakBoost = 2.15f,
        headBrake = 1.15f,
        afterCap = 7.50f,
        breakPx = 56f,
        xRailDamp = 0.48f,
        movingTrackX = 1.18f,
        diagYComp = 0.48f
    ),
    FAR(
        key = "far",
        label = "Tầm Xa",
        shortDesc = "Tầm xa mượt · Phá ngực F1 (+56px) · Giữ viên 2+ 5.50x · Mở bám ngang 1.05x",
        stictionKickPx = 56f,
        subLinearExp = 0.70f,
        derivKick = 0.50f,
        headBudgetPx = 380f,
        baseGain = 3.80f,
        breakBoost = 1.95f,
        headBrake = 0.95f,
        afterCap = 5.50f,
        breakPx = 44f,
        xRailDamp = 0.40f,
        movingTrackX = 1.05f,
        diagYComp = 0.42f
    )
}

/**
 * Consolidated 5 zero-overlap high-impact modules in Tự Build (v5.0).
 * Removes all redundant/overlapping legacy v8 modules.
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
        title = "1€ Adaptive Filter",
        shortDesc = "Lọc rung đầu ngón cái thích nghi CHI 2012 (fc = f_min + β|v|): ghìm chậm cực đầm, vuốt nhanh 0ms trễ."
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
            description = "Hệ số nhân cơ bản của auto_touch_accel (mức Overdrive 4.6–8.0x; quá đầu thì hạ xuống).",
            defaultValue = 6.20f,
            minValue = 0.50f,
            defaultMax = 12.00f,
            hardMax = 18.00f,
            step = 0.10f
        ),
        SliderSpec(
            key = "break_boost",
            label = "Bật tâm phá ngực (break_boost)",
            description = "Lực cộng viên 1 trong quãng break_px. Giữ 1.0–1.4x để chuyển sang viên 2 siêu mượt.",
            defaultValue = 1.15f,
            minValue = 0.00f,
            defaultMax = 3.00f,
            hardMax = 5.00f,
            step = 0.05f
        ),
        SliderSpec(
            key = "brake_gain",
            label = "Giữ lực vùng đầu (brake_gain)",
            description = "Đẩy cao 7.5–16.0x để xóa sạch cảm giác phanh khựng khi kéo từ viên 2 trở đi.",
            defaultValue = 11.00f,
            minValue = 0.30f,
            defaultMax = 18.00f,
            hardMax = 28.00f,
            step = 0.10f
        ),
        SliderSpec(
            key = "sustain_up_gain",
            label = "Lực kéo viên 2–15 (sustain_up_gain)",
            description = "Lực đẩy chính từ viên số 2 trở đi (mặc định 16.5x cực mạnh; nếu quá đầu chỉ việc hạ xuống!).",
            defaultValue = 16.50f,
            minValue = 0.60f,
            defaultMax = 24.00f,
            hardMax = 36.00f,
            step = 0.25f
        ),
        SliderSpec(
            key = "cam_gain_high",
            label = "Xoay cam nhanh (cam_gain_high)",
            description = "Độ nhạy khi xoay camera tốc độ cao ngoài vùng nút bắn.",
            defaultValue = 1.34f,
            minValue = 0.60f,
            defaultMax = 2.50f,
            hardMax = 5.00f,
            step = 0.02f
        ),
        SliderSpec(
            key = "down_boost_max",
            label = "Trần kéo keo xuống (down_boost_max)",
            description = "Lực kéo xuống tối đa đặt bom keo (đẩy cao 15.0x kéo xuống cực nhẹ; quá nhanh thì hạ xuống!).",
            defaultValue = 15.00f,
            minValue = 1.00f,
            defaultMax = 24.00f,
            hardMax = 36.00f,
            step = 0.25f
        )
    )

    val strafeSpec = SliderSpec(
        key = "strafe_x_boost",
        label = "Bù kéo ngang X (strafe_x_boost)",
        description = "Tăng độ bám ngang theo hướng chạy khi kéo chéo địch di chuyển.",
        defaultValue = 2.65f,
        minValue = 1.00f,
        defaultMax = 4.00f,
        hardMax = 6.00f,
        step = 0.05f
    )

    // Turbo Gloo Reversal multiplier (zero-lag full torque)
    val glooReversalMultSpec = SliderSpec(
        key = "gloo_reversal_mult",
        label = "Hệ số bứt tốc keo (gloo_reversal_mult)",
        description = "Nhân tức thì ngay mẫu đảo chiều đầu tiên khi vừa bắn xong chưa nhả tay.",
        defaultValue = 3.20f,
        minValue = 1.00f,
        defaultMax = 6.00f,
        hardMax = 8.00f,
        step = 0.10f
    )

    // Scope Headshot v6: Stribeck-Ballistic F1 Breakaway + Orthogonal Moving-Target Vector Tracking
    val scopeBaseGainSpec = SliderSpec(
        key = "scope_base_gain",
        label = "Lực nền ống ngắm (scope_base_gain)",
        description = "Bù trực tiếp độ nặng cố hữu của ống ngắm 2X/4X để vuốt siêu nhẹ tay.",
        defaultValue = 4.80f,
        minValue = 1.50f,
        defaultMax = 8.00f,
        hardMax = 12.00f,
        step = 0.10f
    )

    val scopeBreakBoostSpec = SliderSpec(
        key = "scope_break_boost",
        label = "Hệ số phá ngực → đầu (scope_break_boost)",
        description = "Nhân xung Stribeck bung khỏi nam châm ngực ngay cửa sổ viên đạn đầu.",
        defaultValue = 2.15f,
        minValue = 1.20f,
        defaultMax = 3.80f,
        hardMax = 5.50f,
        step = 0.05f
    )

    val scopeHeadBrakeSpec = SliderSpec(
        key = "scope_head_brake",
        label = "Tỷ lệ giữ lực viên 2+ ngắm (scope_head_brake)",
        description = "Mở cao 1.05–1.35x để viên 2–8 khi bật 2X kéo siêu nhẹ tay.",
        defaultValue = 1.15f,
        minValue = 0.35f,
        defaultMax = 1.80f,
        hardMax = 2.50f,
        step = 0.05f
    )

    val scopeAfterCapSpec = SliderSpec(
        key = "scope_after_cap",
        label = "Trần kéo viên 2+ ống ngắm (scope_after_cap)",
        description = "Mức trần lực trục Y từ viên 2 trở đi khi bật 2X (7.5x siêu nhẹ; quá đầu thì giảm xuống).",
        defaultValue = 7.50f,
        minValue = 1.00f,
        defaultMax = 12.00f,
        hardMax = 18.00f,
        step = 0.10f
    )

    val scopeBreakPxSpec = SliderSpec(
        key = "scope_break_px",
        label = "Quãng leo thoát ngực (scope_break_px)",
        description = "Quãng kéo tay chuẩn 1220p (~3.2mm = 56px) chuyển êm sang giữ đầu.",
        unit = "px",
        defaultValue = 56f,
        minValue = 24f,
        defaultMax = 110f,
        hardMax = 160f,
        step = 2f,
        decimals = 0
    )

    val scopeStictionKickSpec = SliderSpec(
        key = "scope_stiction_kick",
        label = "Xung đạn đạo phá ngực F1 (scope_stiction_kick)",
        description = "Xung cộng xả 75% trong 0–20ms đầu giúp viên 1 rời ngực chạm đầu ngay tức thì.",
        unit = "px",
        defaultValue = 68f,
        minValue = 0f,
        defaultMax = 120f,
        hardMax = 180f,
        step = 2f,
        decimals = 0
    )

    val scopeSubLinearExpSpec = SliderSpec(
        key = "scope_sublinear_exp",
        label = "Lũy thừa nhạy vi chạm |Δy|^p (scope_sublinear_exp)",
        description = "p ≈ 0.68 khuếch đại cú nhích nhỏ 1–4px đầu tiên để viên 1 thoát ngực cực nhạy.",
        unit = "",
        defaultValue = 0.68f,
        minValue = 0.45f,
        defaultMax = 1.00f,
        hardMax = 1.00f,
        step = 0.01f
    )

    val scopeDerivKickSpec = SliderSpec(
        key = "scope_deriv_kick",
        label = "Bù pha gia tốc 35ms đầu (scope_deriv_kick)",
        description = "Cộng thêm lực dự báo gia tốc khi vừa bật ngón cái ở 35ms đầu tiên.",
        unit = "",
        defaultValue = 0.58f,
        minValue = 0.00f,
        defaultMax = 1.50f,
        hardMax = 2.50f,
        step = 0.05f
    )

    val scopeHeadBudgetSpec = SliderSpec(
        key = "scope_head_budget_px",
        label = "Ngân sách quãng lên đầu (scope_head_budget_px)",
        description = "Tổng quãng đầu ra trục Y (1220p: 215–380px) đủ đưa tâm lên đúng tầm đầu.",
        unit = "px",
        defaultValue = 300f,
        minValue = 120f,
        defaultMax = 500f,
        hardMax = 700f,
        step = 5f,
        decimals = 0
    )

    val scopeXRailSpec = SliderSpec(
        key = "scope_x_rail",
        label = "Khóa rung trục X khi kéo thẳng (scope_x_rail)",
        description = "Chỉ ghìm rung khi vuốt thẳng <9° & chậm ngang; tự mở khóa tức thì khi địch chạy.",
        defaultValue = 0.48f,
        minValue = 0.25f,
        defaultMax = 0.90f,
        hardMax = 1.00f,
        step = 0.02f
    )

    val scopeMovingXSpec = SliderSpec(
        key = "scope_moving_x",
        label = "Bám ngang địch di chuyển (scope_moving_x)",
        description = "Mở khóa lực bám trục X + bù cua vòng cung khi địch chạy ngang/chéo.",
        defaultValue = 1.12f,
        minValue = 0.60f,
        defaultMax = 1.80f,
        hardMax = 2.50f,
        step = 0.02f
    )

    val scopeDiagYCompSpec = SliderSpec(
        key = "scope_diag_y_comp",
        label = "Bù nâng đầu khi kéo chéo (scope_diag_y_comp)",
        description = "Chống sụt lực trục Y theo cos(θ) để vuốt chéo theo địch chạy vẫn lên đầu ngọt.",
        unit = "",
        defaultValue = 0.45f,
        minValue = 0.00f,
        defaultMax = 0.85f,
        hardMax = 1.00f,
        step = 0.05f
    )

    // Consolidated 5 Module Specs
    val syncSpeedSpec = SliderSpec(
        key = "sync_speed",
        label = "Ngưỡng tốc độ cao nguyên (v_mid)",
        description = "Hạ cực thấp 65–110 px/s để ngay cả khi ngón cái kéo rất chậm ở viên 2–15 vẫn ở tầng lực cực đại!",
        unit = "px/s",
        defaultValue = 85f,
        minValue = 50f,
        defaultMax = 1400f,
        hardMax = 2200f,
        step = 5f,
        decimals = 0
    )

    val syncMotivitySpec = SliderSpec(
        key = "sync_motivity",
        label = "Biên độ đẩy lực tầng cao (motivity)",
        description = "Kết hợp v_mid=85 px/s, motivity 1.65x nhân bật lực tầng cao ngay cả khi ngón cái kéo chậm viên 2–15.",
        defaultValue = 1.65f,
        minValue = 1.08f,
        defaultMax = 2.60f,
        hardMax = 4.00f,
        step = 0.05f
    )

    val syncSmoothSpec = SliderSpec(
        key = "sync_smooth",
        label = "Độ mượt đuôi tanh (sync_smooth)",
        description = "0.50 là chuẩn tanh RawAccel; cao hơn giúp đường chuyển êm hơn.",
        unit = "",
        defaultValue = 0.50f,
        minValue = 0.15f,
        defaultMax = 1.00f,
        hardMax = 1.50f,
        step = 0.02f
    )

    val headLockStrengthSpec = SliderSpec(
        key = "head_lock_strength",
        label = "Cường độ khóa đầu (head_lock_strength)",
        description = "Hợp nhất lực phanh giảm tốc (dv/dt<0) + dải nhớt Gaussian trục Y.",
        unit = "",
        defaultValue = 0.28f,
        minValue = 0.05f,
        defaultMax = 0.55f,
        hardMax = 0.75f,
        step = 0.02f
    )

    val headBandWidthSpec = SliderSpec(
        key = "head_band_width",
        label = "Độ rộng vùng giữ đầu (head_band_width)",
        description = "Bề rộng dải giảm chấn vùng đầu quy chiếu theo quãng kéo gần.",
        unit = "px",
        defaultValue = 195f,
        minValue = 90f,
        defaultMax = 300f,
        hardMax = 480f,
        step = 5f,
        decimals = 0
    )

    val shotDelayMsSpec = SliderSpec(
        key = "shot_delay_ms",
        label = "Cửa sổ ra đạn viên 1 (shot_delay_ms)",
        description = "Thời gian tung xung bật tâm đầu khớp lúc viên 1 rời nòng.",
        unit = "ms",
        defaultValue = 65f,
        minValue = 25f,
        defaultMax = 130f,
        hardMax = 200f,
        step = 5f,
        decimals = 0
    )

    val jdragValleyBoostSpec = SliderSpec(
        key = "jdrag_valley_boost",
        label = "Lực móc từ đáy chữ J (jdrag_valley_boost)",
        description = "Tăng lực bật khi kéo xuống/chéo lấy đà rồi móc ngược lên đầu.",
        defaultValue = 1.24f,
        minValue = 1.00f,
        defaultMax = 1.85f,
        hardMax = 2.60f,
        step = 0.02f
    )

    val driveCapSpec = SliderSpec(
        key = "drive_cap_max",
        label = "Trần lực tối đa (drive_cap_max)",
        description = "Mở rất cao 28.0x để daemon không bao giờ cắt ngọn lực kéo viên 2–15.",
        defaultValue = 28.00f,
        minValue = 1.60f,
        defaultMax = 32.00f,
        hardMax = 45.00f,
        step = 0.50f
    )

    val corridorXDampSpec = SliderSpec(
        key = "corridor_x_damp",
        label = "Độ giữ trục thẳng X (corridor_x_damp)",
        description = "Giảm lệch ngang trong góc thẳng 0°–16° (tự nới khi Strafe bật).",
        defaultValue = 0.58f,
        minValue = 0.30f,
        defaultMax = 0.95f,
        hardMax = 1.00f,
        step = 0.02f
    )

    val euroMinCutoffSpec = SliderSpec(
        key = "euro_min_cutoff",
        label = "Cắt nhiễu tĩnh 1€ (euro_min_cutoff)",
        description = "Thấp hơn = ghìm chậm càng đầm, ít rung đầu ngón tay.",
        unit = "Hz",
        defaultValue = 5.5f,
        minValue = 1.5f,
        defaultMax = 12.0f,
        hardMax = 25.0f,
        step = 0.5f,
        decimals = 1
    )

    val euroBetaSpec = SliderSpec(
        key = "euro_beta",
        label = "Độ nhạy tốc độ 1€ (euro_beta)",
        description = "Cao hơn = giảm trễ tức thì khi bật tâm hoặc kéo keo nhanh.",
        unit = "",
        defaultValue = 0.24f,
        minValue = 0.05f,
        defaultMax = 0.80f,
        hardMax = 1.50f,
        step = 0.02f
    )

    // Real /data/adb/auto_touch_accel daemon critical sliders (Overdrive v7 Bullet #2-15 + Turbo Gloo Down)
    val daemonGainYMaxSpec = SliderSpec(
        key = "gain_y_max",
        label = "Trần lực kéo Y daemon (gain_y_max)",
        description = "Mở rất cao 26.0x để lực kéo viên 2–15 bung hết công suất (bạn có thể hạ dần xuống cho vừa tay).",
        defaultValue = 26.00f,
        minValue = 1.20f,
        defaultMax = 32.00f,
        hardMax = 45.00f,
        step = 0.50f
    )

    val daemonBreakPxSpec = SliderSpec(
        key = "break_px",
        label = "Quãng bung phá ngực (break_px)",
        description = "Quãng kéo giữ lực break_boost cho viên 1 (40–50px) rồi chuyển ngay sang Overdrive viên 2.",
        unit = "px",
        defaultValue = 45f,
        minValue = 16f,
        defaultMax = 140f,
        hardMax = 200f,
        step = 2f,
        decimals = 0
    )

    val daemonLeadGainSpec = SliderSpec(
        key = "lead_gain",
        label = "Bù pha khởi kéo sớm (lead_gain)",
        description = "Đẩy lực ngay những ms đầu của cú kéo (1.40x giúp viên 1 rời ngực chạm đầu tức thì).",
        unit = "",
        defaultValue = 1.40f,
        minValue = 0.00f,
        defaultMax = 3.00f,
        hardMax = 4.50f,
        step = 0.05f
    )

    val daemonCushionGainSpec = SliderSpec(
        key = "cushion_gain",
        label = "Cầu đẩy viên 1→2 (cushion_gain)",
        description = "ĐẨY RẤT CAO (11.5x) để phá sạch tường nặng ngay khi chuyển từ viên 1 sang viên 2!",
        defaultValue = 11.50f,
        minValue = 0.35f,
        defaultMax = 18.00f,
        hardMax = 28.00f,
        step = 0.25f
    )

    val daemonSustainDelaySpec = SliderSpec(
        key = "sustain_delay_s",
        label = "Mở giữ sấy sớm từ viên 2 (sustain_delay_s)",
        description = "Đặt 0.03s (30ms) để kích hoạt Overdrive viên 2 NGAY LẬP TỨC trước khi viên 2 kịp rớt lực!",
        unit = "s",
        defaultValue = 0.03f,
        minValue = 0.02f,
        defaultMax = 0.45f,
        hardMax = 0.80f,
        step = 0.01f,
        decimals = 2
    )

    val daemonSustainUpClampSpec = SliderSpec(
        key = "sustain_up_clamp",
        label = "Trần lực viên 2–15 (sustain_up_clamp)",
        description = "Mở rất cao 16.5x (tối đa 36x) để daemon KHÔNG bóp lực kéo của các viên sau — quá mạnh thì giảm xuống.",
        defaultValue = 16.50f,
        minValue = 0.50f,
        defaultMax = 24.00f,
        hardMax = 36.00f,
        step = 0.25f
    )

    val daemonConePowerSpec = SliderSpec(
        key = "cone_power",
        label = "Giảm phạt góc kéo chéo (cone_power)",
        description = "Hạ 0.14 để kéo chéo theo địch đang chạy ngang vẫn giữ gần như 100% lực nâng lên đầu.",
        unit = "",
        defaultValue = 0.14f,
        minValue = 0.10f,
        defaultMax = 1.80f,
        hardMax = 2.50f,
        step = 0.02f
    )

    val daemonSustainXGainSpec = SliderSpec(
        key = "sustain_x_gain",
        label = "Lực lia ngang khi sấy (sustain_x_gain)",
        description = "Tăng độ bám ngang X lúc sấy địch chạy (2.80x bám dính đầu liên hoàn).",
        defaultValue = 2.80f,
        minValue = 0.80f,
        defaultMax = 4.50f,
        hardMax = 6.50f,
        step = 0.05f
    )

    val daemonSustainDownDampSpec = SliderSpec(
        key = "sustain_down_damp",
        label = "Giảm rung xuống vùng đầu (sustain_down_damp)",
        description = "Để 0.40 kết hợp thoát keo nhanh 14px: giữ êm rung nhỏ nhưng kéo xuống đặt keo lập tức bứt tốc!",
        defaultValue = 0.40f,
        minValue = 0.08f,
        defaultMax = 2.40f,
        hardMax = 3.60f,
        step = 0.02f
    )

    val daemonGainYDownSpec = SliderSpec(
        key = "gain_y_down",
        label = "Lực kéo keo xuống nền (gain_y_down)",
        description = "Đẩy rất cao 9.50x (tối đa 28x) để vuốt xuống đặt bom keo siêu nhẹ, siêu nhanh — quá nhạy thì giảm xuống!",
        defaultValue = 9.50f,
        minValue = 1.00f,
        defaultMax = 18.00f,
        hardMax = 28.00f,
        step = 0.25f
    )

    val daemonJUnhookPxSpec = SliderSpec(
        key = "j_unhook_px",
        label = "Độ nhạy móc đáy chữ J (j_unhook_px)",
        description = "Nhận diện kéo xuống/chéo lấy đà rồi móc lên đầu (0 = tắt, 10–16px = J-Drag thực chiến).",
        unit = "px",
        defaultValue = 10f,
        minValue = 0f,
        defaultMax = 30f,
        hardMax = 50f,
        step = 1f,
        decimals = 0
    )

    // Floating Quick-Scope Macro timing specs (user-tunable ms & trigger threshold)
    val qsDelayMsSpec = SliderSpec(
        key = "qs_delay_ms",
        label = "Độ trễ bật ngắm sau khi lia bắn (ms)",
        description = "Cực nhanh 0–12ms: vừa lia nút bắn là tự bấm nút 2X để viên đầu tiên lên đầu luôn.",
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
        description = "24–35ms đủ 1.5–2 khung hình 60 FPS để Free Fire nhận chắc chắn 100% cú bật ngắm.",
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
        label = "Quãng nhích lia bắn để bật ngắm (px)",
        description = "0px = vừa chạm nút bắn là bật ngắm tức thì; 2–6px = chỉ bật ngắm khi bắt đầu lia tâm lên.",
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
        label = "Khoảng nghỉ chống bấm đúp ngắm (ms)",
        description = "Khóa tạm giữa 2 lần nhấp nút bắn để tránh tự bấm tắt ống ngắm khi nhấp liên tục.",
        unit = "ms",
        defaultValue = 220f,
        minValue = 80f,
        defaultMax = 500f,
        hardMax = 800f,
        step = 10f,
        decimals = 0
    )

    // Active 100Hz 2-Stage Ratcheting Steady-Climb Macro specs (Overdrive v7 Bullet #2-#15)
    val scSpeedPxSSpec = SliderSpec(
        key = "sc_speed_pxs",
        label = "Tốc độ bù kéo đều viên 2+ (px/s)",
        description = "Mặc định 820 px/s (220ms đầu bứt 1.28x ≈ 1050 px/s phá nặng viên 2–5), có thể hạ xuống hoặc tăng tới 2200 px/s.",
        unit = "px/s",
        defaultValue = 820f,
        minValue = 80f,
        defaultMax = 1500f,
        hardMax = 2200f,
        step = 20f,
        decimals = 0
    )

    val scDurationMsSpec = SliderSpec(
        key = "sc_duration_ms",
        label = "Thời lượng kéo đều tối đa (ms)",
        description = "Tự cuốn lại (ratchet) liên tục xuyên suốt băng đạn; tự ngắt <1ms khi nhả tay hoặc kéo keo xuống >10px.",
        unit = "ms",
        defaultValue = 1100f,
        minValue = 150f,
        defaultMax = 1800f,
        hardMax = 2500f,
        step = 50f,
        decimals = 0
    )

    val scDelayMsSpec = SliderSpec(
        key = "sc_delay_ms",
        label = "Độ trễ kích hoạt từ viên 2 (ms)",
        description = "35ms kích hoạt ngay lập tức trước khi viên 2 kịp nặng tay.",
        unit = "ms",
        defaultValue = 35f,
        minValue = 15f,
        defaultMax = 220f,
        hardMax = 400f,
        step = 5f,
        decimals = 0
    )

    val scDecelPxSSpec = SliderSpec(
        key = "sc_decel_pxs",
        label = "Ngưỡng tốc tay vào hỗ trợ (px/s)",
        description = "0 = LUÔN tự bơm lực kéo đều sau 35ms mỗi lần lia bắn (đảm bảo viên 2+ không bao giờ bị hụt hỗ trợ!).",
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

    val allSpecs: List<SliderSpec> = coreSpecs + daemonCriticalSpecs + quickScopeSpecs + steadyClimbSpecs + scopeSpecs + listOf(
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
 * Scope Headshot Mode: activated by tapping Scope Zone (2X button at 24.5%, 16.5% in user's HUD),
 * deactivated by tapping Scope Zone again OR performing a fast gloo-wall pull-down.
 */
data class ScopeModeConfig(
    val enabled: Boolean = true,
    val rangePreset: ScopeRangePreset = ScopeRangePreset.MID,
    val zeroGateTrigger: Boolean = true,
    val zoneCenterX: Float = 0.245f,
    val zoneCenterY: Float = 0.165f,
    val zoneRadius: Float = 0.135f,
    val autoOffOnGloo: Boolean = true,
    val stictionKickPx: Float = 76f,
    val subLinearExp: Float = 0.66f,
    val derivKick: Float = 0.62f,
    val headBudgetPx: Float = 520f,
    val baseGain: Float = 4.80f,
    val breakBoost: Float = 2.15f,
    val headBrake: Float = 1.15f,
    val afterCap: Float = 7.50f,
    val breakPx: Float = 56f,
    val xRailDamp: Float = 0.48f,
    val movingTrackX: Float = 1.18f,
    val diagYComp: Float = 0.48f
)

data class GestureGateConfig(
    val enabled: Boolean = true,
    val minVelocityPxS: Float = 210f,
    val minTravelPx: Float = 16f,
    val maxConeAngleDeg: Float = 52f,
    val glooDownBypass: Boolean = true,
    val glooReversalEnabled: Boolean = true,
    val glooReversalPx: Float = 6f,
    val glooReversalVelPxS: Float = 75f,
    val glooReversalMult: Float = 3.20f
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

/**
 * Floating Macro Bubble + Ultra-Fast Quick-Scope Auto-Trigger configuration.
 * Coordinates are sourced 100% directly from the calibrated FireZone & ScopeModeConfig in "Vùng bắn".
 */
data class QuickScopeMacroConfig(
    val quickScopeArmed: Boolean = false,
    val triggerDelayMs: Int = 4,
    val tapHoldMs: Int = 28,
    val triggerDragPx: Int = 3,
    val cooldownMs: Int = 220,
    val autoSwitchDaemonPreset: Boolean = true,
    val injectionMode: QuickScopeInjectionMode = QuickScopeInjectionMode.AUTO,
    val showTapFlash: Boolean = true
)

/**
 * Active 100Hz Slot-8 Steady-Climb Macro:
 * Detects when the user's thumb decelerates mid-spray (Bullets #2-#15) and injects a smooth,
 * constant-speed upward camera glide on a dedicated evdev multitouch slot. Cancels in <1ms on finger lift
 * or downward Gloo Wall pull.
 */
data class SteadyClimbMacroConfig(
    val enabled: Boolean = true,
    val speedPxS: Int = 820,
    val durationMs: Int = 1100,
    val delayMs: Int = 35,
    val decelTriggerPxS: Int = 0
)

/**
 * Exact 1:1 mirror of all additional real keys parsed by /data/adb/auto_touch_accel & 98-auto-dpi.sh (write_tconf).
 */
data class DaemonSyncConfig(
    val activePreset: DaemonCombatPreset = DaemonCombatPreset.SMG_STEADY_SPRAY,
    val autoApplyDaemonRoot: Boolean = true,
    val zoneXMin: Float = 0.45f,
    val gainX: Float = 2.15f,
    val gainYDown: Float = 9.50f,
    val optDriveCap: Boolean = false,
    val optSoftBrake: Boolean = false,
    val optVelCorridor: Boolean = false,
    val tiltDeg: Float = 0.0f,
    val autoTilt: Boolean = false,
    val kSlope: Float = 1.85f,
    val leadGain: Float = 1.40f,
    val leadMax: Float = 1.15f,
    val breakPx: Float = 45.0f,
    val jUnhookPx: Float = 10.0f,
    val jSpanPx: Float = 36.0f,
    val pressureGain: Float = 0.0f,
    val cushionPxFar: Float = 260.0f,
    val cushionPxClose: Float = 520.0f,
    val cushionGain: Float = 11.50f,
    val headPxFar: Float = 540.0f,
    val headPxClose: Float = 920.0f,
    val brakeRatio: Float = 1.00f,
    val brakeMinOutPx: Float = 850.0f,
    val conePower: Float = 0.14f,
    val sustainDelayS: Float = 0.03f,
    val sustainUpClamp: Float = 16.50f,
    val sustainDownDamp: Float = 0.40f,
    val sustainXMicro: Float = 1.35f,
    val sustainXGain: Float = 2.80f,
    val sustainEscapePx: Float = 14f,
    val camGainLow: Float = 1.12f,
    val camYLow: Float = 1.12f,
    val camVMid: Float = 660f,
    val camEuroCutoff: Float = 7.0f,
    val camEuroBeta: Float = 0.35f,
    val gainYBase: Float = 6.50f,
    val gainYMax: Float = 26.00f,
    val velLowPx: Float = 10f,
    val velHighPx: Float = 240f,
    val targetDpi: Int = 480,
    val fps120: Boolean = false
)

data class EngineConfig(
    val enabled: Boolean = true,
    val mode: EngineMode = EngineMode.CUSTOM,
    val weaponPreset: WeaponPreset = WeaponPreset.SMG,
    val strafeMode: Boolean = true,
    val gMid: Float = 6.20f,
    val breakBoost: Float = 1.15f,
    val brakeGain: Float = 11.00f,
    val sustainUpGain: Float = 16.50f,
    val camGainHigh: Float = 1.34f,
    val downBoostMax: Float = 15.00f,
    val strafeXBoost: Float = 2.65f,
    val activeModules: Set<CustomModuleId> = setOf(
        CustomModuleId.SYNC_TANH,
        CustomModuleId.JDRAG_BULLET_SYNC,
        CustomModuleId.EURO_FILTER
    ),
    val syncSpeed: Float = 85f,
    val syncMotivity: Float = 1.65f,
    val syncSmooth: Float = 0.32f,
    val headLockStrength: Float = 0.10f,
    val headBandWidth: Float = 920f,
    val shotDelayMs: Float = 48f,
    val headHoldMs: Float = 135f,
    val jdragValleyBoost: Float = 1.28f,
    val driveCapMax: Float = 28.00f,
    val corridorXDamp: Float = 0.80f,
    val euroMinCutoff: Float = 12.5f,
    val euroBeta: Float = 0.68f,
    val fireZone: FireZoneConfig = FireZoneConfig(),
    val scopeConfig: ScopeModeConfig = ScopeModeConfig(),
    val gestureGate: GestureGateConfig = GestureGateConfig(),
    val daemon: DaemonSyncConfig = DaemonSyncConfig(),
    val quickScope: QuickScopeMacroConfig = QuickScopeMacroConfig(),
    val steadyClimb: SteadyClimbMacroConfig = SteadyClimbMacroConfig()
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
        "gain_y_max" -> copy(daemon = daemon.copy(gainYMax = value))
        "break_px" -> copy(daemon = daemon.copy(breakPx = value))
        "lead_gain" -> copy(daemon = daemon.copy(leadGain = value))
        "cushion_gain" -> copy(daemon = daemon.copy(cushionGain = value))
        "sustain_delay_s" -> copy(daemon = daemon.copy(sustainDelayS = value.coerceIn(0.02f, 0.80f)))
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
        "sc_speed_pxs" -> copy(steadyClimb = steadyClimb.copy(speedPxS = value.toInt().coerceIn(80, 2200)))
        "sc_duration_ms" -> copy(steadyClimb = steadyClimb.copy(durationMs = value.toInt().coerceIn(150, 2500)))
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
    val backgroundStyle: BackgroundStyle = BackgroundStyle.NAVY,
    val compactSliders: Boolean = false,
    val showCommandLog: Boolean = false,
    val showDefaultHudBackground: Boolean = true,
    val executionMode: DeviceExecutionMode = DeviceExecutionMode.ROOT,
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
    val gateEval: DualGateEvaluation = DualGateEvaluation(
        condition1FireZone = false,
        condition2GestureGate = false,
        dualGateActive = false,
        isGlooDownBypass = false,
        isContinuousGlooReversal = false,
        isJDragHook = false,
        isScopeShotActive = false,
        statusLabel = "Chạm nút 2X (Tím) để bật Ngắm · Vuốt J-Drag hoặc Kéo lên→Xuống (Keo)",
        effectiveConeDeg = 52f
    ),
    val gainSample: GainSample = GainSample(1.0f, 1.0f, "Chờ thao tác")
)

object DaemonPresetFactory {
    fun buildConfig(
        preset: DaemonCombatPreset,
        preserveFireZone: FireZoneConfig = FireZoneConfig(),
        preserveScopeConfig: ScopeModeConfig = ScopeModeConfig(),
        preserveGestureGate: GestureGateConfig = GestureGateConfig(),
        preserveQuickScope: QuickScopeMacroConfig = QuickScopeMacroConfig(),
        preserveSteadyClimb: SteadyClimbMacroConfig = SteadyClimbMacroConfig(),
        preserveAutoApplyRoot: Boolean = true,
        preserveDpi: Int = 480,
        preserveFps120: Boolean = false
    ): EngineConfig = when (preset) {
        DaemonCombatPreset.SMG_STEADY_SPRAY -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.SMG,
            shotDelayMs = WeaponPreset.SMG.shotDelayMs,
            headHoldMs = WeaponPreset.SMG.headHoldMs,
            jdragValleyBoost = WeaponPreset.SMG.jdragValleyBoost,
            strafeMode = true,
            gMid = 6.20f,
            breakBoost = 1.15f,
            brakeGain = 11.00f,
            sustainUpGain = 16.50f,
            camGainHigh = 1.34f,
            downBoostMax = 15.00f,
            strafeXBoost = 2.65f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 85f,
            syncMotivity = 1.65f,
            syncSmooth = 0.32f,
            headBandWidth = 920f,
            driveCapMax = 28.00f,
            corridorXDamp = 0.80f,
            euroMinCutoff = 12.5f,
            euroBeta = 0.68f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 2.15f,
                gainYDown = 9.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.85f,
                leadGain = 1.40f,
                leadMax = 1.15f,
                breakPx = 45.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 260.0f,
                cushionPxClose = 520.0f,
                cushionGain = 11.50f,
                headPxFar = 540.0f,
                headPxClose = 920.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 850.0f,
                conePower = 0.14f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 16.50f,
                sustainDownDamp = 0.40f,
                sustainXMicro = 1.35f,
                sustainXGain = 2.80f,
                sustainEscapePx = 14f,
                camGainLow = 1.12f,
                camYLow = 1.12f,
                camVMid = 660f,
                camEuroCutoff = 7.0f,
                camEuroBeta = 0.35f,
                gainYBase = 6.50f,
                gainYMax = 26.00f,
                velLowPx = 10f,
                velHighPx = 240f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.SCOPE_2X_4X -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 5.80f,
            breakBoost = 1.25f,
            brakeGain = 10.00f,
            sustainUpGain = 15.00f,
            camGainHigh = 1.34f,
            downBoostMax = 15.00f,
            strafeXBoost = 2.50f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 95f,
            syncMotivity = 1.60f,
            syncSmooth = 0.34f,
            headBandWidth = 860f,
            driveCapMax = 26.00f,
            corridorXDamp = 0.78f,
            euroMinCutoff = 12.0f,
            euroBeta = 0.64f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 2.05f,
                gainYDown = 9.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.80f,
                leadGain = 1.35f,
                leadMax = 1.10f,
                breakPx = 48.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 250.0f,
                cushionPxClose = 490.0f,
                cushionGain = 10.50f,
                headPxFar = 500.0f,
                headPxClose = 860.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 800.0f,
                conePower = 0.16f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 15.00f,
                sustainDownDamp = 0.40f,
                sustainXMicro = 1.30f,
                sustainXGain = 2.65f,
                sustainEscapePx = 14f,
                camGainLow = 1.10f,
                camYLow = 1.10f,
                camVMid = 660f,
                camEuroCutoff = 7.0f,
                camEuroBeta = 0.35f,
                gainYBase = 6.00f,
                gainYMax = 24.00f,
                velLowPx = 12f,
                velHighPx = 260f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.MOVING_ALLROUND -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 3.80f,
            breakBoost = 1.10f,
            brakeGain = 6.20f,
            sustainUpGain = 9.50f,
            camGainHigh = 1.30f,
            downBoostMax = 12.50f,
            strafeXBoost = 2.20f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 145f,
            syncMotivity = 1.50f,
            syncSmooth = 0.40f,
            headBandWidth = 600f,
            driveCapMax = 20.00f,
            corridorXDamp = 0.68f,
            euroMinCutoff = 8.5f,
            euroBeta = 0.42f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.65f,
                gainYDown = 8.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.60f,
                leadGain = 1.10f,
                leadMax = 0.80f,
                breakPx = 48.0f,
                jUnhookPx = 8.0f,
                jSpanPx = 30.0f,
                cushionPxFar = 180.0f,
                cushionPxClose = 380.0f,
                cushionGain = 6.50f,
                headPxFar = 360.0f,
                headPxClose = 600.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 540.0f,
                conePower = 0.22f,
                sustainDelayS = 0.04f,
                sustainUpClamp = 9.50f,
                sustainDownDamp = 0.42f,
                sustainXMicro = 1.15f,
                sustainXGain = 2.25f,
                sustainEscapePx = 16f,
                gainYBase = 4.00f,
                gainYMax = 18.00f,
                velLowPx = 20f,
                velHighPx = 360f,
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
            jdragValleyBoost = WeaponPreset.SHOTGUN.jdragValleyBoost,
            strafeMode = true,
            gMid = 4.20f,
            breakBoost = 1.45f,
            brakeGain = 6.50f,
            sustainUpGain = 9.00f,
            camGainHigh = 1.36f,
            downBoostMax = 15.00f,
            strafeXBoost = 2.10f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 160f,
            syncMotivity = 1.55f,
            headBandWidth = 520f,
            driveCapMax = 20.00f,
            corridorXDamp = 0.65f,
            euroMinCutoff = 9.5f,
            euroBeta = 0.48f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.65f,
                gainYDown = 9.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.65f,
                leadGain = 1.25f,
                leadMax = 0.90f,
                breakPx = 54.0f,
                jUnhookPx = 14.0f,
                jSpanPx = 38.0f,
                cushionPxFar = 180.0f,
                cushionPxClose = 360.0f,
                cushionGain = 6.80f,
                headPxFar = 340.0f,
                headPxClose = 520.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 520.0f,
                conePower = 0.24f,
                sustainDelayS = 0.05f,
                sustainUpClamp = 9.00f,
                sustainDownDamp = 0.42f,
                sustainXMicro = 1.10f,
                sustainXGain = 2.10f,
                sustainEscapePx = 14f,
                gainYBase = 4.40f,
                gainYMax = 18.00f,
                velLowPx = 22f,
                velHighPx = 380f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.STOCK_1357 -> EngineConfig(
            enabled = true,
            mode = EngineMode.CORE,
            weaponPreset = WeaponPreset.AR,
            strafeMode = false,
            gMid = 1.10f,
            breakBoost = 0.42f,
            brakeGain = 0.84f,
            sustainUpGain = 1.56f,
            camGainHigh = 1.28f,
            downBoostMax = 10.50f,
            strafeXBoost = 1.38f,
            activeModules = emptySet(),
            syncSpeed = 760f,
            syncMotivity = 1.48f,
            syncSmooth = 0.50f,
            headBandWidth = 195f,
            driveCapMax = 12.00f,
            corridorXDamp = 0.58f,
            euroMinCutoff = 5.5f,
            euroBeta = 0.24f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.00f,
                gainYDown = 6.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.35f,
                leadGain = 0.45f,
                leadMax = 0.20f,
                breakPx = 32.0f,
                jUnhookPx = 0.0f,
                jSpanPx = 24.0f,
                cushionPxFar = 36.0f,
                cushionPxClose = 110.0f,
                cushionGain = 0.65f,
                headPxFar = 52.0f,
                headPxClose = 195.0f,
                brakeRatio = 0.84f,
                brakeMinOutPx = 28.0f,
                conePower = 1.10f,
                sustainDelayS = 0.19f,
                sustainUpClamp = 0.92f,
                sustainDownDamp = 0.45f,
                sustainXMicro = 0.72f,
                sustainXGain = 1.20f,
                sustainEscapePx = 22f,
                gainYBase = 1.10f,
                gainYMax = 1.85f,
                velLowPx = 220f,
                velHighPx = 1200f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )
    }

    fun applySteadySprayTier(config: EngineConfig, tier: SteadySprayTier): EngineConfig = when (tier) {
        SteadySprayTier.DAM -> config.copy(
            gMid = 4.60f,
            brakeGain = 7.50f,
            sustainUpGain = 11.00f,
            downBoostMax = 11.00f,
            syncSpeed = 110f,
            syncMotivity = 1.50f,
            driveCapMax = 22.00f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainYBase = 4.80f,
                gainYMax = 20.00f,
                gainYDown = 7.00f,
                cushionGain = 7.50f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 650.0f,
                velLowPx = 14f,
                velHighPx = 300f,
                kSlope = 1.65f,
                sustainDelayS = 0.04f,
                sustainUpClamp = 11.00f,
                sustainDownDamp = 0.42f,
                sustainEscapePx = 16f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 580,
                durationMs = 950,
                delayMs = 45,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.CAN_BANG -> config.copy(
            gMid = 6.20f,
            brakeGain = 11.00f,
            sustainUpGain = 16.50f,
            downBoostMax = 15.00f,
            syncSpeed = 85f,
            syncMotivity = 1.65f,
            driveCapMax = 28.00f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainYBase = 6.50f,
                gainYMax = 26.00f,
                gainYDown = 9.50f,
                cushionGain = 11.50f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 850.0f,
                velLowPx = 10f,
                velHighPx = 240f,
                kSlope = 1.85f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 16.50f,
                sustainDownDamp = 0.40f,
                sustainEscapePx = 14f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 820,
                durationMs = 1100,
                delayMs = 35,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.SIEU_MANH -> config.copy(
            gMid = 8.00f,
            brakeGain = 15.50f,
            sustainUpGain = 22.00f,
            downBoostMax = 20.00f,
            syncSpeed = 65f,
            syncMotivity = 1.80f,
            driveCapMax = 36.00f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainYBase = 8.50f,
                gainYMax = 34.00f,
                gainYDown = 13.00f,
                cushionGain = 16.00f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1100.0f,
                velLowPx = 8f,
                velHighPx = 190f,
                kSlope = 2.00f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 22.00f,
                sustainDownDamp = 0.38f,
                sustainEscapePx = 12f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 1150,
                durationMs = 1400,
                delayMs = 25,
                decelTriggerPxS = 0
            )
        )
    }
}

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
        badge = "MP40/UMP/MP5 · Chống tụt",
        shortDesc = "Cao nguyên lực đều v_mid 195 · Giữ sấy sớm 70ms · Khóa tụt ngực 0.22 · Kéo liên hoàn viên 2–15 vào đầu"
    ),
    SCOPE_2X_4X(
        key = "scope_2x_4x",
        label = "Ống Ngắm 2X/4X Sấy Đều",
        badge = "Bù nặng + Chống tụt lực",
        shortDesc = "Nền 3.25x, v_mid 210, giữ sấy sớm 80ms (4.40x), khóa tụt ngực 0.24 & trần 6.80x — viên 1 lên đầu, sấy tiếp không rớt"
    ),
    MOVING_ALLROUND(
        key = "moving_allround",
        label = "Toàn Diện · Địch Chạy",
        badge = "Thẳng + Chéo mượt",
        shortDesc = "Cân bằng bắn thường + ngắm gần, kéo chéo địch chạy không tụt lực Y (cone 0.38, strafe 1.68x)"
    ),
    SHOTGUN_JDRAG(
        key = "shotgun_jdrag",
        label = "Shotgun · J-Drag",
        badge = "Móc đáy chữ J",
        shortDesc = "Kích hoạt j_unhook 14px + lead 0.88x bật tâm one-tap M1887 & kéo keo ngược siêu nhanh"
    ),
    STOCK_1357(
        key = "stock_1357",
        label = "Gốc 13:57 + Keo",
        badge = "Core gốc an toàn",
        shortDesc = "Giữ chuẩn 13:57 nhưng mở khóa kéo keo xuống 2.80x để đặt keo mượt"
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
        desc = "Kéo êm, ít bay qua đầu (g_mid 2.95 · sấy 3.85 · kéo đều 190 px/s)"
    ),
    CAN_BANG(
        key = "can_bang",
        label = "Cân Bằng",
        desc = "Chuẩn MP40/UMP/MP5 (g_mid 3.45 · sấy 4.65 · kéo đều 240 px/s)"
    ),
    SIEU_MANH(
        key = "sieu_manh",
        label = "Siêu Kéo Đầu",
        desc = "Bám đầu cực gắt khi tay kéo chậm (g_mid 4.05 · sấy 5.50 · kéo đều 300 px/s)"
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
        shortDesc = "Phá ngực F1 cực gắt (+88px) · Nền 3.60x · Bám địch chạy X 1.18x · Ngân sách 380px",
        stictionKickPx = 88f,
        subLinearExp = 0.64f,
        derivKick = 0.65f,
        headBudgetPx = 380f,
        baseGain = 3.60f,
        breakBoost = 2.35f,
        headBrake = 0.64f,
        afterCap = 2.35f,
        breakPx = 68f,
        xRailDamp = 0.46f,
        movingTrackX = 1.18f,
        diagYComp = 0.48f
    ),
    MID(
        key = "mid",
        label = "Tầm Trung",
        shortDesc = "Phá ngực viên 1 (+68px) · Bù kéo chéo địch chạy · Hạ mượt 2.05x · Ngân sách 300px",
        stictionKickPx = 68f,
        subLinearExp = 0.68f,
        derivKick = 0.58f,
        headBudgetPx = 300f,
        baseGain = 3.20f,
        breakBoost = 2.15f,
        headBrake = 0.64f,
        afterCap = 2.05f,
        breakPx = 56f,
        xRailDamp = 0.48f,
        movingTrackX = 1.12f,
        diagYComp = 0.45f
    ),
    FAR(
        key = "far",
        label = "Tầm Xa",
        shortDesc = "Đầm tay tầm xa · Phá ngực F1 (+48px) · Ray thẳng 0.40x · Mở bám ngang 1.00x",
        stictionKickPx = 48f,
        subLinearExp = 0.72f,
        derivKick = 0.45f,
        headBudgetPx = 215f,
        baseGain = 2.75f,
        breakBoost = 1.95f,
        headBrake = 0.60f,
        afterCap = 1.65f,
        breakPx = 44f,
        xRailDamp = 0.40f,
        movingTrackX = 1.00f,
        diagYComp = 0.40f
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
            description = "Hệ số nhân cơ bản của auto_touch_accel (tiểu liên sấy đầu 3.0–4.1x, ống ngắm 2X/4X 2.8–3.6x).",
            defaultValue = 3.45f,
            minValue = 0.50f,
            defaultMax = 4.80f,
            hardMax = 7.00f,
            step = 0.05f
        ),
        SliderSpec(
            key = "break_boost",
            label = "Bật tâm phá ngực (break_boost)",
            description = "Lực cộng ban đầu trong quãng break_px giúp viên 1 thoát khỏi nam châm ngực.",
            defaultValue = 1.65f,
            minValue = 0.00f,
            defaultMax = 2.80f,
            hardMax = 4.50f,
            step = 0.05f
        ),
        SliderSpec(
            key = "brake_gain",
            label = "Giữ lực vùng đầu (brake_gain)",
            description = "Hệ số khi chạm vùng đầu head_px (2.0–2.6x giúp sấy tiểu liên không bị khựng lực giữa chừng).",
            defaultValue = 2.25f,
            minValue = 0.30f,
            defaultMax = 3.20f,
            hardMax = 4.80f,
            step = 0.05f
        ),
        SliderSpec(
            key = "sustain_up_gain",
            label = "Giữ kéo sấy liên hoàn (sustain_up_gain)",
            description = "Lực kéo tiếp sức cho viên 2–15 khi sấy MP40/UMP/MP5 và tay kéo bắt đầu chậm lại.",
            defaultValue = 4.65f,
            minValue = 0.60f,
            defaultMax = 6.00f,
            hardMax = 8.50f,
            step = 0.05f
        ),
        SliderSpec(
            key = "cam_gain_high",
            label = "Xoay cam nhanh (cam_gain_high)",
            description = "Độ nhạy khi xoay camera tốc độ cao ngoài vùng nút bắn.",
            defaultValue = 1.34f,
            minValue = 0.60f,
            defaultMax = 2.20f,
            hardMax = 5.00f,
            step = 0.02f
        ),
        SliderSpec(
            key = "down_boost_max",
            label = "Trần kéo keo xuống (down_boost_max)",
            description = "Trần lực kéo xuống đặt bom keo trong daemon (mở 3.80x đặt keo cực nhanh sau khi sấy).",
            defaultValue = 3.80f,
            minValue = 1.00f,
            defaultMax = 4.80f,
            hardMax = 6.80f,
            step = 0.05f
        )
    )

    val strafeSpec = SliderSpec(
        key = "strafe_x_boost",
        label = "Bù kéo ngang X (strafe_x_boost)",
        description = "Tăng độ bám ngang theo hướng chạy khi kéo chéo địch di chuyển.",
        defaultValue = 1.38f,
        minValue = 1.00f,
        defaultMax = 2.20f,
        hardMax = 3.50f,
        step = 0.02f
    )

    // Turbo Gloo Reversal multiplier (zero-lag full torque)
    val glooReversalMultSpec = SliderSpec(
        key = "gloo_reversal_mult",
        label = "Hệ số bứt tốc keo (gloo_reversal_mult)",
        description = "Nhân tức thì ngay mẫu đảo chiều đầu tiên khi vừa bắn xong chưa nhả tay.",
        defaultValue = 1.85f,
        minValue = 1.00f,
        defaultMax = 3.50f,
        hardMax = 5.00f,
        step = 0.05f
    )

    // Scope Headshot v6: Stribeck-Ballistic F1 Breakaway + Orthogonal Moving-Target Vector Tracking
    val scopeBaseGainSpec = SliderSpec(
        key = "scope_base_gain",
        label = "Lực nền ống ngắm (scope_base_gain)",
        description = "Bù trực tiếp độ nặng 2.6x–3.6x cố hữu của ống ngắm 2X/4X để vuốt nhẹ tay.",
        defaultValue = 3.20f,
        minValue = 1.50f,
        defaultMax = 5.00f,
        hardMax = 7.50f,
        step = 0.05f
    )

    val scopeBreakBoostSpec = SliderSpec(
        key = "scope_break_boost",
        label = "Hệ số phá ngực → đầu (scope_break_boost)",
        description = "Nhân xung Stribeck bung khỏi nam châm ngực ngay cửa sổ viên đạn đầu.",
        defaultValue = 2.15f,
        minValue = 1.20f,
        defaultMax = 3.40f,
        hardMax = 4.80f,
        step = 0.05f
    )

    val scopeHeadBrakeSpec = SliderSpec(
        key = "scope_head_brake",
        label = "Tỷ lệ đầm tay giữ đầu (scope_head_brake)",
        description = "Hạ mượt theo đường cong S khi chạm tầm đầu (giữ nhẹ tay bám mặt).",
        defaultValue = 0.64f,
        minValue = 0.35f,
        defaultMax = 0.95f,
        hardMax = 1.30f,
        step = 0.02f
    )

    val scopeAfterCapSpec = SliderSpec(
        key = "scope_after_cap",
        label = "Trần ghìm đầu viên sau (scope_after_cap)",
        description = "Mức trần êm trục Y sau khi lên đầu (trục X vẫn mở toàn lực bám địch chạy).",
        defaultValue = 2.05f,
        minValue = 1.00f,
        defaultMax = 3.20f,
        hardMax = 4.50f,
        step = 0.05f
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
        label = "Tốc độ đồng bộ chống tụt (v_mid)",
        description = "Hạ thấp 180–230 px/s tạo 'Cao nguyên lực đều': tay kéo chậm giữa loạt sấy vẫn giữ ~90% lực kéo đầu.",
        unit = "px/s",
        defaultValue = 195f,
        minValue = 120f,
        defaultMax = 1400f,
        hardMax = 2200f,
        step = 15f,
        decimals = 0
    )

    val syncMotivitySpec = SliderSpec(
        key = "sync_motivity",
        label = "Biên độ phẳng lực (motivity)",
        description = "Hạ 1.20–1.30 giúp tốc độ tay nhanh hay chậm đều ra lực kéo đều nhau, không bị sụt lực viên 2–15.",
        defaultValue = 1.24f,
        minValue = 1.08f,
        defaultMax = 2.20f,
        hardMax = 3.50f,
        step = 0.02f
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
        description = "Khống chế trần Gain tối đa của daemon (tiểu liên sấy đầu 7.0–8.5x để lực không bị cắt ngọn).",
        defaultValue = 7.80f,
        minValue = 1.60f,
        defaultMax = 9.00f,
        hardMax = 12.00f,
        step = 0.10f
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

    // Real /data/adb/auto_touch_accel daemon critical sliders (Anti-Decay Steady-Spray + Scope + Gloo)
    val daemonGainYMaxSpec = SliderSpec(
        key = "gain_y_max",
        label = "Trần lực kéo Y daemon (gain_y_max)",
        description = "Mở rộng 6.5–8.0x giúp cả loạt đạn tiểu liên & ống ngắm giữ trọn lực kéo lên đầu.",
        defaultValue = 7.20f,
        minValue = 1.20f,
        defaultMax = 8.50f,
        hardMax = 11.00f,
        step = 0.05f
    )

    val daemonBreakPxSpec = SliderSpec(
        key = "break_px",
        label = "Quãng bung phá ngực (break_px)",
        description = "Quãng kéo giữ lực break_boost để viên 1 vượt qua nam châm ngực trước khi vào cao nguyên sấy.",
        unit = "px",
        defaultValue = 74f,
        minValue = 16f,
        defaultMax = 140f,
        hardMax = 200f,
        step = 2f,
        decimals = 0
    )

    val daemonLeadGainSpec = SliderSpec(
        key = "lead_gain",
        label = "Bù pha khởi kéo sớm (lead_gain)",
        description = "Đẩy lực ngay những ms đầu của cú kéo (1.25x giúp viên 1 rời ngực chạm đầu tức thì).",
        unit = "",
        defaultValue = 1.25f,
        minValue = 0.00f,
        defaultMax = 2.00f,
        hardMax = 3.00f,
        step = 0.05f
    )

    val daemonCushionGainSpec = SliderSpec(
        key = "cushion_gain",
        label = "Lực đệm giữa ngực→đầu (cushion_gain)",
        description = "Giữ 2.20–2.60x để tạo cầu nối lực đều từ viên 1 sang viên 2–4 mà không bị hụt giữa chừng.",
        defaultValue = 2.35f,
        minValue = 0.35f,
        defaultMax = 3.50f,
        hardMax = 5.00f,
        step = 0.05f
    )

    val daemonSustainDelaySpec = SliderSpec(
        key = "sustain_delay_s",
        label = "Mở giữ sấy sớm sau viên 1 (sustain_delay_s)",
        description = "MP40/UMP bắn 15 viên/giây (~66ms/viên). Đặt 0.07s (70ms) để kích hoạt chống tụt ngay từ viên số 2!",
        unit = "s",
        defaultValue = 0.07f,
        minValue = 0.04f,
        defaultMax = 0.45f,
        hardMax = 0.80f,
        step = 0.01f,
        decimals = 2
    )

    val daemonSustainUpClampSpec = SliderSpec(
        key = "sustain_up_clamp",
        label = "Trần sấy viên 2–15 (sustain_up_clamp)",
        description = "Trần giữ lực lên đầu trong pha sấy liên hoàn (4.10–4.80x chống nặng viên sau).",
        defaultValue = 4.40f,
        minValue = 0.50f,
        defaultMax = 5.50f,
        hardMax = 7.50f,
        step = 0.05f
    )

    val daemonConePowerSpec = SliderSpec(
        key = "cone_power",
        label = "Giảm phạt góc kéo chéo (cone_power)",
        description = "Hạ 0.18–0.25 để kéo chéo theo địch đang chạy ngang vẫn giữ ~95% lực nâng lên đầu.",
        unit = "",
        defaultValue = 0.18f,
        minValue = 0.10f,
        defaultMax = 1.80f,
        hardMax = 2.50f,
        step = 0.02f
    )

    val daemonSustainXGainSpec = SliderSpec(
        key = "sustain_x_gain",
        label = "Lực lia ngang khi sấy (sustain_x_gain)",
        description = "Tăng độ bám ngang X lúc sấy địch chạy (2.40–2.60x bám dính đầu liên hoàn).",
        defaultValue = 2.50f,
        minValue = 0.80f,
        defaultMax = 3.60f,
        hardMax = 5.20f,
        step = 0.05f
    )

    val daemonSustainDownDampSpec = SliderSpec(
        key = "sustain_down_damp",
        label = "Khóa chống tụt ngực khi sấy (sustain_down_damp)",
        description = "CHÌA KHÓA CHỐNG TỤT NGỰC! Đặt 0.20–0.30 để triệt tiêu 78% trôi ngược xuống ngực lúc sấy; kéo mạnh >140px vẫn thoát keo ngay.",
        defaultValue = 0.22f,
        minValue = 0.10f,
        defaultMax = 2.40f,
        hardMax = 3.60f,
        step = 0.02f
    )

    val daemonGainYDownSpec = SliderSpec(
        key = "gain_y_down",
        label = "Lực kéo xuống nền (gain_y_down)",
        description = "Hệ số kéo xuống đặt bom keo cơ bản trong auto_touch_accel (gốc 1.45x → 2.75x).",
        defaultValue = 2.75f,
        minValue = 1.00f,
        defaultMax = 4.00f,
        hardMax = 5.80f,
        step = 0.05f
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

    // Active 100Hz Steady-Climb Macro specs (Slot-8 smooth upward glide when thumb decelerates)
    val scSpeedPxSSpec = SliderSpec(
        key = "sc_speed_pxs",
        label = "Tốc độ bù kéo đều (px/s)",
        description = "Tốc độ vuốt đều 100Hz bù lực khi ngón tay kéo bắt đầu chậm lại giữa loạt sấy (180–320 px/s).",
        unit = "px/s",
        defaultValue = 240f,
        minValue = 60f,
        defaultMax = 480f,
        hardMax = 750f,
        step = 10f,
        decimals = 0
    )

    val scDurationMsSpec = SliderSpec(
        key = "sc_duration_ms",
        label = "Thời lượng kéo đều tối đa (ms)",
        description = "Tự ngắt tức thì <1ms khi nhả nút bắn hoặc kéo xuống đặt keo; tối đa 520ms (~8 viên MP40).",
        unit = "ms",
        defaultValue = 520f,
        minValue = 150f,
        defaultMax = 900f,
        hardMax = 1400f,
        step = 20f,
        decimals = 0
    )

    val scDelayMsSpec = SliderSpec(
        key = "sc_delay_ms",
        label = "Độ trễ kích hoạt sau viên 1 (ms)",
        description = "Chờ viên 1 vào đầu xong (75–100ms) mới bật bù kéo đều cho viên 2–15.",
        unit = "ms",
        defaultValue = 85f,
        minValue = 30f,
        defaultMax = 220f,
        hardMax = 400f,
        step = 5f,
        decimals = 0
    )

    val scDecelPxSSpec = SliderSpec(
        key = "sc_decel_pxs",
        label = "Ngưỡng cảm biến chậm tay (px/s)",
        description = "Khi tốc tay tụt dưới mức này thì macro mới bơm lực kéo đều (0 = luôn bơm sau delay).",
        unit = "px/s",
        defaultValue = 280f,
        minValue = 0f,
        defaultMax = 650f,
        hardMax = 1000f,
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
    val stictionKickPx: Float = 68f,
    val subLinearExp: Float = 0.68f,
    val derivKick: Float = 0.58f,
    val headBudgetPx: Float = 300f,
    val baseGain: Float = 3.20f,
    val breakBoost: Float = 2.15f,
    val headBrake: Float = 0.64f,
    val afterCap: Float = 2.05f,
    val breakPx: Float = 56f,
    val xRailDamp: Float = 0.48f,
    val movingTrackX: Float = 1.12f,
    val diagYComp: Float = 0.45f
)

data class GestureGateConfig(
    val enabled: Boolean = true,
    val minVelocityPxS: Float = 210f,
    val minTravelPx: Float = 16f,
    val maxConeAngleDeg: Float = 52f,
    val glooDownBypass: Boolean = true,
    val glooReversalEnabled: Boolean = true,
    val glooReversalPx: Float = 8f,
    val glooReversalVelPxS: Float = 90f,
    val glooReversalMult: Float = 1.85f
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
    val speedPxS: Int = 240,
    val durationMs: Int = 520,
    val delayMs: Int = 85,
    val decelTriggerPxS: Int = 280
)

/**
 * Exact 1:1 mirror of all additional real keys parsed by /data/adb/auto_touch_accel & 98-auto-dpi.sh (write_tconf).
 */
data class DaemonSyncConfig(
    val activePreset: DaemonCombatPreset = DaemonCombatPreset.SMG_STEADY_SPRAY,
    val autoApplyDaemonRoot: Boolean = true,
    val zoneXMin: Float = 0.45f,
    val gainX: Float = 1.95f,
    val gainYDown: Float = 2.85f,
    val optDriveCap: Boolean = true,
    val optSoftBrake: Boolean = false,
    val optVelCorridor: Boolean = false,
    val tiltDeg: Float = 0.0f,
    val autoTilt: Boolean = false,
    val kSlope: Float = 1.12f,
    val leadGain: Float = 1.25f,
    val leadMax: Float = 0.90f,
    val breakPx: Float = 74.0f,
    val jUnhookPx: Float = 10.0f,
    val jSpanPx: Float = 36.0f,
    val pressureGain: Float = 0.0f,
    val cushionPxFar: Float = 105.0f,
    val cushionPxClose: Float = 235.0f,
    val cushionGain: Float = 2.35f,
    val headPxFar: Float = 165.0f,
    val headPxClose: Float = 350.0f,
    val brakeRatio: Float = 0.98f,
    val brakeMinOutPx: Float = 110.0f,
    val conePower: Float = 0.18f,
    val sustainDelayS: Float = 0.07f,
    val sustainUpClamp: Float = 4.40f,
    val sustainDownDamp: Float = 0.22f,
    val sustainXMicro: Float = 1.25f,
    val sustainXGain: Float = 2.50f,
    val sustainEscapePx: Float = 140f,
    val camGainLow: Float = 1.12f,
    val camYLow: Float = 1.12f,
    val camVMid: Float = 660f,
    val camEuroCutoff: Float = 7.0f,
    val camEuroBeta: Float = 0.35f,
    val gainYBase: Float = 3.50f,
    val gainYMax: Float = 7.20f,
    val velLowPx: Float = 40f,
    val velHighPx: Float = 680f,
    val targetDpi: Int = 480,
    val fps120: Boolean = false
)

data class EngineConfig(
    val enabled: Boolean = true,
    val mode: EngineMode = EngineMode.CUSTOM,
    val weaponPreset: WeaponPreset = WeaponPreset.SMG,
    val strafeMode: Boolean = true,
    val gMid: Float = 3.45f,
    val breakBoost: Float = 1.65f,
    val brakeGain: Float = 2.25f,
    val sustainUpGain: Float = 4.65f,
    val camGainHigh: Float = 1.34f,
    val downBoostMax: Float = 3.80f,
    val strafeXBoost: Float = 2.45f,
    val activeModules: Set<CustomModuleId> = setOf(
        CustomModuleId.SYNC_TANH,
        CustomModuleId.JDRAG_BULLET_SYNC,
        CustomModuleId.CAP_CORRIDOR,
        CustomModuleId.EURO_FILTER
    ),
    val syncSpeed: Float = 195f,
    val syncMotivity: Float = 1.24f,
    val syncSmooth: Float = 0.42f,
    val headLockStrength: Float = 0.18f,
    val headBandWidth: Float = 350f,
    val shotDelayMs: Float = 48f,
    val headHoldMs: Float = 135f,
    val jdragValleyBoost: Float = 1.28f,
    val driveCapMax: Float = 7.80f,
    val corridorXDamp: Float = 0.80f,
    val euroMinCutoff: Float = 11.5f,
    val euroBeta: Float = 0.58f,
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
        "sustain_delay_s" -> copy(daemon = daemon.copy(sustainDelayS = value.coerceIn(0.04f, 0.80f)))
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
        "sc_speed_pxs" -> copy(steadyClimb = steadyClimb.copy(speedPxS = value.toInt().coerceIn(60, 750)))
        "sc_duration_ms" -> copy(steadyClimb = steadyClimb.copy(durationMs = value.toInt().coerceIn(150, 1400)))
        "sc_delay_ms" -> copy(steadyClimb = steadyClimb.copy(delayMs = value.toInt().coerceIn(30, 400)))
        "sc_decel_pxs" -> copy(steadyClimb = steadyClimb.copy(decelTriggerPxS = value.toInt().coerceIn(0, 1000)))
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
            gMid = 3.45f,
            breakBoost = 1.65f,
            brakeGain = 2.25f,
            sustainUpGain = 4.65f,
            camGainHigh = 1.34f,
            downBoostMax = 3.80f,
            strafeXBoost = 2.45f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.CAP_CORRIDOR,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 195f,
            syncMotivity = 1.24f,
            syncSmooth = 0.42f,
            headBandWidth = 350f,
            driveCapMax = 7.80f,
            corridorXDamp = 0.80f,
            euroMinCutoff = 11.5f,
            euroBeta = 0.58f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.95f,
                gainYDown = 2.85f,
                optDriveCap = true,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.12f,
                leadGain = 1.25f,
                leadMax = 0.90f,
                breakPx = 74.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 105.0f,
                cushionPxClose = 235.0f,
                cushionGain = 2.35f,
                headPxFar = 165.0f,
                headPxClose = 350.0f,
                brakeRatio = 0.98f,
                brakeMinOutPx = 110.0f,
                conePower = 0.18f,
                sustainDelayS = 0.07f,
                sustainUpClamp = 4.40f,
                sustainDownDamp = 0.22f,
                sustainXMicro = 1.25f,
                sustainXGain = 2.50f,
                sustainEscapePx = 140f,
                camGainLow = 1.12f,
                camYLow = 1.12f,
                camVMid = 660f,
                camEuroCutoff = 7.0f,
                camEuroBeta = 0.35f,
                gainYBase = 3.50f,
                gainYMax = 7.20f,
                velLowPx = 40f,
                velHighPx = 680f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.SCOPE_2X_4X -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 3.25f,
            breakBoost = 1.75f,
            brakeGain = 2.15f,
            sustainUpGain = 4.40f,
            camGainHigh = 1.34f,
            downBoostMax = 3.70f,
            strafeXBoost = 2.30f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.CAP_CORRIDOR,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 210f,
            syncMotivity = 1.26f,
            syncSmooth = 0.42f,
            headBandWidth = 345f,
            driveCapMax = 7.50f,
            corridorXDamp = 0.78f,
            euroMinCutoff = 11.0f,
            euroBeta = 0.55f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.85f,
                gainYDown = 2.80f,
                optDriveCap = true,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.14f,
                leadGain = 1.22f,
                leadMax = 0.88f,
                breakPx = 76.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 110.0f,
                cushionPxClose = 240.0f,
                cushionGain = 2.25f,
                headPxFar = 165.0f,
                headPxClose = 345.0f,
                brakeRatio = 0.96f,
                brakeMinOutPx = 115.0f,
                conePower = 0.20f,
                sustainDelayS = 0.08f,
                sustainUpClamp = 4.10f,
                sustainDownDamp = 0.24f,
                sustainXMicro = 1.20f,
                sustainXGain = 2.35f,
                sustainEscapePx = 145f,
                camGainLow = 1.10f,
                camYLow = 1.10f,
                camVMid = 660f,
                camEuroCutoff = 7.0f,
                camEuroBeta = 0.35f,
                gainYBase = 3.30f,
                gainYMax = 6.80f,
                velLowPx = 45f,
                velHighPx = 720f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.MOVING_ALLROUND -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 1.48f,
            breakBoost = 0.92f,
            brakeGain = 1.02f,
            sustainUpGain = 1.98f,
            camGainHigh = 1.30f,
            downBoostMax = 3.20f,
            strafeXBoost = 1.68f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.CAP_CORRIDOR,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 620f,
            syncMotivity = 1.68f,
            syncSmooth = 0.48f,
            headBandWidth = 240f,
            driveCapMax = 3.90f,
            corridorXDamp = 0.68f,
            euroMinCutoff = 7.5f,
            euroBeta = 0.34f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.24f,
                gainYDown = 2.45f,
                optDriveCap = true,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.45f,
                leadGain = 0.78f,
                leadMax = 0.45f,
                breakPx = 48.0f,
                jUnhookPx = 8.0f,
                jSpanPx = 30.0f,
                cushionPxFar = 72.0f,
                cushionPxClose = 165.0f,
                cushionGain = 0.92f,
                headPxFar = 105.0f,
                headPxClose = 240.0f,
                brakeRatio = 0.90f,
                brakeMinOutPx = 68.0f,
                conePower = 0.38f,
                sustainDelayS = 0.28f,
                sustainUpClamp = 1.35f,
                sustainDownDamp = 0.35f,
                sustainXMicro = 0.96f,
                sustainXGain = 1.62f,
                sustainEscapePx = 220f,
                gainYBase = 1.48f,
                gainYMax = 2.75f,
                velLowPx = 160f,
                velHighPx = 1050f,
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
            gMid = 1.62f,
            breakBoost = 1.18f,
            brakeGain = 0.96f,
            sustainUpGain = 1.90f,
            camGainHigh = 1.36f,
            downBoostMax = 3.40f,
            strafeXBoost = 1.65f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 580f,
            syncMotivity = 1.72f,
            headBandWidth = 220f,
            driveCapMax = 4.20f,
            corridorXDamp = 0.65f,
            euroMinCutoff = 8.5f,
            euroBeta = 0.40f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.25f,
                gainYDown = 2.55f,
                optDriveCap = true,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.50f,
                leadGain = 0.88f,
                leadMax = 0.55f,
                breakPx = 54.0f,
                jUnhookPx = 14.0f,
                jSpanPx = 38.0f,
                cushionPxFar = 80.0f,
                cushionPxClose = 180.0f,
                cushionGain = 0.95f,
                headPxFar = 110.0f,
                headPxClose = 220.0f,
                brakeRatio = 0.88f,
                brakeMinOutPx = 72.0f,
                conePower = 0.35f,
                sustainDelayS = 0.25f,
                sustainUpClamp = 1.30f,
                sustainDownDamp = 0.40f,
                sustainXMicro = 0.92f,
                sustainXGain = 1.55f,
                sustainEscapePx = 200f,
                gainYBase = 1.62f,
                gainYMax = 3.10f,
                velLowPx = 140f,
                velHighPx = 980f,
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
            downBoostMax = 2.80f,
            strafeXBoost = 1.38f,
            activeModules = emptySet(),
            syncSpeed = 760f,
            syncMotivity = 1.48f,
            syncSmooth = 0.50f,
            headBandWidth = 195f,
            driveCapMax = 3.20f,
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
                gainYDown = 2.10f,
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
                sustainEscapePx = 420f,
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
            gMid = 2.95f,
            brakeGain = 1.95f,
            sustainUpGain = 3.85f,
            syncSpeed = 215f,
            syncMotivity = 1.28f,
            driveCapMax = 6.80f,
            daemon = config.daemon.copy(
                gainYBase = 2.95f,
                gainYMax = 6.20f,
                cushionGain = 2.00f,
                sustainDelayS = 0.08f,
                sustainUpClamp = 3.70f,
                sustainDownDamp = 0.26f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 190,
                durationMs = 460,
                delayMs = 90,
                decelTriggerPxS = 240
            )
        )
        SteadySprayTier.CAN_BANG -> config.copy(
            gMid = 3.45f,
            brakeGain = 2.25f,
            sustainUpGain = 4.65f,
            syncSpeed = 195f,
            syncMotivity = 1.24f,
            driveCapMax = 7.80f,
            daemon = config.daemon.copy(
                gainYBase = 3.50f,
                gainYMax = 7.20f,
                cushionGain = 2.35f,
                sustainDelayS = 0.07f,
                sustainUpClamp = 4.40f,
                sustainDownDamp = 0.22f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 240,
                durationMs = 520,
                delayMs = 85,
                decelTriggerPxS = 280
            )
        )
        SteadySprayTier.SIEU_MANH -> config.copy(
            gMid = 4.05f,
            brakeGain = 2.65f,
            sustainUpGain = 5.50f,
            syncSpeed = 175f,
            syncMotivity = 1.20f,
            driveCapMax = 8.80f,
            daemon = config.daemon.copy(
                gainYBase = 4.05f,
                gainYMax = 8.20f,
                cushionGain = 2.75f,
                sustainDelayS = 0.06f,
                sustainUpClamp = 5.10f,
                sustainDownDamp = 0.18f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 300,
                durationMs = 600,
                delayMs = 75,
                decelTriggerPxS = 340
            )
        )
    }
}

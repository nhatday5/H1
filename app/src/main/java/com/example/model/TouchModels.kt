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
    SCOPE_2X_4X(
        key = "scope_2x_4x",
        label = "Ống Ngắm 2X/4X Siêu Nhẹ",
        badge = "Bù nặng 3.5x · Phá ngực F1",
        shortDesc = "Nâng mạnh nền 2.85x, đệm 1.42x, sấy 2.35x, trần 5.40x & cone 0.22 — kéo ống ngắm nhẹ tay, viên 1 ăn đầu"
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
        shortDesc = "Giữ chuẩn 13:57 nhưng mở khóa sustain_down_damp 1.15x & down_boost 2.80x để đặt keo mượt"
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
            description = "Hệ số nhân cơ bản của auto_touch_accel (bắn thường 1.3–1.6x, ống ngắm 2X/4X 2.6–3.4x).",
            defaultValue = 2.85f,
            minValue = 0.50f,
            defaultMax = 4.20f,
            hardMax = 6.50f,
            step = 0.05f
        ),
        SliderSpec(
            key = "break_boost",
            label = "Bật tâm phá ngực (break_boost)",
            description = "Lực cộng ban đầu trong quãng break_px giúp tâm thoát khỏi nam châm ngực.",
            defaultValue = 1.75f,
            minValue = 0.00f,
            defaultMax = 2.80f,
            hardMax = 4.50f,
            step = 0.05f
        ),
        SliderSpec(
            key = "brake_gain",
            label = "Hãm vùng đầu (brake_gain)",
            description = "Hệ số khi chạm vùng đầu head_px (giữ >= 1.15x cho ống ngắm để kéo lên mặt không bị ì).",
            defaultValue = 1.32f,
            minValue = 0.30f,
            defaultMax = 2.20f,
            hardMax = 3.50f,
            step = 0.02f
        ),
        SliderSpec(
            key = "sustain_up_gain",
            label = "Giữ kéo sấy Pha 3 (sustain_up_gain)",
            description = "Lực kéo tiếp sức cho các viên 2–4 khi sấy hoặc địch đang di chuyển.",
            defaultValue = 2.95f,
            minValue = 0.60f,
            defaultMax = 4.20f,
            hardMax = 6.50f,
            step = 0.05f
        ),
        SliderSpec(
            key = "cam_gain_high",
            label = "Xoay cam nhanh (cam_gain_high)",
            description = "Độ nhạy khi xoay camera tốc độ cao ngoài vùng nút bắn.",
            defaultValue = 1.32f,
            minValue = 0.60f,
            defaultMax = 2.20f,
            hardMax = 5.00f,
            step = 0.02f
        ),
        SliderSpec(
            key = "down_boost_max",
            label = "Trần kéo keo xuống (down_boost_max)",
            description = "Trần lực kéo xuống đặt bom keo trong daemon (gốc 1.60x → 3.40x siêu nhạy).",
            defaultValue = 3.40f,
            minValue = 1.00f,
            defaultMax = 4.50f,
            hardMax = 6.50f,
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
        label = "Tốc độ đồng bộ (sync_speed)",
        description = "Điểm trục trung tâm v_sync của đường cong đối xứng logarit.",
        unit = "px/s",
        defaultValue = 760f,
        minValue = 300f,
        defaultMax = 1400f,
        hardMax = 2200f,
        step = 20f,
        decimals = 0
    )

    val syncMotivitySpec = SliderSpec(
        key = "sync_motivity",
        label = "Biên độ Motivity (sync_motivity)",
        description = "Tỷ lệ biến thiên mượt từ 1/motivity (chậm) đến motivity (nhanh).",
        defaultValue = 1.48f,
        minValue = 1.10f,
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
        description = "Khống chế trần Gain tối đa của daemon (ống ngắm 2X/4X nên mở 5.8–7.0x để vuốt nhẹ tay).",
        defaultValue = 6.20f,
        minValue = 1.60f,
        defaultMax = 7.20f,
        hardMax = 10.00f,
        step = 0.05f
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

    // Real /data/adb/auto_touch_accel daemon critical sliders (directly fix heavy scope, moving targets & slow gloo)
    val daemonGainYMaxSpec = SliderSpec(
        key = "gain_y_max",
        label = "Trần lực kéo Y daemon (gain_y_max)",
        description = "Mặc định gốc bị khóa 1.55x gây nặng tâm; mở 4.8x–6.2x cho ống ngắm 2X/4X siêu nhẹ.",
        defaultValue = 5.40f,
        minValue = 1.20f,
        defaultMax = 6.80f,
        hardMax = 9.50f,
        step = 0.05f
    )

    val daemonBreakPxSpec = SliderSpec(
        key = "break_px",
        label = "Quãng bung phá ngực (break_px)",
        description = "Quãng kéo giữ lực break_boost để vượt qua nam châm ngực trước khi giảm tốc.",
        unit = "px",
        defaultValue = 76f,
        minValue = 16f,
        defaultMax = 140f,
        hardMax = 200f,
        step = 2f,
        decimals = 0
    )

    val daemonLeadGainSpec = SliderSpec(
        key = "lead_gain",
        label = "Bù pha khởi kéo sớm (lead_gain)",
        description = "Đẩy lực ngay những ms đầu của cú kéo (1.20x giúp viên 1 rời ngực cực nhanh).",
        unit = "",
        defaultValue = 1.20f,
        minValue = 0.00f,
        defaultMax = 2.00f,
        hardMax = 3.00f,
        step = 0.05f
    )

    val daemonCushionGainSpec = SliderSpec(
        key = "cushion_gain",
        label = "Lực đệm giữa ngực→đầu (cushion_gain)",
        description = "THỦ PHẠM GÂY NẶNG GỐC (0.46x)! Nâng 1.30x–1.60x để ống ngắm trượt lên đầu cực nhẹ.",
        defaultValue = 1.42f,
        minValue = 0.35f,
        defaultMax = 2.40f,
        hardMax = 3.60f,
        step = 0.02f
    )

    val daemonSustainUpClampSpec = SliderSpec(
        key = "sustain_up_clamp",
        label = "Trần sấy viên 2–4 (sustain_up_clamp)",
        description = "THỦ PHẠM NẶNG VIÊN SAU (gốc 0.68x)! Nâng 2.00x–2.80x để sấy ống ngắm kéo lên đầu mượt.",
        defaultValue = 2.35f,
        minValue = 0.50f,
        defaultMax = 3.60f,
        hardMax = 5.50f,
        step = 0.05f
    )

    val daemonConePowerSpec = SliderSpec(
        key = "cone_power",
        label = "Giảm phạt góc kéo chéo (cone_power)",
        description = "Gốc 1.60 làm sụt 60% lực Y khi kéo chéo địch chạy! Hạ 0.18–0.35 để bám chéo cực ngọt.",
        unit = "",
        defaultValue = 0.22f,
        minValue = 0.10f,
        defaultMax = 1.80f,
        hardMax = 2.50f,
        step = 0.02f
    )

    val daemonSustainXGainSpec = SliderSpec(
        key = "sustain_x_gain",
        label = "Lực lia ngang khi sấy (sustain_x_gain)",
        description = "Tăng độ bám ngang X lúc sấy địch đang chạy (2.20x bám dính đầu khi bật ngắm).",
        defaultValue = 2.20f,
        minValue = 0.80f,
        defaultMax = 3.40f,
        hardMax = 5.00f,
        step = 0.05f
    )

    val daemonSustainDownDampSpec = SliderSpec(
        key = "sustain_down_damp",
        label = "Mở khóa kéo keo sau bắn (sustain_down_damp)",
        description = "THỦ PHẠM KÉO KEO CHẬM (gốc 0.45x cắt mất nửa tốc)! Nâng 1.25x–1.80x kéo cực nhạy.",
        defaultValue = 1.45f,
        minValue = 0.40f,
        defaultMax = 2.40f,
        hardMax = 3.60f,
        step = 0.05f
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

    val quickScopeSpecs: List<SliderSpec> = listOf(
        qsDelayMsSpec,
        qsHoldMsSpec,
        qsTriggerPxSpec,
        qsCooldownMsSpec
    )

    val daemonCriticalSpecs: List<SliderSpec> = listOf(
        daemonGainYMaxSpec,
        daemonCushionGainSpec,
        daemonSustainUpClampSpec,
        daemonConePowerSpec,
        daemonSustainXGainSpec,
        daemonLeadGainSpec,
        daemonBreakPxSpec,
        daemonSustainDownDampSpec,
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

    val allSpecs: List<SliderSpec> = coreSpecs + daemonCriticalSpecs + quickScopeSpecs + scopeSpecs + listOf(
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
 * Exact 1:1 mirror of all additional real keys parsed by /data/adb/auto_touch_accel & 98-auto-dpi.sh (write_tconf).
 */
data class DaemonSyncConfig(
    val activePreset: DaemonCombatPreset = DaemonCombatPreset.SCOPE_2X_4X,
    val zoneXMin: Float = 0.45f,
    val gainX: Float = 1.80f,
    val gainYDown: Float = 2.75f,
    val optDriveCap: Boolean = true,
    val optSoftBrake: Boolean = false,
    val optVelCorridor: Boolean = false,
    val tiltDeg: Float = 0.0f,
    val autoTilt: Boolean = false,
    val kSlope: Float = 1.65f,
    val leadGain: Float = 1.20f,
    val leadMax: Float = 0.85f,
    val breakPx: Float = 76.0f,
    val jUnhookPx: Float = 10.0f,
    val jSpanPx: Float = 36.0f,
    val pressureGain: Float = 0.0f,
    val cushionPxFar: Float = 110.0f,
    val cushionPxClose: Float = 240.0f,
    val cushionGain: Float = 1.42f,
    val headPxFar: Float = 165.0f,
    val headPxClose: Float = 340.0f,
    val brakeRatio: Float = 0.94f,
    val brakeMinOutPx: Float = 115.0f,
    val conePower: Float = 0.22f,
    val sustainDelayS: Float = 0.38f,
    val sustainUpClamp: Float = 2.35f,
    val sustainDownDamp: Float = 1.45f,
    val sustainXMicro: Float = 1.15f,
    val sustainXGain: Float = 2.20f,
    val sustainEscapePx: Float = 150f,
    val camGainLow: Float = 1.10f,
    val camYLow: Float = 1.10f,
    val camVMid: Float = 660f,
    val camEuroCutoff: Float = 7.0f,
    val camEuroBeta: Float = 0.35f,
    val gainYBase: Float = 2.85f,
    val gainYMax: Float = 5.40f,
    val velLowPx: Float = 100f,
    val velHighPx: Float = 820f,
    val targetDpi: Int = 480,
    val fps120: Boolean = false
)

data class EngineConfig(
    val enabled: Boolean = true,
    val mode: EngineMode = EngineMode.CUSTOM,
    val weaponPreset: WeaponPreset = WeaponPreset.AR,
    val strafeMode: Boolean = true,
    val gMid: Float = 2.85f,
    val breakBoost: Float = 1.75f,
    val brakeGain: Float = 1.32f,
    val sustainUpGain: Float = 2.95f,
    val camGainHigh: Float = 1.34f,
    val downBoostMax: Float = 3.55f,
    val strafeXBoost: Float = 2.15f,
    val activeModules: Set<CustomModuleId> = setOf(
        CustomModuleId.SYNC_TANH,
        CustomModuleId.JDRAG_BULLET_SYNC,
        CustomModuleId.CAP_CORRIDOR,
        CustomModuleId.EURO_FILTER
    ),
    val syncSpeed: Float = 440f,
    val syncMotivity: Float = 2.10f,
    val syncSmooth: Float = 0.42f,
    val headLockStrength: Float = 0.20f,
    val headBandWidth: Float = 340f,
    val shotDelayMs: Float = 65f,
    val headHoldMs: Float = 150f,
    val jdragValleyBoost: Float = 1.36f,
    val driveCapMax: Float = 6.20f,
    val corridorXDamp: Float = 0.78f,
    val euroMinCutoff: Float = 11.0f,
    val euroBeta: Float = 0.55f,
    val fireZone: FireZoneConfig = FireZoneConfig(),
    val scopeConfig: ScopeModeConfig = ScopeModeConfig(),
    val gestureGate: GestureGateConfig = GestureGateConfig(),
    val daemon: DaemonSyncConfig = DaemonSyncConfig(),
    val quickScope: QuickScopeMacroConfig = QuickScopeMacroConfig()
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
        "sustain_up_clamp" -> copy(daemon = daemon.copy(sustainUpClamp = value))
        "cone_power" -> copy(daemon = daemon.copy(conePower = value))
        "sustain_x_gain" -> copy(daemon = daemon.copy(sustainXGain = value))
        "sustain_down_damp" -> copy(daemon = daemon.copy(sustainDownDamp = value))
        "gain_y_down" -> copy(daemon = daemon.copy(gainYDown = value))
        "j_unhook_px" -> copy(daemon = daemon.copy(jUnhookPx = value))
        "qs_delay_ms" -> copy(quickScope = quickScope.copy(triggerDelayMs = value.toInt().coerceIn(0, 120)))
        "qs_hold_ms" -> copy(quickScope = quickScope.copy(tapHoldMs = value.toInt().coerceIn(6, 80)))
        "qs_trigger_px" -> copy(quickScope = quickScope.copy(triggerDragPx = value.toInt().coerceIn(0, 48)))
        "qs_cooldown_ms" -> copy(quickScope = quickScope.copy(cooldownMs = value.toInt().coerceIn(80, 800)))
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
    val accentTheme: AccentTheme = AccentTheme.AMBER,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.NAVY,
    val compactSliders: Boolean = false,
    val showCommandLog: Boolean = true,
    val showDefaultHudBackground: Boolean = true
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
        preserveDpi: Int = 480,
        preserveFps120: Boolean = false
    ): EngineConfig = when (preset) {
        DaemonCombatPreset.SCOPE_2X_4X -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 2.85f,
            breakBoost = 1.75f,
            brakeGain = 1.32f,
            sustainUpGain = 2.95f,
            camGainHigh = 1.34f,
            downBoostMax = 3.55f,
            strafeXBoost = 2.15f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.CAP_CORRIDOR,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 440f,
            syncMotivity = 2.10f,
            syncSmooth = 0.42f,
            headBandWidth = 340f,
            driveCapMax = 6.20f,
            corridorXDamp = 0.78f,
            euroMinCutoff = 11.0f,
            euroBeta = 0.55f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            quickScope = preserveQuickScope,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                gainX = 1.80f,
                gainYDown = 2.75f,
                optDriveCap = true,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.65f,
                leadGain = 1.20f,
                leadMax = 0.85f,
                breakPx = 76.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 110.0f,
                cushionPxClose = 240.0f,
                cushionGain = 1.42f,
                headPxFar = 165.0f,
                headPxClose = 340.0f,
                brakeRatio = 0.94f,
                brakeMinOutPx = 115.0f,
                conePower = 0.22f,
                sustainDelayS = 0.38f,
                sustainUpClamp = 2.35f,
                sustainDownDamp = 1.45f,
                sustainXMicro = 1.15f,
                sustainXGain = 2.20f,
                sustainEscapePx = 150f,
                camGainLow = 1.10f,
                camYLow = 1.10f,
                camVMid = 660f,
                camEuroCutoff = 7.0f,
                camEuroBeta = 0.35f,
                gainYBase = 2.85f,
                gainYMax = 5.40f,
                velLowPx = 100f,
                velHighPx = 820f,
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
            daemon = DaemonSyncConfig(
                activePreset = preset,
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
                sustainDownDamp = 1.30f,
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
            daemon = DaemonSyncConfig(
                activePreset = preset,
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
                sustainDownDamp = 1.35f,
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
            daemon = DaemonSyncConfig(
                activePreset = preset,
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
                sustainDownDamp = 1.15f,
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
}

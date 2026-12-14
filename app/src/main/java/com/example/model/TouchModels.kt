package com.example.model

enum class EngineMode(val key: String, val label: String) {
    CORE("core", "Bản Chính"),
    CUSTOM("custom", "Tự Build")
}

enum class AccentTheme(val key: String, val label: String, val hex: Long) {
    INDIGO("indigo", "Neon Indigo", 0xFF6C63FF),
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
        label = "Tiểu Liên Siêu Nhạy",
        badge = "Hyper v8 · Tầm Gần + Sấy 26x",
        shortDesc = "Nền 9.6x · Sấy viên 2+: 26.0x · Đệm 18.5x · Trần 45x · Keo xuống 15.5x/24x · Macro 1350 px/s · Bật Kéo Tầm Gần"
    ),
    SCOPE_2X_4X(
        key = "scope_2x_4x",
        label = "Ống Ngắm 2X/4X Siêu Nhạy",
        badge = "Hyper v8 · Ngắm 7.2x + Sấy 23x",
        shortDesc = "Nền 8.8x · Đệm 16.5x · Sấy 23.0x · Trần 40x · Ngắm 2X phá ngực +110px · Keo 15.5x/24x"
    ),
    MOVING_ALLROUND(
        key = "moving_allround",
        label = "Toàn Diện · Địch Chạy Nhanh",
        badge = "Hyper v8 · Thẳng + Chéo 4.1x",
        shortDesc = "Bám địch chạy tốc độ cao (Strafe X 4.1x · Sấy X 4.3x), kéo chéo không tụt lực Y + kéo tầm gần chống xung đột"
    ),
    SHOTGUN_JDRAG(
        key = "shotgun_jdrag",
        label = "Shotgun · Tầm Gần & J-Drag",
        badge = "Hyper v8 · One-Tap Cận Chiến",
        shortDesc = "Bật mạnh Kéo Tầm Gần (2.35x · +44px phá ngực) + móc đáy chữ J 14px không chồng xung cho M1887/M1014"
    ),
    STOCK_1357(
        key = "stock_1357",
        label = "Gốc 13:57 Nâng Nhạy",
        badge = "Core nhạy vừa + Keo nhanh",
        shortDesc = "Giữ cấu trúc Core 13:57 ổn định nhưng nâng nhạy tổng và kéo keo xuống 11.0x/18.0x"
    )
}

enum class SteadySprayTier(
    val key: String,
    val label: String,
    val desc: String
) {
    DAM(
        key = "dam",
        label = "Nhạy Cao",
        desc = "Đủ nhẹ mượt dễ kiểm soát (nền 7.2x · sấy 18.0x · đệm 13.0x · keo 11.5x/18x · macro 980 px/s)"
    ),
    CAN_BANG(
        key = "can_bang",
        label = "Siêu Nhạy",
        desc = "Hyper v8 chuẩn (nền 9.6x · sấy 26.0x · đệm 18.5x · keo 15.5x/24x · macro 1350 px/s)"
    ),
    SIEU_MANH(
        key = "sieu_manh",
        label = "Cực Đại MAX",
        desc = "Độ nhạy bùng nổ tối đa (nền 13.5x · sấy 36.0x · đệm 26.0x · keo 22.0x/34x · macro 1950 px/s)"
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
    VUA_TAY("vua_tay", "Vừa Tay", 1.75f, 1.30f, 28f, 56f, 290f, 0.90f),
    MANH("manh", "Chuẩn Đầu F1", 2.25f, 1.58f, 44f, 68f, 240f, 0.87f),
    CUC_DAI("cuc_dai", "Phá Ngực MAX", 2.95f, 2.05f, 62f, 80f, 200f, 0.83f)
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
        shortDesc = "Phá ngực F1 (+135px) · Nền 8.20x · Viên 2+ siêu nhạy 14.50x · Ngân sách 680px",
        stictionKickPx = 135f,
        subLinearExp = 0.60f,
        derivKick = 0.88f,
        headBudgetPx = 680f,
        baseGain = 8.20f,
        breakBoost = 3.10f,
        headBrake = 1.45f,
        afterCap = 14.50f,
        breakPx = 74f,
        xRailDamp = 0.48f,
        movingTrackX = 1.65f,
        diagYComp = 0.58f
    ),
    MID(
        key = "mid",
        label = "Tầm Trung",
        shortDesc = "Phá ngực F1 (+110px) · Nền 7.20x · Viên 2+ nhẹ bẫng 12.00x · Bám X 1.52x",
        stictionKickPx = 110f,
        subLinearExp = 0.64f,
        derivKick = 0.78f,
        headBudgetPx = 580f,
        baseGain = 7.20f,
        breakBoost = 2.80f,
        headBrake = 1.35f,
        afterCap = 12.00f,
        breakPx = 62f,
        xRailDamp = 0.50f,
        movingTrackX = 1.52f,
        diagYComp = 0.54f
    ),
    FAR(
        key = "far",
        label = "Tầm Xa",
        shortDesc = "Tầm xa nhạy mượt · Phá ngực F1 (+82px) · Nền 5.60x · Viên 2+ 8.80x · Bám X 1.35x",
        stictionKickPx = 82f,
        subLinearExp = 0.68f,
        derivKick = 0.64f,
        headBudgetPx = 430f,
        baseGain = 5.60f,
        breakBoost = 2.40f,
        headBrake = 1.20f,
        afterCap = 8.80f,
        breakPx = 48f,
        xRailDamp = 0.44f,
        movingTrackX = 1.35f,
        diagYComp = 0.48f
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
            description = "Hệ số nhân cơ bản của auto_touch_accel (Hyper v8: 7.2–14.0x, mở trần tới 35x; quá đầu thì hạ xuống).",
            defaultValue = 9.60f,
            minValue = 0.50f,
            defaultMax = 20.00f,
            hardMax = 35.00f,
            step = 0.10f
        ),
        SliderSpec(
            key = "break_boost",
            label = "Bật tâm phá ngực (break_boost)",
            description = "Lực cộng viên 1 trong quãng break_px. Hyper v8 mặc định 1.75x (mở tới 8.0x) phá dính ngực tức thì.",
            defaultValue = 1.75f,
            minValue = 0.00f,
            defaultMax = 5.00f,
            hardMax = 8.00f,
            step = 0.05f
        ),
        SliderSpec(
            key = "brake_gain",
            label = "Giữ lực vùng đầu (brake_gain)",
            description = "Đẩy cao 13.0–26.0x (mở tới 50x) để xóa sạch phanh khựng khi kéo liên hoàn từ viên 2 trở đi.",
            defaultValue = 17.50f,
            minValue = 0.30f,
            defaultMax = 32.00f,
            hardMax = 50.00f,
            step = 0.20f
        ),
        SliderSpec(
            key = "sustain_up_gain",
            label = "Lực kéo viên 2–15 (sustain_up_gain)",
            description = "Lực đẩy chính từ viên số 2 trở đi (Hyper v8: 26.0x cực nhẹ tay, mở trần tới 65x).",
            defaultValue = 26.00f,
            minValue = 0.60f,
            defaultMax = 42.00f,
            hardMax = 65.00f,
            step = 0.25f
        ),
        SliderSpec(
            key = "cam_gain_high",
            label = "Xoay cam nhanh (cam_gain_high)",
            description = "Độ nhạy khi xoay camera tốc độ cao ngoài vùng nút bắn (Hyper v8: 2.15x, mở tới 8.0x).",
            defaultValue = 2.15f,
            minValue = 0.60f,
            defaultMax = 4.50f,
            hardMax = 8.00f,
            step = 0.05f
        ),
        SliderSpec(
            key = "down_boost_max",
            label = "Trần kéo keo xuống (down_boost_max)",
            description = "Lực kéo xuống tối đa đặt bom keo (Hyper v8: 24.0x siêu nhanh, mở trần tới 65x).",
            defaultValue = 24.00f,
            minValue = 1.00f,
            defaultMax = 42.00f,
            hardMax = 65.00f,
            step = 0.25f
        )
    )

    val strafeSpec = SliderSpec(
        key = "strafe_x_boost",
        label = "Bù kéo ngang X (strafe_x_boost)",
        description = "Tăng độ bám ngang cực nhạy theo hướng chạy khi kéo chéo địch di chuyển (Hyper v8: 4.10x, trần 10x).",
        defaultValue = 4.10f,
        minValue = 1.00f,
        defaultMax = 6.50f,
        hardMax = 10.00f,
        step = 0.05f
    )

    // Turbo Gloo Reversal multiplier (zero-lag full torque)
    val glooReversalMultSpec = SliderSpec(
        key = "gloo_reversal_mult",
        label = "Hệ số bứt tốc keo (gloo_reversal_mult)",
        description = "Nhân tức thì ngay mẫu đảo chiều đầu tiên khi vừa bắn xong chưa nhả tay (Hyper v8: 4.20x, trần 12x).",
        defaultValue = 4.20f,
        minValue = 1.00f,
        defaultMax = 8.00f,
        hardMax = 12.00f,
        step = 0.10f
    )

    // Conflict-Free Close-Range First-Bullet Headshot Pull specs (Stribeck-Jerk F1)
    val crBoostMultSpec = SliderSpec(
        key = "cr_boost_mult",
        label = "Lực bứt tầm gần phá ngực (cr_boost_mult)",
        description = "Tăng lực hất mạnh ngay 0–68px đầu khi giao tranh tầm gần (tự tách 100% khỏi Ống ngắm 2X & Keo xuống).",
        defaultValue = 2.25f,
        minValue = 1.00f,
        defaultMax = 4.50f,
        hardMax = 6.50f,
        step = 0.05f
    )

    val crF1JerkBoostSpec = SliderSpec(
        key = "cr_f1_jerk_boost",
        label = "Xung giật Viên 1 tức thì (cr_f1_jerk_boost)",
        description = "Bắt gia tốc khởi kéo ngay khung hình đầu (0–45ms) để phá ma sát tĩnh dính ngực TRƯỚC khi viên 1 rời nòng!",
        defaultValue = 1.58f,
        minValue = 1.00f,
        defaultMax = 3.20f,
        hardMax = 5.00f,
        step = 0.05f
    )

    val crSnapKickPxSpec = SliderSpec(
        key = "cr_snap_kick_px",
        label = "Xung cộng thêm phá ngực F1 (cr_snap_kick_px)",
        description = "Cộng thêm lực đẩy bóng tức thì trong 25ms đầu để giật tâm rời ngực lên thẳng đầu ở cự ly 2–10m.",
        unit = "px",
        defaultValue = 44f,
        minValue = 0f,
        defaultMax = 120f,
        hardMax = 180f,
        step = 2f,
        decimals = 0
    )

    val crPunchPxSpec = SliderSpec(
        key = "cr_punch_px",
        label = "Quãng bung tầm gần (cr_punch_px)",
        description = "Cửa sổ kéo tầm gần (0..68px) rồi nhả êm bằng smoothstep sang lực sấy viên 2 — không khựng, không xung đột.",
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
        label = "Ngưỡng tốc tay nhận diện tầm gần (px/s)",
        description = "Vuốt chậm tầm xa (<240 px/s) giữ nguyên độ đầm; hất nhanh cận chiến (>=240 px/s) mở cổng Viên 1 tức thì.",
        unit = "px/s",
        defaultValue = 240f,
        minValue = 100f,
        defaultMax = 900f,
        hardMax = 1400f,
        step = 10f,
        decimals = 0
    )

    val crSettleDampSpec = SliderSpec(
        key = "cr_settle_damp",
        label = "Độ đầm hạ tâm lên đầu tầm gần (cr_settle_damp)",
        description = "Hãm êm nhẹ cuối quãng tầm gần giúp tâm đậu trúng đỉnh đầu thay vì bay vọt lên trời (0.87x tối ưu).",
        defaultValue = 0.87f,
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

    // Scope Headshot v6 (Hyper v8 boosted): Stribeck-Ballistic F1 Breakaway + Orthogonal Moving-Target Vector Tracking
    val scopeBaseGainSpec = SliderSpec(
        key = "scope_base_gain",
        label = "Lực nền ống ngắm (scope_base_gain)",
        description = "Bù trực tiếp độ nặng cố hữu của ống ngắm 2X/4X để vuốt siêu nhẹ tay (Hyper v8: 7.20x, trần 20x).",
        defaultValue = 7.20f,
        minValue = 1.50f,
        defaultMax = 14.00f,
        hardMax = 20.00f,
        step = 0.10f
    )

    val scopeBreakBoostSpec = SliderSpec(
        key = "scope_break_boost",
        label = "Hệ số phá ngực → đầu (scope_break_boost)",
        description = "Nhân xung Stribeck bung khỏi nam châm ngực ngay cửa sổ viên đạn đầu (Hyper v8: 2.80x, trần 8.0x).",
        defaultValue = 2.80f,
        minValue = 1.20f,
        defaultMax = 5.50f,
        hardMax = 8.00f,
        step = 0.05f
    )

    val scopeHeadBrakeSpec = SliderSpec(
        key = "scope_head_brake",
        label = "Tỷ lệ giữ lực viên 2+ ngắm (scope_head_brake)",
        description = "Mở cao 1.20–1.60x để viên 2–8 khi bật 2X kéo siêu nhẹ tay.",
        defaultValue = 1.35f,
        minValue = 0.35f,
        defaultMax = 2.40f,
        hardMax = 3.50f,
        step = 0.05f
    )

    val scopeAfterCapSpec = SliderSpec(
        key = "scope_after_cap",
        label = "Trần kéo viên 2+ ống ngắm (scope_after_cap)",
        description = "Mức trần lực trục Y từ viên 2 trở đi khi bật 2X (Hyper v8: 12.0x siêu nhẹ, trần 32x).",
        defaultValue = 12.00f,
        minValue = 1.00f,
        defaultMax = 22.00f,
        hardMax = 32.00f,
        step = 0.20f
    )

    val scopeBreakPxSpec = SliderSpec(
        key = "scope_break_px",
        label = "Quãng leo thoát ngực (scope_break_px)",
        description = "Quãng kéo tay chuẩn 1220p (~3.5mm = 62px) chuyển êm sang giữ đầu.",
        unit = "px",
        defaultValue = 62f,
        minValue = 24f,
        defaultMax = 130f,
        hardMax = 180f,
        step = 2f,
        decimals = 0
    )

    val scopeStictionKickSpec = SliderSpec(
        key = "scope_stiction_kick",
        label = "Xung đạn đạo phá ngực F1 (scope_stiction_kick)",
        description = "Xung cộng xả 75% trong 0–20ms đầu giúp viên 1 rời ngực chạm đầu ngay tức thì (Hyper v8: +110px).",
        unit = "px",
        defaultValue = 110f,
        minValue = 0f,
        defaultMax = 180f,
        hardMax = 260f,
        step = 2f,
        decimals = 0
    )

    val scopeSubLinearExpSpec = SliderSpec(
        key = "scope_sublinear_exp",
        label = "Lũy thừa nhạy vi chạm |Δy|^p (scope_sublinear_exp)",
        description = "p ≈ 0.64 khuếch đại cú nhích nhỏ 1–4px đầu tiên để viên 1 thoát ngực cực nhạy.",
        unit = "",
        defaultValue = 0.64f,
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
        defaultValue = 0.78f,
        minValue = 0.00f,
        defaultMax = 2.00f,
        hardMax = 3.50f,
        step = 0.05f
    )

    val scopeHeadBudgetSpec = SliderSpec(
        key = "scope_head_budget_px",
        label = "Ngân sách quãng lên đầu (scope_head_budget_px)",
        description = "Tổng quãng đầu ra trục Y đủ đưa tâm lên đúng tầm đầu rồi chuyển êm sang giữ đầu.",
        unit = "px",
        defaultValue = 580f,
        minValue = 120f,
        defaultMax = 800f,
        hardMax = 1100f,
        step = 10f,
        decimals = 0
    )

    val scopeXRailSpec = SliderSpec(
        key = "scope_x_rail",
        label = "Khóa rung trục X khi kéo thẳng (scope_x_rail)",
        description = "Chỉ ghìm rung khi vuốt thẳng <9° & chậm ngang; tự mở khóa tức thì khi địch chạy.",
        defaultValue = 0.50f,
        minValue = 0.25f,
        defaultMax = 0.95f,
        hardMax = 1.00f,
        step = 0.02f
    )

    val scopeMovingXSpec = SliderSpec(
        key = "scope_moving_x",
        label = "Bám ngang địch di chuyển (scope_moving_x)",
        description = "Mở khóa lực bám trục X + bù cua vòng cung khi địch chạy ngang/chéo (Hyper v8: 1.52x, trần 4.0x).",
        defaultValue = 1.52f,
        minValue = 0.60f,
        defaultMax = 2.60f,
        hardMax = 4.00f,
        step = 0.04f
    )

    val scopeDiagYCompSpec = SliderSpec(
        key = "scope_diag_y_comp",
        label = "Bù nâng đầu khi kéo chéo (scope_diag_y_comp)",
        description = "Chống sụt lực trục Y theo cos(θ) để vuốt chéo theo địch chạy vẫn lên đầu ngọt.",
        unit = "",
        defaultValue = 0.54f,
        minValue = 0.00f,
        defaultMax = 0.95f,
        hardMax = 1.00f,
        step = 0.05f
    )

    // Consolidated 5 Module Specs
    val syncSpeedSpec = SliderSpec(
        key = "sync_speed",
        label = "Ngưỡng tốc độ cao nguyên (v_mid)",
        description = "Hạ cực thấp 40–90 px/s để ngay cả khi ngón cái kéo cực chậm ở viên 2–15 vẫn ở tầng lực cực đại!",
        unit = "px/s",
        defaultValue = 65f,
        minValue = 35f,
        defaultMax = 1400f,
        hardMax = 2200f,
        step = 5f,
        decimals = 0
    )

    val syncMotivitySpec = SliderSpec(
        key = "sync_motivity",
        label = "Biên độ đẩy lực tầng cao (motivity)",
        description = "Kết hợp v_mid=65 px/s, motivity 2.15x (trần 6.0x) nhân bật lực tầng cao siêu nhạy ngay khi kéo chậm.",
        defaultValue = 2.15f,
        minValue = 1.08f,
        defaultMax = 4.00f,
        hardMax = 6.00f,
        step = 0.05f
    )

    val syncSmoothSpec = SliderSpec(
        key = "sync_smooth",
        label = "Độ mượt đuôi tanh (sync_smooth)",
        description = "0.28–0.50 là chuẩn tanh RawAccel; thấp hơn giúp bứt nhạy nhanh hơn.",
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
        description = "Hợp nhất lực phanh giảm tốc (dv/dt<0) + dải nhớt Gaussian trục Y.",
        unit = "",
        defaultValue = 0.12f,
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
        defaultValue = 980f,
        minValue = 90f,
        defaultMax = 1200f,
        hardMax = 1600f,
        step = 10f,
        decimals = 0
    )

    val shotDelayMsSpec = SliderSpec(
        key = "shot_delay_ms",
        label = "Cửa sổ ra đạn viên 1 (shot_delay_ms)",
        description = "Thời gian tung xung bật tâm đầu khớp lúc viên 1 rời nòng.",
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
        description = "Tăng lực bật khi kéo xuống/chéo lấy đà rồi móc ngược lên đầu (hòa hợp không chồng xung với Kéo Tầm Gần).",
        defaultValue = 1.55f,
        minValue = 1.00f,
        defaultMax = 2.60f,
        hardMax = 4.00f,
        step = 0.05f
    )

    val driveCapSpec = SliderSpec(
        key = "drive_cap_max",
        label = "Trần lực tối đa (drive_cap_max)",
        description = "Mở rất cao 48.0x (tối đa 85x) để daemon không bao giờ cắt ngọn lực kéo siêu nhạy.",
        defaultValue = 48.00f,
        minValue = 1.60f,
        defaultMax = 65.00f,
        hardMax = 85.00f,
        step = 0.50f
    )

    val corridorXDampSpec = SliderSpec(
        key = "corridor_x_damp",
        label = "Độ giữ trục thẳng X (corridor_x_damp)",
        description = "Giảm lệch ngang trong góc thẳng 0°–16° (tự nới khi Strafe bật).",
        defaultValue = 0.82f,
        minValue = 0.30f,
        defaultMax = 0.98f,
        hardMax = 1.00f,
        step = 0.02f
    )

    val euroMinCutoffSpec = SliderSpec(
        key = "euro_min_cutoff",
        label = "Cắt nhiễu tĩnh 1€ (euro_min_cutoff)",
        description = "Cao hơn (14–20Hz) phản hồi tức thì cực nhạy; thấp hơn ghìm tay đầm hơn.",
        unit = "Hz",
        defaultValue = 14.5f,
        minValue = 1.5f,
        defaultMax = 22.0f,
        hardMax = 35.0f,
        step = 0.5f,
        decimals = 1
    )

    val euroBetaSpec = SliderSpec(
        key = "euro_beta",
        label = "Độ nhạy tốc độ 1€ (euro_beta)",
        description = "Cao hơn = giảm trễ tức thì khi bật tâm cận chiến hoặc kéo keo nhanh.",
        unit = "",
        defaultValue = 0.85f,
        minValue = 0.05f,
        defaultMax = 1.40f,
        hardMax = 2.50f,
        step = 0.05f
    )

    // Real /data/adb/auto_touch_accel daemon critical sliders (Hyper v8 Ultra-Sensitivity)
    val daemonGainYMaxSpec = SliderSpec(
        key = "gain_y_max",
        label = "Trần lực kéo Y daemon (gain_y_max)",
        description = "Mở rất cao 45.0x (tối đa 85x) để lực kéo tầm gần & viên 2–15 bung hết công suất siêu nhạy.",
        defaultValue = 45.00f,
        minValue = 1.20f,
        defaultMax = 60.00f,
        hardMax = 85.00f,
        step = 0.50f
    )

    val daemonBreakPxSpec = SliderSpec(
        key = "break_px",
        label = "Quãng bung phá ngực (break_px)",
        description = "Quãng kéo giữ lực break_boost cho viên 1 (48–60px) rồi chuyển êm sang tầng sấy siêu nhạy.",
        unit = "px",
        defaultValue = 50f,
        minValue = 16f,
        defaultMax = 160f,
        hardMax = 220f,
        step = 2f,
        decimals = 0
    )

    val daemonLeadGainSpec = SliderSpec(
        key = "lead_gain",
        label = "Bù pha khởi kéo sớm (lead_gain)",
        description = "Đẩy lực ngay những ms đầu của cú kéo (2.10x giúp viên 1 rời ngực chạm đầu tức thì, trần 7.0x).",
        unit = "",
        defaultValue = 2.10f,
        minValue = 0.00f,
        defaultMax = 4.50f,
        hardMax = 7.00f,
        step = 0.05f
    )

    val daemonCushionGainSpec = SliderSpec(
        key = "cushion_gain",
        label = "Cầu đẩy viên 1→2 (cushion_gain)",
        description = "Đẩy cực cao 18.5x (tối đa 50x) để phá sạch tường nặng ngay khi chuyển từ viên 1 sang viên 2!",
        defaultValue = 18.50f,
        minValue = 0.35f,
        defaultMax = 32.00f,
        hardMax = 50.00f,
        step = 0.25f
    )

    val daemonSustainDelaySpec = SliderSpec(
        key = "sustain_delay_s",
        label = "Mở giữ sấy sớm từ viên 2 (sustain_delay_s)",
        description = "Đặt 0.02s (20ms) để kích hoạt tầng siêu nhạy viên 2 NGAY LẬP TỨC trước khi đạn kịp rớt ngực!",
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
        label = "Trần lực viên 2–15 (sustain_up_clamp)",
        description = "Mở rất cao 26.0x (tối đa 65x) để daemon KHÔNG bóp lực kéo của các viên sau — quá mạnh thì giảm xuống.",
        defaultValue = 26.00f,
        minValue = 0.50f,
        defaultMax = 42.00f,
        hardMax = 65.00f,
        step = 0.25f
    )

    val daemonConePowerSpec = SliderSpec(
        key = "cone_power",
        label = "Giảm phạt góc kéo chéo (cone_power)",
        description = "Hạ 0.12 để kéo chéo theo địch đang chạy ngang hoặc nhảy cận chiến vẫn giữ gần 100% lực nâng đầu.",
        unit = "",
        defaultValue = 0.12f,
        minValue = 0.10f,
        defaultMax = 1.80f,
        hardMax = 2.50f,
        step = 0.02f
    )

    val daemonSustainXGainSpec = SliderSpec(
        key = "sustain_x_gain",
        label = "Lực lia ngang khi sấy (sustain_x_gain)",
        description = "Tăng độ bám ngang X cực nhạy lúc sấy địch chạy (Hyper v8: 4.30x, trần 10x).",
        defaultValue = 4.30f,
        minValue = 0.80f,
        defaultMax = 7.00f,
        hardMax = 10.00f,
        step = 0.05f
    )

    val daemonSustainDownDampSpec = SliderSpec(
        key = "sustain_down_damp",
        label = "Giảm rung xuống vùng đầu (sustain_down_damp)",
        description = "Để 0.38 kết hợp thoát keo nhanh 10px: giữ êm rung nhỏ nhưng kéo xuống đặt keo lập tức bứt tốc!",
        defaultValue = 0.38f,
        minValue = 0.08f,
        defaultMax = 2.40f,
        hardMax = 3.60f,
        step = 0.02f
    )

    val daemonGainYDownSpec = SliderSpec(
        key = "gain_y_down",
        label = "Lực kéo keo xuống nền (gain_y_down)",
        description = "Đẩy rất cao 15.50x (tối đa 50x) để vuốt xuống đặt bom keo siêu nhẹ, siêu nhanh — quá nhạy thì giảm xuống!",
        defaultValue = 15.50f,
        minValue = 1.00f,
        defaultMax = 32.00f,
        hardMax = 50.00f,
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

    // Active 100Hz 2-Stage Ratcheting Steady-Climb Macro specs (Hyper v8 Bullet #2-#15)
    val scSpeedPxSSpec = SliderSpec(
        key = "sc_speed_pxs",
        label = "Tốc độ bù kéo đều viên 2+ (px/s)",
        description = "Hyper v8 mặc định 1350 px/s (220ms đầu bứt 1.28x ≈ 1720 px/s), có thể hạ xuống hoặc đẩy tới 3600 px/s!",
        unit = "px/s",
        defaultValue = 1350f,
        minValue = 80f,
        defaultMax = 2400f,
        hardMax = 3600f,
        step = 25f,
        decimals = 0
    )

    val scDurationMsSpec = SliderSpec(
        key = "sc_duration_ms",
        label = "Thời lượng kéo đều tối đa (ms)",
        description = "Tự cuốn lại (ratchet) liên tục xuyên suốt băng đạn; tự ngắt <1ms khi nhả tay hoặc kéo keo xuống >10px.",
        unit = "ms",
        defaultValue = 1250f,
        minValue = 150f,
        defaultMax = 2000f,
        hardMax = 2800f,
        step = 50f,
        decimals = 0
    )

    val scDelayMsSpec = SliderSpec(
        key = "sc_delay_ms",
        label = "Độ trễ kích hoạt từ viên 2 (ms)",
        description = "25ms kích hoạt ngay lập tức trước khi viên 2 kịp nặng tay.",
        unit = "ms",
        defaultValue = 25f,
        minValue = 15f,
        defaultMax = 220f,
        hardMax = 400f,
        step = 5f,
        decimals = 0
    )

    val scDecelPxSSpec = SliderSpec(
        key = "sc_decel_pxs",
        label = "Ngưỡng tốc tay vào hỗ trợ (px/s)",
        description = "0 = LUÔN tự bơm lực kéo đều sau 25ms mỗi lần lia bắn (đảm bảo viên 2+ không bao giờ bị hụt hỗ trợ!).",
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
    val stictionKickPx: Float = 110f,
    val subLinearExp: Float = 0.64f,
    val derivKick: Float = 0.78f,
    val headBudgetPx: Float = 580f,
    val baseGain: Float = 7.20f,
    val breakBoost: Float = 2.80f,
    val headBrake: Float = 1.35f,
    val afterCap: Float = 12.00f,
    val breakPx: Float = 62f,
    val xRailDamp: Float = 0.50f,
    val movingTrackX: Float = 1.52f,
    val diagYComp: Float = 0.54f
)

data class GestureGateConfig(
    val enabled: Boolean = true,
    val minVelocityPxS: Float = 160f,
    val minTravelPx: Float = 12f,
    val maxConeAngleDeg: Float = 58f,
    val glooDownBypass: Boolean = true,
    val glooReversalEnabled: Boolean = true,
    val glooReversalPx: Float = 5f,
    val glooReversalVelPxS: Float = 65f,
    val glooReversalMult: Float = 4.20f
)

/**
 * Conflict-Free Close-Range Headshot Pull logic:
 * - Activates ONLY on fast upward hipfire snaps (vy >= velMinPxS) within the short close-range punch window (0..punchPx).
 * - Strictly isolated from Scope 2X/4X (scopeBypass=true) and downward Gloo pulls.
 * - Uses C1 Hermite smoothstep handoff into sustain/cushion and dominant-envelope blending with J-Drag so there is zero conflict or double-stack overshoot.
 */
data class CloseRangeHeadConfig(
    val enabled: Boolean = true,
    val boostMult: Float = 2.25f,
    val f1JerkBoost: Float = 1.58f,
    val snapKickPx: Float = 44f,
    val punchPx: Float = 68f,
    val velMinPxS: Float = 240f,
    val settleDamp: Float = 0.87f,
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
    val speedPxS: Int = 1350,
    val durationMs: Int = 1250,
    val delayMs: Int = 25,
    val decelTriggerPxS: Int = 0
)

/**
 * Exact 1:1 mirror of all additional real keys parsed by /data/adb/auto_touch_accel & 98-auto-dpi.sh (write_tconf).
 */
data class DaemonSyncConfig(
    val activePreset: DaemonCombatPreset = DaemonCombatPreset.SMG_STEADY_SPRAY,
    val autoApplyDaemonRoot: Boolean = true,
    val zoneXMin: Float = 0.45f,
    val gainX: Float = 3.10f,
    val gainYDown: Float = 15.50f,
    val optDriveCap: Boolean = false,
    val optSoftBrake: Boolean = false,
    val optVelCorridor: Boolean = false,
    val tiltDeg: Float = 0.0f,
    val autoTilt: Boolean = false,
    val kSlope: Float = 2.15f,
    val leadGain: Float = 2.10f,
    val leadMax: Float = 1.65f,
    val breakPx: Float = 50.0f,
    val jUnhookPx: Float = 10.0f,
    val jSpanPx: Float = 36.0f,
    val pressureGain: Float = 0.0f,
    val cushionPxFar: Float = 280.0f,
    val cushionPxClose: Float = 560.0f,
    val cushionGain: Float = 18.50f,
    val headPxFar: Float = 580.0f,
    val headPxClose: Float = 980.0f,
    val brakeRatio: Float = 1.00f,
    val brakeMinOutPx: Float = 960.0f,
    val conePower: Float = 0.12f,
    val sustainDelayS: Float = 0.02f,
    val sustainUpClamp: Float = 26.00f,
    val sustainDownDamp: Float = 0.38f,
    val sustainXMicro: Float = 1.85f,
    val sustainXGain: Float = 4.30f,
    val sustainEscapePx: Float = 10f,
    val camGainLow: Float = 1.45f,
    val camYLow: Float = 1.45f,
    val camVMid: Float = 520f,
    val camEuroCutoff: Float = 9.5f,
    val camEuroBeta: Float = 0.55f,
    val gainYBase: Float = 10.00f,
    val gainYMax: Float = 45.00f,
    val velLowPx: Float = 8f,
    val velHighPx: Float = 190f,
    val targetDpi: Int = 480,
    val fps120: Boolean = false
)

data class EngineConfig(
    val enabled: Boolean = true,
    val mode: EngineMode = EngineMode.CUSTOM,
    val weaponPreset: WeaponPreset = WeaponPreset.SMG,
    val strafeMode: Boolean = true,
    val gMid: Float = 9.60f,
    val breakBoost: Float = 1.75f,
    val brakeGain: Float = 17.50f,
    val sustainUpGain: Float = 26.00f,
    val camGainHigh: Float = 2.15f,
    val downBoostMax: Float = 24.00f,
    val strafeXBoost: Float = 4.10f,
    val activeModules: Set<CustomModuleId> = setOf(
        CustomModuleId.SYNC_TANH,
        CustomModuleId.JDRAG_BULLET_SYNC,
        CustomModuleId.EURO_FILTER
    ),
    val syncSpeed: Float = 65f,
    val syncMotivity: Float = 2.15f,
    val syncSmooth: Float = 0.28f,
    val headLockStrength: Float = 0.12f,
    val headBandWidth: Float = 980f,
    val shotDelayMs: Float = 48f,
    val headHoldMs: Float = 135f,
    val jdragValleyBoost: Float = 1.55f,
    val driveCapMax: Float = 48.00f,
    val corridorXDamp: Float = 0.82f,
    val euroMinCutoff: Float = 14.5f,
    val euroBeta: Float = 0.85f,
    val fireZone: FireZoneConfig = FireZoneConfig(),
    val scopeConfig: ScopeModeConfig = ScopeModeConfig(),
    val gestureGate: GestureGateConfig = GestureGateConfig(),
    val closeRange: CloseRangeHeadConfig = CloseRangeHeadConfig(),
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
        "cr_boost_mult" -> copy(closeRange = closeRange.copy(boostMult = value.coerceIn(1.00f, 6.50f)))
        "cr_f1_jerk_boost" -> copy(closeRange = closeRange.copy(f1JerkBoost = value.coerceIn(1.00f, 5.00f)))
        "cr_snap_kick_px" -> copy(closeRange = closeRange.copy(snapKickPx = value.coerceIn(0f, 180f)))
        "cr_punch_px" -> copy(closeRange = closeRange.copy(punchPx = value.coerceIn(24f, 200f)))
        "cr_vel_min_pxs" -> copy(closeRange = closeRange.copy(velMinPxS = value.coerceIn(100f, 1400f)))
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
        "sc_speed_pxs" -> copy(steadyClimb = steadyClimb.copy(speedPxS = value.toInt().coerceIn(80, 3600)))
        "sc_duration_ms" -> copy(steadyClimb = steadyClimb.copy(durationMs = value.toInt().coerceIn(150, 2800)))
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
    val accentTheme: AccentTheme = AccentTheme.INDIGO,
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
        preserveCloseRange: CloseRangeHeadConfig = CloseRangeHeadConfig(),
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
            jdragValleyBoost = 1.55f,
            strafeMode = true,
            gMid = 9.60f,
            breakBoost = 1.75f,
            brakeGain = 17.50f,
            sustainUpGain = 26.00f,
            camGainHigh = 2.15f,
            downBoostMax = 24.00f,
            strafeXBoost = 4.10f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 65f,
            syncMotivity = 2.15f,
            syncSmooth = 0.28f,
            headBandWidth = 980f,
            driveCapMax = 48.00f,
            corridorXDamp = 0.82f,
            euroMinCutoff = 14.5f,
            euroBeta = 0.85f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(enabled = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 3.10f,
                gainYDown = 15.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.15f,
                leadGain = 2.10f,
                leadMax = 1.65f,
                breakPx = 50.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 280.0f,
                cushionPxClose = 560.0f,
                cushionGain = 18.50f,
                headPxFar = 580.0f,
                headPxClose = 980.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 960.0f,
                conePower = 0.12f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 26.00f,
                sustainDownDamp = 0.38f,
                sustainXMicro = 1.85f,
                sustainXGain = 4.30f,
                sustainEscapePx = 10f,
                camGainLow = 1.45f,
                camYLow = 1.45f,
                camVMid = 520f,
                camEuroCutoff = 9.5f,
                camEuroBeta = 0.55f,
                gainYBase = 10.00f,
                gainYMax = 45.00f,
                velLowPx = 8f,
                velHighPx = 190f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.SCOPE_2X_4X -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 8.80f,
            breakBoost = 1.85f,
            brakeGain = 15.50f,
            sustainUpGain = 23.00f,
            camGainHigh = 2.05f,
            downBoostMax = 24.00f,
            strafeXBoost = 3.85f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 75f,
            syncMotivity = 2.05f,
            syncSmooth = 0.30f,
            headBandWidth = 920f,
            driveCapMax = 42.00f,
            corridorXDamp = 0.80f,
            euroMinCutoff = 14.0f,
            euroBeta = 0.80f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(scopeBypass = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 2.95f,
                gainYDown = 15.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.05f,
                leadGain = 2.00f,
                leadMax = 1.55f,
                breakPx = 52.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 270.0f,
                cushionPxClose = 530.0f,
                cushionGain = 16.50f,
                headPxFar = 540.0f,
                headPxClose = 920.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 900.0f,
                conePower = 0.14f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 23.00f,
                sustainDownDamp = 0.38f,
                sustainXMicro = 1.75f,
                sustainXGain = 4.00f,
                sustainEscapePx = 10f,
                camGainLow = 1.40f,
                camYLow = 1.40f,
                camVMid = 540f,
                camEuroCutoff = 9.0f,
                camEuroBeta = 0.50f,
                gainYBase = 9.20f,
                gainYMax = 40.00f,
                velLowPx = 10f,
                velHighPx = 210f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.MOVING_ALLROUND -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 8.40f,
            breakBoost = 1.65f,
            brakeGain = 14.00f,
            sustainUpGain = 21.00f,
            camGainHigh = 2.10f,
            downBoostMax = 21.00f,
            strafeXBoost = 4.30f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 85f,
            syncMotivity = 1.95f,
            syncSmooth = 0.32f,
            headBandWidth = 760f,
            driveCapMax = 38.00f,
            corridorXDamp = 0.78f,
            euroMinCutoff = 13.0f,
            euroBeta = 0.75f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(enabled = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 3.20f,
                gainYDown = 13.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.95f,
                leadGain = 1.85f,
                leadMax = 1.45f,
                breakPx = 50.0f,
                jUnhookPx = 8.0f,
                jSpanPx = 32.0f,
                cushionPxFar = 220.0f,
                cushionPxClose = 460.0f,
                cushionGain = 14.50f,
                headPxFar = 460.0f,
                headPxClose = 760.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 760.0f,
                conePower = 0.12f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 21.00f,
                sustainDownDamp = 0.40f,
                sustainXMicro = 1.85f,
                sustainXGain = 4.50f,
                sustainEscapePx = 12f,
                camGainLow = 1.45f,
                camYLow = 1.45f,
                camVMid = 540f,
                camEuroCutoff = 9.0f,
                camEuroBeta = 0.50f,
                gainYBase = 8.80f,
                gainYMax = 36.00f,
                velLowPx = 12f,
                velHighPx = 240f,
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
            jdragValleyBoost = 1.85f,
            strafeMode = true,
            gMid = 10.20f,
            breakBoost = 2.25f,
            brakeGain = 15.50f,
            sustainUpGain = 22.00f,
            camGainHigh = 2.30f,
            downBoostMax = 26.00f,
            strafeXBoost = 4.00f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 70f,
            syncMotivity = 2.20f,
            headBandWidth = 680f,
            driveCapMax = 46.00f,
            corridorXDamp = 0.76f,
            euroMinCutoff = 15.0f,
            euroBeta = 0.92f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = CloseRangeHeadConfig(
                enabled = true,
                boostMult = 2.65f,
                f1JerkBoost = 1.85f,
                snapKickPx = 54f,
                punchPx = 76f,
                velMinPxS = 220f,
                settleDamp = 0.85f,
                scopeBypass = true
            ),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 3.15f,
                gainYDown = 16.50f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.20f,
                leadGain = 2.35f,
                leadMax = 1.80f,
                breakPx = 58.0f,
                jUnhookPx = 14.0f,
                jSpanPx = 40.0f,
                cushionPxFar = 230.0f,
                cushionPxClose = 480.0f,
                cushionGain = 16.00f,
                headPxFar = 440.0f,
                headPxClose = 680.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 740.0f,
                conePower = 0.14f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 22.00f,
                sustainDownDamp = 0.38f,
                sustainXMicro = 1.75f,
                sustainXGain = 4.10f,
                sustainEscapePx = 10f,
                camGainLow = 1.50f,
                camYLow = 1.50f,
                camVMid = 500f,
                camEuroCutoff = 10.0f,
                camEuroBeta = 0.60f,
                gainYBase = 10.60f,
                gainYMax = 44.00f,
                velLowPx = 10f,
                velHighPx = 210f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.STOCK_1357 -> EngineConfig(
            enabled = true,
            mode = EngineMode.CORE,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 4.20f,
            breakBoost = 1.05f,
            brakeGain = 6.20f,
            sustainUpGain = 9.50f,
            camGainHigh = 1.65f,
            downBoostMax = 18.00f,
            strafeXBoost = 2.40f,
            activeModules = emptySet(),
            syncSpeed = 160f,
            syncMotivity = 1.65f,
            syncSmooth = 0.42f,
            headBandWidth = 420f,
            driveCapMax = 24.00f,
            corridorXDamp = 0.68f,
            euroMinCutoff = 9.0f,
            euroBeta = 0.45f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 1.80f,
                gainYDown = 11.00f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 1.65f,
                leadGain = 1.10f,
                leadMax = 0.85f,
                breakPx = 42.0f,
                jUnhookPx = 6.0f,
                jSpanPx = 28.0f,
                cushionPxFar = 140.0f,
                cushionPxClose = 320.0f,
                cushionGain = 6.50f,
                headPxFar = 260.0f,
                headPxClose = 420.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 400.0f,
                conePower = 0.25f,
                sustainDelayS = 0.05f,
                sustainUpClamp = 9.50f,
                sustainDownDamp = 0.42f,
                sustainXMicro = 1.25f,
                sustainXGain = 2.50f,
                sustainEscapePx = 14f,
                camGainLow = 1.25f,
                camYLow = 1.25f,
                camVMid = 620f,
                camEuroCutoff = 7.5f,
                camEuroBeta = 0.40f,
                gainYBase = 4.40f,
                gainYMax = 20.00f,
                velLowPx = 20f,
                velHighPx = 340f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )
    }

    fun applySteadySprayTier(config: EngineConfig, tier: SteadySprayTier): EngineConfig = when (tier) {
        SteadySprayTier.DAM -> config.copy(
            gMid = 7.20f,
            breakBoost = 1.45f,
            brakeGain = 13.00f,
            sustainUpGain = 18.00f,
            downBoostMax = 18.00f,
            camGainHigh = 1.85f,
            strafeXBoost = 3.40f,
            syncSpeed = 85f,
            syncMotivity = 1.85f,
            driveCapMax = 36.00f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = 2.60f,
                gainYBase = 7.50f,
                gainYMax = 34.00f,
                gainYDown = 11.50f,
                cushionGain = 13.00f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 780.0f,
                velLowPx = 12f,
                velHighPx = 240f,
                kSlope = 1.90f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 18.00f,
                sustainDownDamp = 0.40f,
                sustainXGain = 3.60f,
                sustainEscapePx = 12f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 980,
                durationMs = 1100,
                delayMs = 30,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.CAN_BANG -> config.copy(
            gMid = 9.60f,
            breakBoost = 1.75f,
            brakeGain = 17.50f,
            sustainUpGain = 26.00f,
            downBoostMax = 24.00f,
            camGainHigh = 2.15f,
            strafeXBoost = 4.10f,
            syncSpeed = 65f,
            syncMotivity = 2.15f,
            driveCapMax = 48.00f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = 3.10f,
                gainYBase = 10.00f,
                gainYMax = 45.00f,
                gainYDown = 15.50f,
                cushionGain = 18.50f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 960.0f,
                velLowPx = 8f,
                velHighPx = 190f,
                kSlope = 2.15f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 26.00f,
                sustainDownDamp = 0.38f,
                sustainXGain = 4.30f,
                sustainEscapePx = 10f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 1350,
                durationMs = 1250,
                delayMs = 25,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.SIEU_MANH -> config.copy(
            gMid = 13.50f,
            breakBoost = 2.40f,
            brakeGain = 25.00f,
            sustainUpGain = 36.00f,
            downBoostMax = 34.00f,
            camGainHigh = 2.85f,
            strafeXBoost = 5.40f,
            syncSpeed = 48f,
            syncMotivity = 2.55f,
            driveCapMax = 65.00f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = 3.90f,
                gainYBase = 14.00f,
                gainYMax = 62.00f,
                gainYDown = 22.00f,
                cushionGain = 26.00f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1280.0f,
                velLowPx = 5f,
                velHighPx = 145f,
                kSlope = 2.40f,
                sustainDelayS = 0.01f,
                sustainUpClamp = 36.00f,
                sustainDownDamp = 0.34f,
                sustainXGain = 5.60f,
                sustainEscapePx = 8f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 1950,
                durationMs = 1550,
                delayMs = 20,
                decelTriggerPxS = 0
            )
        )
    }

    /**
     * 1-tap global Hyper-Sensitivity Turbo Booster (+30% across every active sensitivity axis, safely clamped to hardMax).
     */
    fun applyHyperSensitivityBoost(config: EngineConfig, factor: Float = 1.30f): EngineConfig {
        val newGMid = (config.gMid * factor).coerceAtMost(35.0f)
        val newBreak = (config.breakBoost * factor).coerceAtMost(8.0f)
        val newBrake = (config.brakeGain * factor).coerceAtMost(50.0f)
        val newSustain = (config.sustainUpGain * factor).coerceAtMost(65.0f)
        val newCushion = (config.daemon.cushionGain * factor).coerceAtMost(50.0f)
        val newDownMax = (config.downBoostMax * factor).coerceAtMost(65.0f)
        val newDownBase = (config.daemon.gainYDown * factor).coerceAtMost(50.0f)
        val newGainYMax = (config.daemon.gainYMax * factor).coerceAtMost(85.0f)
        val newDriveCap = (config.driveCapMax * factor).coerceAtMost(85.0f)
        val newStrafeX = (config.strafeXBoost * factor).coerceAtMost(10.0f)
        val newSustainX = (config.daemon.sustainXGain * factor).coerceAtMost(10.0f)
        val newGainX = (config.daemon.gainX * factor).coerceAtMost(6.5f)
        val newCamHigh = (config.camGainHigh * factor).coerceAtMost(8.0f)
        val newMotivity = (config.syncMotivity * (1f + (factor - 1f) * 0.55f)).coerceAtMost(6.0f)
        val newVMid = (config.syncSpeed * 0.85f).coerceAtLeast(35f)
        val newMacroSpeed = (config.steadyClimb.speedPxS * factor).toInt().coerceIn(80, 3600)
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
            scopeConfig = config.scopeConfig.copy(
                baseGain = round2((config.scopeConfig.baseGain * factor).coerceAtMost(20.0f)),
                breakBoost = round2((config.scopeConfig.breakBoost * (1f + (factor - 1f) * 0.6f)).coerceAtMost(8.0f)),
                afterCap = round2((config.scopeConfig.afterCap * factor).coerceAtMost(32.0f)),
                stictionKickPx = (config.scopeConfig.stictionKickPx * (1f + (factor - 1f) * 0.5f)).coerceAtMost(260f),
                movingTrackX = round2((config.scopeConfig.movingTrackX * factor).coerceAtMost(4.0f))
            ),
            closeRange = config.closeRange.copy(
                boostMult = round2((config.closeRange.boostMult * (1f + (factor - 1f) * 0.55f)).coerceAtMost(6.5f)),
                f1JerkBoost = round2((config.closeRange.f1JerkBoost * (1f + (factor - 1f) * 0.50f)).coerceAtMost(5.0f)),
                snapKickPx = (config.closeRange.snapKickPx * (1f + (factor - 1f) * 0.6f)).coerceAtMost(180f)
            ),
            steadyClimb = config.steadyClimb.copy(speedPxS = newMacroSpeed),
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = round2(newGainX),
                gainYBase = round2((newGMid + 0.40f).coerceAtMost(35.0f)),
                gainYMax = round2(newGainYMax),
                gainYDown = round2(newDownBase),
                cushionGain = round2(newCushion),
                sustainUpClamp = round2(newSustain),
                sustainXGain = round2(newSustainX),
                camGainLow = round2((config.daemon.camGainLow * (1f + (factor - 1f) * 0.5f)).coerceAtMost(3.5f)),
                camYLow = round2((config.daemon.camYLow * (1f + (factor - 1f) * 0.5f)).coerceAtMost(3.5f))
            )
        )
    }

    private fun round2(v: Float): Float = kotlin.math.round(v * 100f) / 100f
}

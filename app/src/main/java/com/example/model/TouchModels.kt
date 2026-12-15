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
        badge = "Hyper v9 · Tầm Gần + Sấy 42x",
        shortDesc = "Nền 16.0x · Sấy viên 2+: 42.0x · Đệm 28.0x · Trần 80x · Keo xuống 24x/38x · Macro 2200 px/s · 0-lag 1€"
    ),
    SCOPE_2X_4X(
        key = "scope_2x_4x",
        label = "Ống Ngắm 2X/4X Siêu Nhạy",
        badge = "Hyper v9 · Ngắm 11.5x + Sấy 38x",
        shortDesc = "Nền 14.5x · Đệm 26.0x · Sấy 38.0x · Trần 75x · Ngắm 2X phá ngực +155px · Keo 24x/38x"
    ),
    MOVING_ALLROUND(
        key = "moving_allround",
        label = "Toàn Diện · Địch Chạy Nhanh",
        badge = "Hyper v9 · Thẳng + Chéo 6.2x",
        shortDesc = "Bám địch chạy tốc độ cao (Strafe X 6.2x · Sấy X 6.6x), kéo chéo không tụt lực Y + bật đầu tầm gần F1"
    ),
    SHOTGUN_JDRAG(
        key = "shotgun_jdrag",
        label = "Shotgun · Tầm Gần & J-Drag",
        badge = "Hyper v9 · One-Tap Cận Chiến",
        shortDesc = "Bật cực mạnh Kéo Tầm Gần (4.20x · +105px phá ngực) + móc đáy chữ J 10px không chồng xung cho M1887/M1014"
    ),
    STOCK_1357(
        key = "stock_1357",
        label = "Gốc 13:57 Nâng Nhạy",
        badge = "Core nhạy cao + Keo nhanh",
        shortDesc = "Giữ cấu trúc Core 13:57 ổn định nhưng nâng nhạy tổng lên 7.5x và kéo keo xuống 18x/28x"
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
        desc = "Siêu nhẹ dễ kiểm soát (nền 11.5x · sấy 28.0x · đệm 20.0x · keo 18x/28x · macro 1500 px/s)"
    ),
    CAN_BANG(
        key = "can_bang",
        label = "Siêu Nhạy",
        desc = "Hyper v9 chuẩn (nền 16.0x · sấy 42.0x · đệm 28.0x · keo 24x/38x · macro 2200 px/s)"
    ),
    SIEU_MANH(
        key = "sieu_manh",
        label = "Cực Đại MAX",
        desc = "Sức kéo tối thượng (nền 34.0x · sấy 82.0x · đệm 60.0x · keo 50x/72x · macro 4400 px/s)"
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
    VUA_TAY("vua_tay", "Vừa Tay", 2.40f, 1.85f, 48f, 64f, 220f, 0.92f),
    MANH("manh", "Chuẩn Đầu F1", 3.40f, 2.60f, 78f, 78f, 175f, 0.90f),
    CUC_DAI("cuc_dai", "Phá Ngực MAX", 5.80f, 4.40f, 155f, 110f, 115f, 0.88f)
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
        shortDesc = "Phá ngực F1 (+185px) · Nền 13.5x · Viên 2+ siêu nhạy 24.0x · Ngân sách 760px",
        stictionKickPx = 185f,
        subLinearExp = 0.56f,
        derivKick = 1.45f,
        headBudgetPx = 760f,
        baseGain = 13.50f,
        breakBoost = 4.20f,
        headBrake = 1.85f,
        afterCap = 24.00f,
        breakPx = 80f,
        xRailDamp = 0.55f,
        movingTrackX = 2.45f,
        diagYComp = 0.72f
    ),
    MID(
        key = "mid",
        label = "Tầm Trung",
        shortDesc = "Phá ngực F1 (+155px) · Nền 11.5x · Viên 2+ nhẹ bẫng 20.0x · Bám X 2.20x",
        stictionKickPx = 155f,
        subLinearExp = 0.60f,
        derivKick = 1.25f,
        headBudgetPx = 660f,
        baseGain = 11.50f,
        breakBoost = 3.80f,
        headBrake = 1.65f,
        afterCap = 20.00f,
        breakPx = 68f,
        xRailDamp = 0.55f,
        movingTrackX = 2.20f,
        diagYComp = 0.68f
    ),
    FAR(
        key = "far",
        label = "Tầm Xa",
        shortDesc = "Tầm xa nhạy mượt · Phá ngực F1 (+115px) · Nền 8.80x · Viên 2+ 14.5x · Bám X 1.85x",
        stictionKickPx = 115f,
        subLinearExp = 0.64f,
        derivKick = 0.95f,
        headBudgetPx = 500f,
        baseGain = 8.80f,
        breakBoost = 3.10f,
        headBrake = 1.45f,
        afterCap = 14.50f,
        breakPx = 54f,
        xRailDamp = 0.50f,
        movingTrackX = 1.85f,
        diagYComp = 0.60f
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
            description = "Hệ số nhân cơ bản của auto_touch_accel (Hyper v9: 11.5–42.0x, mở trần cực đại tới 80x).",
            defaultValue = 16.00f,
            minValue = 0.50f,
            defaultMax = 45.00f,
            hardMax = 80.00f,
            step = 0.25f
        ),
        SliderSpec(
            key = "break_boost",
            label = "Bật tâm phá ngực (break_boost)",
            description = "Lực cộng viên 1 trong quãng break_px. Hyper v9 mặc định 2.95x (mở trần tới 16x) phá dính ngực tức thì.",
            defaultValue = 2.95f,
            minValue = 0.00f,
            defaultMax = 9.00f,
            hardMax = 16.00f,
            step = 0.10f
        ),
        SliderSpec(
            key = "brake_gain",
            label = "Giữ lực vùng đầu (brake_gain)",
            description = "Đẩy cao 26–68x (mở tới 120x) để xóa sạch phanh khựng khi kéo liên hoàn từ viên 2 trở đi.",
            defaultValue = 26.00f,
            minValue = 0.30f,
            defaultMax = 75.00f,
            hardMax = 120.00f,
            step = 0.50f
        ),
        SliderSpec(
            key = "sustain_up_gain",
            label = "Lực kéo viên 2–15 (sustain_up_gain)",
            description = "Lực đẩy chính từ viên số 2 trở đi (Hyper v9: 42.0x siêu nhẹ tay, mở trần tới 160x).",
            defaultValue = 42.00f,
            minValue = 0.60f,
            defaultMax = 95.00f,
            hardMax = 160.00f,
            step = 0.50f
        ),
        SliderSpec(
            key = "cam_gain_high",
            label = "Xoay cam nhanh (cam_gain_high)",
            description = "Độ nhạy khi xoay camera tốc độ cao ngoài vùng nút bắn (Hyper v9: 3.40x, mở tới 14x).",
            defaultValue = 3.40f,
            minValue = 0.60f,
            defaultMax = 8.00f,
            hardMax = 14.00f,
            step = 0.10f
        ),
        SliderSpec(
            key = "down_boost_max",
            label = "Trần kéo keo xuống (down_boost_max)",
            description = "Lực kéo xuống tối đa đặt bom keo (Hyper v9: 38.0x siêu nhanh, mở trần tới 140x).",
            defaultValue = 38.00f,
            minValue = 1.00f,
            defaultMax = 85.00f,
            hardMax = 140.00f,
            step = 0.50f
        )
    )

    val strafeSpec = SliderSpec(
        key = "strafe_x_boost",
        label = "Bù kéo ngang X (strafe_x_boost)",
        description = "Tăng độ bám ngang cực nhạy theo hướng chạy khi kéo chéo địch di chuyển (Hyper v9: 6.00x, trần 18x).",
        defaultValue = 6.00f,
        minValue = 1.00f,
        defaultMax = 12.00f,
        hardMax = 18.00f,
        step = 0.10f
    )

    // Turbo Gloo Reversal multiplier (zero-lag full torque)
    val glooReversalMultSpec = SliderSpec(
        key = "gloo_reversal_mult",
        label = "Hệ số bứt tốc keo (gloo_reversal_mult)",
        description = "Nhân tức thì ngay mẫu đảo chiều đầu tiên khi vừa bắn xong chưa nhả tay (Hyper v9: 6.00x, trần 20x).",
        defaultValue = 6.00f,
        minValue = 1.00f,
        defaultMax = 12.00f,
        hardMax = 20.00f,
        step = 0.10f
    )

    // Conflict-Free Close-Range First-Bullet Headshot Pull specs (Stribeck-Jerk F1 · Hyper v9)
    val crBoostMultSpec = SliderSpec(
        key = "cr_boost_mult",
        label = "Lực bứt tầm gần phá ngực (cr_boost_mult)",
        description = "Tăng lực hất mạnh ngay 0–78px đầu khi giao tranh tầm gần (tự tách 100% khỏi Ống ngắm 2X & Keo xuống).",
        defaultValue = 3.40f,
        minValue = 1.00f,
        defaultMax = 6.50f,
        hardMax = 10.00f,
        step = 0.10f
    )

    val crF1JerkBoostSpec = SliderSpec(
        key = "cr_f1_jerk_boost",
        label = "Xung giật Viên 1 tức thì (cr_f1_jerk_boost)",
        description = "Bắt gia tốc khởi kéo ngay khung hình đầu (0–45ms) để phá ma sát tĩnh dính ngực TRƯỚC khi viên 1 rời nòng!",
        defaultValue = 2.60f,
        minValue = 1.00f,
        defaultMax = 5.00f,
        hardMax = 8.00f,
        step = 0.10f
    )

    val crSnapKickPxSpec = SliderSpec(
        key = "cr_snap_kick_px",
        label = "Xung cộng thêm phá ngực F1 (cr_snap_kick_px)",
        description = "Cộng thêm lực đẩy bóng tức thì trong 25ms đầu để giật tâm rời ngực lên thẳng đầu ở cự ly 2–10m.",
        unit = "px",
        defaultValue = 78f,
        minValue = 0f,
        defaultMax = 180f,
        hardMax = 280f,
        step = 2f,
        decimals = 0
    )

    val crPunchPxSpec = SliderSpec(
        key = "cr_punch_px",
        label = "Quãng bung tầm gần (cr_punch_px)",
        description = "Cửa sổ kéo tầm gần (0..78px) rồi nhả êm bằng smoothstep sang lực sấy viên 2 — không khựng, không xung đột.",
        unit = "px",
        defaultValue = 78f,
        minValue = 24f,
        defaultMax = 160f,
        hardMax = 220f,
        step = 2f,
        decimals = 0
    )

    val crVelMinPxSSpec = SliderSpec(
        key = "cr_vel_min_pxs",
        label = "Ngưỡng tốc tay nhận diện tầm gần (px/s)",
        description = "Hạ xuống 175 px/s để chỉ cần nhích tay nhẹ đã kích hoạt cổng phá ngực Viên 1 tức thì.",
        unit = "px/s",
        defaultValue = 175f,
        minValue = 80f,
        defaultMax = 900f,
        hardMax = 1400f,
        step = 10f,
        decimals = 0
    )

    val crSettleDampSpec = SliderSpec(
        key = "cr_settle_damp",
        label = "Độ đầm hạ tâm lên đầu tầm gần (cr_settle_damp)",
        description = "Hãm êm cực nhẹ cuối quãng tầm gần giúp tâm đậu trúng đỉnh đầu mà không nặng tay (0.90x tối ưu).",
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

    // Scope Headshot v6 (Hyper v9 boosted): Stribeck-Ballistic F1 Breakaway + Orthogonal Moving-Target Vector Tracking
    val scopeBaseGainSpec = SliderSpec(
        key = "scope_base_gain",
        label = "Lực nền ống ngắm (scope_base_gain)",
        description = "Bù trực tiếp độ nặng cố hữu của ống ngắm 2X/4X để vuốt siêu nhẹ tay (Hyper v9: 11.5x, trần 45x).",
        defaultValue = 11.50f,
        minValue = 1.50f,
        defaultMax = 28.00f,
        hardMax = 45.00f,
        step = 0.20f
    )

    val scopeBreakBoostSpec = SliderSpec(
        key = "scope_break_boost",
        label = "Hệ số phá ngực → đầu (scope_break_boost)",
        description = "Nhân xung Stribeck bung khỏi nam châm ngực ngay cửa sổ viên đạn đầu (Hyper v9: 3.80x, trần 14x).",
        defaultValue = 3.80f,
        minValue = 1.20f,
        defaultMax = 8.00f,
        hardMax = 14.00f,
        step = 0.10f
    )

    val scopeHeadBrakeSpec = SliderSpec(
        key = "scope_head_brake",
        label = "Tỷ lệ giữ lực viên 2+ ngắm (scope_head_brake)",
        description = "Mở cao 1.45–2.20x để viên 2–8 khi bật 2X kéo siêu nhẹ tay.",
        defaultValue = 1.65f,
        minValue = 0.35f,
        defaultMax = 3.20f,
        hardMax = 5.00f,
        step = 0.05f
    )

    val scopeAfterCapSpec = SliderSpec(
        key = "scope_after_cap",
        label = "Trần kéo viên 2+ ống ngắm (scope_after_cap)",
        description = "Mức trần lực trục Y từ viên 2 trở đi khi bật 2X (Hyper v9: 20.0x siêu nhẹ, trần 80x).",
        defaultValue = 20.00f,
        minValue = 1.00f,
        defaultMax = 48.00f,
        hardMax = 80.00f,
        step = 0.50f
    )

    val scopeBreakPxSpec = SliderSpec(
        key = "scope_break_px",
        label = "Quãng leo thoát ngực (scope_break_px)",
        description = "Quãng kéo tay chuẩn 1220p (~3.8mm = 68px) chuyển êm sang giữ đầu.",
        unit = "px",
        defaultValue = 68f,
        minValue = 24f,
        defaultMax = 140f,
        hardMax = 200f,
        step = 2f,
        decimals = 0
    )

    val scopeStictionKickSpec = SliderSpec(
        key = "scope_stiction_kick",
        label = "Xung đạn đạo phá ngực F1 (scope_stiction_kick)",
        description = "Xung cộng xả 75% trong 0–20ms đầu giúp viên 1 rời ngực chạm đầu ngay tức thì (Hyper v9: +155px, trần 360px).",
        unit = "px",
        defaultValue = 155f,
        minValue = 0f,
        defaultMax = 280f,
        hardMax = 360f,
        step = 2f,
        decimals = 0
    )

    val scopeSubLinearExpSpec = SliderSpec(
        key = "scope_sublinear_exp",
        label = "Lũy thừa nhạy vi chạm |Δy|^p (scope_sublinear_exp)",
        description = "p ≈ 0.60 khuếch đại cú nhích nhỏ 1–4px đầu tiên để viên 1 thoát ngực cực nhạy.",
        unit = "",
        defaultValue = 0.60f,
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
        defaultValue = 1.25f,
        minValue = 0.00f,
        defaultMax = 3.00f,
        hardMax = 5.00f,
        step = 0.05f
    )

    val scopeHeadBudgetSpec = SliderSpec(
        key = "scope_head_budget_px",
        label = "Ngân sách quãng lên đầu (scope_head_budget_px)",
        description = "Tổng quãng đầu ra trục Y đủ đưa tâm lên đúng tầm đầu rồi chuyển êm sang giữ đầu.",
        unit = "px",
        defaultValue = 660f,
        minValue = 120f,
        defaultMax = 1000f,
        hardMax = 1400f,
        step = 10f,
        decimals = 0
    )

    val scopeXRailSpec = SliderSpec(
        key = "scope_x_rail",
        label = "Khóa rung trục X khi kéo thẳng (scope_x_rail)",
        description = "Chỉ ghìm rung khi vuốt thẳng <9° & chậm ngang; tự mở khóa tức thì khi địch chạy.",
        defaultValue = 0.55f,
        minValue = 0.25f,
        defaultMax = 0.95f,
        hardMax = 1.00f,
        step = 0.02f
    )

    val scopeMovingXSpec = SliderSpec(
        key = "scope_moving_x",
        label = "Bám ngang địch di chuyển (scope_moving_x)",
        description = "Mở khóa lực bám trục X + bù cua vòng cung khi địch chạy ngang/chéo (Hyper v9: 2.20x, trần 6.5x).",
        defaultValue = 2.20f,
        minValue = 0.60f,
        defaultMax = 4.20f,
        hardMax = 6.50f,
        step = 0.05f
    )

    val scopeDiagYCompSpec = SliderSpec(
        key = "scope_diag_y_comp",
        label = "Bù nâng đầu khi kéo chéo (scope_diag_y_comp)",
        description = "Chống sụt lực trục Y theo cos(θ) để vuốt chéo theo địch chạy vẫn lên đầu ngọt.",
        unit = "",
        defaultValue = 0.68f,
        minValue = 0.00f,
        defaultMax = 0.98f,
        hardMax = 1.00f,
        step = 0.02f
    )

    // Consolidated 5 Module Specs
    val syncSpeedSpec = SliderSpec(
        key = "sync_speed",
        label = "Ngưỡng tốc độ cao nguyên (v_mid)",
        description = "Hạ cực thấp 20–45 px/s để ngay cả khi ngón cái kéo siêu nhẹ vẫn bật thẳng tầng lực cực đại!",
        unit = "px/s",
        defaultValue = 45f,
        minValue = 15f,
        defaultMax = 1400f,
        hardMax = 2200f,
        step = 5f,
        decimals = 0
    )

    val syncMotivitySpec = SliderSpec(
        key = "sync_motivity",
        label = "Biên độ đẩy lực tầng cao (motivity)",
        description = "Kết hợp v_mid=45 px/s, motivity 2.95x (trần 10x) nhân bật lực tầng cao siêu nhạy ngay khi kéo nhẹ.",
        defaultValue = 2.95f,
        minValue = 1.08f,
        defaultMax = 6.00f,
        hardMax = 10.00f,
        step = 0.05f
    )

    val syncSmoothSpec = SliderSpec(
        key = "sync_smooth",
        label = "Độ mượt đuôi tanh (sync_smooth)",
        description = "0.22–0.35 là chuẩn nhạy gắt RawAccel; thấp hơn giúp bứt nhạy nhanh hơn.",
        unit = "",
        defaultValue = 0.24f,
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
        defaultValue = 0.08f,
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
        defaultValue = 1100f,
        minValue = 90f,
        defaultMax = 1400f,
        hardMax = 1800f,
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
        defaultValue = 2.05f,
        minValue = 1.00f,
        defaultMax = 4.00f,
        hardMax = 6.00f,
        step = 0.05f
    )

    val driveCapSpec = SliderSpec(
        key = "drive_cap_max",
        label = "Trần lực tối đa (drive_cap_max)",
        description = "Mở cực cao 88.0x (tối đa 220x) để daemon không bao giờ cắt ngọn lực kéo siêu nhạy.",
        defaultValue = 88.00f,
        minValue = 1.60f,
        defaultMax = 150.00f,
        hardMax = 220.00f,
        step = 1.00f
    )

    val corridorXDampSpec = SliderSpec(
        key = "corridor_x_damp",
        label = "Độ giữ trục thẳng X (corridor_x_damp)",
        description = "Giảm lệch ngang trong góc thẳng 0°–16° (tự nới khi Strafe bật).",
        defaultValue = 0.85f,
        minValue = 0.30f,
        defaultMax = 0.98f,
        hardMax = 1.00f,
        step = 0.02f
    )

    val euroMinCutoffSpec = SliderSpec(
        key = "euro_min_cutoff",
        label = "Cắt nhiễu tĩnh 1€ (euro_min_cutoff)",
        description = "Cao hơn (18–36Hz) = 0ms trễ, phản hồi siêu nhẹ tức thì ngay khi vừa chạm tay!",
        unit = "Hz",
        defaultValue = 18.0f,
        minValue = 1.5f,
        defaultMax = 36.0f,
        hardMax = 50.0f,
        step = 0.5f,
        decimals = 1
    )

    val euroBetaSpec = SliderSpec(
        key = "euro_beta",
        label = "Độ nhạy tốc độ 1€ (euro_beta)",
        description = "Cao hơn (1.2–2.8) = xóa sạch độ trễ khi bật tâm cận chiến hoặc kéo keo nhanh.",
        unit = "",
        defaultValue = 1.25f,
        minValue = 0.05f,
        defaultMax = 2.80f,
        hardMax = 4.50f,
        step = 0.05f
    )

    // Real /data/adb/auto_touch_accel daemon critical sliders (Hyper v9 Extreme)
    val daemonGainYMaxSpec = SliderSpec(
        key = "gain_y_max",
        label = "Trần lực kéo Y daemon (gain_y_max)",
        description = "Mở cực cao 80.0x (tối đa 220x) để lực kéo tầm gần & viên 2–15 bung hết công suất không bị bóp trần.",
        defaultValue = 80.00f,
        minValue = 1.20f,
        defaultMax = 140.00f,
        hardMax = 220.00f,
        step = 1.00f
    )

    val daemonBreakPxSpec = SliderSpec(
        key = "break_px",
        label = "Quãng bung phá ngực (break_px)",
        description = "Quãng kéo giữ lực break_boost cho viên 1 (54–76px) rồi chuyển êm sang tầng sấy siêu nhạy.",
        unit = "px",
        defaultValue = 56f,
        minValue = 16f,
        defaultMax = 160f,
        hardMax = 240f,
        step = 2f,
        decimals = 0
    )

    val daemonLeadGainSpec = SliderSpec(
        key = "lead_gain",
        label = "Bù pha khởi kéo sớm (lead_gain)",
        description = "Đẩy lực ngay những ms đầu của cú kéo (3.40x giúp viên 1 rời ngực chạm đầu tức thì, trần 12x).",
        unit = "",
        defaultValue = 3.40f,
        minValue = 0.00f,
        defaultMax = 7.00f,
        hardMax = 12.00f,
        step = 0.10f
    )

    val daemonCushionGainSpec = SliderSpec(
        key = "cushion_gain",
        label = "Cầu đẩy viên 1→2 (cushion_gain)",
        description = "Đẩy cực cao 28.0x (tối đa 120x) để phá sạch tường nặng ngay khi chuyển từ viên 1 sang viên 2!",
        defaultValue = 28.00f,
        minValue = 0.35f,
        defaultMax = 75.00f,
        hardMax = 120.00f,
        step = 0.50f
    )

    val daemonSustainDelaySpec = SliderSpec(
        key = "sustain_delay_s",
        label = "Mở giữ sấy sớm từ viên 2 (sustain_delay_s)",
        description = "Đặt 0.01s (10ms) để kích hoạt tầng siêu nhạy viên 2 NGAY LẬP TỨC trước khi đạn kịp rớt ngực!",
        unit = "s",
        defaultValue = 0.01f,
        minValue = 0.01f,
        defaultMax = 0.45f,
        hardMax = 0.80f,
        step = 0.01f,
        decimals = 2
    )

    val daemonSustainUpClampSpec = SliderSpec(
        key = "sustain_up_clamp",
        label = "Trần lực viên 2–15 (sustain_up_clamp)",
        description = "Mở cực cao 42.0x (tối đa 160x) để daemon KHÔNG bao giờ bóp lực kéo của các viên sau!",
        defaultValue = 42.00f,
        minValue = 0.50f,
        defaultMax = 95.00f,
        hardMax = 160.00f,
        step = 0.50f
    )

    val daemonConePowerSpec = SliderSpec(
        key = "cone_power",
        label = "Giảm phạt góc kéo chéo (cone_power)",
        description = "Hạ 0.08 để kéo chéo theo địch đang chạy ngang hoặc nhảy cận chiến vẫn giữ gần 100% lực nâng đầu.",
        unit = "",
        defaultValue = 0.08f,
        minValue = 0.05f,
        defaultMax = 1.80f,
        hardMax = 2.50f,
        step = 0.01f
    )

    val daemonSustainXGainSpec = SliderSpec(
        key = "sustain_x_gain",
        label = "Lực lia ngang khi sấy (sustain_x_gain)",
        description = "Tăng độ bám ngang X cực nhạy lúc sấy địch chạy (Hyper v9: 6.40x, trần 18x).",
        defaultValue = 6.40f,
        minValue = 0.80f,
        defaultMax = 12.50f,
        hardMax = 18.00f,
        step = 0.10f
    )

    val daemonSustainDownDampSpec = SliderSpec(
        key = "sustain_down_damp",
        label = "Giảm rung xuống vùng đầu (sustain_down_damp)",
        description = "Để 0.30 kết hợp thoát keo nhanh 8px: giữ êm rung nhỏ nhưng kéo xuống đặt keo lập tức bứt tốc!",
        defaultValue = 0.30f,
        minValue = 0.08f,
        defaultMax = 2.40f,
        hardMax = 3.60f,
        step = 0.02f
    )

    val daemonGainYDownSpec = SliderSpec(
        key = "gain_y_down",
        label = "Lực kéo keo xuống nền (gain_y_down)",
        description = "Đẩy cực cao 24.0x (tối đa 100x) để vuốt xuống đặt bom keo nhẹ như lông hồng!",
        defaultValue = 24.00f,
        minValue = 1.00f,
        defaultMax = 60.00f,
        hardMax = 100.00f,
        step = 0.50f
    )

    val daemonJUnhookPxSpec = SliderSpec(
        key = "j_unhook_px",
        label = "Độ nhạy móc đáy chữ J (j_unhook_px)",
        description = "Nhận diện kéo xuống/chéo lấy đà rồi móc lên đầu (0 = tắt, 5–12px = J-Drag siêu nhạy).",
        unit = "px",
        defaultValue = 8f,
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
        description = "Cực nhanh 0–8ms: vừa lia nút bắn là tự bấm nút 2X để viên đầu tiên lên đầu luôn.",
        unit = "ms",
        defaultValue = 2f,
        minValue = 0f,
        defaultMax = 50f,
        hardMax = 120f,
        step = 1f,
        decimals = 0
    )

    val qsHoldMsSpec = SliderSpec(
        key = "qs_hold_ms",
        label = "Thời gian giữ chạm nút 2X (ms)",
        description = "24–32ms đủ 1.5–2 khung hình 60 FPS để Free Fire nhận chắc chắn 100% cú bật ngắm.",
        unit = "ms",
        defaultValue = 26f,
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
        defaultValue = 2f,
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
        defaultValue = 200f,
        minValue = 80f,
        defaultMax = 500f,
        hardMax = 800f,
        step = 10f,
        decimals = 0
    )

    // Active 100Hz 2-Stage Ratcheting Steady-Climb Macro specs (Hyper v9 Extreme Bullet #2-#15)
    val scSpeedPxSSpec = SliderSpec(
        key = "sc_speed_pxs",
        label = "Tốc độ bù kéo đều viên 2+ (px/s)",
        description = "Hyper v9 mặc định 2200 px/s (220ms đầu bứt 1.28x ≈ 2816 px/s), mở trần cực đại tới 7200 px/s!",
        unit = "px/s",
        defaultValue = 2200f,
        minValue = 80f,
        defaultMax = 4800f,
        hardMax = 7200f,
        step = 50f,
        decimals = 0
    )

    val scDurationMsSpec = SliderSpec(
        key = "sc_duration_ms",
        label = "Thời lượng kéo đều tối đa (ms)",
        description = "Tự cuốn lại (ratchet) liên tục xuyên suốt băng đạn; tự ngắt <1ms khi nhả tay hoặc kéo keo xuống >8px.",
        unit = "ms",
        defaultValue = 1400f,
        minValue = 150f,
        defaultMax = 2200f,
        hardMax = 3000f,
        step = 50f,
        decimals = 0
    )

    val scDelayMsSpec = SliderSpec(
        key = "sc_delay_ms",
        label = "Độ trễ kích hoạt từ viên 2 (ms)",
        description = "18ms kích hoạt ngay lập tức trước khi viên 2 kịp nặng tay.",
        unit = "ms",
        defaultValue = 18f,
        minValue = 15f,
        defaultMax = 220f,
        hardMax = 400f,
        step = 5f,
        decimals = 0
    )

    val scDecelPxSSpec = SliderSpec(
        key = "sc_decel_pxs",
        label = "Ngưỡng tốc tay vào hỗ trợ (px/s)",
        description = "0 = LUÔN tự bơm lực kéo đều sau 18ms mỗi lần lia bắn (đảm bảo viên 2+ không bao giờ bị nặng tay!).",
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
    val stictionKickPx: Float = 155f,
    val subLinearExp: Float = 0.60f,
    val derivKick: Float = 1.25f,
    val headBudgetPx: Float = 660f,
    val baseGain: Float = 11.50f,
    val breakBoost: Float = 3.80f,
    val headBrake: Float = 1.65f,
    val afterCap: Float = 20.00f,
    val breakPx: Float = 68f,
    val xRailDamp: Float = 0.55f,
    val movingTrackX: Float = 2.20f,
    val diagYComp: Float = 0.68f
)

data class GestureGateConfig(
    val enabled: Boolean = true,
    val minVelocityPxS: Float = 140f,
    val minTravelPx: Float = 10f,
    val maxConeAngleDeg: Float = 60f,
    val glooDownBypass: Boolean = true,
    val glooReversalEnabled: Boolean = true,
    val glooReversalPx: Float = 4f,
    val glooReversalVelPxS: Float = 55f,
    val glooReversalMult: Float = 6.00f
)

/**
 * Conflict-Free Close-Range Headshot Pull logic:
 * - Activates ONLY on fast upward hipfire snaps (vy >= velMinPxS) within the short close-range punch window (0..punchPx).
 * - Strictly isolated from Scope 2X/4X (scopeBypass=true) and downward Gloo pulls.
 * - Uses C1 Hermite smoothstep handoff into sustain/cushion and dominant-envelope blending with J-Drag so there is zero conflict or double-stack overshoot.
 */
data class CloseRangeHeadConfig(
    val enabled: Boolean = true,
    val boostMult: Float = 3.40f,
    val f1JerkBoost: Float = 2.60f,
    val snapKickPx: Float = 78f,
    val punchPx: Float = 78f,
    val velMinPxS: Float = 175f,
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

/**
 * Floating Macro Bubble + Ultra-Fast Quick-Scope Auto-Trigger configuration.
 * Coordinates are sourced 100% directly from the calibrated FireZone & ScopeModeConfig in "Vùng bắn".
 */
data class QuickScopeMacroConfig(
    val quickScopeArmed: Boolean = false,
    val triggerDelayMs: Int = 2,
    val tapHoldMs: Int = 26,
    val triggerDragPx: Int = 2,
    val cooldownMs: Int = 200,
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
    val speedPxS: Int = 2200,
    val durationMs: Int = 1400,
    val delayMs: Int = 18,
    val decelTriggerPxS: Int = 0
)

/**
 * Exact 1:1 mirror of all additional real keys parsed by /data/adb/auto_touch_accel & 98-auto-dpi.sh (write_tconf).
 */
data class DaemonSyncConfig(
    val activePreset: DaemonCombatPreset = DaemonCombatPreset.SMG_STEADY_SPRAY,
    val autoApplyDaemonRoot: Boolean = true,
    val zoneXMin: Float = 0.45f,
    val gainX: Float = 4.60f,
    val gainYDown: Float = 24.00f,
    val optDriveCap: Boolean = false,
    val optSoftBrake: Boolean = false,
    val optVelCorridor: Boolean = false,
    val tiltDeg: Float = 0.0f,
    val autoTilt: Boolean = false,
    val kSlope: Float = 2.75f,
    val leadGain: Float = 3.40f,
    val leadMax: Float = 2.50f,
    val breakPx: Float = 56.0f,
    val jUnhookPx: Float = 8.0f,
    val jSpanPx: Float = 36.0f,
    val pressureGain: Float = 0.0f,
    val cushionPxFar: Float = 300.0f,
    val cushionPxClose: Float = 640.0f,
    val cushionGain: Float = 28.00f,
    val headPxFar: Float = 620.0f,
    val headPxClose: Float = 1100.0f,
    val brakeRatio: Float = 1.00f,
    val brakeMinOutPx: Float = 1280.0f,
    val conePower: Float = 0.08f,
    val sustainDelayS: Float = 0.01f,
    val sustainUpClamp: Float = 42.00f,
    val sustainDownDamp: Float = 0.30f,
    val sustainXMicro: Float = 2.25f,
    val sustainXGain: Float = 6.40f,
    val sustainEscapePx: Float = 8f,
    val camGainLow: Float = 1.95f,
    val camYLow: Float = 1.95f,
    val camVMid: Float = 420f,
    val camEuroCutoff: Float = 14.0f,
    val camEuroBeta: Float = 0.90f,
    val gainYBase: Float = 17.00f,
    val gainYMax: Float = 80.00f,
    val velLowPx: Float = 4f,
    val velHighPx: Float = 115f,
    val targetDpi: Int = 480,
    val fps120: Boolean = false
)

data class EngineConfig(
    val enabled: Boolean = true,
    val mode: EngineMode = EngineMode.CUSTOM,
    val weaponPreset: WeaponPreset = WeaponPreset.SMG,
    val strafeMode: Boolean = true,
    val gMid: Float = 16.00f,
    val breakBoost: Float = 2.95f,
    val brakeGain: Float = 26.00f,
    val sustainUpGain: Float = 42.00f,
    val camGainHigh: Float = 3.40f,
    val downBoostMax: Float = 38.00f,
    val strafeXBoost: Float = 6.00f,
    val activeModules: Set<CustomModuleId> = setOf(
        CustomModuleId.SYNC_TANH,
        CustomModuleId.JDRAG_BULLET_SYNC,
        CustomModuleId.EURO_FILTER
    ),
    val syncSpeed: Float = 45f,
    val syncMotivity: Float = 2.95f,
    val syncSmooth: Float = 0.24f,
    val headLockStrength: Float = 0.08f,
    val headBandWidth: Float = 1100f,
    val shotDelayMs: Float = 48f,
    val headHoldMs: Float = 135f,
    val jdragValleyBoost: Float = 2.05f,
    val driveCapMax: Float = 88.00f,
    val corridorXDamp: Float = 0.85f,
    val euroMinCutoff: Float = 18.0f,
    val euroBeta: Float = 1.25f,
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
        "cr_boost_mult" -> copy(closeRange = closeRange.copy(boostMult = value.coerceIn(1.00f, 10.00f)))
        "cr_f1_jerk_boost" -> copy(closeRange = closeRange.copy(f1JerkBoost = value.coerceIn(1.00f, 8.00f)))
        "cr_snap_kick_px" -> copy(closeRange = closeRange.copy(snapKickPx = value.coerceIn(0f, 280f)))
        "cr_punch_px" -> copy(closeRange = closeRange.copy(punchPx = value.coerceIn(24f, 220f)))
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
            jdragValleyBoost = 2.05f,
            strafeMode = true,
            gMid = 16.00f,
            breakBoost = 2.95f,
            brakeGain = 26.00f,
            sustainUpGain = 42.00f,
            camGainHigh = 3.40f,
            downBoostMax = 38.00f,
            strafeXBoost = 6.00f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 45f,
            syncMotivity = 2.95f,
            syncSmooth = 0.24f,
            headBandWidth = 1100f,
            driveCapMax = 88.00f,
            corridorXDamp = 0.85f,
            euroMinCutoff = 18.0f,
            euroBeta = 1.25f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(enabled = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 4.60f,
                gainYDown = 24.00f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.75f,
                leadGain = 3.40f,
                leadMax = 2.50f,
                breakPx = 56.0f,
                jUnhookPx = 8.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 300.0f,
                cushionPxClose = 640.0f,
                cushionGain = 28.00f,
                headPxFar = 620.0f,
                headPxClose = 1100.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1280.0f,
                conePower = 0.08f,
                sustainDelayS = 0.01f,
                sustainUpClamp = 42.00f,
                sustainDownDamp = 0.30f,
                sustainXMicro = 2.25f,
                sustainXGain = 6.40f,
                sustainEscapePx = 8f,
                camGainLow = 1.95f,
                camYLow = 1.95f,
                camVMid = 420f,
                camEuroCutoff = 14.0f,
                camEuroBeta = 0.90f,
                gainYBase = 17.00f,
                gainYMax = 80.00f,
                velLowPx = 4f,
                velHighPx = 115f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.SCOPE_2X_4X -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 14.50f,
            breakBoost = 3.10f,
            brakeGain = 24.00f,
            sustainUpGain = 38.00f,
            camGainHigh = 3.20f,
            downBoostMax = 38.00f,
            strafeXBoost = 5.60f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 50f,
            syncMotivity = 2.80f,
            syncSmooth = 0.25f,
            headBandWidth = 1040f,
            driveCapMax = 82.00f,
            corridorXDamp = 0.84f,
            euroMinCutoff = 17.5f,
            euroBeta = 1.20f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(scopeBypass = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 4.40f,
                gainYDown = 24.00f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.65f,
                leadGain = 3.20f,
                leadMax = 2.35f,
                breakPx = 58.0f,
                jUnhookPx = 8.0f,
                jSpanPx = 36.0f,
                cushionPxFar = 290.0f,
                cushionPxClose = 600.0f,
                cushionGain = 26.00f,
                headPxFar = 580.0f,
                headPxClose = 1040.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1200.0f,
                conePower = 0.09f,
                sustainDelayS = 0.01f,
                sustainUpClamp = 38.00f,
                sustainDownDamp = 0.30f,
                sustainXMicro = 2.15f,
                sustainXGain = 6.00f,
                sustainEscapePx = 8f,
                camGainLow = 1.85f,
                camYLow = 1.85f,
                camVMid = 440f,
                camEuroCutoff = 13.5f,
                camEuroBeta = 0.85f,
                gainYBase = 15.50f,
                gainYMax = 75.00f,
                velLowPx = 5f,
                velHighPx = 125f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.MOVING_ALLROUND -> EngineConfig(
            enabled = true,
            mode = EngineMode.CUSTOM,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 14.00f,
            breakBoost = 2.80f,
            brakeGain = 22.00f,
            sustainUpGain = 35.00f,
            camGainHigh = 3.30f,
            downBoostMax = 35.00f,
            strafeXBoost = 6.20f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 52f,
            syncMotivity = 2.75f,
            syncSmooth = 0.26f,
            headBandWidth = 960f,
            driveCapMax = 76.00f,
            corridorXDamp = 0.80f,
            euroMinCutoff = 17.0f,
            euroBeta = 1.15f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange.copy(enabled = true),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 4.80f,
                gainYDown = 22.00f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.55f,
                leadGain = 3.00f,
                leadMax = 2.25f,
                breakPx = 54.0f,
                jUnhookPx = 7.0f,
                jSpanPx = 32.0f,
                cushionPxFar = 260.0f,
                cushionPxClose = 560.0f,
                cushionGain = 24.00f,
                headPxFar = 540.0f,
                headPxClose = 960.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1100.0f,
                conePower = 0.08f,
                sustainDelayS = 0.01f,
                sustainUpClamp = 35.00f,
                sustainDownDamp = 0.32f,
                sustainXMicro = 2.30f,
                sustainXGain = 6.60f,
                sustainEscapePx = 9f,
                camGainLow = 1.90f,
                camYLow = 1.90f,
                camVMid = 440f,
                camEuroCutoff = 13.0f,
                camEuroBeta = 0.85f,
                gainYBase = 15.00f,
                gainYMax = 70.00f,
                velLowPx = 5f,
                velHighPx = 135f,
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
            jdragValleyBoost = 2.45f,
            strafeMode = true,
            gMid = 17.50f,
            breakBoost = 3.90f,
            brakeGain = 25.00f,
            sustainUpGain = 38.00f,
            camGainHigh = 3.60f,
            downBoostMax = 42.00f,
            strafeXBoost = 6.00f,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.JDRAG_BULLET_SYNC,
                CustomModuleId.EURO_FILTER
            ),
            syncSpeed = 42f,
            syncMotivity = 3.10f,
            headBandWidth = 880f,
            driveCapMax = 92.00f,
            corridorXDamp = 0.78f,
            euroMinCutoff = 19.5f,
            euroBeta = 1.40f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = CloseRangeHeadConfig(
                enabled = true,
                boostMult = 4.20f,
                f1JerkBoost = 3.30f,
                snapKickPx = 105f,
                punchPx = 92f,
                velMinPxS = 145f,
                settleDamp = 0.89f,
                scopeBypass = true
            ),
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 4.70f,
                gainYDown = 26.00f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.95f,
                leadGain = 3.90f,
                leadMax = 2.90f,
                breakPx = 64.0f,
                jUnhookPx = 10.0f,
                jSpanPx = 40.0f,
                cushionPxFar = 280.0f,
                cushionPxClose = 620.0f,
                cushionGain = 26.00f,
                headPxFar = 520.0f,
                headPxClose = 880.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1150.0f,
                conePower = 0.08f,
                sustainDelayS = 0.01f,
                sustainUpClamp = 38.00f,
                sustainDownDamp = 0.30f,
                sustainXMicro = 2.20f,
                sustainXGain = 6.20f,
                sustainEscapePx = 8f,
                camGainLow = 2.00f,
                camYLow = 2.00f,
                camVMid = 400f,
                camEuroCutoff = 15.0f,
                camEuroBeta = 0.95f,
                gainYBase = 18.50f,
                gainYMax = 84.00f,
                velLowPx = 4f,
                velHighPx = 110f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )

        DaemonCombatPreset.STOCK_1357 -> EngineConfig(
            enabled = true,
            mode = EngineMode.CORE,
            weaponPreset = WeaponPreset.AR,
            strafeMode = true,
            gMid = 7.50f,
            breakBoost = 1.65f,
            brakeGain = 11.50f,
            sustainUpGain = 18.00f,
            camGainHigh = 2.20f,
            downBoostMax = 28.00f,
            strafeXBoost = 3.60f,
            activeModules = emptySet(),
            syncSpeed = 100f,
            syncMotivity = 2.05f,
            syncSmooth = 0.35f,
            headBandWidth = 560f,
            driveCapMax = 42.00f,
            corridorXDamp = 0.72f,
            euroMinCutoff = 13.0f,
            euroBeta = 0.75f,
            fireZone = preserveFireZone,
            scopeConfig = preserveScopeConfig,
            gestureGate = preserveGestureGate,
            closeRange = preserveCloseRange,
            quickScope = preserveQuickScope,
            steadyClimb = preserveSteadyClimb,
            daemon = DaemonSyncConfig(
                activePreset = preset,
                autoApplyDaemonRoot = preserveAutoApplyRoot,
                gainX = 2.80f,
                gainYDown = 18.00f,
                optDriveCap = false,
                optSoftBrake = false,
                optVelCorridor = false,
                kSlope = 2.00f,
                leadGain = 1.80f,
                leadMax = 1.35f,
                breakPx = 46.0f,
                jUnhookPx = 6.0f,
                jSpanPx = 28.0f,
                cushionPxFar = 190.0f,
                cushionPxClose = 420.0f,
                cushionGain = 13.00f,
                headPxFar = 340.0f,
                headPxClose = 560.0f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 640.0f,
                conePower = 0.16f,
                sustainDelayS = 0.03f,
                sustainUpClamp = 18.00f,
                sustainDownDamp = 0.36f,
                sustainXMicro = 1.65f,
                sustainXGain = 3.80f,
                sustainEscapePx = 11f,
                camGainLow = 1.50f,
                camYLow = 1.50f,
                camVMid = 520f,
                camEuroCutoff = 10.5f,
                camEuroBeta = 0.65f,
                gainYBase = 8.00f,
                gainYMax = 38.00f,
                velLowPx = 10f,
                velHighPx = 220f,
                targetDpi = preserveDpi,
                fps120 = preserveFps120
            )
        )
    }

    fun applySteadySprayTier(config: EngineConfig, tier: SteadySprayTier): EngineConfig = when (tier) {
        SteadySprayTier.DAM -> config.copy(
            gMid = 11.50f,
            breakBoost = 2.25f,
            brakeGain = 20.00f,
            sustainUpGain = 28.00f,
            downBoostMax = 28.00f,
            camGainHigh = 2.65f,
            strafeXBoost = 4.60f,
            syncSpeed = 60f,
            syncMotivity = 2.40f,
            driveCapMax = 64.00f,
            euroMinCutoff = 15.0f,
            euroBeta = 0.95f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = 3.60f,
                gainYBase = 12.20f,
                gainYMax = 58.00f,
                gainYDown = 18.00f,
                cushionGain = 20.00f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1020.0f,
                velLowPx = 7f,
                velHighPx = 160f,
                kSlope = 2.35f,
                sustainDelayS = 0.02f,
                sustainUpClamp = 28.00f,
                sustainDownDamp = 0.34f,
                sustainXGain = 4.90f,
                sustainEscapePx = 10f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 1500,
                durationMs = 1200,
                delayMs = 24,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.CAN_BANG -> config.copy(
            gMid = 16.00f,
            breakBoost = 2.95f,
            brakeGain = 26.00f,
            sustainUpGain = 42.00f,
            downBoostMax = 38.00f,
            camGainHigh = 3.40f,
            strafeXBoost = 6.00f,
            syncSpeed = 45f,
            syncMotivity = 2.95f,
            driveCapMax = 88.00f,
            euroMinCutoff = 18.0f,
            euroBeta = 1.25f,
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = 4.60f,
                gainYBase = 17.00f,
                gainYMax = 80.00f,
                gainYDown = 24.00f,
                cushionGain = 28.00f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1280.0f,
                velLowPx = 4f,
                velHighPx = 115f,
                kSlope = 2.75f,
                sustainDelayS = 0.01f,
                sustainUpClamp = 42.00f,
                sustainDownDamp = 0.30f,
                sustainXGain = 6.40f,
                sustainEscapePx = 8f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 2200,
                durationMs = 1400,
                delayMs = 18,
                decelTriggerPxS = 0
            )
        )
        SteadySprayTier.SIEU_MANH -> config.copy(
            gMid = 34.00f,
            breakBoost = 6.40f,
            brakeGain = 56.00f,
            sustainUpGain = 82.00f,
            downBoostMax = 72.00f,
            camGainHigh = 6.20f,
            strafeXBoost = 10.20f,
            syncSpeed = 24f,
            syncMotivity = 4.80f,
            driveCapMax = 148.00f,
            euroMinCutoff = 32.0f,
            euroBeta = 2.40f,
            closeRange = config.closeRange.copy(
                enabled = true,
                boostMult = 5.60f,
                f1JerkBoost = 4.30f,
                snapKickPx = 150f,
                punchPx = 110f,
                velMinPxS = 115f,
                settleDamp = 0.89f
            ),
            scopeConfig = config.scopeConfig.copy(
                baseGain = 23.00f,
                breakBoost = 6.20f,
                afterCap = 40.00f,
                stictionKickPx = 245f,
                derivKick = 2.35f,
                movingTrackX = 3.60f
            ),
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = 7.40f,
                gainYBase = 35.00f,
                gainYMax = 136.00f,
                gainYDown = 50.00f,
                cushionGain = 60.00f,
                brakeRatio = 1.00f,
                brakeMinOutPx = 1950.0f,
                velLowPx = 2f,
                velHighPx = 72f,
                kSlope = 3.80f,
                leadGain = 6.00f,
                leadMax = 3.90f,
                sustainDelayS = 0.01f,
                sustainUpClamp = 82.00f,
                sustainDownDamp = 0.25f,
                sustainXGain = 10.60f,
                sustainEscapePx = 6f
            ),
            steadyClimb = config.steadyClimb.copy(
                speedPxS = 4400,
                durationMs = 1900,
                delayMs = 15,
                decelTriggerPxS = 0
            )
        )
    }

    /**
     * 1-tap global Hyper-Sensitivity Turbo Booster (+40% across every active sensitivity axis, safely clamped to Hyper v9 hardMax).
     */
    fun applyHyperSensitivityBoost(config: EngineConfig, factor: Float = 1.40f): EngineConfig {
        val newGMid = (config.gMid * factor).coerceAtMost(80.0f)
        val newBreak = (config.breakBoost * factor).coerceAtMost(16.0f)
        val newBrake = (config.brakeGain * factor).coerceAtMost(120.0f)
        val newSustain = (config.sustainUpGain * factor).coerceAtMost(160.0f)
        val newCushion = (config.daemon.cushionGain * factor).coerceAtMost(120.0f)
        val newDownMax = (config.downBoostMax * factor).coerceAtMost(140.0f)
        val newDownBase = (config.daemon.gainYDown * factor).coerceAtMost(100.0f)
        val newGainYMax = (config.daemon.gainYMax * factor).coerceAtMost(220.0f)
        val newDriveCap = (config.driveCapMax * factor).coerceAtMost(220.0f)
        val newStrafeX = (config.strafeXBoost * factor).coerceAtMost(18.0f)
        val newSustainX = (config.daemon.sustainXGain * factor).coerceAtMost(18.0f)
        val newGainX = (config.daemon.gainX * factor).coerceAtMost(12.0f)
        val newCamHigh = (config.camGainHigh * factor).coerceAtMost(14.0f)
        val newMotivity = (config.syncMotivity * (1f + (factor - 1f) * 0.60f)).coerceAtMost(10.0f)
        val newVMid = (config.syncSpeed * 0.80f).coerceAtLeast(15f)
        val newMacroSpeed = (config.steadyClimb.speedPxS * factor).toInt().coerceIn(80, 7200)
        val newEuroCutoff = (config.euroMinCutoff * 1.25f).coerceIn(14.0f, 50.0f)
        val newEuroBeta = (config.euroBeta * 1.35f).coerceIn(0.85f, 4.50f)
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
                baseGain = round2((config.scopeConfig.baseGain * factor).coerceAtMost(45.0f)),
                breakBoost = round2((config.scopeConfig.breakBoost * (1f + (factor - 1f) * 0.65f)).coerceAtMost(14.0f)),
                afterCap = round2((config.scopeConfig.afterCap * factor).coerceAtMost(80.0f)),
                stictionKickPx = (config.scopeConfig.stictionKickPx * (1f + (factor - 1f) * 0.55f)).coerceAtMost(360f),
                derivKick = round2((config.scopeConfig.derivKick * (1f + (factor - 1f) * 0.60f)).coerceAtMost(5.0f)),
                movingTrackX = round2((config.scopeConfig.movingTrackX * factor).coerceAtMost(6.5f))
            ),
            closeRange = config.closeRange.copy(
                enabled = true,
                boostMult = round2((config.closeRange.boostMult * (1f + (factor - 1f) * 0.65f)).coerceAtMost(10.0f)),
                f1JerkBoost = round2((config.closeRange.f1JerkBoost * (1f + (factor - 1f) * 0.60f)).coerceAtMost(8.0f)),
                snapKickPx = (config.closeRange.snapKickPx * (1f + (factor - 1f) * 0.65f)).coerceAtMost(280f),
                velMinPxS = (config.closeRange.velMinPxS * 0.85f).coerceAtLeast(80f)
            ),
            steadyClimb = config.steadyClimb.copy(speedPxS = newMacroSpeed),
            daemon = config.daemon.copy(
                optDriveCap = false,
                gainX = round2(newGainX),
                gainYBase = round2((newGMid + 1.00f).coerceAtMost(80.0f)),
                gainYMax = round2(newGainYMax),
                gainYDown = round2(newDownBase),
                cushionGain = round2(newCushion),
                sustainUpClamp = round2(newSustain),
                sustainXGain = round2(newSustainX),
                leadGain = round2((config.daemon.leadGain * (1f + (factor - 1f) * 0.55f)).coerceAtMost(12.0f)),
                leadMax = round2((config.daemon.leadMax * (1f + (factor - 1f) * 0.45f)).coerceAtMost(6.0f)),
                kSlope = round2((config.daemon.kSlope * 1.18f).coerceAtMost(4.80f)),
                velLowPx = (config.daemon.velLowPx * 0.75f).coerceAtLeast(1f),
                velHighPx = (config.daemon.velHighPx * 0.82f).coerceAtLeast(50f),
                camGainLow = round2((config.daemon.camGainLow * (1f + (factor - 1f) * 0.5f)).coerceAtMost(6.0f)),
                camYLow = round2((config.daemon.camYLow * (1f + (factor - 1f) * 0.5f)).coerceAtMost(6.0f))
            )
        )
    }

    private fun round2(v: Float): Float = kotlin.math.round(v * 100f) / 100f
}

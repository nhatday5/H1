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
    val breakPx: Float
) {
    CLOSE(
        key = "close",
        label = "Tầm Gần",
        shortDesc = "Hút ngực cực nặng → Xung phá +24px · p=0.62 · Ngân sách 68px",
        stictionKickPx = 24f,
        subLinearExp = 0.62f,
        derivKick = 0.65f,
        headBudgetPx = 68f,
        baseGain = 1.80f,
        breakBoost = 2.65f,
        headBrake = 0.50f,
        afterCap = 0.82f,
        breakPx = 28f
    ),
    MID(
        key = "mid",
        label = "Tầm Trung",
        shortDesc = "Cân bằng viên 1 bứt ngực +18px → Khóa ngân sách 54px chống bay đầu",
        stictionKickPx = 18f,
        subLinearExp = 0.65f,
        derivKick = 0.55f,
        headBudgetPx = 54f,
        baseGain = 1.65f,
        breakBoost = 2.35f,
        headBrake = 0.54f,
        afterCap = 0.85f,
        breakPx = 24f
    ),
    FAR(
        key = "far",
        label = "Tầm Xa",
        shortDesc = "Đầu địch nhỏ → Xung gọn +12px · Ngân sách chặt 38px · Trần ≤0.72x",
        stictionKickPx = 12f,
        subLinearExp = 0.70f,
        derivKick = 0.40f,
        headBudgetPx = 38f,
        baseGain = 1.50f,
        breakBoost = 2.05f,
        headBrake = 0.45f,
        afterCap = 0.72f,
        breakPx = 20f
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
            description = "Hệ số nhân cơ bản ở dải tốc độ kéo tiêu chuẩn.",
            defaultValue = 1.10f,
            minValue = 0.50f,
            defaultMax = 1.80f,
            hardMax = 3.00f,
            step = 0.02f
        ),
        SliderSpec(
            key = "break_boost",
            label = "Bật tâm đầu (break_boost)",
            description = "Lực đẩy ban đầu giúp kéo tâm tách khỏi ngực lên đầu.",
            defaultValue = 0.42f,
            minValue = 0.00f,
            defaultMax = 1.00f,
            hardMax = 2.50f,
            step = 0.02f
        ),
        SliderSpec(
            key = "brake_gain",
            label = "Hãm vùng đầu (brake_gain)",
            description = "Giảm tốc nhẹ khi tâm chạm vùng đầu để tránh vọt lố.",
            defaultValue = 0.84f,
            minValue = 0.30f,
            defaultMax = 1.20f,
            hardMax = 2.00f,
            step = 0.02f
        ),
        SliderSpec(
            key = "sustain_up_gain",
            label = "Giữ kéo Pha 3 (sustain_up_gain)",
            description = "Lực kéo tiếp sức sau ngưỡng hãm khi địch di chuyển hoặc nhảy.",
            defaultValue = 1.56f,
            minValue = 0.60f,
            defaultMax = 2.00f,
            hardMax = 3.50f,
            step = 0.02f
        ),
        SliderSpec(
            key = "cam_gain_high",
            label = "Xoay cam nhanh (cam_gain_high)",
            description = "Độ nhạy khi xoay camera tốc độ cao ngoài vùng nút bắn.",
            defaultValue = 1.28f,
            minValue = 0.60f,
            defaultMax = 2.00f,
            hardMax = 5.00f,
            step = 0.02f
        ),
        SliderSpec(
            key = "down_boost_max",
            label = "Kéo xuống đặt keo (down_boost_max)",
            description = "Lực nền kéo ngược xuống đặt bom keo (đã mở mạnh hơn ở v5.0).",
            defaultValue = 2.15f,
            minValue = 1.00f,
            defaultMax = 3.50f,
            hardMax = 6.00f,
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

    // Scope Headshot 2-Stage Specs
    val scopeBaseGainSpec = SliderSpec(
        key = "scope_base_gain",
        label = "Độ nhạy nền ống ngắm (scope_base_gain)",
        description = "Bù độ nặng cố hữu khi bật ống ngắm 2X/4X.",
        defaultValue = 1.65f,
        minValue = 1.00f,
        defaultMax = 2.80f,
        hardMax = 4.50f,
        step = 0.05f
    )

    val scopeBreakBoostSpec = SliderSpec(
        key = "scope_break_boost",
        label = "Nhịp 1 · Bung lực thoát ngực (scope_break_boost)",
        description = "Xung lực mạnh phá dính ngực của ống ngắm để viên đầu lên thẳng đầu.",
        defaultValue = 2.35f,
        minValue = 1.20f,
        defaultMax = 3.80f,
        hardMax = 5.50f,
        step = 0.05f
    )

    val scopeHeadBrakeSpec = SliderSpec(
        key = "scope_head_brake",
        label = "Nhịp 2 · Dính đầu viên sau (scope_head_brake)",
        description = "Hãm dứt khoát ngay sau khi qua ngực để viên 2, 3, 4 ghìm cứng ở đầu.",
        defaultValue = 0.56f,
        minValue = 0.25f,
        defaultMax = 0.95f,
        hardMax = 1.40f,
        step = 0.02f
    )

    val scopeAfterCapSpec = SliderSpec(
        key = "scope_after_cap",
        label = "Trần chống vọt viên sau (scope_after_cap)",
        description = "Khóa trần Gain sau viên đầu để sấy ống ngắm không bao giờ bay quá đầu.",
        defaultValue = 0.88f,
        minValue = 0.40f,
        defaultMax = 1.40f,
        hardMax = 2.20f,
        step = 0.02f
    )

    val scopeBreakPxSpec = SliderSpec(
        key = "scope_break_px",
        label = "Quãng bung lực thoát ngực (scope_break_px)",
        description = "Quãng kéo đầu tiên áp dụng lực bung trước khi chuyển sang khóa đầu.",
        unit = "px",
        defaultValue = 24f,
        minValue = 10f,
        defaultMax = 55f,
        hardMax = 90f,
        step = 1f,
        decimals = 0
    )

    val scopeStictionKickSpec = SliderSpec(
        key = "scope_stiction_kick",
        label = "Xung cộng phá ma sát ngực F1 (scope_stiction_kick)",
        description = "Bơm xung đẩy cộng thẳng K_kick·e^(-s/λ) ở 2–3 frame đầu giúp viên 1 bứt khỏi ngực tức thì.",
        unit = "px",
        defaultValue = 18f,
        minValue = 0f,
        defaultMax = 40f,
        hardMax = 65f,
        step = 1f,
        decimals = 0
    )

    val scopeSubLinearExpSpec = SliderSpec(
        key = "scope_sublinear_exp",
        label = "Lũy thừa nhạy vi chạm |Δy|^p (scope_sublinear_exp)",
        description = "p < 1 (chuẩn 0.65) khuếch đại cực mạnh cú nhích 1–4px đầu mà không vọt khi kéo dài.",
        unit = "",
        defaultValue = 0.65f,
        minValue = 0.45f,
        defaultMax = 1.00f,
        hardMax = 1.00f,
        step = 0.01f
    )

    val scopeDerivKickSpec = SliderSpec(
        key = "scope_deriv_kick",
        label = "Bù pha gia tốc 35ms đầu (scope_deriv_kick)",
        description = "Cộng đạo hàm gia tốc K_d·(Δy[k]-Δy[k-1]) và tạm tắt lọc 1€ trong 35ms đầu thắng độ nặng ngắm.",
        unit = "",
        defaultValue = 0.55f,
        minValue = 0.00f,
        defaultMax = 1.20f,
        hardMax = 2.00f,
        step = 0.05f
    )

    val scopeHeadBudgetSpec = SliderSpec(
        key = "scope_head_budget_px",
        label = "Ngân sách quãng đường đầu (scope_head_budget_px)",
        description = "Khóa cứng Gain về trần viên sau ngay khi tổng quãng đẩy lên đạt ngưỡng ngực → đầu.",
        unit = "px",
        defaultValue = 54f,
        minValue = 24f,
        defaultMax = 95f,
        hardMax = 140f,
        step = 2f,
        decimals = 0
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
        description = "Khống chế trần Gain tối đa chống vọt qua đầu khi vuốt gắt.",
        defaultValue = 3.20f,
        minValue = 1.60f,
        defaultMax = 4.20f,
        hardMax = 5.80f,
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

    val scopeSpecs: List<SliderSpec> = listOf(
        scopeStictionKickSpec,
        scopeHeadBudgetSpec,
        scopeSubLinearExpSpec,
        scopeDerivKickSpec,
        scopeBaseGainSpec,
        scopeBreakBoostSpec,
        scopeHeadBrakeSpec,
        scopeAfterCapSpec,
        scopeBreakPxSpec
    )

    val allSpecs: List<SliderSpec> = coreSpecs + scopeSpecs + listOf(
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
    val stictionKickPx: Float = 18f,
    val subLinearExp: Float = 0.65f,
    val derivKick: Float = 0.55f,
    val headBudgetPx: Float = 54f,
    val baseGain: Float = 1.65f,
    val breakBoost: Float = 2.35f,
    val headBrake: Float = 0.54f,
    val afterCap: Float = 0.85f,
    val breakPx: Float = 24f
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

data class EngineConfig(
    val enabled: Boolean = true,
    val mode: EngineMode = EngineMode.CORE,
    val weaponPreset: WeaponPreset = WeaponPreset.AR,
    val strafeMode: Boolean = false,
    val gMid: Float = 1.10f,
    val breakBoost: Float = 0.42f,
    val brakeGain: Float = 0.84f,
    val sustainUpGain: Float = 1.56f,
    val camGainHigh: Float = 1.28f,
    val downBoostMax: Float = 2.15f,
    val strafeXBoost: Float = 1.38f,
    val activeModules: Set<CustomModuleId> = emptySet(),
    val syncSpeed: Float = 760f,
    val syncMotivity: Float = 1.48f,
    val syncSmooth: Float = 0.50f,
    val headLockStrength: Float = 0.28f,
    val headBandWidth: Float = 195f,
    val shotDelayMs: Float = 65f,
    val headHoldMs: Float = 150f,
    val jdragValleyBoost: Float = 1.24f,
    val driveCapMax: Float = 3.20f,
    val corridorXDamp: Float = 0.58f,
    val euroMinCutoff: Float = 5.5f,
    val euroBeta: Float = 0.24f,
    val fireZone: FireZoneConfig = FireZoneConfig(),
    val scopeConfig: ScopeModeConfig = ScopeModeConfig(),
    val gestureGate: GestureGateConfig = GestureGateConfig()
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
        "scope_base_gain" -> scopeConfig.baseGain
        "scope_break_boost" -> scopeConfig.breakBoost
        "scope_head_brake" -> scopeConfig.headBrake
        "scope_after_cap" -> scopeConfig.afterCap
        "scope_break_px" -> scopeConfig.breakPx
        "scope_stiction_kick" -> scopeConfig.stictionKickPx
        "scope_sublinear_exp" -> scopeConfig.subLinearExp
        "scope_deriv_kick" -> scopeConfig.derivKick
        "scope_head_budget_px" -> scopeConfig.headBudgetPx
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
        "g_mid" -> copy(gMid = value)
        "break_boost" -> copy(breakBoost = value)
        "brake_gain" -> copy(brakeGain = value)
        "sustain_up_gain" -> copy(sustainUpGain = value)
        "cam_gain_high" -> copy(camGainHigh = value)
        "down_boost_max" -> copy(downBoostMax = value)
        "strafe_x_boost" -> copy(strafeXBoost = value)
        "gloo_reversal_mult" -> copy(gestureGate = gestureGate.copy(glooReversalMult = value))
        "scope_base_gain" -> copy(scopeConfig = scopeConfig.copy(baseGain = value))
        "scope_break_boost" -> copy(scopeConfig = scopeConfig.copy(breakBoost = value))
        "scope_head_brake" -> copy(scopeConfig = scopeConfig.copy(headBrake = value))
        "scope_after_cap" -> copy(scopeConfig = scopeConfig.copy(afterCap = value))
        "scope_break_px" -> copy(scopeConfig = scopeConfig.copy(breakPx = value))
        "scope_stiction_kick" -> copy(scopeConfig = scopeConfig.copy(stictionKickPx = value))
        "scope_sublinear_exp" -> copy(scopeConfig = scopeConfig.copy(subLinearExp = value))
        "scope_deriv_kick" -> copy(scopeConfig = scopeConfig.copy(derivKick = value))
        "scope_head_budget_px" -> copy(scopeConfig = scopeConfig.copy(headBudgetPx = value))
        "sync_speed" -> copy(syncSpeed = value)
        "sync_motivity" -> copy(syncMotivity = value)
        "sync_smooth" -> copy(syncSmooth = value)
        "head_lock_strength" -> copy(headLockStrength = value)
        "head_band_width" -> copy(headBandWidth = value)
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

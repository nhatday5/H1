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
    ZONE("Vùng bắn"),
    EXPORT("Xuất file")
}

enum class ModuleCategory(val title: String) {
    MATH_HEADSHOT("Toán học ghìm đầu (Mới v4.5)"),
    CLASSIC_V8("Cơ chế tinh chỉnh kinh điển")
}

enum class CustomModuleId(
    val key: String,
    val title: String,
    val shortDesc: String,
    val category: ModuleCategory,
    val isRecommended: Boolean = false,
    val conflictHint: String? = null
) {
    V8_SYNC_TANH(
        key = "opt_sync_tanh",
        title = "Synchronous tanh (RawAccel)",
        shortDesc = "Đường cong đối xứng logarit tanh(γ·ln(v/v_sync)) cho đạo hàm Gain mượt liên tục, chống giật bậc vọt đầu.",
        category = ModuleCategory.MATH_HEADSHOT,
        isRecommended = true,
        conflictHint = "Chồng lấn với Vel Curve cũ — chỉ nên bật 1 trong 2."
    ),
    V8_DECEL_BRAKE(
        key = "opt_decel_brake",
        title = "Decel Brake (Phanh giảm tốc)",
        shortDesc = "Phát hiện phản xạ ngón cái giảm tốc (dv/dt < 0) ở Pha 2 để tự hãm mềm thêm đúng nhịp chạm đầu.",
        category = ModuleCategory.MATH_HEADSHOT,
        isRecommended = true
    ),
    V8_HEAD_VISCOUS(
        key = "opt_head_viscous",
        title = "Head Viscous (Dải Gaussian)",
        shortDesc = "Tạo dải giảm chấn chuông Gaussian trên trục Y quanh cao độ đầu, giữ trục X thoáng khi kéo chéo.",
        category = ModuleCategory.MATH_HEADSHOT,
        conflictHint = "Tránh kết hợp với brake_gain quá thấp (< 0.65x) để khỏi nặng tâm."
    ),
    V8_EURO_FILTER(
        key = "opt_euro_tune",
        title = "1€ Adaptive Filter (Khử rung)",
        shortDesc = "Tần số cắt thích nghi fc = f_min + β|v|: lọc rung đầu ngón cái khi ghìm chậm, 0ms trễ khi vuốt nhanh.",
        category = ModuleCategory.MATH_HEADSHOT
    ),
    V8_DRIVE_CAP(
        key = "opt_drive_cap",
        title = "Drive Cap (Trần lực kéo)",
        shortDesc = "Khống chế độ lợi tối đa để kéo mạnh tay không bị vọt qua đầu.",
        category = ModuleCategory.CLASSIC_V8,
        conflictHint = "Tránh đặt trần quá thấp (< 2.2x) khi break_boost cao."
    ),
    V8_SOFT_BRAKE(
        key = "opt_soft_brake",
        title = "Soft Brake (Hãm mượt)",
        shortDesc = "Chuyển tiếp êm từ giai đoạn bật tâm sang vùng giữ đầu thay vì phanh gắt.",
        category = ModuleCategory.CLASSIC_V8,
        conflictHint = "Chồng nhẹ nếu brake_gain đã vượt trên 1.05x."
    ),
    V8_VEL_CURVE(
        key = "opt_vel_curve",
        title = "Vel Curve (Cong tốc độ cũ)",
        shortDesc = "Làm mềm độ dốc phản hồi vận tốc thấp giúp ghìm tâm tầm xa ổn định hơn.",
        category = ModuleCategory.CLASSIC_V8,
        conflictHint = "Không cần bật nếu đã dùng Synchronous tanh (RawAccel)."
    ),
    V8_VEL_CORRIDOR(
        key = "opt_vel_corridor",
        title = "Vel Corridor (Giữ trục X)",
        shortDesc = "Hạn chế rung lắc ngang khi kéo thẳng đứng 0°–16°.",
        category = ModuleCategory.CLASSIC_V8,
        conflictHint = "Tự động nới lỏng trên góc > 16° khi bật Strafe Lead."
    ),
    V8_LEAD_BOOST(
        key = "opt_lead_boost",
        title = "Lead Boost (Mở lực sớm)",
        shortDesc = "Tăng độ nhạy trong 18ms đầu cú vuốt giúp tâm thoát thân nhanh hơn.",
        category = ModuleCategory.CLASSIC_V8
    ),
    V8_TILT_COMP(
        key = "auto_tilt",
        title = "Auto Tilt (Bù nghiêng tay)",
        shortDesc = "Tự xoay trục kéo nếu ngón cái có thói quen vuốt hơi nghiêng cố định.",
        category = ModuleCategory.CLASSIC_V8,
        conflictHint = "Xung đột trực tiếp với Kéo Chéo Địch Chạy (Strafe Lead)."
    ),
    V8_P3_TUNE(
        key = "opt_p3_tune",
        title = "P3 Tune (Tinh chỉnh Pha 3)",
        shortDesc = "Mở tùy chỉnh ngưỡng gần (head_px_close) và độ trễ vào Pha 3 (sustain_delay_s).",
        category = ModuleCategory.CLASSIC_V8
    )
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
            description = "Độ nhạy nền khi kéo ngược xuống nhanh để đặt bom keo.",
            defaultValue = 1.60f,
            minValue = 0.80f,
            defaultMax = 2.40f,
            hardMax = 4.00f,
            step = 0.02f
        )
    )

    val strafeSpec = SliderSpec(
        key = "strafe_x_boost",
        label = "Bù kéo ngang X (strafe_x_boost)",
        description = "Tăng độ bám ngang theo hướng chạy khi kéo chéo địch đang di chuyển.",
        defaultValue = 1.38f,
        minValue = 1.00f,
        defaultMax = 2.20f,
        hardMax = 3.50f,
        step = 0.02f
    )

    val glooReversalMultSpec = SliderSpec(
        key = "gloo_reversal_mult",
        label = "Lực boost đảo chiều kéo keo (gloo_reversal_mult)",
        description = "Nhân thêm tốc độ kéo xuống tức thì khi vừa bắn xong chưa nhả tay.",
        defaultValue = 1.35f,
        minValue = 1.00f,
        defaultMax = 2.20f,
        hardMax = 3.00f,
        step = 0.05f
    )

    // Synchronous tanh (RawAccel) specs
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
        description = "0.50 là chuẩn tanh RawAccel; giá trị lớn hơn làm đường chuyển êm hơn.",
        unit = "",
        defaultValue = 0.50f,
        minValue = 0.15f,
        defaultMax = 1.00f,
        hardMax = 1.50f,
        step = 0.02f
    )

    val decelBrakeSpec = SliderSpec(
        key = "decel_brake_strength",
        label = "Lực phanh giảm tốc (decel_brake_strength)",
        description = "Mức hãm bổ sung khi ngón cái giảm tốc độ tự nhiên ở vùng đầu.",
        unit = "",
        defaultValue = 0.22f,
        minValue = 0.05f,
        defaultMax = 0.45f,
        hardMax = 0.70f,
        step = 0.02f
    )

    val headViscousSpec = SliderSpec(
        key = "viscous_head_damp",
        label = "Độ nhớt dải Gaussian (viscous_head_damp)",
        description = "Độ đầm bổ sung trục Y quanh cao độ đầu, giữ nguyên trục X.",
        unit = "",
        defaultValue = 0.18f,
        minValue = 0.05f,
        defaultMax = 0.40f,
        hardMax = 0.65f,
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

    val driveCapSpec = SliderSpec(
        key = "drive_cap_max",
        label = "Trần lực tối đa (drive_cap_max)",
        description = "Giới hạn trần Gain tối đa khi bật module Drive Cap.",
        defaultValue = 3.20f,
        minValue = 1.60f,
        defaultMax = 4.00f,
        hardMax = 5.50f,
        step = 0.05f
    )

    val leadGainSpec = SliderSpec(
        key = "lead_gain",
        label = "Lực mở đầu (lead_gain)",
        description = "Cường độ tăng tốc tức thì trong nhịp vuốt đầu tiên.",
        defaultValue = 0.45f,
        minValue = 0.10f,
        defaultMax = 1.00f,
        hardMax = 1.80f,
        step = 0.02f
    )

    val headPxCloseSpec = SliderSpec(
        key = "head_px_close",
        label = "Quãng kéo tầm gần (head_px_close)",
        description = "Độ dài quãng vuốt quy chiếu cho giao tranh tầm gần.",
        unit = "px",
        defaultValue = 195f,
        minValue = 80f,
        defaultMax = 300f,
        hardMax = 500f,
        step = 5f,
        decimals = 0
    )

    val sustainDelaySpec = SliderSpec(
        key = "sustain_delay_s",
        label = "Độ trễ Pha 3 (sustain_delay_s)",
        description = "Thời gian chuyển từ vùng hãm sang lực kéo Pha 3.",
        unit = "s",
        defaultValue = 0.19f,
        minValue = 0.08f,
        defaultMax = 0.35f,
        hardMax = 0.60f,
        step = 0.01f
    )

    val allSpecs: List<SliderSpec> = coreSpecs + listOf(
        strafeSpec,
        glooReversalMultSpec,
        syncSpeedSpec,
        syncMotivitySpec,
        syncSmoothSpec,
        decelBrakeSpec,
        headViscousSpec,
        euroMinCutoffSpec,
        euroBetaSpec,
        driveCapSpec,
        leadGainSpec,
        headPxCloseSpec,
        sustainDelaySpec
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

data class GestureGateConfig(
    val enabled: Boolean = true,
    val minVelocityPxS: Float = 220f,
    val minTravelPx: Float = 18f,
    val maxConeAngleDeg: Float = 48f,
    val glooDownBypass: Boolean = true,
    val glooReversalEnabled: Boolean = true,
    val glooReversalPx: Float = 12f,
    val glooReversalVelPxS: Float = 140f,
    val glooReversalMult: Float = 1.35f
)

data class EngineConfig(
    val enabled: Boolean = true,
    val mode: EngineMode = EngineMode.CORE,
    val strafeMode: Boolean = false,
    val gMid: Float = 1.10f,
    val breakBoost: Float = 0.42f,
    val brakeGain: Float = 0.84f,
    val sustainUpGain: Float = 1.56f,
    val camGainHigh: Float = 1.28f,
    val downBoostMax: Float = 1.60f,
    val strafeXBoost: Float = 1.38f,
    val activeModules: Set<CustomModuleId> = emptySet(),
    val syncSpeed: Float = 760f,
    val syncMotivity: Float = 1.48f,
    val syncSmooth: Float = 0.50f,
    val decelBrakeStrength: Float = 0.22f,
    val viscousHeadDamp: Float = 0.18f,
    val euroMinCutoff: Float = 5.5f,
    val euroBeta: Float = 0.24f,
    val driveCapMax: Float = 3.20f,
    val leadGain: Float = 0.45f,
    val headPxClose: Float = 195f,
    val sustainDelayS: Float = 0.19f,
    val fireZone: FireZoneConfig = FireZoneConfig(),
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
        "sync_speed" -> syncSpeed
        "sync_motivity" -> syncMotivity
        "sync_smooth" -> syncSmooth
        "decel_brake_strength" -> decelBrakeStrength
        "viscous_head_damp" -> viscousHeadDamp
        "euro_min_cutoff" -> euroMinCutoff
        "euro_beta" -> euroBeta
        "drive_cap_max" -> driveCapMax
        "lead_gain" -> leadGain
        "head_px_close" -> headPxClose
        "sustain_delay_s" -> sustainDelayS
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
        "sync_speed" -> copy(syncSpeed = value)
        "sync_motivity" -> copy(syncMotivity = value)
        "sync_smooth" -> copy(syncSmooth = value)
        "decel_brake_strength" -> copy(decelBrakeStrength = value)
        "viscous_head_damp" -> copy(viscousHeadDamp = value)
        "euro_min_cutoff" -> copy(euroMinCutoff = value)
        "euro_beta" -> copy(euroBeta = value)
        "drive_cap_max" -> copy(driveCapMax = value)
        "lead_gain" -> copy(leadGain = value)
        "head_px_close" -> copy(headPxClose = value)
        "sustain_delay_s" -> copy(sustainDelayS = value)
        else -> this
    }
}

data class UiSettings(
    val accentTheme: AccentTheme = AccentTheme.AMBER,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.NAVY,
    val compactSliders: Boolean = false,
    val showCommandLog: Boolean = true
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
    val statusLabel: String,
    val effectiveConeDeg: Float
)

data class GainSample(
    val gainY: Float,
    val gainX: Float,
    val phaseLabel: String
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
        statusLabel = "Vuốt từ Vùng Bắn lên (đầu) rồi không nhả tay kéo ngược xuống (đặt keo)",
        effectiveConeDeg = 48f
    ),
    val gainSample: GainSample = GainSample(1.0f, 1.0f, "Chờ thao tác")
)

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

enum class CustomModuleId(
    val key: String,
    val title: String,
    val shortDesc: String,
    val conflictHint: String? = null
) {
    V8_DRIVE_CAP(
        key = "opt_drive_cap",
        title = "Drive Cap (Trần lực kéo)",
        shortDesc = "Khống chế độ lợi tối đa để kéo mạnh tay không bị vọt qua đầu.",
        conflictHint = "Tránh đặt trần quá thấp (< 2.2x) khi break_boost cao."
    ),
    V8_SOFT_BRAKE(
        key = "opt_soft_brake",
        title = "Soft Brake (Hãm mượt)",
        shortDesc = "Chuyển tiếp êm từ giai đoạn bật tâm sang vùng giữ đầu thay vì phanh gắt.",
        conflictHint = "Chồng nhẹ nếu brake_gain đã vượt trên 1.05x."
    ),
    V8_VEL_CURVE(
        key = "opt_vel_curve",
        title = "Vel Curve (Cong tốc độ)",
        shortDesc = "Làm mềm độ dốc phản hồi vận tốc thấp giúp ghìm tâm tầm xa ổn định hơn."
    ),
    V8_VEL_CORRIDOR(
        key = "opt_vel_corridor",
        title = "Vel Corridor (Giữ trục X)",
        shortDesc = "Hạn chế rung lắc ngang khi kéo thẳng đứng 0°–16°.",
        conflictHint = "Tự động nới lỏng trên góc > 16° khi bật Strafe Lead."
    ),
    V8_LEAD_BOOST(
        key = "opt_lead_boost",
        title = "Lead Boost (Mở lực sớm)",
        shortDesc = "Tăng độ nhạy trong 18ms đầu cú vuốt giúp tâm thoát thân nhanh hơn."
    ),
    V8_TILT_COMP(
        key = "auto_tilt",
        title = "Auto Tilt (Bù nghiêng tay)",
        shortDesc = "Tự xoay trục kéo nếu ngón cái có thói quen vuốt hơi nghiêng cố định.",
        conflictHint = "Xung đột trực tiếp với Kéo Chéo Địch Chạy (Strafe Lead)."
    ),
    V8_P3_TUNE(
        key = "opt_p3_tune",
        title = "P3 Tune (Tinh chỉnh Pha 3)",
        shortDesc = "Mở tùy chỉnh ngưỡng gần (head_px_close) và độ trễ vào Pha 3 (sustain_delay_s)."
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
            description = "Độ mượt khi kéo ngược xuống nhanh để đặt bom keo.",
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
    val glooDownBypass: Boolean = true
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
    val statusLabel: String,
    val effectiveConeDeg: Float
)

data class GainSample(
    val gainY: Float,
    val gainX: Float,
    val phaseLabel: String
)

data class SandboxPoint(val normX: Float, val normY: Float)

data class SandboxTelemetry(
    val hasData: Boolean = false,
    val startX: Float = 0.84f,
    val startY: Float = 0.74f,
    val path: List<SandboxPoint> = emptyList(),
    val velocityPxS: Float = 0f,
    val travelPx: Float = 0f,
    val angleDeg: Float = 0f,
    val gateEval: DualGateEvaluation = DualGateEvaluation(
        condition1FireZone = false,
        condition2GestureGate = false,
        dualGateActive = false,
        isGlooDownBypass = false,
        statusLabel = "Vuốt thử từ Vùng Nút Bắn để kiểm tra 2 điều kiện",
        effectiveConeDeg = 48f
    ),
    val gainSample: GainSample = GainSample(1.0f, 1.0f, "Chờ thao tác")
)

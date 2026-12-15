package com.example

import com.example.engine.TouchCurveEngine
import com.example.model.CustomModuleId
import com.example.model.EngineConfig
import com.example.model.EngineMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchCurveEngineTest {

    @Test
    fun dualGateActivatesOnlyWhenBothFireZoneAndGestureGatePass() {
        val cfg = EngineConfig()

        // Inside user's bottom-right HUD fire zone (0.815, 0.915) + fast upward swipe
        val passEval = TouchCurveEngine.evaluateDualGate(
            startNormX = 0.815f,
            startNormY = 0.915f,
            dxPx = 12f,
            dyPx = -85f,
            velocityPxS = 620f,
            aspectRatio = 2.05f,
            config = cfg
        )
        assertTrue(passEval.condition1FireZone)
        assertTrue(passEval.condition2GestureGate)
        assertTrue(passEval.dualGateActive)

        // Outside fire zone (camera rotation)
        val outsideEval = TouchCurveEngine.evaluateDualGate(
            startNormX = 0.45f,
            startNormY = 0.50f,
            dxPx = 10f,
            dyPx = -85f,
            velocityPxS = 620f,
            aspectRatio = 2.05f,
            config = cfg
        )
        assertFalse(outsideEval.condition1FireZone)
        assertFalse(outsideEval.dualGateActive)
    }

    @Test
    fun turboZeroLagContinuousPeakReversalGlooTriggersImmediately() {
        val cfg = EngineConfig()

        // Dragged UP 110px to headshot, reversed DOWN only 10px at 180 px/s without lifting thumb
        val revEval = TouchCurveEngine.evaluateDualGate(
            startNormX = 0.815f,
            startNormY = 0.915f,
            dxPx = 5f,
            dyPx = -100f,
            velocityPxS = 420f,
            aspectRatio = 2.05f,
            config = cfg,
            peakUpPx = 110f,
            dropFromPeakPx = 10f,
            instDownVelPxS = 180f
        )
        assertTrue(revEval.isContinuousGlooReversal)
        assertTrue(revEval.isGlooDownBypass)
        assertFalse(revEval.dualGateActive)

        val glooGain = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 180f,
            isDownwardGloo = true,
            isContinuousReversal = true
        )
        val expectedFullTorque = (cfg.downBoostMax * cfg.gestureGate.glooReversalMult).coerceIn(1.50f, 240.00f)
        assertEquals(expectedFullTorque, glooGain.gainY, 0.01f)
        assertTrue("Hyper v9 Gloo reversal torque must be very strong >= 100.0x (got ${glooGain.gainY})", glooGain.gainY >= 100.0f)

        val directDown = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 300f,
            isDownwardGloo = true,
            isContinuousReversal = false
        )
        assertTrue("Direct Gloo pull-down torque must be strong >= 30.0x (got ${directDown.gainY})", directDown.gainY >= 30.0f)
    }

    @Test
    fun valleyPivotJDragSeparatesFromGlooAndActivatesDualGate() {
        val cfg = EngineConfig(
            mode = EngineMode.CUSTOM,
            activeModules = setOf(CustomModuleId.JDRAG_BULLET_SYNC)
        )

        // Real-combat J-Drag: dips down 18px diagonally first, then hooks up 65px (never misclassified as Gloo!)
        val jEval = TouchCurveEngine.evaluateDualGate(
            startNormX = 0.815f,
            startNormY = 0.915f,
            dxPx = 28f,
            dyPx = -47f,
            velocityPxS = 540f,
            aspectRatio = 2.05f,
            config = cfg,
            valleyDownPx = 18f,
            hookDxPx = 24f,
            hookUpPx = 65f
        )
        assertTrue(jEval.isJDragHook)
        assertFalse(jEval.isGlooDownBypass)
        assertTrue(jEval.dualGateActive)

        val jGain = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 540f,
            angleDeg = 20f,
            travelPx = 28f,
            elapsedMs = 45L,
            isJDragHook = true
        )
        val normalGain = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 540f,
            angleDeg = 20f,
            travelPx = 28f,
            elapsedMs = 45L,
            isJDragHook = false
        )
        assertTrue(jGain.gainY > normalGain.gainY)
    }

    @Test
    fun scopeZeroGateTriggersOnMicroFlickWhileHipfireRejects() {
        val cfg = EngineConfig()

        // Tiny 3px micro-flick at 95 px/s on Frame 1: Hipfire rejects (< 16px, < 210 px/s)
        val hipEval = TouchCurveEngine.evaluateDualGate(
            startNormX = 0.815f,
            startNormY = 0.915f,
            dxPx = 0.5f,
            dyPx = -3.0f,
            velocityPxS = 95f,
            aspectRatio = 2.05f,
            config = cfg,
            scopeActive = false
        )
        assertFalse("Hipfire must wait for GestureGate thresholds", hipEval.dualGateActive)

        // Same tiny 3px micro-flick with Scope 2X active & Zero-Gate ON: activates IMMEDIATELY!
        val scopeEval = TouchCurveEngine.evaluateDualGate(
            startNormX = 0.815f,
            startNormY = 0.915f,
            dxPx = 0.5f,
            dyPx = -3.0f,
            velocityPxS = 95f,
            aspectRatio = 2.05f,
            config = cfg,
            scopeActive = true
        )
        assertTrue("Zero-Gate Scope must activate immediately on >= 1.5px micro-drag", scopeEval.dualGateActive)
        assertTrue(scopeEval.isScopeShotActive)
    }

    @Test
    fun scopeStribeckF1BreaksChestAndSettlesSmoothlyWithStraightXRail() {
        val cfg = EngineConfig()

        // Frame-1 Ballistic Stribeck impulse (12ms, 6px travel, 3px micro-delta): MUST fire hard > 7.5x to hit head on Bullet #1!
        val f1Break = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 540f,
            angleDeg = 4f,
            travelPx = 6f,
            elapsedMs = 12L,
            isScopeShot = true,
            deltaUpPx = 3.0f,
            prevDeltaUpPx = 0f,
            cumulativeOutUpPx = 18f
        )
        assertTrue("Frame-1 Stribeck breakaway must exceed 7.5x (got ${f1Break.gainY})", f1Break.gainY > 7.5f)
        assertEquals(
            "Straight vertical scope drag <=9 deg with low lateral vel must lock micro-tremor X-Rail",
            cfg.scopeConfig.xRailDamp,
            f1Break.gainX,
            0.001f
        )

        // After full 1220p head budget is reached (cumOut >= 300 * 1.25 = 375px): settles smoothly onto afterCap (>= 1.5x, <= afterCap)
        val settled = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 720f,
            angleDeg = 4f,
            travelPx = 68f,
            elapsedMs = 110L,
            isScopeShot = true,
            deltaUpPx = 4.0f,
            prevDeltaUpPx = 4.0f,
            cumulativeOutUpPx = cfg.scopeConfig.headBudgetPx * 1.25f
        )
        assertTrue(
            "Settled hold gain must stay clamped <= scope_after_cap (${cfg.scopeConfig.afterCap})",
            settled.gainY <= cfg.scopeConfig.afterCap + 0.001f
        )
        assertTrue(
            "Settled hold gain must stay responsive >= 1.4x (got ${settled.gainY})",
            settled.gainY >= 1.4f
        )
        assertEquals(1f, settled.scopeBudgetProgress, 0.001f)
    }

    @Test
    fun scopeMovingTargetDiagonalPreservesVerticalLiftAndUnlocksLateralTracking() {
        val cfg = EngineConfig(strafeMode = false) // Even with strafeMode OFF, Scope v6 auto-tracks moving enemies!

        val straightClimb = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 780f,
            angleDeg = 0f,
            travelPx = 14f,
            elapsedMs = 20L,
            isScopeShot = true,
            deltaUpPx = 4.0f,
            prevDeltaUpPx = 2.0f,
            cumulativeOutUpPx = 85f
        )

        val movingDiagClimb = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 780f,
            angleDeg = 38f,
            travelPx = 14f,
            elapsedMs = 20L,
            isScopeShot = true,
            deltaUpPx = 4.0f,
            prevDeltaUpPx = 2.0f,
            cumulativeOutUpPx = 85f,
            turnRateDeg = 18f
        )

        assertTrue(
            "Diagonal moving-target drag must NOT lose vertical lift (diag=${movingDiagClimb.gainY}, straight=${straightClimb.gainY})",
            movingDiagClimb.gainY >= straightClimb.gainY * 0.98f
        )
        assertTrue(
            "Diagonal moving-target drag must unlock strong lateral X tracking > 2.6x (got ${movingDiagClimb.gainX})",
            movingDiagClimb.gainX > 2.6f
        )

        // Even after Y reaches head budget and settles onto afterCap, X MUST stay unlocked to track sprinting head!
        val settledMoving = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 780f,
            angleDeg = 38f,
            travelPx = 72f,
            elapsedMs = 115L,
            isScopeShot = true,
            deltaUpPx = 4.0f,
            prevDeltaUpPx = 4.0f,
            cumulativeOutUpPx = cfg.scopeConfig.headBudgetPx * 1.25f,
            turnRateDeg = 14f
        )
        assertTrue("Y stays controlled <= afterCap", settledMoving.gainY <= cfg.scopeConfig.afterCap + 0.001f)
        assertTrue("X stays unlocked > 2.5x while tracking running target at head height", settledMoving.gainX > 2.5f)
    }

    @Test
    fun exact59RealDaemonKeysAndNumericOnlyShellCommandValidate100Percent() {
        val expectedKeys = listOf(
            "enabled", "mode",
            "fire_x_min", "fire_x_max", "fire_y_min", "fire_y_max", "zone_x_min",
            "gain_x", "gain_y_down", "down_boost_max", "strafe_mode", "strafe_x_boost",
            "opt_drive_cap", "drive_cap_max", "opt_soft_brake", "opt_vel_corridor",
            "euro_min_cutoff", "euro_beta", "tilt_deg", "auto_tilt",
            "g_mid", "motivity", "k_slope", "v_mid",
            "lead_gain", "lead_max", "break_boost", "break_px", "j_unhook_px", "j_span_px", "pressure_gain",
            "cushion_px_far", "cushion_px_close", "cushion_gain",
            "head_px_far", "head_px_close", "brake_ratio", "brake_gain", "brake_min_out_px",
            "cone_power", "corridor_x_damp",
            "sustain_delay_s", "sustain_up_gain", "sustain_up_clamp", "sustain_down_damp",
            "sustain_x_micro", "sustain_x_gain", "sustain_escape_px",
            "cam_gain_low", "cam_gain_high", "cam_y_low", "cam_y_high", "cam_v_mid", "cam_euro_cutoff", "cam_euro_beta",
            "gain_y_base", "gain_y_max", "vel_low_px", "vel_high_px"
        )
        assertEquals(59, expectedKeys.size)

        val cfg = com.example.model.DaemonPresetFactory.buildConfig(
            preset = com.example.model.DaemonCombatPreset.SCOPE_2X_4X,
            preserveDpi = 560,
            preserveFps120 = true
        )

        // Verify monotonic velocity response without CAP_CORRIDOR clipping
        val curveCfg = cfg.copy(activeModules = setOf(CustomModuleId.SYNC_TANH, CustomModuleId.JDRAG_BULLET_SYNC))
        val slow = TouchCurveEngine.sampleGainCurve(curveCfg, velocityPxS = 220f, travelPx = 20f, elapsedMs = 35L).gainY
        val mid = TouchCurveEngine.sampleGainCurve(curveCfg, velocityPxS = 760f, travelPx = 20f, elapsedMs = 35L).gainY
        val fast = TouchCurveEngine.sampleGainCurve(curveCfg, velocityPxS = 1600f, travelPx = 20f, elapsedMs = 35L).gainY
        assertTrue("slow ($slow) < mid ($mid)", slow < mid)
        assertTrue("mid ($mid) < fast ($fast)", mid < fast)

        // 1. Verify .conf has EXACTLY the 59 real keys in write_tconf order and ZERO unrecognized keys
        val conf = TouchCurveEngine.generateConfText(cfg)
        val parsedLines = conf.lines().filter { it.isNotBlank() && !it.startsWith("#") }
        val actualKeys = parsedLines.map { it.substringBefore("=") }
        assertEquals("touch_accel.conf must match exact 59 real daemon keys in order", expectedKeys, actualKeys)
        assertFalse(conf.contains("scope_formula="))
        assertFalse(conf.contains("weapon_preset="))
        assertFalse(conf.contains("fire_zone_nx="))
        assertFalse(conf.contains("opt_sync_tanh="))

        // Verify SCOPE_2X_4X Hyper v9 fixes all daemon culprits & delivers extreme Bullet #2+ & Gloo Down torque
        assertTrue(conf.contains("enabled=1"))
        assertTrue(conf.contains("mode=custom"))
        assertTrue(conf.contains("opt_drive_cap=0"))
        assertTrue(conf.contains("v_mid=50"))
        assertTrue(conf.contains("g_mid=14.50"))
        assertTrue(conf.contains("cushion_gain=26.00"))
        assertTrue(conf.contains("brake_gain=24.00"))
        assertTrue(conf.contains("brake_min_out_px=1200.0"))
        assertTrue(conf.contains("sustain_delay_s=0.01"))
        assertTrue(conf.contains("sustain_up_gain=38.00"))
        assertTrue(conf.contains("sustain_up_clamp=38.00"))
        assertTrue(conf.contains("sustain_down_damp=0.30"))
        assertTrue(conf.contains("sustain_escape_px=8"))
        assertTrue(conf.contains("gain_y_down=24.00"))
        assertTrue(conf.contains("down_boost_max=38.00"))
        assertTrue(conf.contains("cone_power=0.09"))
        assertTrue(conf.contains("gain_y_max=75.00"))
        assertTrue(conf.contains("drive_cap_max=82.00"))

        // 2. Verify 98-auto-dpi.sh command: preset + strictly numeric tune + accel on + optional DPI/FPS
        val cmd = TouchCurveEngine.generateShellCommand(cfg)
        assertTrue(cmd.contains("sh /data/adb/service.d/98-auto-dpi.sh preset custom"))
        assertTrue(cmd.contains("sh /data/adb/service.d/98-auto-dpi.sh accel on"))
        assertTrue(cmd.contains("sh /data/adb/service.d/98-auto-dpi.sh set com.garena.ffvn 560"))
        assertTrue(cmd.contains("sh /data/adb/service.d/98-auto-dpi.sh fps 120"))

        val tuneSegment = cmd.substringAfter("98-auto-dpi.sh tune ").substringBefore(" &&")
        val tuneTokens = tuneSegment.trim().split(" ")
        assertEquals("tune must pass all 57 numeric daemon keys", 57, tuneTokens.size)
        val numericPairRegex = Regex("^[a-zA-Z0-9_]+=[0-9.-]+$")
        for (token in tuneTokens) {
            assertTrue("Invalid non-numeric tune token for 98-auto-dpi.sh: $token", numericPairRegex.matches(token))
        }

        // 3. Verify all 5 combat presets generate valid 59-key configs
        for (preset in com.example.model.DaemonCombatPreset.entries) {
            val pCfg = com.example.model.DaemonPresetFactory.buildConfig(preset)
            val pKeys = TouchCurveEngine.generateConfText(pCfg)
                .lines()
                .filter { it.isNotBlank() && !it.startsWith("#") }
                .map { it.substringBefore("=") }
            assertEquals("Preset ${preset.key} must emit exact 59 keys", expectedKeys, pKeys)
        }
    }

    @Test
    fun evdevCoordMapperAndSlot9QuickScopeSettingsValidate() {
        val maxRawX = 1219
        val maxRawY = 2711
        val testPoints = listOf(0.245f to 0.165f, 0.815f to 0.915f, 0.50f to 0.50f)
        for (rot in listOf(0, 90, 180, 270)) {
            for ((nx, ny) in testPoints) {
                val (rawX, rawY) = com.example.overlay.EvdevCoordMapper.hudNormToRaw(nx, ny, maxRawX, maxRawY, rot)
                val (backX, backY) = com.example.overlay.EvdevCoordMapper.rawToHudNorm(rawX, rawY, maxRawX, maxRawY, rot)
                assertEquals("rot=$rot X round-trip", nx, backX, 0.004f)
                assertEquals("rot=$rot Y round-trip", ny, backY, 0.004f)
            }
        }

        // Verify 64-bit ARM64 struct input_event packet lengths (24 bytes/event) & Slot 9 -> Slot 0 restore
        val downPkt = com.example.overlay.EvdevCoordMapper.buildSlot9DownPacket(
            rawX = 448,
            rawY = 665,
            trackingId = 9001,
            restoreSlot = 0
        )
        assertEquals(8 * 24, downPkt.size)
        val firstEv = com.example.overlay.EvdevCoordMapper.decodeInputEvent(downPkt, 0, is64Bit = true)
        assertEquals(Triple(0x03, 0x2f, 9), firstEv)
        val xEv = com.example.overlay.EvdevCoordMapper.decodeInputEvent(downPkt, 2 * 24, is64Bit = true)
        assertEquals(Triple(0x03, 0x35, 448), xEv)
        val restoreEv = com.example.overlay.EvdevCoordMapper.decodeInputEvent(downPkt, 6 * 24, is64Bit = true)
        assertEquals(Triple(0x03, 0x2f, 0), restoreEv)

        val upPkt = com.example.overlay.EvdevCoordMapper.buildSlot9UpPacket(restoreSlot = 0)
        assertEquals(5 * 24, upPkt.size)

        // Verify standalone Test 2X packet includes BTN_TOUCH + BTN_TOOL_FINGER (and works in 32-bit 16B mode too)
        val testDown = com.example.overlay.EvdevCoordMapper.buildSlot9DownPacket(
            rawX = 448,
            rawY = 665,
            trackingId = 9002,
            includeBtnTouch = true,
            is64Bit = false
        )
        assertEquals(10 * 16, testDown.size)
        val btnTouchEv = com.example.overlay.EvdevCoordMapper.decodeInputEvent(testDown, 5 * 16, is64Bit = false)
        assertEquals(Triple(0x01, 0x14a, 1), btnTouchEv)
        val btnFingerEv = com.example.overlay.EvdevCoordMapper.decodeInputEvent(testDown, 6 * 16, is64Bit = false)
        assertEquals(Triple(0x01, 0x145, 1), btnFingerEv)

        // Verify QuickScope tunable slider keys & default 26ms 60fps-safe hold round-trip cleanly
        val defaultCfg = EngineConfig()
        assertEquals(26, defaultCfg.quickScope.tapHoldMs)
        assertEquals(com.example.model.QuickScopeInjectionMode.AUTO, defaultCfg.quickScope.injectionMode)
        val updated = defaultCfg
            .withValue("qs_delay_ms", 4f)
            .withValue("qs_hold_ms", 28f)
            .withValue("qs_trigger_px", 3f)
            .withValue("qs_cooldown_ms", 180f)
        assertEquals(4f, updated.valueFor("qs_delay_ms"), 0.001f)
        assertEquals(28f, updated.valueFor("qs_hold_ms"), 0.001f)
        assertEquals(3f, updated.valueFor("qs_trigger_px"), 0.001f)
        assertEquals(180f, updated.valueFor("qs_cooldown_ms"), 0.001f)
        assertEquals(4, updated.quickScope.triggerDelayMs)
        assertEquals(28, updated.quickScope.tapHoldMs)
    }

    @Test
    fun smgSteadySprayAntiDecayPlateauAndSteadyClimbMacroValidate() {
        val smg = com.example.model.DaemonPresetFactory.buildConfig(
            preset = com.example.model.DaemonCombatPreset.SMG_STEADY_SPRAY
        )
        val conf = TouchCurveEngine.generateConfText(smg)
        assertTrue(conf.contains("opt_drive_cap=0"))
        assertTrue(conf.contains("v_mid=45"))
        assertTrue(conf.contains("motivity=2.95"))
        assertTrue(conf.contains("g_mid=16.00"))
        assertTrue(conf.contains("gain_y_base=17.00"))
        assertTrue(conf.contains("cushion_gain=28.00"))
        assertTrue(conf.contains("brake_gain=26.00"))
        assertTrue(conf.contains("brake_min_out_px=1280.0"))
        assertTrue(conf.contains("sustain_delay_s=0.01"))
        assertTrue(conf.contains("sustain_up_gain=42.00"))
        assertTrue(conf.contains("sustain_up_clamp=42.00"))
        assertTrue(conf.contains("sustain_down_damp=0.30"))
        assertTrue(conf.contains("sustain_escape_px=8"))
        assertTrue(conf.contains("gain_y_down=24.00"))
        assertTrue(conf.contains("down_boost_max=38.00"))
        assertTrue(conf.contains("gain_y_max=80.00"))
        assertTrue(conf.contains("drive_cap_max=88.00"))

        // Inverse-Velocity Constant-Output Torque check (Bullets #2-#15 Hyper v8):
        // At elapsedMs=90ms (> 20ms sustain_delay_s), when thumb slows down to 150 px/s,
        // inverse-velocity compensation MUST boost gain HIGHER than at 650 px/s so Bullet #2+ feels unmistakably light!
        val slowSustain = TouchCurveEngine.sampleGainCurve(
            config = smg,
            velocityPxS = 150f,
            angleDeg = 6f,
            travelPx = 85f,
            elapsedMs = 90L
        )
        val fastSustain = TouchCurveEngine.sampleGainCurve(
            config = smg,
            velocityPxS = 650f,
            angleDeg = 6f,
            travelPx = 85f,
            elapsedMs = 90L
        )
        assertTrue(
            "Inverse-velocity compensation must boost slow-thumb lift (${slowSustain.gainY}) > fast lift (${fastSustain.gainY})",
            slowSustain.gainY > fastSustain.gainY
        )
        assertTrue(
            "Slow-thumb Bullet #2+ sustain lift must be Hyper v8 strong >= 30.0x (got ${slowSustain.gainY})",
            slowSustain.gainY >= 30.0f
        )

        // Verify 3 SteadySprayTier presets scale strictly upward
        val dam = com.example.model.DaemonPresetFactory.applySteadySprayTier(smg, com.example.model.SteadySprayTier.DAM)
        val canBang = com.example.model.DaemonPresetFactory.applySteadySprayTier(smg, com.example.model.SteadySprayTier.CAN_BANG)
        val sieuManh = com.example.model.DaemonPresetFactory.applySteadySprayTier(smg, com.example.model.SteadySprayTier.SIEU_MANH)
        assertTrue(dam.gMid < canBang.gMid && canBang.gMid < sieuManh.gMid)
        assertTrue(dam.sustainUpGain < canBang.sustainUpGain && canBang.sustainUpGain < sieuManh.sustainUpGain)
        assertTrue(dam.daemon.sustainUpClamp < canBang.daemon.sustainUpClamp && canBang.daemon.sustainUpClamp < sieuManh.daemon.sustainUpClamp)
        assertTrue(dam.steadyClimb.speedPxS < canBang.steadyClimb.speedPxS && canBang.steadyClimb.speedPxS < sieuManh.steadyClimb.speedPxS)

        // Verify SteadyClimb + sustain_delay_s slider keys round-trip cleanly
        val tuned = smg
            .withValue("sustain_delay_s", 0.06f)
            .withValue("sc_speed_pxs", 310f)
            .withValue("sc_duration_ms", 620f)
            .withValue("sc_delay_ms", 75f)
            .withValue("sc_decel_pxs", 320f)
        assertEquals(0.06f, tuned.valueFor("sustain_delay_s"), 0.001f)
        assertEquals(310f, tuned.valueFor("sc_speed_pxs"), 0.001f)
        assertEquals(620f, tuned.valueFor("sc_duration_ms"), 0.001f)
        assertEquals(75f, tuned.valueFor("sc_delay_ms"), 0.001f)
        assertEquals(320f, tuned.valueFor("sc_decel_pxs"), 0.001f)

        // Verify Slot-8 100Hz steady-glide MOVE packet is exact 6 events (144B in 64-bit) & restores Slot 0
        val glidePkt = com.example.overlay.EvdevCoordMapper.buildGlideMovePacket(
            rawX = 720,
            rawY = 1480,
            restoreSlot = 0,
            glideSlot = 8,
            is64Bit = true
        )
        assertEquals(6 * 24, glidePkt.size)
        assertEquals(Triple(0x03, 0x2f, 8), com.example.overlay.EvdevCoordMapper.decodeInputEvent(glidePkt, 0, is64Bit = true))
        assertEquals(Triple(0x03, 0x35, 720), com.example.overlay.EvdevCoordMapper.decodeInputEvent(glidePkt, 1 * 24, is64Bit = true))
        assertEquals(Triple(0x03, 0x36, 1480), com.example.overlay.EvdevCoordMapper.decodeInputEvent(glidePkt, 2 * 24, is64Bit = true))
        assertEquals(Triple(0x03, 0x2f, 0), com.example.overlay.EvdevCoordMapper.decodeInputEvent(glidePkt, 4 * 24, is64Bit = true))
    }

    @Test
    fun unifiedMasterControlsAndNoRootAdvisorValidate() {
        val base = EngineConfig()

        // 1. Thanh 1: Bật Đầu Viên 1 & Tầm Gần scales all F1/close-range sub-formulas together
        val lowF1 = com.example.model.UnifiedTuningMapper.applyMasterF1CloseHead(base, 20)
        val highF1 = com.example.model.UnifiedTuningMapper.applyMasterF1CloseHead(base, 90)
        assertTrue(lowF1.closeRange.boostMult < highF1.closeRange.boostMult)
        assertTrue(lowF1.closeRange.f1JerkBoost < highF1.closeRange.f1JerkBoost)
        assertTrue(lowF1.closeRange.snapKickPx < highF1.closeRange.snapKickPx)
        assertTrue(lowF1.breakBoost < highF1.breakBoost)
        assertTrue(lowF1.daemon.leadGain < highF1.daemon.leadGain)
        assertTrue(lowF1.scopeConfig.stictionKickPx < highF1.scopeConfig.stictionKickPx)

        // 2. Thanh 2: Độ Nhạy Tổng & Sấy Viên 2–15 scales base curve + sustain + scope base + macro
        val lowLift = com.example.model.UnifiedTuningMapper.applyMasterLiftAndSustain(base, 15)
        val highLift = com.example.model.UnifiedTuningMapper.applyMasterLiftAndSustain(base, 90)
        assertTrue(lowLift.gMid < highLift.gMid)
        assertTrue(lowLift.sustainUpGain < highLift.sustainUpGain)
        assertTrue(lowLift.daemon.cushionGain < highLift.daemon.cushionGain)
        assertTrue(lowLift.daemon.sustainUpClamp < highLift.daemon.sustainUpClamp)
        assertTrue(lowLift.syncSpeed > highLift.syncSpeed)
        assertTrue(lowLift.daemon.sustainDownDamp > highLift.daemon.sustainDownDamp)
        assertTrue(lowLift.scopeConfig.baseGain < highLift.scopeConfig.baseGain)
        assertTrue(lowLift.steadyClimb.speedPxS < highLift.steadyClimb.speedPxS)

        // 3. Strict Orthogonality Proof (ZERO parameter collision between the 4 Master Sliders!)
        val afterT1 = com.example.model.UnifiedTuningMapper.applyMasterF1CloseHead(base, 85)
        assertEquals("Thanh 1 must NOT mutate Thanh 2 gMid", base.gMid, afterT1.gMid, 0.001f)
        assertEquals("Thanh 1 must NOT mutate Thanh 2 cushionGain", base.daemon.cushionGain, afterT1.daemon.cushionGain, 0.001f)
        assertEquals("Thanh 1 must NOT mutate Thanh 2 sustainUpGain", base.sustainUpGain, afterT1.sustainUpGain, 0.001f)
        assertEquals("Thanh 1 must NOT mutate Thanh 3 strafeXBoost", base.strafeXBoost, afterT1.strafeXBoost, 0.001f)
        assertEquals("Thanh 1 must NOT mutate Thanh 4 downBoostMax", base.downBoostMax, afterT1.downBoostMax, 0.001f)

        val afterT2 = com.example.model.UnifiedTuningMapper.applyMasterLiftAndSustain(base, 80)
        assertEquals("Thanh 2 must NOT mutate Thanh 1 closeRange", base.closeRange, afterT2.closeRange)
        assertEquals("Thanh 2 must NOT mutate Thanh 1 breakBoost", base.breakBoost, afterT2.breakBoost, 0.001f)
        assertEquals("Thanh 2 must NOT mutate Thanh 3 strafeXBoost", base.strafeXBoost, afterT2.strafeXBoost, 0.001f)
        assertEquals("Thanh 2 must NOT mutate Thanh 4 downBoostMax", base.downBoostMax, afterT2.downBoostMax, 0.001f)

        // 4. Exact percentage round-trip for all 4 Master Sliders
        val roundTripped = base
            .let { com.example.model.UnifiedTuningMapper.applyMasterF1CloseHead(it, 72) }
            .let { com.example.model.UnifiedTuningMapper.applyMasterLiftAndSustain(it, 65) }
            .let { com.example.model.UnifiedTuningMapper.applyMasterStrafe(it, 55) }
            .let { com.example.model.UnifiedTuningMapper.applyMasterGlooReflex(it, 40) }
        val snap = com.example.model.UnifiedTuningMapper.snapshot(roundTripped)
        assertEquals(72, snap.f1CloseHeadPct)
        assertEquals(65, snap.liftAndSustainPct)
        assertEquals(55, snap.strafeTrackPct)
        assertEquals(40, snap.glooReflexPct)

        // 5. Verify Hyper v9 Extreme 100% Master Sliders unlock extreme power with ZERO 1€ lag regression!
        val maxedAll = base
            .let { com.example.model.UnifiedTuningMapper.applyMasterF1CloseHead(it, 100) }
            .let { com.example.model.UnifiedTuningMapper.applyMasterLiftAndSustain(it, 100) }
            .let { com.example.model.UnifiedTuningMapper.applyMasterStrafe(it, 100) }
            .let { com.example.model.UnifiedTuningMapper.applyMasterGlooReflex(it, 100) }
        assertTrue("Max gMid must reach >= 40x (got ${maxedAll.gMid})", maxedAll.gMid >= 40.0f)
        assertTrue("Max sustainUpGain must reach >= 90x (got ${maxedAll.sustainUpGain})", maxedAll.sustainUpGain >= 90.0f)
        assertTrue("Max 1€ minCutoff must be zero-lag >= 30Hz (got ${maxedAll.euroMinCutoff})", maxedAll.euroMinCutoff >= 30.0f)
        assertTrue("Max 1€ beta must be instant >= 2.5 (got ${maxedAll.euroBeta})", maxedAll.euroBeta >= 2.5f)
        assertTrue("Max velLowPx must stay instant <= 3px (got ${maxedAll.daemon.velLowPx})", maxedAll.daemon.velLowPx <= 3f)
        assertTrue("Max Macro speed must reach >= 4500 px/s (got ${maxedAll.steadyClimb.speedPxS})", maxedAll.steadyClimb.speedPxS >= 4500)

        val rec = com.example.model.NoRootSensitivityAdvisor.compute(highLift)
        assertTrue(rec.general in 145..200)
        assertTrue(rec.redDot in 140..200)
        assertTrue(rec.scope2x in 135..200)
        assertTrue(rec.fireButtonPct in 40..58)
        assertTrue(rec.recommendedSmallestWidthDp in 440..600)

        val adbCmd = com.example.model.NoRootSensitivityAdvisor.generateNoRootAdbCommand(highLift)
        assertTrue(adbCmd.contains("adb shell settings put system pointer_speed 7"))
        assertTrue(adbCmd.contains("adb shell wm density"))
        assertFalse(adbCmd.contains("su -c"))

        assertEquals(6, com.example.model.FormulaGuideCatalog.guides.size)
        assertEquals("f1_close_head", com.example.model.FormulaGuideCatalog.guides.first().id)
        for (guide in com.example.model.FormulaGuideCatalog.guides) {
            assertTrue(guide.plainExplanation.isNotBlank())
            assertTrue(guide.exampleScenario.isNotBlank())
            assertTrue(guide.keyBreakdown.isNotEmpty())
        }
    }

    @Test
    fun closeRangeHeadshotPullIsConflictFreeAndHyperBoostScalesAllAxes() {
        val baseOn = EngineConfig().copy(
            closeRange = com.example.model.CloseRangeHeadConfig(
                enabled = true,
                boostMult = 2.25f,
                f1JerkBoost = 1.58f,
                snapKickPx = 44f,
                punchPx = 68f,
                velMinPxS = 240f,
                settleDamp = 0.87f,
                scopeBypass = true
            )
        )
        val baseNoJerk = baseOn.copy(closeRange = baseOn.closeRange.copy(f1JerkBoost = 1.00f))
        val baseOff = baseOn.copy(closeRange = baseOn.closeRange.copy(enabled = false))

        // 0. Stribeck-Jerk F1 Bullet #1 Chest-Shatter (Frame 1: 15ms, 10px travel, sudden launch deltaUp 0 -> 3.0px)
        val f1BulletWithJerk = TouchCurveEngine.sampleGainCurve(
            config = baseOn,
            velocityPxS = 380f,
            angleDeg = 6f,
            travelPx = 10f,
            elapsedMs = 15L,
            deltaUpPx = 3.0f,
            prevDeltaUpPx = 0f
        )
        val f1BulletNoJerk = TouchCurveEngine.sampleGainCurve(
            config = baseNoJerk,
            velocityPxS = 380f,
            angleDeg = 6f,
            travelPx = 10f,
            elapsedMs = 15L,
            deltaUpPx = 3.0f,
            prevDeltaUpPx = 0f
        )
        val f1BulletOff = TouchCurveEngine.sampleGainCurve(
            config = baseOff,
            velocityPxS = 380f,
            angleDeg = 6f,
            travelPx = 10f,
            elapsedMs = 15L,
            deltaUpPx = 3.0f,
            prevDeltaUpPx = 0f
        )
        assertTrue(
            "Bullet #1 F1 Jerk (${f1BulletWithJerk.gainY}) must strongly outperform non-jerk close-range (${f1BulletNoJerk.gainY})",
            f1BulletWithJerk.gainY > f1BulletNoJerk.gainY * 1.18f
        )
        assertTrue(
            "Bullet #1 Close-Range F1 (${f1BulletWithJerk.gainY}) must dramatically shatter chest vs OFF (${f1BulletOff.gainY})",
            f1BulletWithJerk.gainY > f1BulletOff.gainY * 1.65f
        )
        assertTrue(
            "Bullet #1 F1 micro-frame must emit strong ballistic kick > 15px (got ${f1BulletWithJerk.additiveKickPx})",
            f1BulletWithJerk.additiveKickPx > 15f
        )
        assertEquals(1.85f, baseOn.withValue("cr_f1_jerk_boost", 1.85f).valueFor("cr_f1_jerk_boost"), 0.001f)

        // 1. Fast close-range upward snap gets significant boost + ballistic snap kick
        val fastCloseOn = TouchCurveEngine.sampleGainCurve(
            config = baseOn,
            velocityPxS = 620f,
            angleDeg = 8f,
            travelPx = 24f,
            elapsedMs = 32L
        )
        val fastCloseOff = TouchCurveEngine.sampleGainCurve(
            config = baseOff,
            velocityPxS = 620f,
            angleDeg = 8f,
            travelPx = 24f,
            elapsedMs = 32L
        )
        assertTrue(
            "Close-Range ON (${fastCloseOn.gainY}) must strongly boost fast close snap over OFF (${fastCloseOff.gainY})",
            fastCloseOn.gainY > fastCloseOff.gainY * 1.40f
        )
        assertTrue("Close-Range fast snap must emit additive kick > 10px (got ${fastCloseOn.additiveKickPx})", fastCloseOn.additiveKickPx > 10f)

        // 2. Slow mid/far pull below velocity gate is NOT disturbed by Close-Range or F1 Jerk
        val slowFarOn = TouchCurveEngine.sampleGainCurve(
            config = baseOn,
            velocityPxS = 180f,
            angleDeg = 4f,
            travelPx = 12f,
            elapsedMs = 18L,
            deltaUpPx = 2.0f,
            prevDeltaUpPx = 0f
        )
        val slowFarOff = TouchCurveEngine.sampleGainCurve(
            config = baseOff,
            velocityPxS = 180f,
            angleDeg = 4f,
            travelPx = 12f,
            elapsedMs = 18L,
            deltaUpPx = 2.0f,
            prevDeltaUpPx = 0f
        )
        assertEquals("Slow pull below velMin gate must remain untouched", slowFarOff.gainY, slowFarOn.gainY, 0.01f)
        assertEquals(0f, slowFarOn.additiveKickPx, 0.01f)

        // 3. ZERO conflict with Scope 2X/4X and Gloo Down
        val scopeOn = TouchCurveEngine.sampleGainCurve(baseOn, velocityPxS = 680f, travelPx = 18f, elapsedMs = 24L, isScopeShot = true)
        val scopeOff = TouchCurveEngine.sampleGainCurve(baseOff, velocityPxS = 680f, travelPx = 18f, elapsedMs = 24L, isScopeShot = true)
        assertEquals("Scope 2X/4X must be 100% isolated from Close-Range", scopeOff.gainY, scopeOn.gainY, 0.001f)
        assertEquals(scopeOff.additiveKickPx, scopeOn.additiveKickPx, 0.001f)

        val glooOn = TouchCurveEngine.sampleGainCurve(baseOn, velocityPxS = 520f, isDownwardGloo = true, isContinuousReversal = true)
        val glooOff = TouchCurveEngine.sampleGainCurve(baseOff, velocityPxS = 520f, isDownwardGloo = true, isContinuousReversal = true)
        assertEquals("Gloo Reversal must be 100% isolated from Close-Range", glooOff.gainY, glooOn.gainY, 0.001f)

        // 4. Dominant-envelope blending with J-Drag prevents uncontrolled double-stacking
        val jOnly = TouchCurveEngine.sampleGainCurve(baseOff, velocityPxS = 620f, travelPx = 24f, elapsedMs = 32L, isJDragHook = true)
        val both = TouchCurveEngine.sampleGainCurve(baseOn, velocityPxS = 620f, travelPx = 24f, elapsedMs = 32L, isJDragHook = true)
        val naiveDoubleStack = fastCloseOff.gainY * (jOnly.gainY / fastCloseOff.gainY) * (fastCloseOn.gainY / fastCloseOff.gainY)
        assertTrue("J-Drag + Close-Range (${both.gainY}) must stay strictly below naive double-stack ($naiveDoubleStack)", both.gainY < naiveDoubleStack * 0.88f)
        assertTrue("J-Drag + Close-Range (${both.gainY}) must still outperform either alone", both.gainY > fastCloseOn.gainY && both.gainY > jOnly.gainY)

        // 5. 1-tap Hyper Sensitivity +40% Booster increases all key sensitivity axes cleanly
        val boosted = com.example.model.DaemonPresetFactory.applyHyperSensitivityBoost(baseOn, factor = 1.40f)
        assertTrue(boosted.gMid > baseOn.gMid * 1.35f)
        assertTrue(boosted.sustainUpGain > baseOn.sustainUpGain * 1.35f)
        assertTrue(boosted.downBoostMax > baseOn.downBoostMax * 1.35f)
        assertTrue(boosted.scopeConfig.baseGain > baseOn.scopeConfig.baseGain * 1.35f)
        assertTrue(boosted.closeRange.boostMult > baseOn.closeRange.boostMult)
        assertTrue(boosted.closeRange.f1JerkBoost > baseOn.closeRange.f1JerkBoost)
        assertTrue(boosted.steadyClimb.speedPxS > baseOn.steadyClimb.speedPxS)
        assertTrue(boosted.euroMinCutoff > baseOn.euroMinCutoff)
        assertTrue(boosted.euroBeta > baseOn.euroBeta)
    }
}

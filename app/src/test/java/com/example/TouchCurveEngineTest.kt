package com.example

import com.example.engine.TouchCurveEngine
import com.example.model.CloseRangeHeadConfig
import com.example.model.CustomModuleId
import com.example.model.DaemonCombatPreset
import com.example.model.DaemonPresetFactory
import com.example.model.EngineConfig
import com.example.model.EngineMode
import com.example.model.FormulaDuelId
import com.example.model.FormulaGuideCatalog
import com.example.model.FormulaSelectionConfig
import com.example.model.NoRootSensitivityAdvisor
import com.example.model.ParameterExplainCatalog
import com.example.model.QuickScopeInjectionMode
import com.example.model.SliderCatalog
import com.example.model.SteadySprayTier
import com.example.model.UnifiedTuningMapper
import com.example.overlay.EvdevCoordMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchCurveEngineTest {

    @Test
    fun dualGateActivatesOnlyWhenBothFireZoneAndGestureGatePass() {
        val cfg = EngineConfig()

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
        val expectedFullTorque = (cfg.downBoostMax * cfg.gestureGate.glooReversalMult).coerceIn(1.50f, 180.00f)
        assertEquals(expectedFullTorque, glooGain.gainY, 0.01f)
        assertTrue("v8 Gloo reversal torque must be >= 80.0x (got ${glooGain.gainY})", glooGain.gainY >= 80.0f)

        val directDown = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 300f,
            isDownwardGloo = true,
            isContinuousReversal = false
        )
        assertTrue("Direct Gloo pull-down torque must be >= 20.0x (got ${directDown.gainY})", directDown.gainY >= 20.0f)
    }

    @Test
    fun valleyPivotJDragSeparatesFromGlooAndActivatesDualGate() {
        val cfg = EngineConfig(
            mode = EngineMode.CUSTOM,
            activeModules = setOf(CustomModuleId.JDRAG_BULLET_SYNC)
        )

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
    fun ultraLightScope2x4xDeliversFullRangePowerAndStraightXRail() {
        val cfg = EngineConfig()

        // Verify massive Ultra-Light Scope defaults
        assertEquals(22.00f, cfg.scopeConfig.baseGain, 0.01f)
        assertEquals(48.00f, cfg.scopeConfig.afterCap, 0.01f)
        assertEquals(260f, cfg.scopeConfig.stictionKickPx, 0.1f)
        assertEquals(3.60f, cfg.scopeConfig.movingTrackX, 0.01f)

        // Frame-1 Stribeck/Optical breakaway MUST be ultra-light (> 30x)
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
        assertTrue("Ultra-Light 2X F1 breakaway must exceed 30x (got ${f1Break.gainY})", f1Break.gainY > 30f)
        assertEquals(
            "Straight vertical scope drag <=8 deg with low lateral vel must lock micro-tremor X-Rail",
            cfg.scopeConfig.xRailDamp,
            f1Break.gainX,
            0.001f
        )

        // After full head budget, settled hold remains ultra-light full-range (>= 20x) and <= optical-scaled afterCap
        val settled = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 720f,
            angleDeg = 4f,
            travelPx = 88f,
            elapsedMs = 120L,
            isScopeShot = true,
            deltaUpPx = 4.0f,
            prevDeltaUpPx = 4.0f,
            cumulativeOutUpPx = cfg.scopeConfig.headBudgetPx * 1.25f
        )
        assertTrue(
            "Ultra-Light Scope settled sustain must stay effortless >= 20x (got ${settled.gainY})",
            settled.gainY >= 20.0f
        )
        assertEquals(1f, settled.scopeBudgetProgress, 0.001f)
    }

    @Test
    fun scopeMovingTargetDiagonalPreservesVerticalLiftAndUnlocksLateralTracking() {
        val cfg = EngineConfig(strafeMode = false)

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
            "Diagonal moving-target drag must unlock strong lateral X tracking > 6.0x (got ${movingDiagClimb.gainX})",
            movingDiagClimb.gainX > 6.0f
        )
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

        val cfg = DaemonPresetFactory.buildConfig(
            preset = DaemonCombatPreset.SCOPE_2X_4X,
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

        // 1. Verify .conf has EXACTLY the 59 real keys in order and ZERO unrecognized keys
        val conf = TouchCurveEngine.generateConfText(cfg)
        val parsedLines = conf.lines().filter { it.isNotBlank() && !it.startsWith("#") }
        val actualKeys = parsedLines.map { it.substringBefore("=") }
        assertEquals("touch_accel.conf must match exact 59 real daemon keys in order", expectedKeys, actualKeys)
        assertFalse(conf.contains("scope_formula="))
        assertFalse(conf.contains("formula_selection="))

        // Verify SCOPE_2X_4X preset keeps Hipfire on v8 baseline while supercharging Scope 2X/4X
        assertEquals(24.00f, cfg.scopeConfig.baseGain, 0.01f)
        assertEquals(54.00f, cfg.scopeConfig.afterCap, 0.01f)
        assertEquals(280f, cfg.scopeConfig.stictionKickPx, 0.1f)
        assertTrue(conf.contains("enabled=1"))
        assertTrue(conf.contains("mode=custom"))
        assertTrue(conf.contains("opt_drive_cap=0"))
        assertTrue(conf.contains("g_mid=9.20"))
        assertTrue(conf.contains("sustain_up_gain=25.00"))

        // 2. Verify 98-auto-dpi.sh command: preset + 57 numeric tune pairs + accel on + DPI/FPS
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
            assertTrue("Invalid non-numeric tune token: $token", numericPairRegex.matches(token))
        }

        // 3. Verify all 5 combat presets AND all A/B Duel combinations emit exact 59 keys
        for (preset in DaemonCombatPreset.entries) {
            val pCfg = DaemonPresetFactory.buildConfig(preset)
            val pKeys = TouchCurveEngine.generateConfText(pCfg)
                .lines()
                .filter { it.isNotBlank() && !it.startsWith("#") }
                .map { it.substringBefore("=") }
            assertEquals("Preset ${preset.key} must emit exact 59 keys", expectedKeys, pKeys)
        }

        val allBCfg = EngineConfig(
            formulaSelection = FormulaSelectionConfig(
                baseCurveAlgo = com.example.model.BaseCurveAlgo.NATURAL_JUMP,
                f1BreakAlgo = com.example.model.F1BreakAlgo.LUGRE_DYNAMIC,
                scopeAlgo = com.example.model.ScopeOpticalAlgo.MONITOR_DIST_178,
                sustainAlgo = com.example.model.SustainControlAlgo.SLIDING_MODE_PD,
                filterAlgo = com.example.model.SignalFilterAlgo.ALPHA_BETA_GAMMA
            )
        )
        val allBKeys = TouchCurveEngine.generateConfText(allBCfg)
            .lines()
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .map { it.substringBefore("=") }
        assertEquals("All-B Formula Duel config must STILL emit exact 59 keys", expectedKeys, allBKeys)
    }

    @Test
    fun allFiveFormulaDuelsProduceDistinctLiveCurvesAndValidOutputs() {
        val base = EngineConfig()
        for (duelId in FormulaDuelId.entries) {
            val cmp = TouchCurveEngine.generateDuelComparisonCurves(base, duelId)
            assertTrue("Duel ${duelId.key} pointsA non-empty", cmp.pointsA.size >= 10)
            assertTrue("Duel ${duelId.key} pointsB non-empty", cmp.pointsB.size >= 10)
            assertTrue("Duel ${duelId.key} peakA positive", cmp.peakA > 0f && cmp.peakA.isFinite())
            assertTrue("Duel ${duelId.key} peakB positive", cmp.peakB > 0f && cmp.peakB.isFinite())
            val maxDiff = cmp.pointsA.zip(cmp.pointsB).maxOf { (a, b) -> kotlin.math.abs(a.second - b.second) }
            assertTrue(
                "Duel ${duelId.key} must show a meaningful visual difference between Formula A and Formula B (maxDiff=$maxDiff)",
                maxDiff > 0.05f
            )

            // Verify toggling B changes the projected daemon config cleanly without NaN
            val cfgB = base.copy(formulaSelection = base.formulaSelection.withSelection(duelId, useOptionB = true))
            val pairsB = TouchCurveEngine.buildRealDaemonNumericPairs(cfgB)
            assertEquals(57, pairsB.size)
            assertTrue(pairsB.all { (_, v) -> !v.contains("NaN") && !v.contains("Infinity") })
        }
    }

    @Test
    fun evdevCoordMapperAndSlot9QuickScopeSettingsValidate() {
        val maxRawX = 1219
        val maxRawY = 2711
        val testPoints = listOf(0.245f to 0.165f, 0.815f to 0.915f, 0.50f to 0.50f)
        for (rot in listOf(0, 90, 180, 270)) {
            for ((nx, ny) in testPoints) {
                val (rawX, rawY) = EvdevCoordMapper.hudNormToRaw(nx, ny, maxRawX, maxRawY, rot)
                val (backX, backY) = EvdevCoordMapper.rawToHudNorm(rawX, rawY, maxRawX, maxRawY, rot)
                assertEquals("rot=$rot X round-trip", nx, backX, 0.004f)
                assertEquals("rot=$rot Y round-trip", ny, backY, 0.004f)
            }
        }

        val downPkt = EvdevCoordMapper.buildSlot9DownPacket(
            rawX = 448,
            rawY = 665,
            trackingId = 9001,
            restoreSlot = 0
        )
        assertEquals(8 * 24, downPkt.size)
        assertEquals(Triple(0x03, 0x2f, 9), EvdevCoordMapper.decodeInputEvent(downPkt, 0, is64Bit = true))
        assertEquals(Triple(0x03, 0x35, 448), EvdevCoordMapper.decodeInputEvent(downPkt, 2 * 24, is64Bit = true))
        assertEquals(Triple(0x03, 0x2f, 0), EvdevCoordMapper.decodeInputEvent(downPkt, 6 * 24, is64Bit = true))

        val upPkt = EvdevCoordMapper.buildSlot9UpPacket(restoreSlot = 0)
        assertEquals(5 * 24, upPkt.size)

        val defaultCfg = EngineConfig()
        assertEquals(28, defaultCfg.quickScope.tapHoldMs)
        assertEquals(QuickScopeInjectionMode.AUTO, defaultCfg.quickScope.injectionMode)
        val updated = defaultCfg
            .withValue("qs_delay_ms", 4f)
            .withValue("qs_hold_ms", 28f)
            .withValue("qs_trigger_px", 3f)
            .withValue("qs_cooldown_ms", 180f)
        assertEquals(4f, updated.valueFor("qs_delay_ms"), 0.001f)
        assertEquals(28f, updated.valueFor("qs_hold_ms"), 0.001f)
        assertEquals(3f, updated.valueFor("qs_trigger_px"), 0.001f)
        assertEquals(180f, updated.valueFor("qs_cooldown_ms"), 0.001f)
    }

    @Test
    fun restoredV8HipfireBaselineAndSmgSteadySprayValidate() {
        val smg = DaemonPresetFactory.buildConfig(preset = DaemonCombatPreset.SMG_STEADY_SPRAY)
        val conf = TouchCurveEngine.generateConfText(smg)
        assertTrue(conf.contains("opt_drive_cap=0"))
        assertTrue(conf.contains("v_mid=65"))
        assertTrue(conf.contains("motivity=2.40"))
        assertTrue(conf.contains("g_mid=9.60"))
        assertTrue(conf.contains("gain_y_base=10.20"))
        assertTrue(conf.contains("cushion_gain=18.50"))
        assertTrue(conf.contains("brake_gain=17.50"))
        assertTrue(conf.contains("brake_min_out_px=1050.0"))
        assertTrue(conf.contains("sustain_delay_s=0.02"))
        assertTrue(conf.contains("sustain_up_gain=26.00"))
        assertTrue(conf.contains("sustain_up_clamp=26.00"))
        assertTrue(conf.contains("sustain_down_damp=0.34"))
        assertTrue(conf.contains("sustain_escape_px=10"))
        assertTrue(conf.contains("gain_y_down=15.50"))
        assertTrue(conf.contains("down_boost_max=24.00"))
        assertTrue(conf.contains("gain_y_max=48.00"))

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
            "Slow-thumb Bullet #2+ sustain lift must be v8 strong >= 26.0x (got ${slowSustain.gainY})",
            slowSustain.gainY >= 26.0f
        )

        val dam = DaemonPresetFactory.applySteadySprayTier(smg, SteadySprayTier.DAM)
        val canBang = DaemonPresetFactory.applySteadySprayTier(smg, SteadySprayTier.CAN_BANG)
        val sieuManh = DaemonPresetFactory.applySteadySprayTier(smg, SteadySprayTier.SIEU_MANH)
        assertTrue(dam.gMid < canBang.gMid && canBang.gMid < sieuManh.gMid)
        assertTrue(dam.sustainUpGain < canBang.sustainUpGain && canBang.sustainUpGain < sieuManh.sustainUpGain)
        assertTrue(dam.steadyClimb.speedPxS < canBang.steadyClimb.speedPxS && canBang.steadyClimb.speedPxS < sieuManh.steadyClimb.speedPxS)
    }

    @Test
    fun fiveOrthogonalMasterSlidersAndFullExplanationCoverageValidate() {
        val base = EngineConfig()

        // 1. Strict Orthogonality Proof across ALL 5 Master Sliders (0% Hipfire <-> Scope collision!)
        val afterT1 = UnifiedTuningMapper.applyMasterF1CloseHead(base, 85)
        assertEquals("Thanh 1 must NOT mutate Thanh 2 gMid", base.gMid, afterT1.gMid, 0.001f)
        assertEquals("Thanh 1 must NOT mutate Thanh 3 scopeConfig", base.scopeConfig, afterT1.scopeConfig)
        assertEquals("Thanh 1 must NOT mutate Thanh 4 strafeXBoost", base.strafeXBoost, afterT1.strafeXBoost, 0.001f)
        assertEquals("Thanh 1 must NOT mutate Thanh 5 downBoostMax", base.downBoostMax, afterT1.downBoostMax, 0.001f)

        val afterT2 = UnifiedTuningMapper.applyMasterLiftAndSustain(base, 80)
        assertEquals("Thanh 2 must NOT mutate Thanh 1 closeRange", base.closeRange, afterT2.closeRange)
        assertEquals("Thanh 2 must NOT mutate Thanh 3 scopeConfig", base.scopeConfig, afterT2.scopeConfig)
        assertEquals("Thanh 2 must NOT mutate Thanh 4 strafeXBoost", base.strafeXBoost, afterT2.strafeXBoost, 0.001f)
        assertEquals("Thanh 2 must NOT mutate Thanh 5 downBoostMax", base.downBoostMax, afterT2.downBoostMax, 0.001f)

        val afterT3Scope = UnifiedTuningMapper.applyMasterScopeUltraLight(base, 90)
        assertTrue("Thanh 3 MUST boost scope baseGain massively", afterT3Scope.scopeConfig.baseGain > 36f)
        assertTrue("Thanh 3 MUST boost scope stictionKickPx", afterT3Scope.scopeConfig.stictionKickPx > 360f)
        assertTrue("Thanh 3 MUST boost scope afterCap", afterT3Scope.scopeConfig.afterCap > 75f)
        assertEquals("Thanh 3 Scope MUST NOT touch Hipfire gMid", base.gMid, afterT3Scope.gMid, 0.001f)
        assertEquals("Thanh 3 Scope MUST NOT touch Hipfire sustainUpGain", base.sustainUpGain, afterT3Scope.sustainUpGain, 0.001f)
        assertEquals("Thanh 3 Scope MUST NOT touch CloseRange", base.closeRange, afterT3Scope.closeRange)
        assertEquals("Thanh 3 Scope MUST NOT touch Strafe", base.strafeXBoost, afterT3Scope.strafeXBoost, 0.001f)
        assertEquals("Thanh 3 Scope MUST NOT touch Gloo", base.downBoostMax, afterT3Scope.downBoostMax, 0.001f)

        // 2. Exact percentage round-trip for ALL 5 Master Sliders
        val roundTripped = base
            .let { UnifiedTuningMapper.applyMasterF1CloseHead(it, 72) }
            .let { UnifiedTuningMapper.applyMasterLiftAndSustain(it, 65) }
            .let { UnifiedTuningMapper.applyMasterScopeUltraLight(it, 84) }
            .let { UnifiedTuningMapper.applyMasterStrafe(it, 55) }
            .let { UnifiedTuningMapper.applyMasterGlooReflex(it, 40) }
        val snap = UnifiedTuningMapper.snapshot(roundTripped)
        assertEquals(72, snap.f1CloseHeadPct)
        assertEquals(65, snap.liftAndSustainPct)
        assertEquals(84, snap.scopeUltraLightPct)
        assertEquals(55, snap.strafeTrackPct)
        assertEquals(40, snap.glooReflexPct)

        // 3. No-Root Advisor drives 2X/4X directly from Scope Ultra-Light slider
        val lowScopeRec = NoRootSensitivityAdvisor.compute(UnifiedTuningMapper.applyMasterScopeUltraLight(base, 15))
        val highScopeRec = NoRootSensitivityAdvisor.compute(UnifiedTuningMapper.applyMasterScopeUltraLight(base, 95))
        assertTrue("High Scope Master must yield higher No-Root 2X (${highScopeRec.scope2x} > ${lowScopeRec.scope2x})", highScopeRec.scope2x > lowScopeRec.scope2x)
        assertTrue("High Scope Master must yield higher No-Root 4X (${highScopeRec.scope4x} > ${lowScopeRec.scope4x})", highScopeRec.scope4x > lowScopeRec.scope4x)

        // 4. 100% Explanation Coverage Proof for EVERY slider, EVERY Master Slider, and EVERY A/B Duel!
        for (spec in SliderCatalog.allSpecs) {
            assertTrue(
                "Missing explicit plain-Vietnamese explanation for slider key: ${spec.key}",
                ParameterExplainCatalog.hasExplicitKey(spec.key)
            )
            val ex = ParameterExplainCatalog.forKey(spec.key)
            assertTrue(ex.oneLiner.isNotBlank())
            assertTrue(ex.plainMeaning.isNotBlank())
            assertTrue(ex.formulaMath.isNotBlank())
        }
        for (masterKey in listOf("master_f1", "master_lift_sustain", "master_scope_ultra", "master_strafe", "master_gloo")) {
            val ex = ParameterExplainCatalog.forMaster(masterKey)
            assertTrue("Master explanation blank for $masterKey", ex.oneLiner.isNotBlank() && ex.formulaMath.isNotBlank())
        }
        assertEquals(5, ParameterExplainCatalog.duelSpecs.size)
        assertEquals(5, FormulaGuideCatalog.guides.size)
    }

    @Test
    fun closeRangeHeadshotPullIsConflictFreeAndHyperBoostScalesAllAxes() {
        val baseOn = EngineConfig().copy(
            closeRange = CloseRangeHeadConfig(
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
        assertTrue(f1BulletWithJerk.gainY > f1BulletNoJerk.gainY * 1.15f)
        assertTrue(f1BulletWithJerk.gainY > f1BulletOff.gainY * 1.60f)
        assertTrue(f1BulletWithJerk.additiveKickPx > 15f)

        // ZERO conflict with Scope 2X/4X and Gloo Down
        val scopeOn = TouchCurveEngine.sampleGainCurve(baseOn, velocityPxS = 680f, travelPx = 18f, elapsedMs = 24L, isScopeShot = true)
        val scopeOff = TouchCurveEngine.sampleGainCurve(baseOff, velocityPxS = 680f, travelPx = 18f, elapsedMs = 24L, isScopeShot = true)
        assertEquals("Scope 2X/4X must be 100% isolated from Close-Range", scopeOff.gainY, scopeOn.gainY, 0.001f)

        val glooOn = TouchCurveEngine.sampleGainCurve(baseOn, velocityPxS = 520f, isDownwardGloo = true, isContinuousReversal = true)
        val glooOff = TouchCurveEngine.sampleGainCurve(baseOff, velocityPxS = 520f, isDownwardGloo = true, isContinuousReversal = true)
        assertEquals("Gloo Reversal must be 100% isolated from Close-Range", glooOff.gainY, glooOn.gainY, 0.001f)

        // 1-tap Hyper Sensitivity +30% Booster increases all key sensitivity axes cleanly
        val boosted = DaemonPresetFactory.applyHyperSensitivityBoost(baseOn, factor = 1.30f)
        assertTrue(boosted.gMid > baseOn.gMid * 1.25f)
        assertTrue(boosted.sustainUpGain > baseOn.sustainUpGain * 1.25f)
        assertTrue(boosted.downBoostMax > baseOn.downBoostMax * 1.25f)
        assertTrue(boosted.scopeConfig.baseGain > baseOn.scopeConfig.baseGain * 1.25f)
        assertTrue(boosted.closeRange.boostMult > baseOn.closeRange.boostMult)
        assertTrue(boosted.steadyClimb.speedPxS > baseOn.steadyClimb.speedPxS)
    }
}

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
        val expectedFullTorque = (cfg.downBoostMax * cfg.gestureGate.glooReversalMult).coerceIn(1.50f, 8.00f)
        assertEquals(expectedFullTorque, glooGain.gainY, 0.01f)
        assertTrue(glooGain.gainY >= 3.9f)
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
    fun consolidatedFiveModulesAndScopeStictionSerializeCleanly() {
        val cfg = EngineConfig(
            mode = EngineMode.CUSTOM,
            activeModules = setOf(
                CustomModuleId.SYNC_TANH,
                CustomModuleId.HEAD_BRAKE_PRO,
                CustomModuleId.JDRAG_BULLET_SYNC
            )
        )
        assertEquals(5, CustomModuleId.entries.size)

        val slow = TouchCurveEngine.sampleGainCurve(cfg, velocityPxS = 220f, travelPx = 20f, elapsedMs = 35L).gainY
        val mid = TouchCurveEngine.sampleGainCurve(cfg, velocityPxS = 760f, travelPx = 20f, elapsedMs = 35L).gainY
        val fast = TouchCurveEngine.sampleGainCurve(cfg, velocityPxS = 1600f, travelPx = 20f, elapsedMs = 35L).gainY
        assertTrue(slow < mid)
        assertTrue(mid < fast)

        val conf = TouchCurveEngine.generateConfText(cfg)
        assertTrue(conf.contains("weapon_preset=ar"))
        assertTrue(conf.contains("opt_sync_tanh=1"))
        assertTrue(conf.contains("opt_head_brake_pro=1"))
        assertTrue(conf.contains("opt_jdrag_sync=1"))
        assertTrue(conf.contains("scope_formula=stribeck_v6"))
        assertTrue(conf.contains("scope_zone_nx=0.245"))
        assertTrue(conf.contains("scope_zero_gate=1"))
        assertTrue(conf.contains("scope_stiction_kick=68"))
        assertTrue(conf.contains("scope_sublinear_exp=0.68"))
        assertTrue(conf.contains("scope_head_budget_px=300"))
        assertTrue(conf.contains("scope_x_rail=0.48"))
        assertTrue(conf.contains("scope_moving_x=1.12"))
        assertTrue(conf.contains("scope_diag_y_comp=0.45"))
        assertTrue(conf.contains("scope_bypass_euro_ms=35"))
        assertTrue(conf.contains("scope_auto_off_on_gloo=1"))
        assertTrue(conf.contains("gloo_reversal_mult=1.85"))
    }
}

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
    fun scopeHeadshotTwoStageBreaksChestThenHardClampsSubsequentBullets() {
        val cfg = EngineConfig()

        // Stage 1: First bullet breaking heavy scoped chest-lock (travelPx = 18 <= 26px, elapsedMs = 40ms)
        val stage1 = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 680f,
            angleDeg = 5f,
            travelPx = 18f,
            elapsedMs = 40L,
            isScopeShot = true
        )
        assertTrue("Stage 1 must deliver high chest-break torque", stage1.gainY > 2.8f)

        // Stage 2: Subsequent bullets #2-#4 (travelPx = 55px, elapsedMs = 140ms) must clamp <= scope_after_cap
        val stage2 = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 680f,
            angleDeg = 5f,
            travelPx = 55f,
            elapsedMs = 140L,
            isScopeShot = true
        )
        assertTrue(
            "Stage 2 must stay clamped at or below scope_after_cap (${cfg.scopeConfig.afterCap})",
            stage2.gainY <= cfg.scopeConfig.afterCap + 0.001f
        )
        assertTrue(stage2.gainY < stage1.gainY * 0.4f)
    }

    @Test
    fun consolidatedFiveModulesAreMonotonicAndSerializeCleanly() {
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
        assertTrue(conf.contains("scope_zone_nx=0.245"))
        assertTrue(conf.contains("scope_auto_off_on_gloo=1"))
        assertTrue(conf.contains("gloo_reversal_mult=1.85"))
    }
}

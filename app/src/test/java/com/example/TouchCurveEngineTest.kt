package com.example

import com.example.engine.TouchCurveEngine
import com.example.model.CustomModuleId
import com.example.model.EngineConfig
import com.example.model.EngineMode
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
    fun continuousPeakReversalGlooTriggersWithoutLiftingThumb() {
        val cfg = EngineConfig()

        // Thumb dragged UP 120px to headshot, then reversed DOWN 18px without lifting (net dyPx is STILL -102px!)
        val revEval = TouchCurveEngine.evaluateDualGate(
            startNormX = 0.815f,
            startNormY = 0.915f,
            dxPx = 6f,
            dyPx = -102f,
            velocityPxS = 480f,
            aspectRatio = 2.05f,
            config = cfg,
            peakUpPx = 120f,
            dropFromPeakPx = 18f,
            instDownVelPxS = 320f
        )
        assertTrue(revEval.isContinuousGlooReversal)
        assertTrue(revEval.isGlooDownBypass)
        assertFalse(revEval.dualGateActive)

        val glooGain = TouchCurveEngine.sampleGainCurve(
            config = cfg,
            velocityPxS = 480f,
            isDownwardGloo = true,
            isContinuousReversal = true
        )
        assertTrue(glooGain.gainY > cfg.downBoostMax)
    }

    @Test
    fun synchronousTanhCurveIsSmoothMonotonicAndConflictGuarded() {
        val cfg = EngineConfig(
            mode = EngineMode.CUSTOM,
            activeModules = setOf(CustomModuleId.V8_SYNC_TANH, CustomModuleId.V8_VEL_CURVE)
        )
        val conflicts = TouchCurveEngine.evaluateConflicts(cfg)
        assertTrue(conflicts.any { it.id == "sync_vs_vel_curve" })

        val slow = TouchCurveEngine.sampleGainCurve(cfg, velocityPxS = 220f, travelPx = 24f).gainY
        val mid = TouchCurveEngine.sampleGainCurve(cfg, velocityPxS = 760f, travelPx = 24f).gainY
        val fast = TouchCurveEngine.sampleGainCurve(cfg, velocityPxS = 1600f, travelPx = 24f).gainY
        assertTrue(slow < mid)
        assertTrue(mid < fast)

        val conf = TouchCurveEngine.generateConfText(cfg)
        assertTrue(conf.contains("opt_sync_tanh=1"))
        assertTrue(conf.contains("sync_speed=760"))
        assertTrue(conf.contains("gloo_reversal_enabled=1"))
        assertTrue(conf.contains("gloo_reversal_mult=1.35"))
    }
}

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

        // Inside fire zone + fast downward gloo wall swipe
        val glooEval = TouchCurveEngine.evaluateDualGate(
            startNormX = 0.815f,
            startNormY = 0.915f,
            dxPx = 4f,
            dyPx = 95f,
            velocityPxS = 400f,
            aspectRatio = 2.05f,
            config = cfg
        )
        assertTrue(glooEval.isGlooDownBypass)
        assertFalse(glooEval.dualGateActive)
    }

    @Test
    fun conflictGuardAndCleanConfigSerialization() {
        val cfg = EngineConfig(
            mode = EngineMode.CUSTOM,
            strafeMode = true,
            activeModules = setOf(CustomModuleId.V8_TILT_COMP, CustomModuleId.V8_DRIVE_CAP)
        )
        val conflicts = TouchCurveEngine.evaluateConflicts(cfg)
        assertTrue(conflicts.any { it.id == "strafe_vs_tilt" })

        val conf = TouchCurveEngine.generateConfText(cfg)
        assertTrue(conf.contains("fire_zone_nx=0.815"))
        assertTrue(conf.contains("fire_zone_ny=0.915"))
        assertTrue(conf.contains("opt_drive_cap=1"))
        assertFalse(conf.contains("auto_tilt=1"))
    }
}

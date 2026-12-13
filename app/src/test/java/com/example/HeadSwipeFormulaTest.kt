package com.example

import com.example.engine.TouchCurveEngine
import com.example.model.EngineConfig
import com.example.model.HeadSwipeFormulaEngine
import com.example.model.PosePoint
import com.example.model.SelfExclusionRect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HeadSwipeFormulaTest {

    @Test
    fun allowedLandmarksStrictlyExcludeArmsHandsAndFingers() {
        // ML Kit PoseLandmark IDs 13..22 are elbows, wrists, pinkies, indexes, thumbs
        for (armOrFingerId in 13..22) {
            assertFalse(
                "Arm/finger landmark $armOrFingerId must be excluded",
                armOrFingerId in HeadSwipeFormulaEngine.ALLOWED_LANDMARK_IDS
            )
        }
        // Head, Torso, Legs must be included
        assertTrue(HeadSwipeFormulaEngine.LM_NOSE in HeadSwipeFormulaEngine.ALLOWED_LANDMARK_IDS)
        assertTrue(HeadSwipeFormulaEngine.LM_LEFT_SHOULDER in HeadSwipeFormulaEngine.ALLOWED_LANDMARK_IDS)
        assertTrue(HeadSwipeFormulaEngine.LM_LEFT_HIP in HeadSwipeFormulaEngine.ALLOWED_LANDMARK_IDS)
        assertTrue(HeadSwipeFormulaEngine.LM_LEFT_KNEE in HeadSwipeFormulaEngine.ALLOWED_LANDMARK_IDS)
        assertTrue(HeadSwipeFormulaEngine.LM_LEFT_ANKLE in HeadSwipeFormulaEngine.ALLOWED_LANDMARK_IDS)
    }

    @Test
    fun selfPlayerExclusionRejectsMainCharacterAndKeepsEnemyBot() {
        val screenW = 2400
        val screenH = 1080
        val selfExclusion = SelfExclusionRect()

        // Main player avatar in Free Fire screenshot: x ≈ 0.435, head at y ≈ 0.47, feet at y ≈ 0.96
        val mainPlayerLandmarks = buildCharacterLandmarks(
            cx = screenW * 0.435f,
            headY = screenH * 0.47f,
            bodyH = screenH * 0.50f
        )
        val rejectedSelf = HeadSwipeFormulaEngine.extractArmlessSkeleton(
            landmarks = mainPlayerLandmarks,
            screenWidthPx = screenW,
            screenHeightPx = screenH,
            excludeSelfRect = selfExclusion
        )
        assertNull("Main 3rd-person foreground player must be rejected", rejectedSelf)

        // Enemy bot directly in crosshair / right of player: x ≈ 0.505, head at y ≈ 0.48, bodyH ≈ 0.14
        val crosshairBotLandmarks = buildCharacterLandmarks(
            cx = screenW * 0.505f,
            headY = screenH * 0.48f,
            bodyH = screenH * 0.14f
        )
        val detectedBot1 = HeadSwipeFormulaEngine.extractArmlessSkeleton(
            landmarks = crosshairBotLandmarks,
            screenWidthPx = screenW,
            screenHeightPx = screenH,
            excludeSelfRect = selfExclusion
        )
        assertNotNull("Enemy bot near crosshair (x=50.5%) must be detected", detectedBot1)

        // Enemy bot further right (x ≈ 0.62)
        val rightBotLandmarks = buildCharacterLandmarks(
            cx = screenW * 0.62f,
            headY = screenH * 0.48f,
            bodyH = screenH * 0.15f
        )
        val detectedBot2 = HeadSwipeFormulaEngine.extractArmlessSkeleton(
            landmarks = rightBotLandmarks,
            screenWidthPx = screenW,
            screenHeightPx = screenH,
            excludeSelfRect = selfExclusion
        )
        assertNotNull("Enemy bot on right side (x=62%) must be detected", detectedBot2)
    }

    @Test
    fun formulaScalesMonotonicallyAcrossCloseMidAndFarRanges() {
        val cfg = EngineConfig()
        val closeSk = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.46f)
        val midSk = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.27f)
        val farSk = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.15f)

        val closeFm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(closeSk, cfg, comfortDragPx = 48f)
        val midFm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(midSk, cfg, comfortDragPx = 48f)
        val farFm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(farSk, cfg, comfortDragPx = 48f)

        assertEquals("Tầm Gần", closeFm.targetRangeLabel)
        assertEquals("Tầm Trung", midFm.targetRangeLabel)
        assertEquals("Tầm Xa", farFm.targetRangeLabel)

        assertTrue(closeFm.targetLiftPx > midFm.targetLiftPx)
        assertTrue(midFm.targetLiftPx > farFm.targetLiftPx)
        assertTrue(closeFm.recommendedGMid > midFm.recommendedGMid)
        assertTrue(midFm.recommendedGMid > farFm.recommendedGMid)
        assertTrue(closeFm.recommendedHeadBudgetPx > farFm.recommendedHeadBudgetPx)
    }

    @Test
    fun applyFormulaToConfigPreservesAll59DaemonKeys() {
        val base = EngineConfig()
        val sk = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.30f)
        val fm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(sk, base, comfortDragPx = 48f)
        val applied = HeadSwipeFormulaEngine.applyFormulaToConfig(base, fm)

        val confLines = TouchCurveEngine.generateConfText(applied)
            .lines()
            .filter { it.isNotBlank() && !it.startsWith("#") }
        assertEquals("Must preserve all 59 daemon keys", 59, confLines.size)
        assertTrue(confLines.contains("enabled=1"))
        assertEquals(fm.recommendedGMid, applied.gMid, 0.001f)
        assertEquals(fm.recommendedSustainGain, applied.sustainUpGain, 0.001f)
        assertTrue(applied.daemon.optSoftBrake)
    }

    @Test
    fun diagonalStrafeAndCrouchPreserveSafeHeadCorridorWithoutBodyStickOrOvershoot() {
        val cfg = EngineConfig()
        val standing = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.30f, tiltDeg = 0f, crouching = false)
        val strafingRight = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.30f, tiltDeg = 22f, crouching = false)
        val crouching = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.30f, tiltDeg = 14f, crouching = true)

        assertEquals(com.example.model.TargetPosture.STANDING, standing.posture)
        assertEquals(com.example.model.TargetPosture.STRAFING_RIGHT, strafingRight.posture)
        assertEquals(com.example.model.TargetPosture.CROUCHING, crouching.posture)

        assertTrue("Strafing right must report positive head tilt angle", strafingRight.headTiltAngleDeg > 12f)

        listOf(standing, strafingRight, crouching).forEach { sk ->
            val fm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(sk, cfg, comfortDragPx = 48f)
            assertTrue("Must have positive anti-body-stick floor", fm.minThumbSwipePx > 0f)
            assertTrue("Optimal swipe must clear body-stick floor", fm.requiredThumbSwipePx > fm.minThumbSwipePx)
            assertTrue("Anti-overshoot ceiling must stay above optimal swipe", fm.maxThumbSwipePx > fm.requiredThumbSwipePx)
            assertTrue("Head window band must be positive", fm.headWindowBandPx > 0f)
        }

        // Velocity-lead tracking: head moving right across frames must project predictedHeadCenter ahead to the right
        val frame1 = HeadSwipeFormulaEngine.extractArmlessSkeleton(
            landmarks = buildCharacterLandmarks(cx = 1200f, headY = 480f, bodyH = 260f),
            screenWidthPx = 2400,
            screenHeightPx = 1080,
            timestampMs = 1000L
        )!!
        val frame2 = HeadSwipeFormulaEngine.extractArmlessSkeleton(
            landmarks = buildCharacterLandmarks(cx = 1240f, headY = 480f, bodyH = 260f),
            screenWidthPx = 2400,
            screenHeightPx = 1080,
            timestampMs = 1050L
        )!!
        val smoothed = HeadSwipeFormulaEngine.smoothSkeleton(frame1, frame2, alpha = 0.62f, leadPredictionMs = 50)
        assertTrue("Velocity-lead must project head ahead to the right", smoothed.predictedHeadCenter.x > smoothed.headCenter.x)
        assertEquals(com.example.model.TargetPosture.STRAFING_RIGHT, smoothed.posture)
    }

    private fun buildCharacterLandmarks(cx: Float, headY: Float, bodyH: Float): Map<Int, PosePoint> {
        val headH = bodyH * 0.145f
        val shoulderY = headY + headH * 0.80f
        val hipY = shoulderY + bodyH * 0.32f
        val kneeY = hipY + bodyH * 0.24f
        val ankleY = headY - headH * 0.5f + bodyH
        val sw = headH * 0.9f
        val hw = headH * 0.55f
        return mapOf(
            HeadSwipeFormulaEngine.LM_NOSE to PosePoint(cx, headY),
            HeadSwipeFormulaEngine.LM_LEFT_EYE to PosePoint(cx - headH * 0.18f, headY - headH * 0.10f),
            HeadSwipeFormulaEngine.LM_RIGHT_EYE to PosePoint(cx + headH * 0.18f, headY - headH * 0.10f),
            HeadSwipeFormulaEngine.LM_LEFT_EAR to PosePoint(cx - headH * 0.36f, headY),
            HeadSwipeFormulaEngine.LM_RIGHT_EAR to PosePoint(cx + headH * 0.36f, headY),
            HeadSwipeFormulaEngine.LM_LEFT_SHOULDER to PosePoint(cx - sw, shoulderY),
            HeadSwipeFormulaEngine.LM_RIGHT_SHOULDER to PosePoint(cx + sw, shoulderY),
            HeadSwipeFormulaEngine.LM_LEFT_HIP to PosePoint(cx - hw, hipY),
            HeadSwipeFormulaEngine.LM_RIGHT_HIP to PosePoint(cx + hw, hipY),
            HeadSwipeFormulaEngine.LM_LEFT_KNEE to PosePoint(cx - hw * 0.9f, kneeY),
            HeadSwipeFormulaEngine.LM_RIGHT_KNEE to PosePoint(cx + hw * 0.9f, kneeY),
            HeadSwipeFormulaEngine.LM_LEFT_ANKLE to PosePoint(cx - hw, ankleY),
            HeadSwipeFormulaEngine.LM_RIGHT_ANKLE to PosePoint(cx + hw, ankleY)
        )
    }
}

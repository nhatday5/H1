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

    @Test
    fun foveaCrosshairZoomUnprojectsAccuratelyAndMagnifiesDistantTargets() {
        val selfEx = SelfExclusionRect()
        val wide = com.example.model.FoveaRoiCalculator.computeRoi(
            zoomMode = com.example.model.CrosshairZoomMode.WIDE_1_6X,
            isLandscape = true,
            selfExclusion = selfEx
        )
        val standard = com.example.model.FoveaRoiCalculator.computeRoi(
            zoomMode = com.example.model.CrosshairZoomMode.STANDARD_2_2X,
            isLandscape = true,
            selfExclusion = selfEx
        )
        val sniper = com.example.model.FoveaRoiCalculator.computeRoi(
            zoomMode = com.example.model.CrosshairZoomMode.SNIPER_3_0X,
            isLandscape = true,
            selfExclusion = selfEx
        )
        val fallback = com.example.model.FoveaRoiCalculator.computeRoi(
            zoomMode = com.example.model.CrosshairZoomMode.STANDARD_2_2X,
            isLandscape = true,
            selfExclusion = selfEx,
            useWideFallback = true
        )

        assertTrue("3.0x zoom ROI must be narrower than 2.2x", sniper.width < standard.width)
        assertTrue("2.2x zoom ROI must be narrower than 1.6x", standard.width < wide.width)
        assertTrue("Fallback ROI must be marked wide fallback and span horizon", fallback.isWideFallback && fallback.width > 0.85f)

        // Exact center of 256x256 ROI bitmap must unproject to exact center of the normalized ROI on screen
        val (sx, sy) = standard.unprojectToScreen(
            roiX = 128f,
            roiY = 128f,
            roiBmpW = 256,
            roiBmpH = 256,
            screenW = 2400,
            screenH = 1080
        )
        val expectedX = ((standard.left + standard.right) * 0.5f) * 2400f
        val expectedY = ((standard.top + standard.bottom) * 0.5f) * 1080f
        assertEquals(expectedX, sx, 0.5f)
        assertEquals(expectedY, sy, 0.5f)
    }

    @Test
    fun oneEuroFilterDampsStationaryJitterWhileTrackingFastStrafes() {
        val filter = com.example.model.OneEuroFilter1D(minCutoffHz = 1.25f, beta = 0.009f)
        val dt = 0.07f // ~14 FPS low-end cadence

        // Warm-up at x = 1200 with +/- 4px stationary sensor noise
        var maxDeviation = 0f
        filter.filter(1200f, dt)
        val jitterSamples = listOf(1204f, 1196f, 1204f, 1196f, 1204f, 1196f)
        for (sample in jitterSamples) {
            val out = filter.filter(sample, dt)
            maxDeviation = kotlin.math.max(maxDeviation, kotlin.math.abs(out - 1200f))
        }
        assertTrue("Stationary +/-4px jitter must be damped significantly (was $maxDeviation)", maxDeviation < 2.2f)

        // Sudden fast strafe jump (+90px across 3 frames) must open cutoff quickly without lagging behind
        var lastFast = 1200f
        for (step in 1..4) {
            lastFast = filter.filter(1200f + step * 35f, dt)
        }
        assertTrue("Fast strafe tracking must stay responsive (got $lastFast vs target 1340)", lastFast > 1295f)
    }

    @Test
    fun dualPhaseFormulaBalancesOneTapSnapAndSmgSprayHoldAcrossRanges() {
        val cfg = EngineConfig()
        val closeSk = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.46f)
        val midSk = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.27f)
        val farSk = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.15f)

        val closeFm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(closeSk, cfg, comfortDragPx = 48f)
        val midFm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(midSk, cfg, comfortDragPx = 48f)
        val farFm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(farSk, cfg, comfortDragPx = 48f)

        listOf(closeFm, midFm, farFm).forEach { fm ->
            assertTrue("1-Tap speed must exceed base swipe speed", fm.oneTapSpeedPxS > fm.requiredSwipeSpeedPxS)
            assertTrue("SMG spray hold speed must stay within physical thumb band", fm.sprayHoldSpeedPxS in 12f..95f)
            assertTrue("SMG stability score must be in 60..99%", fm.sprayStabilityScore in 60..99)
        }
        assertTrue("Close-range 1-Tap break boost must exceed mid-range", closeFm.recommendedBreakBoost >= midFm.recommendedBreakBoost)
        assertTrue("Mid-range 1-Tap break boost must exceed far-range", midFm.recommendedBreakBoost >= farFm.recommendedBreakBoost)

        val applied = HeadSwipeFormulaEngine.applyFormulaToConfig(cfg, midFm)
        assertEquals(midFm.recommendedBreakBoost, applied.breakBoost, 0.001f)
        assertEquals(midFm.recommendedSustainGain, applied.sustainUpGain, 0.001f)
        assertTrue(applied.daemon.optSoftBrake)
    }

    @Test
    fun headOnlyPeekBehindCoverAndSteepOmniAnglesAreDetectedCleanly() {
        val cfg = EngineConfig()
        // Enemy peeking ONLY head behind a gloo wall (zero shoulders/hips/legs visible!)
        val peekLandmarks = mapOf(
            HeadSwipeFormulaEngine.LM_NOSE to PosePoint(1500f, 440f, 0.72f),
            HeadSwipeFormulaEngine.LM_LEFT_EYE to PosePoint(1490f, 434f, 0.68f),
            HeadSwipeFormulaEngine.LM_RIGHT_EYE to PosePoint(1510f, 434f, 0.68f),
            HeadSwipeFormulaEngine.LM_LEFT_EAR to PosePoint(1480f, 440f, 0.55f),
            HeadSwipeFormulaEngine.LM_RIGHT_EAR to PosePoint(1520f, 440f, 0.55f)
        )
        val peekFrame = HeadSwipeFormulaEngine.extractArmlessSkeleton(
            landmarks = peekLandmarks,
            screenWidthPx = 2400,
            screenHeightPx = 1080,
            excludeSelfRect = SelfExclusionRect()
        )
        assertNotNull("Head-only enemy peeking behind cover must be detected", peekFrame)
        assertEquals(com.example.model.TargetPosture.HEAD_PEEK, peekFrame!!.posture)

        // Steep flank (+55 deg) & jumping enemy
        val steepFlank = HeadSwipeFormulaEngine.buildPreviewSkeleton(bodyScaleRatio = 0.28f, tiltDeg = 55f)
        assertEquals(com.example.model.TargetPosture.FLANK_STEEP_RIGHT, steepFlank.posture)
        val steepFm = HeadSwipeFormulaEngine.computeHeadSwipeFormula(steepFlank, cfg, comfortDragPx = 48f)
        assertTrue("Steep 55 deg tilt must stay above 32 deg", steepFm.headTiltAngleDeg > 32f)
        assertTrue("Steep 55 deg must keep valid safe corridor", steepFm.maxThumbSwipePx > steepFm.requiredThumbSwipePx && steepFm.requiredThumbSwipePx > steepFm.minThumbSwipePx)

        // Default config starts in Head-Only mode with live sensitivity sync ON
        val defaultPoseCfg = com.example.model.PoseOverlayConfig()
        assertTrue(defaultPoseCfg.headOnlyVisualMode)
        assertEquals(0.0f, defaultPoseCfg.skeletonVisualAlpha, 0.001f)
        assertTrue(defaultPoseCfg.autoSyncFormulaLive)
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

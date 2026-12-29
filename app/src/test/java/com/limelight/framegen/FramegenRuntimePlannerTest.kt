package com.limelight.framegen

import com.limelight.preferences.FramegenSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class FramegenRuntimePlannerTest {

    @Test
    fun computePresentationFps_respectsZeroFgMultiplierAndCap() {
        assertEquals(60, FramegenRuntimePlanner.computePresentationFps(30, true, FramegenSettings.MULTIPLIER_2X, 120))
        assertEquals(90, FramegenRuntimePlanner.computePresentationFps(30, true, FramegenSettings.MULTIPLIER_3X, 120))
        assertEquals(120, FramegenRuntimePlanner.computePresentationFps(30, true, FramegenSettings.MULTIPLIER_4X, 120))
        assertEquals(120, FramegenRuntimePlanner.computePresentationFps(60, true, FramegenSettings.MULTIPLIER_4X, 120))
        assertEquals(144, FramegenRuntimePlanner.computePresentationFps(60, true, FramegenSettings.MULTIPLIER_3X, 144))
        assertEquals(120, FramegenRuntimePlanner.computePresentationFps(30, true, FramegenSettings.MULTIPLIER_ADAPTIVE, 120))
        assertEquals(120, FramegenRuntimePlanner.computePresentationFps(60, true, FramegenSettings.MULTIPLIER_ADAPTIVE, 120))
        // High-refresh streams at or above MAX_PRESENTATION_FPS (144) must not throw coerceIn(min > max).
        assertEquals(144, FramegenRuntimePlanner.computePresentationFps(144, true, FramegenSettings.MULTIPLIER_2X, 144))
        assertEquals(165, FramegenRuntimePlanner.computePresentationFps(165, true, FramegenSettings.MULTIPLIER_2X, 165))
        assertEquals(165, FramegenRuntimePlanner.computePresentationFps(165, true, FramegenSettings.MULTIPLIER_3X, 144))
        assertEquals(165, FramegenRuntimePlanner.computePresentationFps(165, true, FramegenSettings.MULTIPLIER_4X, 120))
        assertEquals(165, FramegenRuntimePlanner.computePresentationFps(165, true, FramegenSettings.MULTIPLIER_ADAPTIVE, 165))
    }

    @Test
    fun computePresentationFps_keepsLsfgAtDouble() {
        assertEquals(120, FramegenRuntimePlanner.computePresentationFps(60, false, FramegenSettings.MULTIPLIER_4X, 144))
        assertEquals(60, FramegenRuntimePlanner.computePresentationFps(30, false, FramegenSettings.MULTIPLIER_3X, 120))
    }

    @Test
    fun resolveQueueMax_liftsQueueForZeroFgMultipliers() {
        assertEquals(4, FramegenSettings.resolveQueueMax(2, FramegenSettings.MULTIPLIER_2X, true))
        assertEquals(5, FramegenSettings.resolveQueueMax(2, FramegenSettings.MULTIPLIER_3X, true))
        assertEquals(6, FramegenSettings.resolveQueueMax(2, FramegenSettings.MULTIPLIER_4X, true))
        assertEquals(6, FramegenSettings.resolveQueueMax(2, FramegenSettings.MULTIPLIER_ADAPTIVE, true))
        assertEquals(8, FramegenSettings.resolveQueueMax(8, FramegenSettings.MULTIPLIER_4X, true))
        assertEquals(2, FramegenSettings.resolveQueueMax(2, FramegenSettings.MULTIPLIER_4X, false))
    }

    @Test
    fun activeMenuModeAndIndex_reflectRealRuntimeState() {
        assertEquals(FramegenRuntimePlanner.MODE_OFF, FramegenRuntimePlanner.activeMenuMode(false, FramegenSettings.MULTIPLIER_4X))
        assertEquals(FramegenSettings.MULTIPLIER_2X, FramegenRuntimePlanner.activeMenuMode(true, FramegenSettings.MULTIPLIER_2X))
        assertEquals(FramegenSettings.MULTIPLIER_3X, FramegenRuntimePlanner.activeMenuMode(true, FramegenSettings.MULTIPLIER_3X))
        assertEquals(FramegenSettings.MULTIPLIER_4X, FramegenRuntimePlanner.activeMenuMode(true, FramegenSettings.MULTIPLIER_4X))
        assertEquals(FramegenSettings.MULTIPLIER_ADAPTIVE, FramegenRuntimePlanner.activeMenuMode(true, FramegenSettings.MULTIPLIER_ADAPTIVE))
        assertEquals(0, FramegenRuntimePlanner.menuModeIndex(FramegenRuntimePlanner.MODE_OFF))
        assertEquals(1, FramegenRuntimePlanner.menuModeIndex(FramegenSettings.MULTIPLIER_2X))
        assertEquals(2, FramegenRuntimePlanner.menuModeIndex(FramegenSettings.MULTIPLIER_3X))
        assertEquals(3, FramegenRuntimePlanner.menuModeIndex(FramegenSettings.MULTIPLIER_4X))
        assertEquals(4, FramegenRuntimePlanner.menuModeIndex(FramegenSettings.MULTIPLIER_ADAPTIVE))
        assertEquals(0, FramegenRuntimePlanner.menuModeIndex("unknown"))
    }

    @Test
    fun defaultQualityPreset_isClarityForZeroFgAndPerformanceForLsfg() {
        assertEquals(FramegenSettings.QUALITY_CLARITY, FramegenSettings.defaultQualityPreset(useZeroFg = true))
        assertEquals(FramegenSettings.QUALITY_PERFORMANCE, FramegenSettings.defaultQualityPreset(useZeroFg = false))
        assertEquals(
            1920,
            FramegenSettings.resolveInternalWidthForPreset(preset = null, useZeroFg = true, streamWidth = 2560)
        )
        assertEquals(
            640,
            FramegenSettings.resolveInternalWidthForPreset(preset = null, useZeroFg = false, streamWidth = 2560)
        )
        // Explicit saved preference is always preserved regardless of backend.
        assertEquals(
            640,
            FramegenSettings.resolveInternalWidthForPreset(
                preset = FramegenSettings.QUALITY_PERFORMANCE,
                useZeroFg = true,
                streamWidth = 2560
            )
        )
        assertEquals(
            1920,
            FramegenSettings.resolveInternalWidthForPreset(
                preset = FramegenSettings.QUALITY_CLARITY,
                useZeroFg = false,
                streamWidth = 2560
            )
        )
    }

    @Test
    fun resolveInternalWidthForPreset_scalesAllPresetsForTabletAndPhone() {
        // 2560 stream: clarity 0.75x -> 1920, balanced 0.50x -> 1280, performance 0.25x -> 640
        assertEquals(1920, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_CLARITY, true, 2560))
        assertEquals(1280, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_BALANCED, true, 2560))
        assertEquals(640, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_PERFORMANCE, true, 2560))
        // 2656 phone stream: clarity 0.75x -> 1984 (ZeroFG uncapped to 3840), balanced -> 1328, performance -> 656
        assertEquals(1984, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_CLARITY, true, 2656))
        assertEquals(1328, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_BALANCED, true, 2656))
        assertEquals(656, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_PERFORMANCE, true, 2656))
        // Custom 100% on ZeroFG passes full native width without 1920 clamp (so fg==present skips FSR1)
        assertEquals(2560, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_CUSTOM, true, 2560, 100))
        assertEquals(2656, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_CUSTOM, true, 2656, 100))
        assertEquals(3408, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_CUSTOM, true, 3408, 100))
        // LSFG stays capped at 1920 to protect low-end shader cost
        assertEquals(1920, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_CUSTOM, false, 2560, 100))
        assertEquals(1024, FramegenSettings.resolveInternalWidthForPreset(FramegenSettings.QUALITY_CUSTOM, true, 2560, 40))
        // Capture resolution covers 2560x1440, 2656x1220, tablet native 3408x2272, and 4K 3840x2160
        assertEquals(true, FramegenSettings.isCaptureResolutionSupported(2560, 1440))
        assertEquals(true, FramegenSettings.isCaptureResolutionSupported(2656, 1220))
        assertEquals(true, FramegenSettings.isCaptureResolutionSupported(3408, 2272))
        assertEquals(true, FramegenSettings.isCaptureResolutionSupported(3840, 2160))
    }
}

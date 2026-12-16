package com.limelight.binding.video

import com.limelight.preferences.PreferenceConfiguration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StandardLowLatencyPolicyTest {

    @Test
    fun matchesXringHardwareDecodersOnly() {
        assertTrue(StandardLowLatencyPolicy.isXringDecoder("c2.xring.avc.decoder"))
        assertTrue(StandardLowLatencyPolicy.isXringDecoder("c2.xring.hevc.decoder"))
        assertTrue(StandardLowLatencyPolicy.isXringDecoder("c2.xring.av1.decoder"))
        assertTrue(StandardLowLatencyPolicy.isXringDecoder("c2.xring.dolby.decoder"))
        assertFalse(StandardLowLatencyPolicy.isXringDecoder("c2.xring.avc.encoder"))
        assertFalse(StandardLowLatencyPolicy.isXringDecoder("c2.qti.avc.decoder"))
    }

    @Test
    fun requiresApi30AndMatchesEitherXringOrAdvertisedFeature() {
        assertFalse(
            StandardLowLatencyPolicy.isEligible(
                sdkInt = 29,
                decoderName = "c2.xring.avc.decoder",
                advertisedLowLatency = true,
                mimeType = "video/avc",
                hevcLowLatencyMode = PreferenceConfiguration.HEVC_LOW_LATENCY_AUTO,
            )
        )
        assertTrue(
            StandardLowLatencyPolicy.isEligible(
                sdkInt = 30,
                decoderName = "c2.xring.avc.decoder",
                advertisedLowLatency = false,
                mimeType = "video/avc",
                hevcLowLatencyMode = PreferenceConfiguration.HEVC_LOW_LATENCY_AUTO,
            )
        )
        assertTrue(
            StandardLowLatencyPolicy.isEligible(
                sdkInt = 30,
                decoderName = "c2.qti.hevc.decoder",
                advertisedLowLatency = true,
                mimeType = "video/hevc",
                hevcLowLatencyMode = PreferenceConfiguration.HEVC_LOW_LATENCY_AUTO,
            )
        )
        assertFalse(
            StandardLowLatencyPolicy.isEligible(
                sdkInt = 30,
                decoderName = "c2.other.avc.decoder",
                advertisedLowLatency = false,
                mimeType = "video/avc",
                hevcLowLatencyMode = PreferenceConfiguration.HEVC_LOW_LATENCY_AUTO,
            )
        )
    }

    @Test
    fun twoStageFallbackProgressesFromExtraToStandardOnlyThenDefault() {
        val s0 = StandardLowLatencyPolicy.stageForAttempt(standardLowLatencyEligible = true, attempt = 0)
        val s1 = StandardLowLatencyPolicy.stageForAttempt(standardLowLatencyEligible = true, attempt = 1)
        val s2 = StandardLowLatencyPolicy.stageForAttempt(standardLowLatencyEligible = true, attempt = 2)

        assertEquals(StandardLowLatencyPolicy.ConfigureStage.EXTRA_AND_STANDARD, s0)
        assertEquals(StandardLowLatencyPolicy.ConfigureStage.STANDARD_ONLY, s1)
        assertEquals(StandardLowLatencyPolicy.ConfigureStage.DEFAULT_NO_LOW_LATENCY, s2)

        assertTrue(StandardLowLatencyPolicy.hasMoreStages(true, s0, legacyMoreAttempts = false))
        assertTrue(StandardLowLatencyPolicy.hasMoreStages(true, s1, legacyMoreAttempts = false))
        assertFalse(StandardLowLatencyPolicy.hasMoreStages(true, s2, legacyMoreAttempts = true))
    }

    @Test
    fun hevcLowLatencyOffDoesNotDisableAvcOrAv1OnXring() {
        assertFalse(
            StandardLowLatencyPolicy.isEligible(
                sdkInt = 36,
                decoderName = "c2.xring.hevc.decoder",
                advertisedLowLatency = true,
                mimeType = "video/hevc",
                hevcLowLatencyMode = PreferenceConfiguration.HEVC_LOW_LATENCY_OFF,
            )
        )
        assertTrue(
            StandardLowLatencyPolicy.isEligible(
                sdkInt = 36,
                decoderName = "c2.xring.avc.decoder",
                advertisedLowLatency = false,
                mimeType = "video/avc",
                hevcLowLatencyMode = PreferenceConfiguration.HEVC_LOW_LATENCY_OFF,
            )
        )
        assertTrue(
            StandardLowLatencyPolicy.isEligible(
                sdkInt = 36,
                decoderName = "c2.xring.av1.decoder",
                advertisedLowLatency = false,
                mimeType = "video/av01",
                hevcLowLatencyMode = PreferenceConfiguration.HEVC_LOW_LATENCY_OFF,
            )
        )
    }
}

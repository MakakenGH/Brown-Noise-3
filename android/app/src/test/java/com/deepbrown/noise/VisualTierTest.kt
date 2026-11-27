package com.deepbrown.noise

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualTierTest {
    @Test
    fun deviceSignalsChooseTheTier() {
        assertEquals(VisualTier.Lite, chooseVisualTier(true, false, true))
        assertEquals(VisualTier.Lite, chooseVisualTier(false, true, true))
        assertEquals(VisualTier.Lite, chooseVisualTier(false, false, false))
        assertEquals(VisualTier.Full, chooseVisualTier(false, false, true))
    }

    @Test
    fun aSlowFrameWindowDowngradesButAFastOneDoesNot() {
        assertTrue(shouldDowngradeVisuals(totalFrameNanos = 60L * 30_000_000L, frames = 60))
        assertFalse(shouldDowngradeVisuals(totalFrameNanos = 60L * 16_000_000L, frames = 60))
        assertFalse(shouldDowngradeVisuals(totalFrameNanos = 0L, frames = 0))
    }
}

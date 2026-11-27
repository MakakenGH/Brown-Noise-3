package com.deepbrown.noise

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UiTextTest {
    @Test
    fun soundCountsReadNaturally() {
        assertEquals("0 sounds", formatSoundCount(0))
        assertEquals("1 sound", formatSoundCount(1))
        assertEquals("6 sounds", formatSoundCount(6))
    }

    @Test
    fun timerReadoutUsesMinutesThenMinutesColonSeconds() {
        assertNull(formatTimerReadout(0L))
        assertNull(formatTimerReadout(-1L))
        assertEquals("11 min left", formatTimerReadout(11 * 60_000L))
        assertEquals("2 min left", formatTimerReadout(120_000L))
        assertEquals("1:59 left", formatTimerReadout(119_000L))
        assertEquals("0:45 left", formatTimerReadout(45_000L))
    }

    @Test
    fun timerProgressIsClamped() {
        assertEquals(0f, timerProgress(0L, 60_000L), 0.0001f)
        assertEquals(0.5f, timerProgress(30_000L, 60_000L), 0.0001f)
        assertEquals(1f, timerProgress(90_000L, 60_000L), 0.0001f)
        assertEquals(0f, timerProgress(30_000L, 0L), 0.0001f)
    }

    @Test
    fun timerWinsOverStatusInThePlayer() {
        assertEquals("12 min left", playerReadout(12 * 60_000L, "Previewing"))
        assertEquals("Previewing", playerReadout(0L, "Previewing"))
        assertNull(playerReadout(0L, null))
    }

    @Test
    fun timerFinishedAndStartingWinOverStatus() {
        assertEquals("Timer finished", playerReadout(0L, "Previewing", timerFinished = true))
        assertEquals("Starting…", playerReadout(120_000L, null, starting = true))
        assertEquals("12 min left", playerReadout(12 * 60_000L, null, starting = false))
    }

    @Test
    fun noiseSubtitleIsSentenceCase() {
        assertEquals("Green noise", noiseSubtitle("Green"))
    }
}

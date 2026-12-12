package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaceholderClipTest {
    private fun stream(name: String? = null, title: String? = null, description: String? = null) = Stream(
        name = name, title = title, description = description, url = "https://x/y",
        ytId = null, infoHash = null, fileIdx = null, externalUrl = null,
        behaviorHints = null, addonName = "A", addonLogo = null
    )

    @Test
    fun markersMatchCaseInsensitiveInAnyTextField() {
        assertTrue(PlaceholderClip.hasMarker(stream(name = "[StremThru] No Matching File")))
        assertTrue(PlaceholderClip.hasMarker(stream(title = "FILE NOT FOUND")))
        assertTrue(PlaceholderClip.hasMarker(stream(description = "x\nNot Cached\ny")))
        assertTrue(PlaceholderClip.hasMarker(stream(name = "Download failed")))
    }

    @Test
    fun markersNeedWholeWords() {
        assertFalse(PlaceholderClip.hasMarker(stream(title = "Terror.2022.1080p")))
        assertFalse(PlaceholderClip.hasMarker(stream(title = "Errors and Omissions")))
        assertFalse(PlaceholderClip.hasMarker(stream(title = "Error 404 (2021)")))
        assertFalse(PlaceholderClip.hasMarker(stream(name = "Film 1080p CZ dabing")))
        assertFalse(PlaceholderClip.hasMarker(stream()))
    }

    @Test
    fun shortKnownDurationIsPlaceholderOnlyWhileFallbackActive() {
        assertTrue(PlaceholderClip.isShortClip(5_000L, isLive = false, fallbackActive = true))
        assertTrue(PlaceholderClip.isShortClip(59_999L, isLive = false, fallbackActive = true))
        assertFalse(PlaceholderClip.isShortClip(60_000L, isLive = false, fallbackActive = true))
        assertFalse(PlaceholderClip.isShortClip(5_000L, isLive = false, fallbackActive = false))
        assertFalse(PlaceholderClip.isShortClip(5_000L, isLive = true, fallbackActive = true))
    }

    @Test
    fun unknownDurationIsNotPlaceholder() {
        assertFalse(PlaceholderClip.isShortClip(0L, isLive = false, fallbackActive = true))
        assertFalse(PlaceholderClip.isShortClip(-9_223_372_036_854_775_807L, isLive = false, fallbackActive = true))
    }

    private fun feed(vararg durations: Long): PlaceholderClip.Stability =
        durations.fold(PlaceholderClip.Stability()) { acc, d -> PlaceholderClip.nextStability(acc, d) }

    private fun decide(s: PlaceholderClip.Stability, frame: Boolean = true, grew: Boolean = false) =
        PlaceholderClip.shouldFallback(s, frame, grew, isLive = false, easyFallbackActive = true)

    @Test
    fun transientShortThenLongDoesNotFallBack() {
        assertFalse(decide(feed(5_000L, 5_000L, 7_200_000L, 7_200_000L)))
        assertFalse(decide(feed(5_000L, 5_000L)))
    }

    @Test
    fun stableShortFallsBack() {
        assertTrue(decide(feed(5_000L, 5_000L, 5_000L)))
        assertFalse(decide(feed(5_000L, 5_000L, 5_000L), frame = false))
        assertFalse(PlaceholderClip.shouldFallback(feed(5_000L, 5_000L, 5_000L), true, false, false, false))
    }

    @Test
    fun growthDoesNotFallBack() {
        assertFalse(decide(feed(5_000L, 5_000L, 5_000L), grew = true))
    }
}

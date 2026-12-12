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
        assertTrue(PlaceholderClip.hasMarker(stream(title = "[Error] bad link")))
    }

    @Test
    fun markersNeedWholeWords() {
        assertFalse(PlaceholderClip.hasMarker(stream(title = "Terror.2022.1080p")))
        assertFalse(PlaceholderClip.hasMarker(stream(title = "Errors and Omissions")))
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
}

package com.nuvio.tv.ui.screens.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SameSourceRetryTrackerTest {
    private val url = "https://example.com/a.mkv"

    @Test
    fun sameErrorOnSameSourceRetriesTwiceThenGivesUp() {
        val tracker = SameSourceRetryTracker()
        assertTrue(tracker.mayRetry(url, "2004/416"))
        assertTrue(tracker.mayRetry(url, "2004/416"))
        assertFalse(tracker.mayRetry(url, "2004/416"))
        assertFalse(tracker.mayRetry(url, "2004/416"))
    }

    @Test
    fun newSourceOrDifferentErrorStartsOver() {
        val tracker = SameSourceRetryTracker()
        repeat(3) { tracker.mayRetry(url, "2004/416") }
        assertTrue(tracker.mayRetry("https://example.com/b.mkv", "2004/416"))
        assertTrue(tracker.mayRetry("https://example.com/b.mkv", "2001/null"))
    }

    @Test
    fun alternatingErrorsStillHitTotalCap() {
        val tracker = SameSourceRetryTracker()
        val results = (1..6).map { tracker.mayRetry(url, if (it % 2 == 0) "a" else "b") }
        assertEquals(listOf(true, true, true, true, false, false), results)
    }

    @Test
    fun resetAllowsRetriesAgain() {
        val tracker = SameSourceRetryTracker()
        repeat(3) { tracker.mayRetry(url, "x") }
        tracker.reset()
        assertTrue(tracker.mayRetry(url, "x"))
    }
}

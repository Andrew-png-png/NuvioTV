package com.nuvio.tv.ui.screens.player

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
    fun resetAllowsRetriesAgain() {
        val tracker = SameSourceRetryTracker()
        repeat(3) { tracker.mayRetry(url, "x") }
        tracker.reset()
        assertTrue(tracker.mayRetry(url, "x"))
    }
}

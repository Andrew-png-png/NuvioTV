package com.nuvio.tv.core.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeakBoxDetectorTest {
    private val gb = 1024L * 1024 * 1024

    @Test
    fun strongBoxIsNotWeak() = assertFalse(WeakBoxDetector.isWeak(2160, true, 4 * gb))

    @Test
    fun anyLimitMakesItWeak() {
        assertTrue(WeakBoxDetector.isWeak(1080, true, 4 * gb))
        assertTrue(WeakBoxDetector.isWeak(2160, false, 4 * gb))
        assertTrue(WeakBoxDetector.isWeak(2160, true, 2 * gb))
    }
}

package com.nuvio.tv.ui.screens.detail

import com.nuvio.tv.ui.screens.detail.LikeHeartButton.Heart
import com.nuvio.tv.ui.screens.detail.LikeHeartButton.Like
import org.junit.Assert.assertEquals
import org.junit.Test

class LikeHeartStateTest {
    @Test
    fun litState() {
        assertEquals(LikeHeartState(false, false), LikeHeartState.from(null))
        for (r in listOf(7, 8)) assertEquals(LikeHeartState(true, false), LikeHeartState.from(r))
        for (r in listOf(9, 10)) assertEquals(LikeHeartState(false, true), LikeHeartState.from(r))
        for (r in 1..6) assertEquals(LikeHeartState(false, false), LikeHeartState.from(r))
    }

    @Test
    fun nextRatingToggles() {
        assertEquals(8, nextRating(Like, null))
        assertEquals(null, nextRating(Like, 8))
        assertEquals(null, nextRating(Like, 7))
        assertEquals(8, nextRating(Like, 10))
        assertEquals(8, nextRating(Like, 5))
        assertEquals(10, nextRating(Heart, null))
        assertEquals(null, nextRating(Heart, 10))
        assertEquals(null, nextRating(Heart, 9))
        assertEquals(10, nextRating(Heart, 8))
        assertEquals(10, nextRating(Heart, 3))
    }
}

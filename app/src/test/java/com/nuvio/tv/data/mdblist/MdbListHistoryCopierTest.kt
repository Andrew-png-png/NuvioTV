package com.nuvio.tv.data.mdblist

import com.nuvio.tv.domain.model.WatchedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MdbListHistoryCopierTest {
    @Test
    fun movieKeepsRealWatchDate() {
        val item = WatchedItem("tt0133093", "movie", "The Matrix", watchedAt = 1_700_000_000_000L).toMdbListHistoryItem()
        assertNotNull(item)
        assertEquals(1_700_000_000_000L, item!!.watchedAtEpochMs)
    }

    @Test
    fun episodeKeepsSeasonAndEpisode() {
        val item = WatchedItem("tt0944947", "series", "GoT", season = 2, episode = 5, watchedAt = 5L).toMdbListHistoryItem()
        assertEquals(2, item!!.media.episode?.season)
        assertEquals(5, item.media.episode?.number)
    }

    @Test
    fun showWithoutEpisodeIsNeverSent() {
        assertNull(WatchedItem("tt0944947", "series", "GoT", watchedAt = 5L).toMdbListHistoryItem())
    }
}

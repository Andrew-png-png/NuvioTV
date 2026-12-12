package com.nuvio.tv.data.mdblist

import com.nuvio.tv.domain.model.WatchedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import com.nuvio.tv.core.profile.ProfileManager
import com.nuvio.tv.core.tracking.TrackingMutationResult
import com.nuvio.tv.data.local.WatchedItemsPreferences
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows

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

    private fun copier(result: TrackingMutationResult): MdbListHistoryCopier {
        val watched = mockk<WatchedItemsPreferences>()
        coEvery { watched.getAllItems(1) } returns listOf(WatchedItem("tt0133093", "movie", "The Matrix", watchedAt = 1L))
        val writer = mockk<MdbListTrackingHistoryWriter>()
        coEvery { writer.addToHistory(1, any()) } returns result
        val profiles = mockk<ProfileManager>()
        every { profiles.activeProfileId } returns MutableStateFlow(1)
        return MdbListHistoryCopier(watched, writer, profiles)
    }

    @Test
    fun copyCountsSentItems() = runBlocking {
        val result = copier(TrackingMutationResult(1)).copy { _, _ -> }
        assertEquals(1, result.sent)
    }

    @Test
    fun rejectedWriteIsAFailureNotZeroSent() {
        assertThrows(IllegalStateException::class.java) {
            runBlocking { copier(TrackingMutationResult(0)).copy { _, _ -> } }
        }
    }
}

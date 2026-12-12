package com.nuvio.tv.data.mdblist

import com.nuvio.tv.core.profile.ProfileManager
import com.nuvio.tv.core.tracking.TrackingHistoryItem
import com.nuvio.tv.core.tracking.buildTrackingMediaReference
import com.nuvio.tv.data.local.WatchedItemsPreferences
import com.nuvio.tv.domain.model.WatchedItem
import javax.inject.Inject
import javax.inject.Singleton

/** Null for a show without season and episode: MDBList would mark every episode watched. */
internal fun WatchedItem.toMdbListHistoryItem(): TrackingHistoryItem? {
    val item = TrackingHistoryItem(
        media = buildTrackingMediaReference(
            contentType = contentType,
            parentMetaId = contentId,
            title = title,
            seasonNumber = season,
            episodeNumber = episode
        ),
        watchedAtEpochMs = watchedAt
    )
    return item.takeUnless { it.isWholeSeriesMark }
}

data class MdbListHistoryCopyResult(val total: Int, val sent: Int, val skipped: Int)

/** One-shot push of the active profile's local watched history to MDBList, with the real watch dates. */
@Singleton
class MdbListHistoryCopier @Inject constructor(
    private val watched: WatchedItemsPreferences,
    private val writer: MdbListTrackingHistoryWriter,
    private val profiles: ProfileManager
) {
    suspend fun copy(onProgress: (done: Int, total: Int) -> Unit): MdbListHistoryCopyResult {
        val profileId = profiles.activeProfileId.value
        val all = watched.getAllItems(profileId)
        val items = all.mapNotNull { it.toMdbListHistoryItem() }
        var sent = 0
        onProgress(0, items.size)
        for (batch in items.chunked(BATCH)) {
            val result = writer.addToHistory(profileId, batch)
            // The writer answers an empty result when the account is no longer the active profile's.
            check(result.attemptedCount > 0) { "MDBList history write was not accepted" }
            sent += (result.attemptedCount - result.notFoundCount).coerceAtLeast(0)
            onProgress(minOf(sent, items.size), items.size)
        }
        return MdbListHistoryCopyResult(all.size, sent, all.size - sent)
    }

    private companion object {
        const val BATCH = 100
    }
}

package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream

/** Spots debrid placeholder clips ("No Matching File" and similar) that play fine but are not the film. */
object PlaceholderClip {
    private val MARKER = Regex(
        "\\b(no matching file|file not found|not cached|download failed|error)\\b",
        RegexOption.IGNORE_CASE
    )
    const val MIN_REAL_DURATION_MS = 60_000L

    fun hasMarker(stream: Stream): Boolean =
        listOfNotNull(stream.name, stream.title, stream.description).any { MARKER.containsMatchIn(it) }

    /** Known duration under a minute; unknown (<= 0) never counts. Live and inactive fallback never count. */
    fun isShortClip(durationMs: Long, isLive: Boolean, fallbackActive: Boolean): Boolean =
        fallbackActive && !isLive && durationMs in 1 until MIN_REAL_DURATION_MS
}

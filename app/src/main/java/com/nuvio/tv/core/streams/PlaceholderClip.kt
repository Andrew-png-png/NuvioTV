package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream

/** Spots debrid placeholder clips ("No Matching File" and similar) that play fine but are not the film. */
object PlaceholderClip {
    private val MARKER = Regex(
        "\\b(no matching file|file not found|not cached|download failed)\\b",
        RegexOption.IGNORE_CASE
    )
    const val MIN_REAL_DURATION_MS = 60_000L

    fun hasMarker(stream: Stream): Boolean =
        listOfNotNull(stream.name, stream.title, stream.description).any { MARKER.containsMatchIn(it) }

    const val STABLE_TICKS = 3

    /** Same duration seen on [ticks] consecutive ticks. */
    data class Stability(val durationMs: Long = 0L, val ticks: Int = 0)

    fun nextStability(prev: Stability, durationMs: Long): Stability =
        if (durationMs == prev.durationMs) prev.copy(ticks = prev.ticks + 1) else Stability(durationMs, 1)

    /** Decide only on a trustworthy duration: first frame shown, no growth, same short value for [STABLE_TICKS] ticks. */
    fun shouldFallback(
        stability: Stability, firstFrameRendered: Boolean, durationGrew: Boolean,
        isLive: Boolean, easyFallbackActive: Boolean
    ): Boolean = firstFrameRendered && !durationGrew && stability.ticks >= STABLE_TICKS &&
        isShortClip(stability.durationMs, isLive, easyFallbackActive)

    /** Known duration under a minute; unknown (<= 0) never counts. Live and inactive fallback never count. */
    fun isShortClip(durationMs: Long, isLive: Boolean, fallbackActive: Boolean): Boolean =
        fallbackActive && !isLive && durationMs in 1 until MIN_REAL_DURATION_MS
}

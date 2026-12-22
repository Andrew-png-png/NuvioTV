package com.nuvio.tv.core.player

import com.nuvio.tv.core.streams.EasyModeFilm
import com.nuvio.tv.core.streams.EasyModeStreamClassifier
import com.nuvio.tv.domain.model.AddonStreams

/** When Easy Mode may stop waiting for slower addons and pick. */
object EasyModeWaitPolicy {
    const val MAX_WAIT_MS = 15_000L

    /** Tiers 1, 2 and 4: playable 1080p+ Czech/Slovak dub from any addon. */
    private val EARLY_TIERS = setOf(1, 2, 4)

    /**
     * True when EASY may pick now from the streams received so far: a playable good Czech/Slovak
     * dub arrived (unless a binge preference is active), or every installed Webshare/AIOStreams answered.
     */
    fun canPickNow(
        received: List<AddonStreams>,
        installedAddonNames: Set<String>,
        bingePreferenceActive: Boolean,
        film: EasyModeFilm? = null
    ): Boolean {
        fun installed(key: String) = installedAddonNames.any { key in it.lowercase() }
        fun answered(key: String) = received.any { key in it.addonName.lowercase() }
        val watched = listOf("webshare", "aiostreams").filter { installed(it) }
        if (watched.isNotEmpty() && watched.all { answered(it) }) return true
        if (bingePreferenceActive) return false
        return received.any { group ->
            group.streams.any { EasyModeStreamClassifier.tier(EasyModeStreamClassifier.facts(it)) in EARLY_TIERS &&
                StreamAutoPlaySelector.isPlayable(it) && film?.mayBe(it) != false }
        }
    }
}

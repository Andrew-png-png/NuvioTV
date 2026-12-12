package com.nuvio.tv.core.player

import com.nuvio.tv.core.streams.EasyModeStreamClassifier
import com.nuvio.tv.domain.model.AddonStreams

/** When Easy Mode may stop waiting for slower addons and pick. */
object EasyModeWaitPolicy {
    const val MAX_WAIT_MS = 15_000L

    /** True when EASY may pick now from the streams received so far. */
    fun canPickNow(
        received: List<AddonStreams>,
        installedAddonNames: Set<String>,
        bingePreferenceActive: Boolean
    ): Boolean {
        fun installed(key: String) = installedAddonNames.any { key in it.lowercase() }
        fun answered(key: String) = received.any { key in it.addonName.lowercase() }
        val bothAnswered = listOf("webshare", "aiostreams").all { !installed(it) || answered(it) }
        if (bothAnswered) return true
        if (bingePreferenceActive) return false
        return received.any { group ->
            group.streams.any { EasyModeStreamClassifier.tier(it) == 1 && StreamAutoPlaySelector.isPlayable(it) }
        }
    }
}

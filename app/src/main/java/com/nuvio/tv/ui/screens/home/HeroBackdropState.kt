package com.nuvio.tv.ui.screens.home

import com.nuvio.tv.domain.model.MetaPreview

object HeroBackdropState {
    @Volatile
    var currentHeroBackdropUrl: String? = null
        private set

    /** Last backdrop URL that was actually displayed — survives navigation for seamless back transitions. */
    @Volatile
    var lastDisplayedUrl: String? = null

    /** The title last opened from Home, shown on the details screen while its full details load. */
    @Volatile
    var openedPreview: MetaPreview? = null

    /** Null unless Home last opened exactly this title: a movie and a series can share a tmdb: id. */
    fun previewFor(itemId: String?, itemType: String?): MetaPreview? =
        openedPreview?.takeIf { it.id == itemId && it.apiType.equals(itemType, ignoreCase = true) }

    fun update(url: String?) {
        currentHeroBackdropUrl = url
        if (!url.isNullOrBlank()) {
            lastDisplayedUrl = url
        }
    }

    /**
     * Forgets everything when a Home session ends or starts, and when the active profile changes
     * while Home lives. The Modern hero seeds a newly composed Home with [lastDisplayedUrl] and
     * keeps it until the focused item resolves, so a URL left over from another profile would sit
     * under that profile's rows.
     */
    fun reset() {
        currentHeroBackdropUrl = null
        lastDisplayedUrl = null
        openedPreview = null
    }

    fun consumeAndClear(): String? {
        val url = currentHeroBackdropUrl
        currentHeroBackdropUrl = null
        return url
    }
}

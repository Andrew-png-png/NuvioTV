package com.nuvio.tv.ui.screens.home

import com.nuvio.tv.domain.model.ContentType
import com.nuvio.tv.domain.model.MetaPreview
import com.nuvio.tv.domain.model.PosterShape
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HeroBackdropStateTest {

    @After
    fun tearDown() = HeroBackdropState.reset()

    @Test
    fun `the opened title is only shown for that exact title`() {
        val movie = MetaPreview(
            id = "tmdb:808", type = ContentType.MOVIE, name = "Shrek", poster = null,
            posterShape = PosterShape.POSTER, background = null, logo = null, description = "An ogre",
            releaseInfo = "2001", imdbRating = null, genres = emptyList()
        )
        HeroBackdropState.openedPreview = movie

        assertEquals(movie, HeroBackdropState.previewFor("tmdb:808", "movie"))
        assertNull(HeroBackdropState.previewFor("tmdb:808", "series"))
        assertNull(HeroBackdropState.previewFor("tmdb:809", "movie"))
        assertNull(HeroBackdropState.previewFor(null, null))

        HeroBackdropState.reset()
        assertNull(HeroBackdropState.previewFor("tmdb:808", "movie"))
    }
}

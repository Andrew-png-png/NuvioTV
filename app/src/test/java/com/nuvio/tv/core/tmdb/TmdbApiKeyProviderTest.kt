package com.nuvio.tv.core.tmdb

import org.junit.Assert.assertEquals
import org.junit.Test

class TmdbApiKeyProviderTest {
    @Test
    fun userKeyWins() = assertEquals("user", TmdbApiKeyProvider.resolve(" user ", "built"))

    @Test
    fun blankUserKeyFallsBackToBuildKey() {
        assertEquals("built", TmdbApiKeyProvider.resolve("", "built"))
        assertEquals("built", TmdbApiKeyProvider.resolve("   ", "built"))
    }

    @Test
    fun noKeyAtAllIsBlank() = assertEquals("", TmdbApiKeyProvider.resolve("", ""))
}

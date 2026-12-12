package com.nuvio.tv.core.watchly

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WatchlyRefreshTest {
    @Test
    fun urlStripsManifestAndAppendsRefresh() {
        val expected = "https://example.test/abc123/dashboard/refresh"
        assertEquals(expected, watchlyRefreshUrl("https://example.test/abc123/manifest.json"))
        assertEquals(expected, watchlyRefreshUrl("https://example.test/abc123"))
        assertEquals(expected, watchlyRefreshUrl(" https://example.test/abc123/ "))
    }

    @Test
    fun urlRejectsMissingTokenQueryAndOtherSchemes() {
        assertNull(watchlyRefreshUrl("https://example.test/manifest.json"))
        assertNull(watchlyRefreshUrl("https://example.test"))
        assertNull(watchlyRefreshUrl("https://example.test/abc123/manifest.json?x=1"))
        assertNull(watchlyRefreshUrl("ftp://example.test/abc123"))
    }

    @Test
    fun refreshClientHasNoInterceptorsAndNoRedirects() {
        val base = okhttp3.OkHttpClient.Builder()
            .addInterceptor { it.proceed(it.request()) }
            .addNetworkInterceptor { it.proceed(it.request()) }
            .build()
        val client = base.forWatchlyRefresh()
        assertTrue(client.interceptors.isEmpty())
        assertTrue(client.networkInterceptors.isEmpty())
        assertFalse(client.followRedirects)
        assertFalse(client.followSslRedirects)
        assertEquals(1, base.interceptors.size)
    }

    @Test
    fun identifiesWatchlyByIdOrName() {
        assertTrue(isWatchlyAddon("com.bimal.watchly", "Anything"))
        assertTrue(isWatchlyAddon("x", " WATCHLY - Dad"))
        assertFalse(isWatchlyAddon("com.other", "Cinemeta"))
    }

    @Test
    fun capAllowsFourCallsPerRollingDay() {
        val day = WatchlyRefreshPolicy.WINDOW_MS
        val now = 10 * day
        assertTrue(WatchlyRefreshPolicy.canRefresh(emptyList(), now))
        assertTrue(WatchlyRefreshPolicy.canRefresh(listOf(now - 3, now - 2, now - 1), now))
        assertFalse(WatchlyRefreshPolicy.canRefresh(listOf(now - 4, now - 3, now - 2, now - 1), now))
        // The oldest call falls out of the window exactly at 24 h.
        assertTrue(WatchlyRefreshPolicy.canRefresh(listOf(now - day, now - 3, now - 2, now - 1), now))
        assertEquals(listOf(now - 1), WatchlyRefreshPolicy.recent(listOf(now - day - 1, now - 1), now))
    }

    @Test
    fun debouncerFiresOnceAfterLastRequestPerProfile() {
        val dispatcher = StandardTestDispatcher()
        val scope = TestScope(dispatcher)
        val fired = mutableListOf<Int>()
        val debouncer = WatchlyDebouncer(scope, 60_000L) { fired += it }

        debouncer.request(1)
        scope.advanceTimeBy(40_000); scope.runCurrent()
        debouncer.request(1)
        debouncer.request(2)
        scope.advanceTimeBy(40_000); scope.runCurrent()
        assertEquals(emptyList<Int>(), fired.filter { it == 1 })
        scope.advanceTimeBy(21_000); scope.runCurrent()
        assertEquals(listOf(2, 1), fired.sortedByDescending { it == 2 })
        scope.advanceTimeBy(120_000); scope.runCurrent()
        assertEquals(2, fired.size)
    }
}

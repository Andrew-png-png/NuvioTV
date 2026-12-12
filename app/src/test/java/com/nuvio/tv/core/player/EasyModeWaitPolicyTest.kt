package com.nuvio.tv.core.player

import com.nuvio.tv.domain.model.AddonStreams
import com.nuvio.tv.domain.model.Stream
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EasyModeWaitPolicyTest {

    private val installed = setOf("Webshare", "AIOStreams", "Cinemeta")

    @Test
    fun playableDubWithoutBingePicksNow() {
        assertTrue(EasyModeWaitPolicy.canPickNow(listOf(webshareDub()), installed, false))
    }

    @Test
    fun dubWithBingePreferenceWaitsForBothAddons() {
        assertFalse(EasyModeWaitPolicy.canPickNow(listOf(webshareDub()), installed, true))
        assertTrue(EasyModeWaitPolicy.canPickNow(listOf(webshareDub(), group("AIOStreams")), installed, true))
    }

    @Test
    fun unplayableDubDoesNotShortCircuit() {
        val unplayable = group("Webshare", stream("Webshare", "Film 1080p CZ Dabing", url = null))
        assertFalse(EasyModeWaitPolicy.canPickNow(listOf(unplayable), installed, false))
    }

    @Test
    fun bothAddonsReceivedWithoutDubPicksNow() {
        val groups = listOf(group("Webshare", stream("Webshare", "Film 720p")), group("AIOStreams"))
        assertTrue(EasyModeWaitPolicy.canPickNow(groups, installed, false))
    }

    @Test
    fun onlyAioReceivedWhileWebshareInstalledWaits() {
        assertFalse(EasyModeWaitPolicy.canPickNow(listOf(group("AIOStreams")), installed, false))
    }

    @Test
    fun uninstalledAddonIsNotWaitedFor() {
        assertTrue(EasyModeWaitPolicy.canPickNow(listOf(group("AIOStreams")), setOf("AIOStreams"), false))
    }

    @Test
    fun aioStreamsDubPicksAtOnce() {
        val g = group("AIOStreams", stream("AIOStreams", "Film 1080p CZ Dabing"))
        assertTrue(EasyModeWaitPolicy.canPickNow(listOf(g), installed, false))
    }

    @Test
    fun otherAddonDubPicksAtOnce() {
        val g = group("Cinemeta", stream("Cinemeta", "Film 1080p CZ Dabing"))
        assertTrue(EasyModeWaitPolicy.canPickNow(listOf(g), installed, false))
    }

    @Test
    fun subsOnlyDoesNotPickEarly() {
        val g = group("AIOStreams", stream("AIOStreams", "Film 1080p CZ Titulky"))
        assertFalse(EasyModeWaitPolicy.canPickNow(listOf(g), setOf("Webshare", "AIOStreams"), false))
    }

    @Test
    fun nothingInstalledDoesNotPickEarly() {
        assertFalse(EasyModeWaitPolicy.canPickNow(listOf(group("Cinemeta")), setOf("Cinemeta"), false))
    }

    @Test
    fun addonMatchingIsCaseInsensitive() {
        assertTrue(EasyModeWaitPolicy.canPickNow(listOf(group("WEBSHARE.cz")), setOf("WebShare.cz"), false))
    }

    private fun webshareDub() = group("Webshare", stream("Webshare", "Film 1080p CZ Dabing"))

    private fun group(addon: String, vararg streams: Stream) = AddonStreams(addon, null, streams.toList())

    private fun stream(addon: String, description: String, url: String? = "https://x/y") = Stream(
        name = "Webshare", title = null, description = description, url = url,
        ytId = null, infoHash = null, fileIdx = null, externalUrl = null,
        behaviorHints = null, addonName = addon, addonLogo = null
    )
}

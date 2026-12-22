package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EasyModeStreamClassifierTest {

    private val webshareDesc = "Coco (2017) [2160p] [CZ,SK,EN Dabing] [CZ+SK Titulky].mkv\n19.58 GB · 👍 0 · EN/CZ"

    @Test
    fun webshareDubWithSubs() {
        val s = stream("Webshare", name = "Webshare\n2160p", description = webshareDesc)
        val f = EasyModeStreamClassifier.facts(s)
        assertTrue(f.isWebshare)
        assertTrue(f.hasCzSkAudio)
        assertTrue(f.hasCzSkSubs)
        assertEquals(2160, f.resolution)
        assertEquals(7, EasyModeStreamClassifier.tier(s)) // 19.58 GB is over the 15 GB cap
    }

    @Test
    fun webshareEnglishOnly() {
        val s = stream("Webshare", name = "Webshare\n2160p", description = "Coco_2017_4K.mkv\n11.35 GB · 👍 0 · EN")
        val f = EasyModeStreamClassifier.facts(s)
        assertFalse(f.hasCzSkAudio)
        assertFalse(f.hasCzSkSubs)
        assertEquals(5, EasyModeStreamClassifier.tier(s))
    }

    @Test
    fun aioStreamsSubsOnly() {
        val s = stream("AIOStreams", name = "[TB⚡] Meteor 1080p", description = "📁 Coco (2017)\n🌐 🇬🇧📝 🇨🇿 / 🇸🇰")
        val f = EasyModeStreamClassifier.facts(s)
        assertTrue(f.isAioStreams)
        assertFalse(f.hasCzSkAudio)
        assertTrue(f.hasCzSkSubs)
        assertEquals(1080, f.resolution)
        assertEquals(3, EasyModeStreamClassifier.tier(s))
    }

    @Test
    fun aioStreamsDub() {
        val s = stream("AIOStreams", name = "[TB⚡] Meteor 2160p", description = "🌐 🇨🇿 / 🇸🇰 / 🇬🇧📝 🇨🇿")
        assertEquals(2, EasyModeStreamClassifier.tier(s))
    }

    @Test
    fun flagsWithoutSubMarkerAreAudio() {
        val f = EasyModeStreamClassifier.facts(stream("AIOStreams", name = "1080p", description = "🌐 🇨🇿 / 🇬🇧"))
        assertTrue(f.hasCzSkAudio)
        assertFalse(f.hasCzSkSubs)
    }

    @Test
    fun otherAddonTiers() {
        assertEquals(4, EasyModeStreamClassifier.tier(stream("Torrentio", name = "1080p", title = "Film.2019.1080p.CZ.dabing.mkv")))
        assertEquals(6, EasyModeStreamClassifier.tier(stream("Torrentio", name = "720p", title = "Film.2019.720p.CZ.dabing.mkv")))
        assertEquals(7, EasyModeStreamClassifier.tier(stream("Torrentio", name = "720p", title = "Film.2019.720p.mkv")))
        assertEquals(5, EasyModeStreamClassifier.tier(stream("Torrentio", name = "1080p", title = "Film.2019.1080p.mkv")))
    }

    @Test
    fun unknownResolutionIsZero() {
        assertEquals(0, EasyModeStreamClassifier.facts(stream("Torrentio", title = "Film.mkv")).resolution)
    }

    @Test
    fun wholeTokensOnly() {
        val f = EasyModeStreamClassifier.facts(stream("Torrentio", title = "Movie.Disk.Rusk.dabing.1080p"))
        assertFalse(f.hasCzSkAudio)
        assertFalse(f.hasCzSkSubs)
    }

    @Test
    fun webshareSubsOnlyIsTier5() {
        val s = stream("Webshare", name = "Webshare\n1080p", description = "Film.mkv [CZ Titulky]\n2 GB · 👍 0 · EN")
        val f = EasyModeStreamClassifier.facts(s)
        assertFalse(f.hasCzSkAudio)
        assertTrue(f.hasCzSkSubs)
        assertEquals(5, EasyModeStreamClassifier.tier(s))
    }

    @Test
    fun slovakOnlyDub() {
        assertTrue(EasyModeStreamClassifier.facts(stream("Webshare", title = "Film [SK Dabing] 1080p")).hasCzSkAudio)
    }

    @Test
    fun slovakAudioFlagForTieBreak() {
        fun sk(title: String) = EasyModeStreamClassifier.facts(stream("Webshare", title = title)).hasSkAudio
        assertTrue(sk("Film [SK Dabing] 1080p"))
        assertTrue(sk("Film 1080p EN/SK"))
        assertTrue(sk("🌐 🇸🇰 / 🇬🇧📝 🇨🇿"))
        assertFalse(sk("Film [CZ Dabing] 1080p"))
        assertFalse(sk("Film [SK Titulky] 1080p"))
        assertFalse(sk("🌐 🇬🇧📝 🇸🇰"))
    }

    @Test
    fun slashListAfterSubsLabelIsNotAudio() {
        assertFalse(EasyModeStreamClassifier.facts(stream("Webshare", title = "Film 1080p Subs: CZ/EN")).hasCzSkAudio)
    }

    @Test
    fun resolutionFromQualityValueAndFilename() {
        val s = stream("Torrentio", title = "Film", qualityValue = 1080)
        assertEquals(1080, EasyModeStreamClassifier.facts(s).resolution)
        assertEquals(2160, EasyModeStreamClassifier.facts(stream("Torrentio", filename = "Film.2160p.mkv")).resolution)
    }

    private fun stream(
        addonName: String,
        name: String? = null,
        title: String? = null,
        description: String? = null,
        filename: String? = null,
        qualityValue: Int = -1,
        videoSize: Long? = null
    ): Stream = Stream(
        name = name, title = title, description = description, url = "https://x/y",
        ytId = null, infoHash = null, fileIdx = null, externalUrl = null,
        behaviorHints = if (filename == null && videoSize == null) null else
            com.nuvio.tv.domain.model.StreamBehaviorHints(
                notWebReady = null, bingeGroup = null, countryWhitelist = null, proxyHeaders = null,
                filename = filename, videoSize = videoSize
            ),
        addonName = addonName, addonLogo = null, qualityValue = qualityValue
    )

    @Test
    fun fileSizeIsNotResolution() {
        assertEquals(0, EasyModeStreamClassifier.facts(stream("Torrentio", title = "Film.mkv", description = "1080 MB 720 MB")).resolution)
        assertEquals(480, EasyModeStreamClassifier.facts(stream("Torrentio", title = "Film.480p.mkv", description = "1080 MB")).resolution)
    }

    private val gb = 1024L * 1024 * 1024

    @Test
    fun over15GbDropsToTier7() {
        assertEquals(7, EasyModeStreamClassifier.tier(stream("Webshare", title = "Film CZ dabing 2160p", description = "19.58 GB")))
        assertEquals(7, EasyModeStreamClassifier.tier(stream("Webshare", title = "Film CZ dabing 2160p", description = "19,58 GB")))
    }

    @Test
    fun under15GbKeepsItsTier() {
        assertEquals(1, EasyModeStreamClassifier.tier(stream("Webshare", title = "Film CZ dabing 2160p", description = "11.35 GB")))
        assertEquals(1, EasyModeStreamClassifier.tier(stream("Webshare", title = "Film CZ dabing 1080p", description = "850 MB")))
        assertEquals(1, EasyModeStreamClassifier.tier(stream("Webshare", title = "Film CZ dabing 1080p")))
    }

    @Test
    fun videoSizeHintBeatsText() {
        assertEquals(1, EasyModeStreamClassifier.tier(stream("Webshare", title = "Film CZ dabing 2160p", description = "19.58 GB", videoSize = 10 * gb)))
        assertEquals(7, EasyModeStreamClassifier.tier(stream("Webshare", title = "Film CZ dabing 2160p", description = "2 GB", videoSize = 16 * gb)))
    }

    @Test
    fun thousandsSeparatorIsNotADecimal() {
        assertEquals(1500L * 1024 * 1024, EasyModeStreamClassifier.facts(stream("Webshare", description = "1,500 MB")).sizeBytes)
        assertEquals((19.58 * gb).toLong(), EasyModeStreamClassifier.facts(stream("Webshare", description = "19,58 GB")).sizeBytes)
    }
}

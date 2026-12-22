package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EasyModeFilmTest {

    private fun mayBe(title: String, year: String, file: String) =
        EasyModeFilm.of("movie", title, year)!!.mayBe(
            Stream(
                name = file, title = null, description = null, url = "https://x/y",
                ytId = null, infoHash = null, fileIdx = null, externalUrl = null,
                behaviorHints = null, addonName = "Webshare", addonLogo = null
            )
        )

    @Test
    fun onlyOtherYearsMeanAnotherFilm() {
        assertEquals(false, mayBe("Shrek", "2001", "Shrek 4 (2010) 1080p"))
        assertEquals(true, mayBe("Shrek", "2001", "Shrek (2001) 1080p"))
        assertEquals(true, mayBe("Shrek", "2001", "Shrek 2002 1080p")) // release dates differ by country
        assertEquals(true, mayBe("Shrek", "2001", "Shrek 1920x1080 1950 MB"))
    }

    @Test
    fun yearsInTheTitleAreIgnored() {
        assertEquals(true, mayBe("1917", "2019", "1917.1080p.CZ.mkv"))
        assertEquals(true, mayBe("Blade Runner 2049", "2017", "Blade Runner 2049 1080p"))
        assertEquals(false, mayBe("Blade Runner 2049", "2017", "Blade Runner (1982) 1080p"))
    }

    @Test
    fun seriesAndUnknownYearsAreNotChecked() {
        assertNull(EasyModeFilm.of("series", "Dark", "2017"))
        assertNull(EasyModeFilm.of("movie", "Shrek", null))
        assertNull(EasyModeFilm.of("movie", "Shrek", ""))
    }
}

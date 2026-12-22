package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream

/** The film Easy Mode picks a source for. Webshare also lists other films, such as Shrek 4 for Shrek. */
class EasyModeFilm private constructor(private val title: String, private val year: Int) {

    /**
     * False when the stream only names other years than the film's. Years that are part of the title
     * (1917) say nothing, a year more or less is a different release date, and no year keeps the stream.
     */
    fun mayBe(stream: Stream): Boolean {
        val years = YEAR.findAll(EasyModeStreamClassifier.text(stream)).map { it.value }
            .filterNot { it in title }.map { it.toInt() }.toList()
        return years.isEmpty() || years.any { it in year - 1..year + 1 }
    }

    companion object {
        // Not the 1920 of "1920x1080" or a size such as "1950 MB".
        private val YEAR = Regex("(?<![0-9])(?:19|20)[0-9]{2}(?![0-9]|x[0-9]|\\s*MB)", RegexOption.IGNORE_CASE)

        /** Null for series, whose files carry episode or series years, and when the year is unknown. */
        fun of(contentType: String?, title: String?, year: String?): EasyModeFilm? {
            if (!contentType.equals("movie", ignoreCase = true)) return null
            val value = year?.let { YEAR.find(it) }?.value?.toInt() ?: return null
            return EasyModeFilm(title.orEmpty(), value)
        }
    }
}

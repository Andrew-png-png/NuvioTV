package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream

/** Classifies a stream into Easy Mode tiers (1 best .. 7) by Czech/Slovak audio, subtitles and resolution. */
object EasyModeStreamClassifier {
    data class Facts(
        val isWebshare: Boolean,
        val isAioStreams: Boolean,
        val hasCzSkAudio: Boolean,
        val hasCzSkSubs: Boolean,
        val resolution: Int,
        val sizeBytes: Long? = null
    ) {
        val oversize get() = sizeBytes != null && sizeBytes > MAX_SIZE_BYTES
    }

    private val LANG = setOf("cz", "sk", "cs")
    private val DUB = setOf("dabing", "dab", "dub")
    private val SUBS = setOf("titulky", "tit", "subs", "sub")
    private val SEGMENT = Regex("[\\[\\]()|\\n]")
    private val NON_LETTER = Regex("[^\\p{L}]+")
    private val WHITESPACE = Regex("\\s+")
    // Resolution only; needs a p/i suffix or 4k/uhd so sizes like "1080 MB" are not read as resolution.
    private val RESOLUTION = Regex("(?<![0-9])(?:(2160|1440|1080|720|576|480|360)[pi]|(4k|uhd))(?![0-9a-z])", RegexOption.IGNORE_CASE)
    private val SIZE = Regex("(?<![0-9.,])([0-9]+(?:[.,][0-9]+)*)\\s*(TB|GB|MB)(?![a-z])", RegexOption.IGNORE_CASE)
    /** Sources over this size drop to the last tier. */
    const val MAX_SIZE_BYTES = 15L * 1024 * 1024 * 1024
    private val THOUSANDS = Regex("[0-9]{1,3}(,[0-9]{3})+")
    private val FLAGS = listOf("🇨🇿", "🇸🇰")

    internal fun text(stream: Stream): String =
        listOfNotNull(stream.name, stream.title, stream.description, stream.behaviorHints?.filename).joinToString("\n")

    fun facts(stream: Stream): Facts {
        val text = text(stream)
        var audio = false
        var subs = false

        // shortcut: AIOStreams rule relies on the owner's formatter (flags, 📝 before subtitle flags); upgrade if family configs differ.
        if (FLAGS.any { it in text }) {
            val audioPart = text.substringBefore("📝")
            val subsPart = if ("📝" in text) text.substringAfter("📝") else ""
            audio = FLAGS.any { it in audioPart }
            subs = FLAGS.any { it in subsPart }
        }
        for (segment in text.split(SEGMENT)) {
            val tokens = segment.lowercase().split(NON_LETTER).filter { it.isNotEmpty() }.toSet()
            if (tokens.none { it in LANG }) continue
            if (tokens.any { it in DUB }) audio = true
            if (tokens.any { it in SUBS }) subs = true
        }
        // Language list such as "EN/CZ".
        // shortcut: slash-list rule only checks the word right before the list ("Subs: EN CZ/SK" still counts as audio); upgrade if family addon formats differ.
        // A list right after a "Subs"/"Titulky" label is subtitles, not audio.
        val words = text.split(WHITESPACE)
        if (words.withIndex().any { (i, w) ->
                '/' in w && w.lowercase().split(NON_LETTER).any { it in LANG } &&
                    words.getOrNull(i - 1)?.lowercase()?.split(NON_LETTER)?.none { it in SUBS } != false
            }) audio = true

        // qualityValue is pixel height (2160/1080/...; -1 unknown), see StreamRepositoryImpl.parseQualityValue.
        val resolution = maxOf(
            RESOLUTION.findAll(text).maxOfOrNull { it.groupValues[1].toIntOrNull() ?: 2160 } ?: 0,
            stream.qualityValue.coerceAtLeast(0)
        )
        val addon = stream.addonName.lowercase()
        // The addon's size hint beats the text; no size at all means no cap.
        val size = stream.behaviorHints?.videoSize?.takeIf { it > 0 } ?: SIZE.find(text)?.let { m ->
            val n = m.groupValues[1].let { if (THOUSANDS.matches(it)) it.replace(",", "") else it.replace(',', '.') }.toDoubleOrNull() ?: return@let null
            val unit = when (m.groupValues[2].uppercase()) { "TB" -> 1L shl 40; "GB" -> 1L shl 30; else -> 1L shl 20 }
            (n * unit).toLong()
        }
        return Facts("webshare" in addon, "aiostreams" in addon, audio, subs, resolution, size)
    }

    fun tier(stream: Stream): Int = tier(facts(stream))

    fun tier(f: Facts): Int {
        val good = f.resolution >= 1080
        return when {
            f.oversize -> 7
            good && f.isWebshare && f.hasCzSkAudio -> 1
            good && f.isAioStreams && f.hasCzSkAudio -> 2
            good && f.isAioStreams && f.hasCzSkSubs -> 3
            good && f.hasCzSkAudio -> 4
            good -> 5
            f.hasCzSkAudio -> 6
            else -> 7
        }
    }
}

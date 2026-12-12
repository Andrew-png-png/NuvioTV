package com.nuvio.tv.core.tmdb

import com.nuvio.tv.BuildConfig

/**
 * Effective TMDB key: the user's own key (entered in settings, stored on-device only) wins,
 * else the build-time key (empty in release builds). Plain volatile read, safe on any thread.
 */
object TmdbApiKeyProvider {
    @Volatile
    var userKey: String = ""

    fun current(): String = resolve(userKey, BuildConfig.TMDB_API_KEY)

    internal fun resolve(user: String, builtIn: String): String = user.trim().ifBlank { builtIn }
}

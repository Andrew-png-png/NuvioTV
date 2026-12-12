package com.nuvio.tv.core.watchly

import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nuvio.tv.core.profile.ProfileManager
import com.nuvio.tv.data.local.ProfileDataStoreFactory
import com.nuvio.tv.domain.repository.AddonRepository
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

private const val WATCHLY_ADDON_ID = "com.bimal.watchly"
private const val MANIFEST_SUFFIX = "/manifest.json"

/** Watchly's manifest id, or a name that starts with "Watchly" (a profiled install is "Watchly - Name"). */
internal fun isWatchlyAddon(id: String, name: String): Boolean =
    id.equals(WATCHLY_ADDON_ID, ignoreCase = true) || name.trim().startsWith("watchly", ignoreCase = true)

/**
 * `{base}/{token}/manifest.json` (or the same without the suffix) to `{base}/{token}/dashboard/refresh`.
 * Null when there is no token segment or the URL carries a query, so no guess is ever sent.
 */
internal fun watchlyRefreshUrl(manifestUrl: String): String? {
    var url = manifestUrl.trim().trimEnd('/')
    if (url.endsWith(MANIFEST_SUFFIX, ignoreCase = true)) url = url.dropLast(MANIFEST_SUFFIX.length)
    url = url.trimEnd('/')
    if ('?' in url || '#' in url) return null
    val rest = when {
        url.startsWith("https://", ignoreCase = true) -> url.substring(8)
        url.startsWith("http://", ignoreCase = true) -> url.substring(7)
        else -> return null
    }
    val slash = rest.indexOf('/')
    if (slash <= 0 || slash == rest.length - 1) return null
    return "$url/dashboard/refresh"
}

/** The token is a path segment: no logging/Sentry interceptors may see the URL, and no redirect may carry it elsewhere. */
internal fun OkHttpClient.forWatchlyRefresh(): OkHttpClient = newBuilder().apply {
    interceptors().clear()
    networkInterceptors().clear()
    followRedirects(false)
    followSslRedirects(false)
}.build()

internal object WatchlyRefreshPolicy {
    const val DEBOUNCE_MS = 60_000L
    const val MAX_CALLS = 4
    const val WINDOW_MS = 24 * 60 * 60 * 1000L

    fun recent(history: List<Long>, now: Long): List<Long> = history.filter { now - it in 0 until WINDOW_MS }

    fun canRefresh(history: List<Long>, now: Long): Boolean = recent(history, now).size < MAX_CALLS
}

/** Runs [action] once per profile, [delayMs] after the last [request] for that profile. */
internal class WatchlyDebouncer(
    private val scope: CoroutineScope,
    private val delayMs: Long,
    private val action: suspend (Int) -> Unit
) {
    private val pending = ConcurrentHashMap<Int, Job>()

    fun request(profileId: Int) {
        pending.remove(profileId)?.cancel()
        pending[profileId] = scope.launch {
            delay(delayMs)
            pending.remove(profileId, coroutineContext[Job])
            action(profileId)
        }
    }
}

@Singleton
class WatchlyRefreshPreferences @Inject constructor(
    private val factory: ProfileDataStoreFactory,
    private val profiles: ProfileManager
) {
    private val enabledKey = booleanPreferencesKey("watchly_auto_refresh")
    private val callsKey = stringPreferencesKey("watchly_refresh_calls")

    private fun store(profileId: Int) = factory.get(profileId, FEATURE)

    val enabled: Flow<Boolean> = profiles.activeProfileId.flatMapLatest { id ->
        store(id).data.map { it[enabledKey] ?: true }
    }

    suspend fun isEnabled(profileId: Int): Boolean = store(profileId).data.first()[enabledKey] ?: true

    suspend fun setEnabled(enabled: Boolean) {
        store(profiles.activeProfileId.value).edit { it[enabledKey] = enabled }
    }

    suspend fun calls(profileId: Int): List<Long> =
        store(profileId).data.first()[callsKey].orEmpty().split(',').mapNotNull(String::toLongOrNull)

    suspend fun saveCalls(profileId: Int, calls: List<Long>) {
        store(profileId).edit { it[callsKey] = calls.joinToString(",") }
    }

    private companion object {
        const val FEATURE = "watchly_refresh"
    }
}

/** Asks the installed Watchly addon to rebuild its recommendations after a like or a finished watch. */
@Singleton
class WatchlyRefreshScheduler @Inject constructor(
    private val addons: AddonRepository,
    private val preferences: WatchlyRefreshPreferences,
    private val profiles: ProfileManager,
    @param:Named("addonPermissive") http: OkHttpClient
) {
    private val http = http.forWatchlyRefresh()

    private val debouncer = WatchlyDebouncer(
        CoroutineScope(SupervisorJob() + Dispatchers.IO), WatchlyRefreshPolicy.DEBOUNCE_MS, ::refreshNow
    )

    fun request(profileId: Int = profiles.activeProfileId.value) = debouncer.request(profileId)

    private suspend fun refreshNow(profileId: Int) {
        try {
            if (profiles.activeProfileId.value != profileId || !preferences.isEnabled(profileId)) return
            val url = addons.getInstalledAddons().first()
                .firstOrNull { it.enabled && isWatchlyAddon(it.id, it.name) }
                ?.let { watchlyRefreshUrl(it.baseUrl) } ?: return
            val now = System.currentTimeMillis()
            val calls = preferences.calls(profileId)
            if (!WatchlyRefreshPolicy.canRefresh(calls, now)) return
            // Recorded before the call so a hanging request still counts against the cap.
            preferences.saveCalls(profileId, WatchlyRefreshPolicy.recent(calls, now) + now)
            http.newCall(Request.Builder().url(url).post("".toRequestBody()).build()).execute().use {
                Log.d(TAG, if (it.isSuccessful) "watchly refresh ok" else "watchly refresh failed ${it.code}")
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            // Exception text can carry the URL, so only the outcome is logged.
            Log.d(TAG, "watchly refresh failed")
        }
    }

    private companion object {
        const val TAG = "WatchlyRefresh"
    }
}

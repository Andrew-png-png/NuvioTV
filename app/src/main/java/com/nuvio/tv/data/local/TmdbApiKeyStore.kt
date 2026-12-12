package com.nuvio.tv.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nuvio.tv.core.tmdb.TmdbApiKeyProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.tmdbApiKeyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tmdb_api_key",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/**
 * User-entered TMDB key. Device-wide and local only: deliberately not part of any profile or
 * account sync, and allowBackup is off. Mirrors into [TmdbApiKeyProvider] for non-suspending reads.
 */
@Singleton
class TmdbApiKeyStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val dataStore = context.tmdbApiKeyDataStore
    private val key = stringPreferencesKey("tmdb_user_api_key")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        // One tiny local read so the key is in place before any TMDB request can be made at startup.
        TmdbApiKeyProvider.userKey = runBlocking { dataStore.data.first()[key].orEmpty() }
    }

    val userKey: StateFlow<String> = dataStore.data
        .map { it[key].orEmpty() }
        .onEach { TmdbApiKeyProvider.userKey = it }
        .stateIn(scope, SharingStarted.Eagerly, "")

    suspend fun setUserKey(value: String) {
        dataStore.edit { if (value.isBlank()) it.remove(key) else it[key] = value.trim() }
    }
}

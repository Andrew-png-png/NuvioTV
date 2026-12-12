# Fork customizations

Changes this fork carries on top of upstream `dev`. Check each one when merging upstream.

| Change | Upstream files touched | Why |
|---|---|---|
| Trakt sign-in without a client secret | `data/repository/TraktAuthService.kt`, `data/remote/dto/trakt/TraktAuthDtos.kt` | New Trakt apps use PKCE and get no client secret |
| Update check points at the fork | app/build.gradle.kts GITHUB_OWNER | Updates come from Andrew-png-png/NuvioTV releases, not upstream |
| Crash reports default off | SentrySettingsDataStore.kt | Nothing is sent unless the owner turns it on |
| Load all Home rows 800 ms after startup | `ui/screens/home/HomeViewModelCatalogPipeline.kt` | Rows are ready before the user scrolls to them; costs some scroll smoothness on fast scrolls |
| Easy Mode (EASY auto-play) | StreamAutoPlaySelector, StreamAutoPlayPolicy, PlayerSettingsDataStore, StreamScreenViewModel, two settings screens | Auto-play Czech/Slovak sources for older viewers |
| Skip debrid placeholder clips (Easy Mode) | core/streams/PlaceholderClip, StreamAutoPlaySelector, PlayerRuntimeController*SourceFallback | "No Matching File" clips played as good sources; marked streams are skipped, clips under 60 s fall back to the next source |
| Czech translation completed | res/values-cs/*, one Kotlin hardcoded text | Upstream Czech was ~800 strings short; kept in the fork |
| Like and Heart buttons | `ui/screens/detail/LikeHeartState.kt`, HeroSection, MetaDetailsScreen, `strings_ratings.xml` (en/cs/sk) | One-press rate 8 (Like) / 10 (Heart) on the show/movie via the Rating source; with MDBList this feeds Watchly (>=9 loved, 7-8.9 liked) |
| Own TMDB key in settings | `core/tmdb/TmdbApiKeyProvider.kt`, `data/local/TmdbApiKeyStore.kt`, TmdbSettingsScreen/ViewModel/TmdbApiKeyDialog, NetworkModule (blank-key 401 interceptor), the 5 TMDB call sites + PluginRuntime, NuvioApplication, app/build.gradle.kts (release blanks TMDB_API_KEY), `strings.xml` (en/cs/sk) | Release APK carries no personal TMDB key; the user enters their own, stored on-device only (not synced, backup off) |
| Copy watched history to MDBList | `data/mdblist/MdbListHistoryCopier.kt`, MdbListTrackerViewModel, MdbListAccountDialog, `strings_watchly.xml` (en/cs/sk) | One-shot button in the connected MDBList dialog; pushes the active profile's local watched items with real dates (never a whole show without episodes) so Watchly sees the history |
| Watchly auto-refresh | `core/watchly/WatchlyRefresh.kt`, TrackingRatings, WatchProgressRepositoryImpl, MdbListAccountDialog | After a saved rating or a completed watch, POSTs `{addon url}/dashboard/refresh` 60 s later (debounced); max 4 per rolling 24 h per profile; per-profile toggle, default on; never logs the URL |
| Ships as Nuvio+ next to official app | `app/build.gradle.kts` (androidComponents: full+release id `com.nuvioplus.tv`, `appLabel` manifest placeholder), `AndroidManifest.xml` labels, cs/sk Easy Mode strings | Full release installs separately from `com.nuvio.tv`, launcher label "Nuvio+", signed with own key from local.properties; updater already points at Andrew-png-png/NuvioTV. Deep links `nuvio://` and `stremio://` show a chooser. **Publish an update:** bump `versionCode` and `versionName` (semver, e.g. `1.2.0-beta.7`) in `app/build.gradle.kts`, run `./gradlew :app:assembleFullRelease`, create a GitHub release with tag `v<versionName>` (prerelease/beta tags go to the Beta channel) and attach the universal APK (`app-full-universal-release.apk`, only one .apk or name containing `universal`). |

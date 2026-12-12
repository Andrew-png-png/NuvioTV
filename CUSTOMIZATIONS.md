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

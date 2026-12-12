# Fork customizations

Changes this fork carries on top of upstream `dev`. Check each one when merging upstream.

| Change | Upstream files touched | Why |
|---|---|---|
| Trakt sign-in without a client secret | `data/repository/TraktAuthService.kt`, `data/remote/dto/trakt/TraktAuthDtos.kt` | New Trakt apps use PKCE and get no client secret |
| Easy Mode (EASY auto-play) | StreamAutoPlaySelector, StreamAutoPlayPolicy, PlayerSettingsDataStore, StreamScreenViewModel, two settings screens | Auto-play Czech/Slovak sources for older viewers |

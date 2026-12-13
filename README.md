# realryo1-x-patches

[![Add to Reseam](.github/assets/add-to-reseam.svg)](https://reseam.app/add/?url=https%3A%2F%2Fgithub.com%2Frealryo1%2Frealryo1-x-patches)

Extra patches for X, made to be used alongside the official `reseam-patches` bundle in [Reseam](https://reseam.app). This is a third-party patch source, not part of Reseam.

## Patches

<!-- patches:start -->

### `com.twitter.android` 12.46.1-prod.01

| Patch | What it does |
|---|---|
| Hide Explore spotlight ads | Hides the promoted spotlight at the top of Explore, which Hide ads in reseam-patches lets through. |

<!-- patches:end -->

### Hide Explore spotlight ads

Hides the Promoted Trend Spotlight, the full-width promotion at the top of the Explore tab.

<img src=".github/assets/explore-spotlight.jpg" alt="Explore without the patch (left, with the spotlight) and with it (right, without)" width="600">

`Hide ads` in `reseam-patches` does not remove it: the spotlight's `timeline_entry` row has no `promoted_metadata` (the promotion sits inside the entry data), so the official filter lets it through. This patch drops rows whose `client_event_info` names the `promoted_trend_spotlight` component, and rows with a `superhero-` entry id, which some versions use for the same unit.

It hooks the same `SQLiteConnection.prepare` implementations as the official timeline filter and adds its conditions after `timeline_id = ?`, so it works with `Hide ads` on or off and in either patch order.

Tested on X 12.46.1-prod.01 with reseam-patches 1.17.1.

## Signing key

Reseam Manager shows the source's key before adding it. Check that it is:

```text
d01b3c65ee7c51fa70f0fe40dfcfa818b32e57ca544f0775f085457d3b345f0f
```

## Build

JDK 17, the Android SDK with `ANDROID_HOME` set, and the `reseam` CLI of the version in `settings.gradle.kts`, on `PATH` or at `RESEAM_BIN`.

```shell
./gradlew bundle
reseam bundle list build/reseam/realryo1-x-patches.reseam
```

Releases are built and signed by `.github/workflows/release.yml` on `v*` tags, with the signing key in the repository secret `BUNDLE_SIGNING_KEY_B64`.

## License

AGPL-3.0-or-later. `HideExploreSpotlightPatch.kt` is modified from `timelineQueryFilter` in [reseam-patches](https://github.com/Reseam/patches), Copyright (C) 2026 Reseam contributors, and keeps that attribution.

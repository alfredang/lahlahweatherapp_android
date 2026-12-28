# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

LahLah Weather (Android) shows current weather and local time for a searched city or the device location, a world clock with each city's weather, and a Nearby tab with a Google Map filtered to eateries, attractions or train stations. Kotlin, Jetpack Compose, Material 3, single `:app` module. There is no backend of our own: weather and geocoding come from the free Open-Meteo APIs (no key), the map from the Google Maps SDK through maps-compose, and address lookups from the platform `Geocoder`. It is the Android twin of the iOS app at `../../iOS/lahlahweatherapp`. Called "Tertiary Weather" up to 1.6.2; always write "LahLah Weather" (two capital Ls).

## Identity (never change)

- applicationId `com.tertiaryinfotech.tertiaryweatherapp`. The namespace (and Kotlin package) is different: `com.tertiaryinfotech.weatherapp`.
- Publishes on the corporate Google Play account only. `scripts/play_release.py` uses the shared service account key at `~/.config/tertiary/play-publisher.json` (override with `SUPPLY_JSON_KEY`).

## Commands

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew :app:bundleRelease     # signed AAB, needs keystore.properties
python3 scripts/play_release.py --track production --dry-run   # validate; run again without --dry-run to publish
python3 scripts/play_release.py --status
```

There are no tests: no `app/src/test` or `app/src/androidTest`, and no test dependencies in `app/build.gradle.kts`.

`play_release.py` flags: `--track` (default `production`), `--aab`, `--dry-run`, `--status`, `--skip-listing`, `--skip-bundle` (listing only), `--release-status` (default `completed`; `draft` for an app never published before). In one Play edit it sets the listing text from `store/listing.json`, replaces the icon, feature graphic and screenshots from `play-assets/`, uploads the AAB and stages the release. It stops if the AAB versionCode differs from `app/build.gradle.kts`.

## Architecture

All source is in one flat package, `app/src/main/java/com/tertiaryinfotech/weatherapp/`.

- `MainActivity.kt` is the only activity. It loads `AppearanceStore`, then `RootScreen` shows a bottom `NavigationBar` with five tabs (Weather, World Time, Nearby, Feedback, About) switched by a `rememberSaveable` index. There is no Navigation library.
- `WeatherService` (an `object`) is the whole network layer: `HttpURLConnection` plus `org.json` on `Dispatchers.IO`, calling `geocoding-api.open-meteo.com/v1/search` and `api.open-meteo.com/v1/forecast`. `WeatherModels.kt` has the data classes and the WMO code to label and icon mapping (`WeatherCondition.from`).
- `WeatherViewModel` is the only ViewModel. It exposes `WeatherUiState` (`Idle`, `Loading`, `Loaded`, `Failed`) as a `StateFlow` for `WeatherScreen`: `search()` geocodes through Open-Meteo, `locateMe()` uses `DeviceLocation.currentLocation` and the platform `Geocoder`. The launch-time locate runs `quietly`, so a failure falls back to `Idle` and shows no error.
- `DeviceLocation.kt` takes the location fix with `LocationManagerCompat`. It is shared by the Weather and Nearby tabs.
- `WorldClockScreen.kt` and `NearbyScreen.kt` keep their state in the composables, without a ViewModel. World Time stores its cities as JSON in the `world_clock` SharedPreferences (`cities_json`; it still reads the 1.0 key `city_ids`). Nearby does not call a places API: each `NearbyCategory` restyles Google's own map so only that kind of place keeps its icon, and taps come through `onPOIClick`. Directions and Street View open as Google Maps URLs.
- `Theme.kt` holds the LahLah Ember light and dark colour schemes and `AppearanceStore`, which keeps the Light, Dark or System choice in the `settings` SharedPreferences (`appearance`). Light is the default.

Config and secrets:

- `local.properties` holds `sdk.dir` and `MAPS_API_KEY`. `app/build.gradle.kts` reads the key from there, or from the `MAPS_API_KEY` environment variable, and passes it to the manifest as the `${MAPS_API_KEY}` placeholder for `com.google.android.geo.API_KEY`. Without it the app builds but the Nearby map is blank.
- Release signing is read from `keystore.properties` at the repo root. The key names are upper case here: `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`. `RELEASE_STORE_FILE` is resolved from the repo root; the upload keystore is `weatherapp-upload-keystore.jks`. Both are gitignored.
- `BuildConfig` is used only for `VERSION_NAME` and `VERSION_CODE` on the About tab.

## Gotchas

- The launcher icons and `play-assets/icon-512.png` are drawn by `scripts/make_icon.swift` in the iOS repo, and the hero banner `res/drawable-nodpi/hero_city.png` comes from the iOS repo's `art/` (`hero_city.py`, `hero_city.svg`). Change the source there, not the PNGs here.
- Release notes are the bullets of the top `CHANGELOG.md` entry, cut at 495 characters. The `### Play submission` section of an entry is an internal record and is left out. The script reads the CHANGELOG on purpose: a hand-kept notes field once went stale (1.8 shipped with the 1.7 notes).
- `store/listing.json` is the listing text source. The script deletes every Play listing language other than the one in that file.
- The release build is not minified (`isMinifyEnabled = false`), unlike most sibling LahLah apps, and `app/proguard-rules.pro` has no rules.
- `play-services-maps` pulls in Fragment 1.0, and `registerForActivityResult` needs 1.3.0 or later, so `androidx.fragment.ktx` is declared explicitly. Do not remove it.
- System bar icons follow the app's own theme choice, not the device's: `MainActivity` calls `enableEdgeToEdge` again whenever the choice changes.
- `.claude/` is gitignored in this repo, so the skills in `.claude/skills` are local only.
- There is no `gradlew.bat`; only the Unix wrapper is in the repo.
- Data attribution is required on the About tab and in the listing: Open-Meteo (CC BY 4.0) for weather and geocoding, Google for the map and places.

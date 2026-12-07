# TunePresence

TunePresence is an Android app that listens to media notifications and shares the
current playback activity with Discord using Discord Social SDK. Playback pauses
are reflected as paused activity; when playback ends, the activity is cleared.

## Requirements

- Android Studio with Android SDK Platform 37 (API extension 1)
- JDK 25 and Gradle wrapper
- Android NDK 28.2.13676358 and CMake 3.22.1
- Discord Social SDK 1.11 for Android, obtained through Discord's official
  developer distribution

The Discord SDK AAR is not included in this repository. Before building, place
the SDK's Android release file at:

```text
app/libs/discord_partner_sdk.aar
```

See [the Discord Social SDK setup notes](docs/discord-social-sdk.md) for runtime
requirements and GitHub Actions configuration.

## Build and test

From the repository root:

```shell
./gradlew testDebugUnitTest lintDebug assembleDebug
```

The app also requires Discord's Android app for unauthenticated Rich Presence and
user-granted notification access to observe media playback.

A `v*` tag triggers a release build that attaches an unsigned APK. Sign it before
installing or distributing it.

## Licensing

TunePresence source code is licensed under the Mozilla Public License 2.0; see
[`LICENSE`](LICENSE). The license does not apply to the separately obtained
Discord Social SDK or other third-party dependencies. Their notices and licenses
are provided in the project where applicable.

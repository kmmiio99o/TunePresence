# TunePresence

TunePresence brings the track you are listening to into your Discord activity.
It reads active Android media sessions and reflects whether playback is playing
or paused. When playback stops, TunePresence clears the activity.

Built for Android with Kotlin, Jetpack Compose, and Material 3 Expressive.

## What it can do

- Share the current track and playback state through Discord Social SDK.
- Show paused activity, or clear the Discord activity when playback is paused.
- Choose which media apps can share activity by excluding individual apps.
- Turn Rich Presence on or off from Settings or the Quick Settings tile.
- Connect Discord during setup and view the connected profile in Settings.
- Keep listening for media sessions in the background after notification access
  is granted. Android battery settings may affect background reliability.

## Requirements

- Android 7.0 (API 24) or newer to run the app.
- Android SDK Platform 37.1, JDK 25, NDK 28.2.13676358, and CMake 3.22.1 to build.
- Discord Social SDK 1.11 for Android, obtained through Discord's official
  developer distribution.
- The Discord Android app installed and signed in.

The SDK AAR is not included in this repository. Obtain it through Discord's
official developer distribution and place the Android release file at:

```text
app/libs/discord_partner_sdk.aar
```

The AAR is excluded so its distribution remains subject to Discord's terms. See
[Discord Social SDK setup](docs/discord-social-sdk.md) for the full build and
runtime requirements.

## Build and test

Open the project in Android Studio after installing the requirements above, or
run these commands from the repository root:

```shell
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Android notification access must be enabled for TunePresence to observe media
sessions. Rich Presence can be switched off at any time; doing so clears the
current Discord activity while keeping the account authorization saved.

## Check for updates

Open **Settings → App updates** to check manually. TunePresence also checks when
the app starts and every 24 hours while it remains in the foreground. An update
badge appears on Settings when a release is available. The app compares the
installed APK's SHA-256 digest with the release's `app-release.apk.sha256.txt`;
it only offers an update when they differ. Downloaded APKs are additionally
checked for their digest, package name, version, and signing certificate before
Android's installer opens. Android still requires the user to approve
installation and may ask you to allow installs from TunePresence in system
settings.

## Checks and releases

GitHub Actions runs the Discord SDK archive tests for pull requests and pushes
to `main` or `dev`. When the private SDK download credentials are available, it
also runs Android unit tests, lint, and a debug build, then uploads the debug APK
as a workflow artifact. Fork pull requests cannot access repository secrets, so
their Android build is explicitly skipped while the public archive tests still
run.

To publish a release, add curated notes at
`.github/release-notes/vX.Y.Z.md` and push a semantic version tag such as
`v0.1.2` from the intended `main` commit. The release workflow builds and signs
the APK, creates its SHA-256 checksum and update manifest, then publishes them
with the curated notes. If no version-specific note file exists, it generates
categorized notes from merged pull requests. The APK's version name matches the
tag, and its version code increases with each release workflow run.

```shell
git tag -a v0.1.2 -m "TunePresence v0.1.2"
git push origin v0.1.2
```

The workflows need the SDK AAR from a private HTTPS endpoint. Add these
repository Actions secrets and point them to a secured artifact location:

- `DISCORD_SOCIAL_SDK_DOWNLOAD_URL`
- `DISCORD_SOCIAL_SDK_DOWNLOAD_TOKEN`

Releases also need signing secrets. Generate a repository-specific keystore on a
trusted machine and keep it outside the repository:

```shell
keytool -genkeypair -v \
  -keystore tunepresence-release.jks \
  -alias tunepresence-release \
  -keyalg RSA -keysize 4096 -validity 10000
base64 -w 0 tunepresence-release.jks
```

Add the base64 output and the key details as repository Actions secrets:
`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and
`ANDROID_KEY_PASSWORD`. Back up the keystore securely; losing it prevents future
updates from installing over builds signed with that key. **Never commit the
keystore or its passwords.** The release workflow fails rather than publishing
an unsigned APK if signing secrets are missing.

Pull requests from forks cannot access repository secrets, so their Android
build checks stop at the SDK download step. Do not expose the private SDK
download credentials to untrusted pull request code.

## Privacy and permissions

Android notification-listener access lets TunePresence observe active media
sessions. The app uses track metadata and playback state to update Discord
activity. Exclude individual media apps or turn Rich Presence off in Settings
whenever you do not want activity shared.

## Contributing

Use the [bug report](.github/ISSUE_TEMPLATE/bug_report.yml) or
[feature request](.github/ISSUE_TEMPLATE/feature_request.yml) form, or open a
pull request using the repository template. The forms do not request Discord
usernames or account IDs; remove tokens and personal information from any logs
you share.

## License

TunePresence source code is licensed under the Mozilla Public License 2.0; see
[`LICENSE`](LICENSE). The license does not apply to Discord Social SDK or other
third-party components. Their own notices and terms apply.

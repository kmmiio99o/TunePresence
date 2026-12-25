<div align="center">

  <img src="assets/tunepresence-about.gif" width="144">

  <h1>TunePresence</h1>

  <p>
    <strong>Music, in sync.</strong><br>
    Let Discord show what you’re listening to on Android—whether the track is playing or paused.
  </p>

  <p>
    <a href="https://github.com/kmmiio99o/TunePresence/releases/latest"><strong>Download</strong></a> ·
    <a href="#features"><strong>Features</strong></a> ·
    <a href="#build-from-source"><strong>Build from source</strong></a> ·
    <a href="#privacy-and-permissions"><strong>Privacy</strong></a> ·
    <a href="https://github.com/kmmiio99o/TunePresence/issues/new/choose"><strong>Report an issue</strong></a>
  </p>

  <p>
    <a href="https://github.com/kmmiio99o/TunePresence/releases/latest">
      <img src="https://img.shields.io/badge/Download-latest%20APK-42D9B3?style=for-the-badge&logo=android&logoColor=17223F&labelColor=17223F" alt="Download the latest APK">
    </a>
  </p>

  <p>
    <img src="https://img.shields.io/github/v/release/kmmiio99o/TunePresence?style=for-the-badge&color=42D9B3&labelColor=17223F&logo=github" alt="Latest release">
    <img src="https://img.shields.io/github/actions/workflow/status/kmmiio99o/TunePresence/checks.yml?branch=main&style=for-the-badge&label=Android%20checks" alt="Android checks">
    <img src="https://img.shields.io/github/license/kmmiio99o/TunePresence?style=for-the-badge&color=42D9B3&labelColor=17223F" alt="Mozilla Public License 2.0">
  </p>

</div>

---

TunePresence reads active Android media sessions and shares the current track
and playback state through Discord Social SDK. It’s built with Kotlin, Jetpack
Compose, and Material 3 Expressive.

<a id="features"></a>
## ✨ Features

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>🎧 Live listening status</h3>
      <ul>
        <li>Share track details and artwork with your Discord activity.</li>
        <li>Show when a track is playing or paused.</li>
        <li>Choose whether paused tracks should remain visible.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>🎛️ Your playback, your choice</h3>
      <ul>
        <li>Exclude individual media apps from sharing activity.</li>
        <li>Toggle Rich Presence from Settings or the Quick Settings tile.</li>
        <li>Choose the activity name, artist line, and paused-track behavior.</li>
        <li>Choose a system, light, or dark theme with optional wallpaper colors.</li>
        <li>Keep listening for media sessions in the background.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🔗 Discord connection</h3>
      <ul>
        <li>Authorize your Discord account in the app.</li>
        <li>See the connected profile in Settings.</li>
        <li>Use the Discord Android app, signed in to your account.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>🛡️ Verified updates</h3>
      <ul>
        <li>Check for updates in Settings or when the app starts.</li>
        <li>Verify downloaded APKs before opening Android’s installer.</li>
        <li>Review the release notes before installing an update.</li>
      </ul>
    </td>
  </tr>
</table>

## 📥 Download

<div align="center">

  <a href="https://github.com/kmmiio99o/TunePresence/releases/latest">
    <img src="https://img.shields.io/badge/Get%20TunePresence-GitHub%20Releases-42D9B3?style=for-the-badge&logo=github&logoColor=white&labelColor=17223F" alt="Get TunePresence from GitHub Releases">
  </a>

</div>

Download the signed APK from [GitHub Releases](https://github.com/kmmiio99o/TunePresence/releases/latest).
Android will ask you to approve installation. To update an existing installation,
use a release signed with the same key.

## 🚀 Get started

1. Install TunePresence and open it.
2. Connect your Discord account.
3. Grant notification access when Android asks. TunePresence uses it to observe
   active media sessions.
4. Start playback in a media app. TunePresence will publish the supported track
   details and playback state.

You can turn Rich Presence off at any time. This clears your current Discord
activity while keeping your account authorization saved.

<a id="build-from-source"></a>
## 🛠️ Build from source

### Requirements

- Android 7.0 (API 24) or newer to run TunePresence.
- Android SDK Platform 37.1, JDK 25, NDK 28.2.13676358, and CMake 3.22.1 to build.
- Discord Social SDK 1.11 for Android, obtained through Discord’s official
  developer distribution.
- The Discord Android app, installed and signed in, to publish activity.

The Discord SDK AAR is not included in this repository. Obtain it through
Discord’s official developer distribution and place the Android release file at:

```text
app/libs/discord_partner_sdk.aar
```

See [Discord Social SDK setup](docs/discord-social-sdk.md) for SDK terms,
runtime details, and GitHub Actions configuration.

### Build and test

Open the project in Android Studio after installing the requirements above, or
run this command from the repository root:

```shell
./gradlew --no-daemon testDebugUnitTest lintRelease assembleRelease
```

The unit tests run on the host; this command only assembles Release APKs.

## 🔄 Checks and releases

GitHub Actions runs the public Discord SDK archive tests for pull requests and
pushes to `main` or `dev`. When the private SDK download credentials are
available, it also runs Android unit tests, release lint, and a release build.
Fork pull requests cannot access repository secrets, so their Android build is
explicitly skipped while the public archive tests still run.

Releases are created from semantic-version tags on commits in `main`. To publish
one, add curated notes at `.github/release-notes/vX.Y.Z.md`, then push a tag such
as `v0.1.2`:

```shell
git tag -a v0.1.2 -m "TunePresence v0.1.2"
git push origin v0.1.2
```

The workflow builds, signs, and verifies universal and ABI-specific APKs, then
publishes each with a SHA-256 checksum and an update manifest. The in-app
updater selects a compatible ABI APK and falls back to the universal APK. If no
version-specific note file exists, the workflow generates categorized notes
from merged pull requests. The APK version name matches the tag, and its
version code increases with each release workflow run.

The workflows need the SDK AAR from a private HTTPS endpoint. Configure these
repository Actions secrets with access to that secured artifact:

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

Add the base64 output and key details as repository Actions secrets:
`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and
`ANDROID_KEY_PASSWORD`. Back up the keystore securely; losing it prevents future
updates from installing over builds signed with that key. **Never commit the
keystore or its passwords.** The release workflow fails rather than publishing
unsigned APKs if signing secrets are missing.

<a id="privacy-and-permissions"></a>
## 🔒 Privacy and permissions

Android notification-listener access lets TunePresence observe active media
sessions. When Rich Presence is enabled, supported track metadata and playback
state are sent to Discord. In Settings, you can choose the activity name, hide
the artist line, exclude individual media apps, turn off paused activity, or
disable Rich Presence.

Notification access is required for song detection. Update notifications are
optional and only provide alerts when an app update is ready; installation
access is requested by Android only after you choose to install an update.

Android battery settings may affect background reliability. If updates do not
arrive while TunePresence is in the background, check your device’s battery
settings for the app.

## 🤝 Contributing and support

Use the [bug report](.github/ISSUE_TEMPLATE/bug_report.yml) or
[feature request](.github/ISSUE_TEMPLATE/feature_request.yml) form, or open a
pull request using the repository template. Remove tokens and personal
information from logs before sharing them.

## 📄 License

TunePresence source code is licensed under the Mozilla Public License 2.0; see
[`LICENSE`](LICENSE). The license does not apply to Discord Social SDK or other
third-party components. Their own notices and terms apply.

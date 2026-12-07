# Discord Social SDK integration

The app uses Discord Social SDK 1.11 for Android Rich Presence with application ID
`1393926887562285160`. The SDK AAR is intentionally not stored in this repository.
Obtain it through Discord's official developer distribution and comply with its
terms. Place the Android release AAR at `app/libs/discord_partner_sdk.aar`;
the C++/JNI bridge and activity mapping live under `app/src/main/cpp` and
`app/src/main/java/dev/zaveqo/tunepresence/integration/discord`.
The Android package identity is `dev.zaveqo.tunepresence`; the Discord application ID
and its `discord-1393926887562285160` callback scheme remain tied to the configured
Discord Developer Portal application. Changing the Android package creates a separate
installation, so settings and permissions do not transfer. Uninstall the old app to
avoid duplicate OAuth callback handlers, then grant notification access and authorize
Discord in the new app.

The SDK can publish Rich Presence on Android without OAuth account linking when the
Discord app is installed and signed in. TunePresence sends the current song title,
artist, and playback state. Pausing updates the activity state to `Paused`; no active
media session clears the activity.

## Build setup

The project uses the AAR's Prefab headers and native libraries to build the C++
bridge for Android ABIs. Open/build the project with Android NDK 28.2.13676358
and CMake 3.22.1 installed.

The AAR is excluded so its distribution remains subject to Discord's own terms.
The MPL-2.0 license at the repository root applies to TunePresence source files,
not to Discord's SDK or other third-party components. The SDK's own terms apply
to the separately obtained SDK and its use.

### GitHub Actions

The Android check and release workflows need access to the separately obtained
AAR. Configure these repository Actions secrets with an HTTPS download endpoint
and a bearer token that can access it:

- `DISCORD_SOCIAL_SDK_DOWNLOAD_URL`
- `DISCORD_SOCIAL_SDK_DOWNLOAD_TOKEN`

The workflows download the AAR into the expected local path for the duration of
the job. Do not add the AAR to Git or publish it as a standalone repository
artifact. Pull requests from forks cannot access repository secrets and therefore
cannot run the Android build jobs.

## Runtime requirements

- The Discord Android app must be installed and signed in for Android Rich Presence
  without authentication.
- Android Rich Presence without authentication requires Social SDK 1.10 or later;
  this project integration targets 1.11.
- Android notification access is separately granted by the user from the app's
  **Allow media access** button.
- The SDK's `License-Notices.txt` is included at
  `app/src/main/assets/licenses/discord-social-sdk.txt`.

References:

- [Discord Social SDK for mobile](https://docs.discord.com/developers/discord-social-sdk/core-concepts/mobile)
- [Platform compatibility](https://docs.discord.com/developers/discord-social-sdk/core-concepts/platform-compatibility)
- [Setting Rich Presence](https://docs.discord.com/developers/discord-social-sdk/development-guides/setting-rich-presence)

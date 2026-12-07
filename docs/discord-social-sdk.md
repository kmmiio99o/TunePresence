# Discord Social SDK integration

TunePresence uses Discord Social SDK 1.11 for Android Rich Presence. Its Android
AAR is not stored in this repository. Obtain the Android release AAR through
Discord's official developer distribution and place it at:

```text
app/libs/discord_partner_sdk.aar
```

The bridge uses the AAR's Prefab headers and native libraries to build the C++
integration. Local builds require Android SDK Platform 37.1, JDK 25, Android NDK
28.2.13676358, and CMake 3.22.1.

The AAR is excluded so its distribution remains subject to Discord's terms. The
MPL-2.0 license at the repository root applies to TunePresence source files, not
to Discord's SDK or other third-party components. The SDK's own terms apply to
the separately obtained SDK and its use.

## GitHub Actions

The Android check and release workflows need access to the separately obtained
AAR. Configure these repository Actions secrets with an HTTPS download endpoint
and a bearer token that can access it:

- `DISCORD_SOCIAL_SDK_DOWNLOAD_URL`
- `DISCORD_SOCIAL_SDK_DOWNLOAD_TOKEN`

The URL must remain valid when each workflow runs. Short-lived signed URLs
expire; replace the Actions secret before running a workflow if its URL has
expired. Prefer a stable HTTPS endpoint that can provide a fresh SDK download.

The workflows download the SDK artifact and extract the Prefab-enabled AAR into
the expected local path for the duration of the job. The download may be the
AAR itself or a ZIP bundle containing `discord_partner_sdk.aar`. Do not add the
AAR to Git or publish it as a standalone repository artifact. Forked pull
requests cannot access repository secrets, so their
Android build checks stop at the SDK download step. Android checks run on pull
requests and pushes to `main`. The release workflow also runs on pushes to
`main` and publishes a separate GitHub Release with a signed APK,
`app-release.apk.sha256.txt`, and update manifest when its build succeeds. It
generates a unique release identifier for each main-branch run; the trigger is
a branch push, not a tag push.

The release job also requires these repository Actions secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Generate the signing keystore on a trusted machine, keep it outside this
repository, and store a secure backup. Add the base64-encoded keystore and its
credentials as Actions secrets. Never commit the keystore or passwords. The
workflow signs the APK with those secrets and does not fall back to publishing
an unsigned build.

The in-app updater reads the latest public GitHub Release and compares the
installed APK's SHA-256 with `app-release.apk.sha256.txt` to determine whether an
update is available. It then verifies downloaded APK bytes against the checksum
and checks the package name, version, and signing certificate before handing it
to Android's installer. Installation always requires user confirmation.

## Runtime requirements

- The Discord Android app must be installed and signed in.
- TunePresence requires authorizing your Discord account in the app before it
  publishes activity.
- Android notification access must be granted from TunePresence's **Allow media
  access** action.
- The SDK's `License-Notices.txt` is included at
  `app/src/main/assets/licenses/discord-social-sdk.txt`.

References:

- [Discord Social SDK for mobile](https://docs.discord.com/developers/discord-social-sdk/core-concepts/mobile)
- [Platform compatibility](https://docs.discord.com/developers/discord-social-sdk/core-concepts/platform-compatibility)
- [Setting Rich Presence](https://docs.discord.com/developers/discord-social-sdk/development-guides/setting-rich-presence)

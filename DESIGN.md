---
omd: 0.1
brand: TunePresence
bootstrapped_from: google
bootstrapped_at: 2026-12-07T13:04:00+01:00
---

# TunePresence — Material 3 Expressive

This document defines how TunePresence uses **Material 3 Expressive (M3 Expressive)** in its Android interface. It is an implementation guide, not a Google product clone. Material's published system is the authority for component behavior; the existing TunePresence theme is the authority for project colors and shapes. Do not replace the app's visual identity with Google Search, Google Sans, or Google Blue.

M3 Expressive is an evolution of Material 3, not a separate competing design system. It keeps Material's semantic theming, reusable components, and accessibility model, then makes more room for distinctive shapes, more expressive component variants, and motion that makes state changes easier to notice and understand. Expressive does not mean every surface should be loud or animated: expression should reinforce hierarchy, status, and interaction.

## 1. Visual Theme & Atmosphere

TunePresence is a music-first utility: it observes Android media sessions and can reflect the current track and playback state in Discord Rich Presence. Its interface should feel clear, lively, and personable without obscuring whether a track is playing, paused, unavailable, or disconnected.

Use M3 Expressive to give meaningful moments character: a shape-changing loading indicator while finding installed media apps, a wave-shaped determinate progress indicator while a track advances, or a short launch reveal. Keep settings, permissions, authorization, errors, and explanatory text calm and legible.

The project's visual identity is its wave mark and its existing Material theme, not a copied Google logo or a fixed Google-site palette. **Gradients are not part of TunePresence's visual language.** Use solid semantic Material colors and tonal surfaces.

- **Recognizable hierarchy:** large display or headline styles are reserved for a page's primary idea; titles, body text, and labels retain their distinct roles.
- **Meaningful shape:** use the existing Material shape scale to distinguish containers and controls. Avoid adding arbitrary corner radii to every element.
- **Stateful motion:** animation explains a transition or ongoing state. It must not imply that paused audio is moving or that an unknown process has measurable progress.
- **Controlled emphasis:** expressive components are accents in an otherwise coherent interface, not decoration applied uniformly.
- **About-page mark:** its solid cookie silhouette may rotate slowly as a brand accent around the actual app icon; keep the icon upright and stop the rotation when reduced motion is enabled.
- **Personalization without loss of identity:** use Android dynamic color where supported, while retaining a deliberate fallback palette and adequate contrast.

## 2. Color Palette & Roles

### Observed product colors

TunePresence uses Material 3 semantic roles through `MaterialTheme.colorScheme`. On Android 12 (API 31) and later, dynamic color is enabled by default and derives light or dark schemes from the user's system palette. The app follows the system dark-mode setting. On older Android versions, or when dynamic color is disabled, the current fallback key colors are:

| Scheme | Primary | Secondary | Tertiary |
|---|---|---|---|
| Light | `#6650A4` | `#625B71` | `#7D5260` |
| Dark | `#D0BCFF` | `#CCC2DC` | `#EFB8C8` |

These are the values currently defined in `ui/theme/Color.kt`, not a requirement to hard-code those colors throughout the UI. Material-generated `surface`, `onSurface`, container, outline, and error roles should come from the active `ColorScheme`.

### Source-domain boundary

Material 3's color model is role-based. A source palette is transformed into tonal palettes and then into light or dark semantic roles; components consume roles such as `primary`, `onPrimary`, `surfaceContainerLow`, `onSurfaceVariant`, and `error` instead of selecting unrelated raw hex values. Dynamic color is an Android 12+ personalization path, not a promise that every device will have the same appearance.

Do not treat colors captured from Google's search, marketing, or business products as TunePresence tokens. Do not use a fixed color to imitate a screenshot when the same component can use a semantic role. When a color must be overridden, update the theme mapping centrally and provide a contrast-safe counterpart.

**No gradients:** do not use gradient fills, gradient backgrounds, or gradient strokes. Create depth and emphasis with semantic surface/container roles, tonal elevation, shape, spacing, and carefully limited solid accents.

## 3. Typography Rules

### Evidence classes

- **Material system guidance:** Compose Material 3 provides the semantic type scale and default styles; use `MaterialTheme.typography`.
- **Current TunePresence implementation:** `ui/theme/Type.kt` currently uses `Typography()` without custom overrides. Do not claim that a project-specific font family or custom type scale exists.
- **Expressive application:** use hierarchy and contrast purposefully. The word “expressive” is not permission to enlarge every title, use novelty fonts, or reduce readability.

### Observed hierarchy

Material 3's standard type scale has five roles—display, headline, title, body, and label—with large, medium, and small sizes. Compose's documented default scale includes:

| Role | Default size / line height | Typical TunePresence use |
|---|---:|---|
| `displayLarge` | 57 / 64 sp | Rare, screen-level hero content only |
| `displayMedium` | 45 / 52 sp | Occasional onboarding emphasis |
| `displaySmall` | 36 / 44 sp | Main screen headline |
| `headlineLarge` | 32 / 40 sp | Major screen heading |
| `headlineMedium` | 28 / 36 sp | Section heading |
| `headlineSmall` | 24 / 32 sp | Dialog or compact page heading |
| `titleLarge` | 22 / 28 sp | Prominent card or app-bar title |
| `titleMedium` | 16 / 24 sp | List and card titles |
| `titleSmall` | 14 / 20 sp | Compact item title |
| `bodyLarge` | 16 / 24 sp | Primary explanation |
| `bodyMedium` | 14 / 20 sp | Supporting explanation |
| `bodySmall` | 12 / 16 sp | Dense supporting detail |
| `labelLarge` | 14 / 20 sp | Prominent button label |
| `labelMedium` | 12 / 16 sp | Timestamp and secondary status |
| `labelSmall` | 11 / 16 sp | Fine-print metadata; use sparingly |

Values above are Compose Material 3 defaults, not mandatory sizes for every screen. Prefer the closest semantic style and adjust the theme only when a repeated product need justifies it. Keep track titles readable at system font scale, allow wrapping where appropriate, and use tabular numerals for elapsed and total times so the labels do not jitter as seconds change.

## 4. Component Stylings

Material components inherit the app's `MaterialTheme`; prefer their established variants and state APIs over hand-built lookalikes. Use an expressive variant when it clarifies importance or state, then keep adjacent controls quieter.

### Business Profile high-emphasis action

This heading belongs to the source reference; its measured Google styling is **not** a TunePresence token. In TunePresence, use a Material high-emphasis action for a genuinely primary task, such as starting Discord authorization or granting a required permission. Use the standard `Button` or a suitable M3 Expressive variant with the theme's semantic colors, clear verb-first copy, and a visible enabled/disabled state. Do not make every setting a primary action.

### Business Profile medium-emphasis action

This source-reference heading is not a copied component specification. Use a tonal or outlined Material action for a secondary choice, such as opening Discord client settings or retrying a recoverable operation. Keep its emphasis below the primary action and retain standard Material interaction feedback.

### Business Profile navigation menu item

Use the Material navigation component that fits the actual window: a bottom `NavigationBar` for a small set of top-level destinations on a compact device; consider a rail or an adaptive pattern when the window is wider. Keep navigation labels and selection state legible. Do not copy the source reference's nav dimensions as TunePresence values.

### Business Profile inactive image card

TunePresence's media and status surfaces should use `Card`/`Surface` with semantic container colors and the existing shape scale. Distinguish playing, paused, empty, loading, and error states through content and state semantics, not merely through a changed tint. An inactive state must not look like a clickable active control.

### Dark Search submit key

This is not a TunePresence component token. For playback controls and settings actions, use their appropriate Material components and semantic roles in both light and dark schemes. Avoid tiny, custom-styled controls; preserve accessible touch targets and visible pressed, focused, and disabled states.

### Advanced Search text field

This is not a TunePresence component token. Use Material text fields for editable settings, such as a custom Discord application ID or activity name. Keep labels persistent, explain validation errors in text, and do not use placeholder text as the only label.

**TunePresence-specific expressive components:**

- Use `LoadingIndicator` for a genuine loading task such as discovery of installed media apps; its morphing shapes should not be used as an always-on decoration.
- Use `LinearWavyProgressIndicator` for a song only when the media session supplies valid duration and position. It is determinate media progress, not an indeterminate loading animation. If the player needs wave-phase continuity across pause and resume, an app-owned track may reuse Material's dimensions, stroke, wavelength, and theme colors while managing phase separately.
- While playback is active, let the determinate value advance and allow the wave to move. When paused, freeze the displayed progress and disable wave motion. When playback has stopped or the timing data is invalid, use the standard static linear presentation or omit timestamps rather than showing stale or invented values.
- Provide elapsed and total time as text in addition to the visual indicator. Expose meaningful progress semantics to accessibility services.

## 5. Layout Principles

- Lead with the current media or the next useful action. Do not spend the first screen on technical setup language when a concise status and clear action will do.
- Group related settings and give each group a clear heading. Use spacing and semantic surfaces before adding borders or decorative cards.
- Use a consistent spacing rhythm based on the existing layouts. Prefer multiples of 4 dp, with 8 dp as a useful base step; treat this as a working grid, not a reason to distort a platform component.
- Keep media artwork at a stable aspect ratio so resolving artwork cannot unexpectedly move controls.
- Leave enough room for larger fonts, long localized track/artist names, and narrow phones. Avoid fixed heights around text that can wrap.
- Keep controls near the content they affect. A playback progress bar and timestamps belong with the track, not in a remote settings section.
- Respect system bars, display cutouts, gesture regions, and keyboard insets.

## 6. Depth & Elevation

Material 3 communicates elevation primarily through tonal surface changes, with shadow as a supporting cue. In TunePresence:

| Treatment | Use |
|---|---|
| Base surface | Screen background and broad page structure |
| Low/high surface containers | Grouped settings or media information when a real hierarchy is needed |
| Primary/secondary/tertiary containers | Selected, highlighted, or expressive state; choose the role whose contrast is appropriate |
| Shadow elevation | A floating element that must separate from content beneath it |

Do not stack cards inside cards without a clear hierarchy. Dark mode should retain surface contrast through the generated scheme rather than adding arbitrary black overlays. Gradients are prohibited; they are not a substitute for tonal elevation.

## 7. Do's and Don'ts

### Do

- Use Material 3 Expressive as the component and motion system, not just as a color palette.
- Read color, typography, and shape from the active `MaterialTheme`.
- Use dynamic color on supported Android versions and keep a complete fallback scheme.
- Make expressiveness purposeful: a wavy determinate player bar communicates musical motion; a shape-changing loading indicator communicates discovery work.
- Make actual app states truthful. A paused track must not have a moving playhead or a countdown that implies it is still playing.
- Keep text, controls, timestamps, and icons readable under large font settings and across light/dark themes.
- Preserve the project's established solid-color palette and wave identity.
- Honor Android's reduced-animation/animator settings for decorative motion.

### Don't

- Add gradients.
- Copy Google product colors, typography, logo, or measured surface styles into TunePresence.
- Animate a paused, stopped, unknown, or excluded media session as though it were playing.
- Use indeterminate progress for a song whose duration and position are known.
- Use an expressive component everywhere just because the API exists.
- Build custom versions of buttons, fields, progress indicators, or navigation when a Material component already fits.
- Remove focus indication, rely on color alone for meaning, or hide status text in an icon-only affordance.
- Add motion that delays launch, blocks input, loops without conveying active state, or fights system accessibility settings.

## 8. Responsive Behavior

TunePresence is phone-first, but Compose layouts should respond to the actual available window rather than assuming a single portrait width. On compact windows, keep the primary media summary and most important action easy to reach. On wider windows, use additional space for grouping or a navigation rail only when it improves navigation; do not stretch text lines or controls without purpose.

Support portrait and landscape, split-screen, large system fonts, and Android's window insets. Keep artwork aspect ratio stable and let text wrap. Test light and dark schemes and both dynamic-color and fallback-color paths. Material's adaptive/navigation libraries are options when the app grows; adding them is not required merely to claim M3 Expressive support.

## 9. Agent Prompt Guide

### Quick reference

- **System:** Android Jetpack Compose + Material 3 Expressive; use `MaterialTheme`.
- **Color:** `MaterialTheme.colorScheme` roles first; dynamic light/dark color on Android 12+, current purple fallback otherwise.
- **Typography:** semantic `MaterialTheme.typography` roles; current project uses `Typography()` defaults.
- **Shapes:** use the app's current `Shapes` mapping: 8, 12, 18, 24, and 32 dp from extra-small to extra-large.
- **Motion:** stateful, brief, interruptible, and meaningful; always honor reduced motion.
- **Playback:** determinate wave progress only with valid media timing; freeze on pause; never invent timestamps.
- **Components:** use official Material 3 Compose components and expressive variants already supported by the resolved dependency.
- **Brand constraint:** solid colors only. No gradients and no Google brand assets.
- **Voice:** friendly, plain, optimistic, and technically honest.

Before adding a component or token, inspect the existing theme and dependency version. Do not hard-code a new palette, radius scale, or motion system in an individual screen.

The system fits together through `MaterialTheme`: semantic color roles, a type hierarchy, a reusable shape scale, and components that already carry interaction states. Dynamic color personalizes the palette on supported Android versions; motion explains transitions and should stop when the represented activity stops. M3 Expressive extends these foundations with more expressive component and motion options—it does not replace them with a separate palette or make every element decorative.

Official references used for this guide:

- Material Design, **M3 Expressive: Engaging UX Design** (announced May 13, 2025): https://m3.material.io/blog/building-with-m3-expressive
- Android Developers, **Material 3 in Jetpack Compose** (theme, color, typography, shapes, components, dynamic color): https://developer.android.com/develop/ui/compose/designsystems/material3
- Android Developers, **Progress indicators** (determinate/indeterminate, linear/circular, expressive wavy variants and Compose usage): https://developer.android.com/develop/ui/compose/components/progress
- Material Design, **Progress indicators**: https://m3.material.io/components/progress-indicators/overview
- Material Design, **Motion**: https://m3.material.io/styles/motion/overview
- AndroidX, **Compose Material 3 release notes**: https://developer.android.com/jetpack/androidx/releases/compose-material3

These sources describe the Material system. Project-specific palette and shape values above were checked against TunePresence's theme source on 2026-12-07.

## 10. Voice & Tone

TunePresence should sound upbeat and human without hiding technical facts. Prefer short, direct language and tell users what is happening and what they can do next. Permission, authentication, and network errors should be calm and specific; do not blame the user or claim that Discord has updated until the SDK reports success.

| Context | Tone |
|---|---|
| Now playing | Quietly cheerful, minimal; let the music and progress carry the energy |
| Setup and permissions | Encouraging, clear about why access is needed |
| Connection or authorization | Direct and reassuring, with an explicit next action |
| Errors | Plain-language cause when known, actionable recovery, no false certainty |
| Settings | Concise and neutral; explain consequences for privacy-sensitive choices |

## 11. Brand Narrative

TunePresence is an Android application that reads compatible media-session information and publishes listening activity through Discord Social SDK. The product purpose, based on the current project scope, is to let a listener's Discord activity reflect the track and its playing or paused state.

No company founding date, public launch date, or official tagline is documented in the project context. Do not invent one or present a working description as a historical company claim. The product's thesis for interface decisions is: **show the listener's current media state clearly and faithfully, with as little friction as possible.**

## 12. Principles

1. **Reflect the real state.** Playing, paused, stopped, unavailable, and disconnected are distinct states. Visual motion and timestamps must agree with the media session.
2. **Make permission understandable.** Notification access and Discord authorization are powerful capabilities. Explain their purpose and let users control source apps and Discord client configuration.
3. **Put the useful thing first.** Make the current track, playback status, and next setup action easier to find than implementation details.
4. **Use expression to clarify.** Waves, shape changes, and transitions should reinforce progress, loading, or selection—not add unrelated decoration.
5. **Keep the system adaptable.** Use Material semantics, dynamic color, dark mode, font scaling, and responsive Compose layouts rather than designing for one screenshot.
6. **Keep the surface honest and uncluttered.** No gradients, false success, stale progress, or status text that contradicts the actual state.

## 13. Personas

These are **behavioral audience hypotheses inferred from the current product scope**, not personas validated by user research:

- **The Discord music listener:** plays audio on Android and wants their profile to show the current track and whether playback is active or paused.
- **The multi-app listener:** switches between installed media players and wants reliable source detection with a way to exclude apps that should not publish activity.
- **The privacy-conscious customizer:** wants to understand notification and Discord authorization, choose a supported Discord client/application, and control what is shared.

Do not assume age, location, musical taste, or technical expertise from these use cases.

## 14. States

| State | UI behavior |
|---|---|
| No media session | Explain that a supported player must be active; avoid stale title, art, or timestamps |
| Discovering installed apps | Center the Material expressive loading indicator; keep the rest of the page stable |
| Playing with valid timing | Show track metadata, advancing determinate wavy progress, and elapsed/total timestamps |
| Paused with valid timing | Keep the paused activity explicit; freeze progress and timestamps, stop wave motion, and omit a running Discord end timestamp |
| Stopped or timing unavailable | Show no stale timestamps; use a static standard linear bar only where a progress track remains meaningful |
| App excluded | Explain that this source will not publish activity; keep the choice visible and reversible |
| Missing notification access | State why access is needed and link to the system setting |
| Discord not authorized | Offer authorization and describe the return-to-app flow |
| Connecting or updating | Use a concise status; do not claim success before the SDK confirms it |
| SDK/network error | Show a recoverable error and a clear retry or settings action; preserve useful media information locally where appropriate |

## 15. Motion & Easing

Material motion is part of interaction feedback and state communication. M3 Expressive makes more motion patterns available; it does not require continuous animation. Prefer a transition that explains cause and continuity: a selection can settle into its selected shape, a loading indicator can morph while discovery is actually running, and a playback indicator can advance while audio is playing.

- Use the Material 3/Compose component motion where it already exists before writing custom animation.
- Keep transitions responsive and interruptible when the underlying state changes again.
- Use custom motion only for a clear purpose, such as the brief TunePresence launch reveal or a purposeful playback-state change.
- Observe system animation/reduced-motion settings. In reduced motion, remove continuous wave motion and use a static determinate bar; preserve the information and state change.
- For the player's wavy track, provide actual progress in the `[0, 1]` range. Freeze its phase when playback pauses, smoothly flatten its amplitude, and resume from the retained phase; reset phase only for a new track. Setting Material's `waveSpeed` to `0.dp` resets its internal phase, so use app-owned phase state when continuity is required. Reduced motion uses a static determinate bar. Do not substitute an indeterminate animation for unknown song progress.
- Do not animate layout dimensions continuously or delay interaction until a decorative animation completes.

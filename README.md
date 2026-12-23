# Brewdoro for Android

An offline Pomodoro timer with an animated coffee cup. Android companion to [Brewdoro for Linux](https://github.com/coreharbor/brewdoro), implemented independently in Kotlin and Jetpack Compose.

**[Preview 0.1.8](https://github.com/coreharbor/brewdoro-android/releases/tag/v0.1.8-preview.1)** adds three wisps of steam during focus and four coffee beans for cycle progress. A gold outline marks the current focus. Solid gold beans show completed sessions and gray beans show upcoming sessions.

[Reset works like the Linux app](docs/LINUX_BEHAVIOR.md). Reset stops the current timer. When the timer is idle and the cycle has progress, the button changes to **Reset session**. Tap it to clear progress and keep the selected mode. The full reset in Settings still switches to focus.

[0.1.4 verification report](docs/VERIFICATION.md) · [0.1.4 CI](https://github.com/coreharbor/brewdoro-android/actions/runs/38748155393) · [Linux parity criteria](docs/LINUX_PARITY.md)

Version 0.1.8 rendered in Robolectric

<img src="docs/images/brewdoro-0.1.8-start.png" alt="First focus ready to start" width="220"> <img src="docs/images/brewdoro-0.1.8-focus.png" alt="Second focus in progress" width="220"> <img src="docs/images/brewdoro-0.1.8-break.png" alt="Long break after four completed sessions" width="220">

Landscape adapts to available space; normal-font controls fit without scrolling even at 640x360dp. Very short windows/large fonts have scroll fallback with full-width action labels. Rotation/recreation retains running/paused sessions and settings drafts.

**Installing the preview** — This APK uses a development signing key. If Android reports a signature conflict, record your settings before uninstalling the previous preview. Uninstalling clears the local timer and settings.

Press Start once: focus → short break → focus; after four focus sessions, long break → a fresh cycle. Cycle and autostart default ON; either can be disabled behind the gear. Background transitions require Android alarm access and may be delayed by power restrictions.

## Scope

- Focus, short break and long break; a long break after four focus sessions.
- Subtly flowing coffee surface, pause/resume, reset and automatic next-session start (optional manual mode).
- Gear-only comfort settings: system notification-tone picker (default/silent/local tone), system/off/short/double vibration, optional screen-on during visible running focus. Comfort changes save immediately, independently of timer drafts. System DND/channel overrides remain authoritative; reduced motion disables the wave.
- Configurable durations and cycle/autostart switches, persisted session and local settings.
- Android completion notifications, with transparent permission/fallback behavior.
- Russian and English interface; no account, server, analytics or network permission.

Android 8.0 (API 26) or newer. First development version: 0.1.0.

## Project documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Implementation plan and acceptance gates](docs/PLAN.md)
- [Privacy](PRIVACY.md)
- [Real-device testing](docs/DEVICE_TESTING.md)
- [Production signing](docs/SIGNING.md)
- [Comfort settings and fluid motion](docs/COMFORT.md)

## Build and install

Open the repository in Android Studio, or use JDK 17 and Android SDK platform 35 / build tools 35.0.0:

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

The APK is `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions produces the same development artifact after successful tests and lint. No SDK or signing keys belong in Git.

## Background timing limitations

The timer uses elapsed-time deadlines, not decrementing UI ticks. Exact background alarms require separate Android access; without it an inexact completion/next-stage transition may be delayed. Notifications also require permission on Android 13+. Force-stop and manufacturer power restrictions can prevent delivery. Revoking exact access can cancel alarms until the app is reopened. A crash after recording completion but before posting the notification can lose that notification; it will not double-count the cycle.

No Android 16 device result is claimed until the physical-phone checklist is performed.

MIT licensed. Existing Brewdoro design and behavior are credited to Brewdoro contributors. Android and Linux releases are independent.

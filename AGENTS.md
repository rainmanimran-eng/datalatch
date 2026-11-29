# AGENTS.md — DataLatch

Instructions for coding agents (OpenAI Codex, Claude Code, others) working in this repo.
Read `README.md` first: it explains what the app does and why it works the way it does.

## What this is
DataLatch is an Android no-root firewall: per-app rules (Mobile + Wi-Fi / Wi-Fi only / Blocked)
plus an Offline mode. It uses a local `VpnService` that forwards nothing: only the apps blocked
on the current network go into the VPN, and their packets are dropped.

## Tech
- Kotlin, Jetpack Compose (Material 3), Room
- Package / applicationId: `app.datalatch`
- minSdk 29 (Android 10), targetSdk 36, compile against platform 37.1
- Gradle wrapper (Kotlin DSL), JDK 17+ (CI uses 21)

## Layout
- `app/src/main/java/app/datalatch/`
  - `vpn/` — `FirewallVpnService`, `NetworkMonitor`, `PacketParser`, `BlockCounter`
  - `data/` — Room database, models, prefs, installed-apps list, data usage
  - `ui/` — `MainActivity`, `MainViewModel`, `screens/` (Home, Apps, AppDetail, Settings), theme
  - `tile/` — Offline mode quick-settings tile
  - `receiver/` — boot / package-change receivers
- `app/src/test/` — unit tests
- `store/` — Play Store assets

## Commands
- Test, lint and build (same as CI): `./gradlew testDebugUnitTest lintDebug assembleDebug`
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Gradle needs network access to download dependencies the first time.

## Rules — do not break these
- The app must **never** get the `INTERNET` permission. Nothing is forwarded; blocked traffic is dropped.
- No ads, no tracking, no analytics, no account or sign-in.
- Apps that are allowed on the current network must stay **outside** the VPN (full speed, no battery cost).
- Every user-facing string goes in resources in **both English and Bangla (বাংলা)**.
- Keep the Play Store justifications in `README.md` true (VpnService, `QUERY_ALL_PACKAGES`, `specialUse` foreground service).
- Run the CI command above before saying a change is done.

## Roadmap
See "Planned next" in `README.md`.

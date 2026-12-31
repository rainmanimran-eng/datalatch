# DataLatch

You decide which apps may use mobile data. No ads, no tracking, no account.

Every app, system apps included, gets one of three rules:

| Rule | On Wi-Fi | On mobile data |
|---|---|---|
| **Mobile + Wi-Fi** | ✅ | ✅ |
| **Wi-Fi only** | ✅ | ❌ |
| **Blocked** | ❌ | ❌ |

**Offline mode** cuts mobile data for one app until you turn it off: for example
Spotify while you listen to downloaded songs. Use the switch on the app's page, or the
**Offline mode** tile in the pulled-down quick settings, which acts on the app you were
just using.

## How it works (no root needed)

Android lets a VPN app choose which apps go through it. DataLatch starts a VPN that
exists only on the phone and leads nowhere, and puts **only the apps that are blocked on
the current network** inside it. Their traffic is dropped. Every other app is left out
of the VPN and uses Wi-Fi or mobile data directly, at full speed and with no battery cost.

When the phone switches between Wi-Fi and mobile data, or a rule changes, the VPN is
rebuilt with the new list. Wi-Fi counts only once Android confirms it reaches the
internet; on Wi-Fi without internet, Android uses mobile data, so mobile rules apply.

Because nothing is forwarded, **DataLatch has no internet permission at all.**

Blocked packets are read only to count connection attempts per app ("Facebook was
blocked 47 times today"), using Android's `getConnectionOwnerUid`.

### Known limits (true for every no-root firewall)
- Only one VPN can run at a time. Starting another VPN turns DataLatch off.
- A few Android system processes don't go through any VPN: calls (VoLTE, Wi-Fi calling),
  MMS, some carrier services, and hotspot/tethering traffic.
- Blocked apps wait for a timeout rather than failing instantly.
- Apps that share one Android user ID (some system apps) share a rule.

## Setting it up on a phone
1. Install and open DataLatch, and turn on the switch. Android asks to allow the VPN.
2. Settings > Network > VPN > gear next to DataLatch: turn on **Always-on VPN**, so it
   comes back after a restart. **Leave "Block connections without VPN" off**: with it on,
   Android also cuts the apps you allowed.
3. Optional: allow **Usage access** (from the Home or Settings screen) to see data use per
   app and to use the Offline mode tile.
4. Optional: add the **Offline mode** tile: pull down quick settings, tap the edit
   (pencil) button, drag the tile in.

## Version 1 (this version)
- Three rules per app, with installed and system apps, search and filters
- Important system apps marked with a warning
- Rule for newly installed apps (default: Wi-Fi only) and a notification asking about each new app
- Offline mode switch and quick settings tile
- Home: protection status, mobile data used today, top data users, blocked attempts today
- English and বাংলা
- Restarts itself after a phone restart or app update

## Planned next
- Temporary allow (15 min, 1 hour, today)
- Data pack tracker with low-data actions
- Per-app daily mobile data limit
- Block everything when the screen is off, except chosen apps
- Live data speed in the notification
- Profiles (Normal, Saving, Emergency, Roaming) and schedules
- Weekly report and full blocked log
- Backup and restore to a file (phone storage or Google Drive via Android's file picker, no sign-in)
- PIN / fingerprint lock
- One-time Pro unlock

## Building
Needs JDK 17+ and the Android SDK (platform 37.1). Then:

```
./gradlew testDebugUnitTest assembleDebug
```

The test APK lands in `app/build/outputs/apk/debug/`. Every push to `main` also builds
it on GitHub: open **Actions**, pick the latest run, and download `datalatch-debug-apk`.

Tech: Kotlin, Jetpack Compose (Material 3), Room. Minimum Android 10, targets Android 16.

## Google Play notes
- `VpnService`: Play allows it for device firewalls. Fill in the VPN declaration: core
  function is an on-device firewall; no traffic leaves the phone.
- `QUERY_ALL_PACKAGES`: needed to list every app so it can have a rule. Declare it.
- Foreground service type `specialUse`: explain it keeps the firewall running.

## License

MIT — see LICENSE.

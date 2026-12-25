<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Tap to Lock Icon" />

  <h1>Tap to Lock</h1>

  <p>
    <strong>Ultra-light transparent 1×1 screen lock widget for Pixel (Android 14–18) with 0% background overhead, native Pixel haptics, and Material 3 Expressive UI</strong>
  </p>

  <p>
    <a href="README.ru.md"><strong>Читать на русском</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/tap-to-lock/releases/latest"><strong>Download APK</strong></a>
    &nbsp;•&nbsp;
    <a href="#key-advantages">Advantages</a>
    &nbsp;•&nbsp;
    <a href="#setup">Setup</a>
    &nbsp;•&nbsp;
    <a href="#how-it-works">How it works</a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-14%2B-3B63F6?style=flat-square&logo=android&logoColor=white" alt="Android 14+" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-6338E8?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Background-0%25%20JIT-0F9D58?style=flat-square" alt="0% Background" />
    <a href="https://github.com/stonepulse/tap-to-lock/releases/latest"><img src="https://img.shields.io/badge/APK-1.8%20MB-1E8E3E?style=flat-square" alt="APK 1.8 MB" /></a>
  </p>
</div>

---

> **About this project:**
> Most screen-lock widgets either keep a permanent **AccessibilityService** running 24/7, draw heavy touch-blocking overlays, or rely on Device Admin (which breaks fingerprint/face unlock). **Tap to Lock** uses a clean **JIT Ephemeral Accessibility** pattern: it wakes up for ~100 ms strictly at the moment you tap the invisible widget, locks the screen with native animation and biometrics intact, and immediately turns itself off.

---

## Preview

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/assets/screen_main.png" width="270" alt="Tap to Lock main screen" />
      <br />
      <sub><b>Main Settings (Ready)</b><br />Material 3 Expressive + Google Sans Flex, live idle status, and native haptic presets</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/assets/screen_setup.png" width="270" alt="Tap to Lock one-time ADB setup" />
      <br />
      <sub><b>One-Time ADB Setup</b><br />Copyable grant command — survives reboots and Pixel OTA updates</sub>
    </td>
  </tr>
</table>

---

## Key Advantages

- **True 0% background overhead:** No persistent `AccessibilityService`, no foreground services, no `WAKE_LOCK`, no `AlarmManager`, and `updatePeriodMillis="0"`. Your phone sleeps in Deep Doze completely undisturbed.
- **Biometrics stay intact:** Uses `GLOBAL_ACTION_LOCK_SCREEN` instead of Device Admin `lockNow()`, so fingerprint, Face Unlock, and Active Unlock work normally without asking for your PIN.
- **100% invisible & resizable 1×1 widget:** Pure XML `RemoteViews` with zero bitmap memory, no ripple flash on the first tap of a double-tap, and a temporary placement outline toggle inside settings.
- **No Shizuku, no root, no overlays:** Only two permissions (`WRITE_SECURE_SETTINGS` and `VIBRATE`). No `INTERNET`, no `SYSTEM_ALERT_WINDOW`, no analytics.
- **Survives reboots & Pixel OTA updates:** Unlike Wireless Debugging / Shizuku helpers, `WRITE_SECURE_SETTINGS` is persisted permanently by Android.
- **Delta-safe with other Accessibility apps:** Parses `enabled_accessibility_services` and adds/removes *only* its own component, backed by a 1.5 s watchdog rollback — tools like screen readers or automation services are never overwritten.
- **Native Pixel LRA haptic presets:** Calibrated hardware primitives (`PRIMITIVE_CLICK` + `PRIMITIVE_TICK`) scaled to your system touch intensity, played via `USAGE_ACCESSIBILITY` inside the bound service so Android never drops them as background haptics:
  - **Click:** minimal single click (~60 ms, system token 12).
  - **Unlock:** exact Pixel unlock feel — `TICK → 52 ms → CLICK` (token 9).
  - **Latch:** mirror lock latch — `CLICK → 38 ms → TICK` (finishes cleanly before screen-off).
- **Double-tap by default:** Prevents accidental locks while swiping on the Home screen (switchable to instant single tap).
- **Bilingual & Material 3 Expressive:** Dynamic Wallpaper colors, Pixel system **Google Sans Flex** variable font (with optical dark-mode `GRADE=-25`), full **English** and **Russian** localization, and adaptive monochrome icon for Pixel Themed Icons.

---

## Setup

1. Download the latest APK from [GitHub Releases](https://github.com/stonepulse/tap-to-lock/releases/latest) and install it.
2. Grant the single permission **once** via computer ADB or on-device aShell:

   ```bash
   adb shell pm grant com.pavel.taptolock android.permission.WRITE_SECURE_SETTINGS
   ```

   *(If Android shows Restricted Settings on sideloaded builds, you can also run `adb shell appops set com.pavel.taptolock ACCESS_RESTRICTED_SETTINGS allow`.)*

3. Open **Tap to Lock**, optionally turn on **Show widget outline**, tap **Add 1×1 widget to Home**, place/resize it where you like, then turn the outline off.

**Uninstall / clean rollback:**

```bash
adb uninstall com.pavel.taptolock
```

Uninstalling automatically revokes `WRITE_SECURE_SETTINGS` and leaves zero traces in system settings.

---

## How It Works

```text
Invisible 1×1 Widget (double tap)
  → LockTapReceiver (FLAG_RECEIVER_FOREGROUND, non-exported)
  → JitLockController (adds ONLY our service to enabled_accessibility_services)
  → EphemeralLockService.onServiceConnected() (~80–120 ms)
      • Plays native Pixel haptic preset (USAGE_ACCESSIBILITY)
      • Calls performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
      • Removes ONLY our component + calls disableSelf()
  → 0% background, biometrics preserved
```

> **Note on Advanced Protection Mode (AAPM):** If Android 17+ *Advanced Protection* is enabled, the OS blocks all non-tool accessibility services system-wide (`DISALLOW_NON_TOOL_ACCESSIBILITY_SERVICES`), so this app cannot bind the lock service in that mode.

---

## Build from Source

Requires JDK 17+ and Android SDK 36.

```bash
./gradlew assembleRelease
```

To sign with your own keystore, add `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD` to `local.properties` (never committed). Signed with APK Signature Scheme v3 (4096-bit RSA), 16 KB page-size aligned.

---

## License

Released under the [MIT License](LICENSE).

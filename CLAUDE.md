# disable_nxtpaper_key — harness notes

Start here, in this order: `docs/STATUS.md` (what is done, what is open, phone state),
`docs/ARCHITECTURE.md` (root cause, how SystemUI handles the key, rejected approaches),
then `README.md` for user-facing behavior.
Update `docs/STATUS.md` whenever you finish or discover something; the next session relies on it.

Goal: make the faulty NXTPAPER slider key of the user's TCL 50 Pro NXTPAPER 5G
(T803E, Android 16) have no effect, **without root**. The key sends false ON events.

## Layout

| Path | What |
|---|---|
| `app/src/main/java/dev/solodev/disable_nxtpaper_key/Policy.java` | The rule: `TSWT_state` 1 -> 0, preset -> 2, `switch_imm` -> 1; log ring |
| `.../GuardService.java` | Foreground service, `ContentObserver` on the three settings |
| `.../BootReceiver.java` | Starts the service on boot and on app update |
| `.../MainActivity.java` | Status, enable switch, "Fix now", battery exemption, grant command, log |
| `app/src/main/res/values/strings.xml` | All UI text |
| `app/build.gradle.kts` | **Version lives here** (`versionCode`, `versionName`) |
| `scripts/` | `adb` helpers: disable-key, enable-key, close-dialog, status, build-apk, install-app |
| `tools/grabkey/grabkey.c` | Optional `EVIOCGRAB` blocker; not persistent; binary is gitignored |

## This host

| Thing | Value |
|---|---|
| Android SDK | `~/Android/Sdk` (build-tools 36.x, platform 36); Java 21 |
| Build | `./gradlew assembleDebug` (Gradle 9.1.0 wrapper, AGP 9.0.1); debug keystore signing |
| Device | adb serial `E6PJT8JJZ9DELRAQ`, USB; plain `adb` works (no `viavpn`) |
| APK drop | `~/Downloads/disable_nxtpaper_key.apk` (the user installs from there) |
| Remote | `git@github.com:ShlomoSerber/disable_nxtpaper_key.git` (`origin`) |

The user writes in Spanish (voseo) and prefers autonomy: do the work, confirm only before
destructive or outward-facing actions (pushing, uninstalling the app, rebooting the phone,
changing settings the user did not ask about).

## Invariants

1. **No root.** Every fix must work with `adb` shell privileges and a normal app.
2. **Keep the package name** `dev.solodev.disable_nxtpaper_key`. Changing it forces a reinstall
   and a new `pm grant WRITE_SECURE_SETTINGS`.
3. **The key must never open the mode dialog or change the display.** Preset `2` plus
   `TSWT_state` clamped to `0` is the mechanism; read `docs/ARCHITECTURE.md` before changing it.
4. **Do not retry rejected approaches** listed in `docs/ARCHITECTURE.md` without new evidence.
5. **Everything in English**: code, comments, UI strings, scripts, docs, commit messages.

Conventions: plain Java, no AndroidX or other dependencies; UI text only in `strings.xml`;
shell scripts `set -euo pipefail`; bump `versionCode` and `versionName` for every build
the user installs.

Useful commands:
```
scripts/status.sh                              # settings, grant, service state
scripts/build-apk.sh && scripts/install-app.sh # build, install, grant, open
adb logcat -d -s DisableNxtpaperKey            # app log
adb logcat -d | grep NxtpaperComponent         # SystemUI reaction to the key
adb shell settings put secure TSWT_state 1     # simulate a false ON; the app reverts it
```

# disable_nxtpaper_key

Disables the NXTPAPER slider key of a **TCL 50 Pro NXTPAPER 5G (T803E, Android 16)**
without root.

The key's electrical contact is faulty. It sends false "ON" events while nobody
touches it, and the phone turns on paper mode by itself. The fault is in hardware;
the real fix is a repair. This project makes the key have no effect at all.

It has two parts:

- **The app** (`app/`, package `com.example.nxtpaperkeyoff`). A foreground service
  that keeps the key neutralized, including after phone calls. This is the main fix.
- **The scripts** (`scripts/`). One-shot `adb` commands. They are the base layer and
  the fallback when the app is not installed.

## Install the app (once)

1. Connect the phone over USB with USB debugging authorized.
2. Build and install:

       scripts/build-apk.sh      # writes ~/Downloads/nxtpaper-key-off.apk
       scripts/install-app.sh    # installs it, grants permissions, opens the app

   Without the scripts, install the APK by hand and run:

       adb shell pm grant com.example.nxtpaperkeyoff android.permission.WRITE_SECURE_SETTINGS

   The grant survives reboots and app updates. Only an uninstall removes it.
3. In the app, tap **Remove battery restriction** and allow it. TCL kills
   background processes aggressively.

After that there is nothing to do. The permanent notification
"NXTPAPER key disabled" shows that the service is alive.

## Do not

- Do not use **Force stop** on the app in Settings. Android stops delivering
  `BOOT_COMPLETED` to it until you open it by hand again.
- Do not pick a mode in **Settings > NXTPAPER zone** (Max Ink, Ink Paper, Color Paper).
  The app reverts it at once. Without the app, picking a mode gives the key its
  effect back; run `scripts/nxtpaper-key-off.sh` again.

## If the mode dialog appears (three modes, no close button)

This should not happen with the app running. Without the app, it appears after a
phone call ends (see `docs/ARCHITECTURE.md`). Do not pick a mode. To close it:

- In the app: tap **Fix now**.
- Without a PC: move the physical key to ON and back to OFF. The real OFF event
  closes the dialog.
- With a PC: `scripts/nxtpaper-modal-close.sh`.

## Check

    scripts/status.sh

Expected: `TSWT_state=0`, `tct_nxtpaper_mode_select=2`, `tct_nxtpaper_switch_imm=1`,
permission granted, service running.

## Use the key again

Turn off **Protection enabled** in the app, then run `scripts/nxtpaper-key-restore.sh`
or pick a mode in Settings > NXTPAPER zone.

## Scripts

| Script | What it does |
|---|---|
| `scripts/nxtpaper-key-off.sh` | Writes the settings that make the key a no-op. Survives reboots, no process needed. Leaves the post-call dialog hole open. |
| `scripts/nxtpaper-key-restore.sh` | Gives the key its effect back (preset Color Paper). |
| `scripts/nxtpaper-modal-close.sh` | Closes the mode dialog by writing `TSWT_state=0`. |
| `scripts/status.sh` | Prints settings, permission and service state. |
| `scripts/build-apk.sh` | Builds the debug APK into `~/Downloads/nxtpaper-key-off.apk`. |
| `scripts/install-app.sh` | Installs the APK, grants permissions, opens the app. |

`tools/grabkey/grabkey.c` is an optional kernel-level blocker for testing and for
logging false events. It does not persist. See `docs/ARCHITECTURE.md`.

## Build

Gradle 9.1.0 (wrapper), AGP 9.0.1, plain Java, no external dependencies,
compileSdk 36, minSdk 30, targetSdk 35. Debug signing (`~/.android/debug.keystore`),
enough for manual install.

    ./gradlew assembleDebug

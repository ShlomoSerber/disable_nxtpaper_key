# Status

It describes the project as it is now; git history keeps how it got here.

## Built

- Scripts: `disable-key.sh` and `enable-key.sh` (the preset-2 settings), `close-dialog.sh` (the post-call dialog hole in SystemUI), `grabkey`, `status.sh`, `build-apk.sh`, `install-app.sh`.
- App version 1.1 (versionCode 2), package `dev.solodev.disable_nxtpaper_key` (the `dev.solodev.<project>` convention), app name "Disable NXTPAPER Key", APK `disable_nxtpaper_key.apk`, log tag `DisableNxtpaperKey`. UI text in `strings.xml`. It builds; how it works is in `ARCHITECTURE.md`, "Layer 2".

## Phone state (last checked 2026-09-23)

- The phone runs the earlier app, version 1.0, under the package `com.example.nxtpaperkeyoff`, with the permission granted and the service running. Version 1.1 is not installed.
- Settings: `TSWT_state=0`, `tct_nxtpaper_mode_select=2`, `tct_nxtpaper_switch_imm=1`, `nxtpaper_ink_style_state=0`.
- Unknown: whether the user tapped "Remove battery restriction".

## Open

- Install 1.1 on the phone: `scripts/build-apk.sh && scripts/install-app.sh`. The new package is a separate app: the script grants it the permission and then uninstalls `com.example.nxtpaperkeyoff`. Until then the 1.0 app keeps protecting the phone.
- Not tested: service start after a real reboot (`BOOT_COMPLETED`). The receiver is registered and the app is not in the stopped state, so it should work.
- Not tested on the device: closing the dialog by moving the key ON then OFF (verified in code only).
- Not confirmed with the user: whether the post-call dialog has stayed away.

## Gotchas

- Keep the package name `dev.solodev.disable_nxtpaper_key`. A new package means a new install and a new `pm grant`.
- "Force stop" in Settings disables `BOOT_COMPLETED` until the app is opened by hand.
- A stale copy of the scripts lives in `~/Desktop/My Files/TCL 50 Pro NXTPAPER (T803E)/nxtpaper-key-off`. This repository supersedes it.

# Status

Last updated: 2026-09-28.

## Done

- 2026-09-22: diagnosed the faulty slider contact; found the preset-2 settings trick;
  wrote `scripts/disable-key.sh`, `enable-key.sh`, `grabkey`.
- 2026-09-23: found the post-call dialog hole in SystemUI; added
  `scripts/close-dialog.sh`; built the app (version 1.0, Spanish UI), installed
  it over adb, granted `WRITE_SECURE_SETTINGS` and `POST_NOTIFICATIONS`, tested it
  (see `ARCHITECTURE.md`, "Layer 2").
- 2026-09-28: turned the two loose folders into this repository. Translated code, UI,
  scripts and docs to English. Moved UI text to `strings.xml`. Bumped to version 1.1
  (versionCode 2). Added `status.sh`, `build-apk.sh`, `install-app.sh`. Version 1.1
  builds; it is **not installed** on the phone yet (the phone was not connected).
  Renamed everything to the project name: package `dev.solodev.disable_nxtpaper_key`
  (was `com.example.nxtpaperkeyoff`, follows the `dev.solodev.<project>` convention of
  the other projects), app name "Disable NXTPAPER Key", APK
  `disable_nxtpaper_key.apk`, log tag `DisableNxtpaperKey`, scripts `disable-key.sh`,
  `enable-key.sh`, `close-dialog.sh`.

## Phone state (last known, 2026-09-23)

- App 1.0 installed under the **old** package `com.example.nxtpaperkeyoff`, permission
  granted, service running.
- Settings: `TSWT_state=0`, `tct_nxtpaper_mode_select=2`, `tct_nxtpaper_switch_imm=1`,
  `nxtpaper_ink_style_state=0`.
- Unknown: whether the user tapped "Remove battery restriction".

## Open

- Install 1.1 on the phone: `scripts/build-apk.sh && scripts/install-app.sh`.
  The new package is a separate app: the script grants it the permission and then
  uninstalls the old `com.example.nxtpaperkeyoff`. Until then the old app keeps
  protecting the phone.
- Not tested: service start after a real reboot (`BOOT_COMPLETED`). The receiver is
  registered and the app is not in the stopped state, so it should work.
- Not tested on the device: closing the dialog by moving the key ON then OFF
  (verified in code only).
- Not confirmed with the user: whether the post-call dialog stayed away since
  2026-09-23.

## Gotchas

- Keep the package name `dev.solodev.disable_nxtpaper_key`. A new package means a new
  install and a new `pm grant`.
- "Force stop" in Settings disables `BOOT_COMPLETED` until the app is opened by hand.
- An older, stale copy of the scripts lives in
  `~/Desktop/My Files/TCL 50 Pro NXTPAPER (T803E)/nxtpaper-key-off` (2026-09-22 version).
  This repository supersedes it.
- The Claude sessions that built this: `a456fddc-ccd4-4f17-b968-2302dc67fb3e`
  (2026-09-22) and `ffbcdd68-d6ab-4b72-8204-038a22459987` (2026-09-23), both under
  project `~/Desktop/No memory`. Search them with the archive plugin if a detail is
  missing here.

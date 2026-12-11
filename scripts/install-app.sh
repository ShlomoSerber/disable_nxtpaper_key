#!/bin/bash
# Installs (or updates) the app on the connected phone, grants its permissions
# and starts the service. The grant survives reboots and updates, not uninstalls.
# Also removes the 1.0 build if it is present: its package name ends in
# `.nxtpaperkeyoff`.
set -euo pipefail
PKG=dev.solodev.disable_nxtpaper_key
APK=${1:-$HOME/Downloads/disable_nxtpaper_key.apk}
adb wait-for-device
adb install -r "$APK"
adb shell pm grant $PKG android.permission.WRITE_SECURE_SETTINGS
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS
adb shell am start -n $PKG/.MainActivity >/dev/null
for legacy in $(adb shell pm list packages | tr -d '\r' | sed -n 's/^package:\(.*\.nxtpaperkeyoff\)$/\1/p'); do
  adb uninstall "$legacy" >/dev/null
  echo "Removed the old app $legacy."
done
echo "Installed and granted. In the app, tap \"Remove battery restriction\" once."

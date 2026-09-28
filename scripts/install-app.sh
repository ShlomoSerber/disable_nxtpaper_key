#!/bin/bash
# Installs (or updates) the app on the connected phone, grants its permissions
# and starts the service. The grant survives reboots and updates, not uninstalls.
# Also removes the pre-rename build (com.example.nxtpaperkeyoff) if it is present.
set -euo pipefail
PKG=dev.solodev.disable_nxtpaper_key
LEGACY_PKG=com.example.nxtpaperkeyoff
APK=${1:-$HOME/Downloads/disable_nxtpaper_key.apk}
adb wait-for-device
adb install -r "$APK"
adb shell pm grant $PKG android.permission.WRITE_SECURE_SETTINGS
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS
adb shell am start -n $PKG/.MainActivity >/dev/null
if adb shell pm list packages | grep -q "package:$LEGACY_PKG\$"; then
  adb uninstall $LEGACY_PKG >/dev/null
  echo "Removed the old app $LEGACY_PKG."
fi
echo "Installed and granted. In the app, tap \"Remove battery restriction\" once."

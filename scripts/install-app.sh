#!/bin/bash
# Installs (or updates) the app on the connected phone, grants its permissions
# and starts the service. The grant survives reboots and updates, not uninstalls.
set -euo pipefail
PKG=com.example.nxtpaperkeyoff
APK=${1:-$HOME/Downloads/nxtpaper-key-off.apk}
adb wait-for-device
adb install -r "$APK"
adb shell pm grant $PKG android.permission.WRITE_SECURE_SETTINGS
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS
adb shell am start -n $PKG/.MainActivity >/dev/null
echo "Installed and granted. In the app, tap \"Remove battery restriction\" once."

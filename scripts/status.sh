#!/bin/bash
# Prints the key settings, the app's permission and whether its service runs.
set -euo pipefail
PKG=dev.solodev.disable_nxtpaper_key
adb wait-for-device
for k in TSWT_state tct_nxtpaper_mode_select tct_nxtpaper_switch_imm nxtpaper_ink_style_state; do
  echo "$k=$(adb shell settings get secure "$k")"
done
echo "expected: TSWT_state=0 tct_nxtpaper_mode_select=2 tct_nxtpaper_switch_imm=1 nxtpaper_ink_style_state=0"
if adb shell pm list packages | grep -q "package:$PKG\$"; then
  echo "app: installed, version $(adb shell dumpsys package $PKG | sed -n 's/.*versionName=//p' | head -1)"
  adb shell dumpsys package $PKG | grep -q "WRITE_SECURE_SETTINGS: granted=true" \
    && echo "WRITE_SECURE_SETTINGS: granted" || echo "WRITE_SECURE_SETTINGS: NOT granted (run scripts/install-app.sh)"
  adb shell dumpsys activity services $PKG | grep -q GuardService \
    && echo "GuardService: running" || echo "GuardService: not running (open the app)"
else
  echo "app: not installed (run scripts/install-app.sh)"
fi

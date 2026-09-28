#!/bin/bash
# Closes the NXTPAPER key dialog without picking a mode.
# Writes TSWT_state=0: SystemUI sees the key as OFF and dismisses the dialog.
# Leaves the preset alone; if you already picked a mode, run nxtpaper-key-off.sh.
set -euo pipefail
adb wait-for-device
adb shell "settings put secure TSWT_state 0"
echo "Done. TSWT_state=$(adb shell settings get secure TSWT_state), preset=$(adb shell settings get secure tct_nxtpaper_mode_select) (must be 2)"

#!/bin/bash
# Undoes nxtpaper-key-off.sh: the key activates "Color Paper Mode" again.
# Turn off "Protection enabled" in the app first, or the app reverts this at once.
set -euo pipefail
adb wait-for-device
adb shell "settings put secure tct_nxtpaper_mode_select 0"   # 0 = Color Paper, 1 = Ink Paper, 3 = Max Ink
adb shell "settings put secure tct_nxtpaper_switch_imm 1"
echo "Done. The NXTPAPER key works again."

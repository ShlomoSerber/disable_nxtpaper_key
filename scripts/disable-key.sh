#!/bin/bash
# Disables the NXTPAPER key of the TCL 50 Pro NXTPAPER (T803E) without root.
# Writes system settings only; the effect survives reboots.
# Run once with the phone connected over USB, or again if someone picked a
# mode in Settings > "NXTPAPER zone".
set -euo pipefail
adb wait-for-device
adb shell "settings put secure tct_nxtpaper_mode_select 2"   # key preset = normal theme (no paper mode)
adb shell "settings put secure tct_nxtpaper_switch_imm 1"    # apply the preset immediately, no dialog
adb shell "settings put secure TSWT_state 0"                  # key state: OFF
adb shell "settings put secure nxtpaper_ink_style_state 0"    # paper mode: off
adb shell "settings put secure nxtpaper_anim_prestage 0"
echo "Done. Current values:"
for k in tct_nxtpaper_mode_select tct_nxtpaper_switch_imm TSWT_state nxtpaper_ink_style_state; do
  echo "  $k=$(adb shell settings get secure "$k")"
done

#!/bin/bash
# Builds the debug APK and copies it to ~/Downloads/nxtpaper-key-off.apk.
set -euo pipefail
cd "$(dirname "$0")/.."
./gradlew --quiet assembleDebug
cp app/build/outputs/apk/debug/app-debug.apk ~/Downloads/nxtpaper-key-off.apk
echo "APK: ~/Downloads/nxtpaper-key-off.apk"

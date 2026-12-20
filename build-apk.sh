#!/usr/bin/env bash
set -euo pipefail

echo "Building ChargeBattery.pro Android APK..."
if command -v gradle >/dev/null 2>&1; then
  gradle assembleDebug
elif [ -x ./gradlew ]; then
  ./gradlew assembleDebug
else
  echo "Error: Gradle not found. Open this folder in Android Studio or run via GitHub Actions."
  exit 1
fi

echo "APK built at: app/build/outputs/apk/debug/app-debug.apk"

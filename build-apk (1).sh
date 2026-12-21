#!/usr/bin/env bash
set -euo pipefail

# ChargeBattery.pro — Android APK Build Script (Bubblewrap TWA)
# Prerequisites: Node.js 18+, JDK 17+, Android SDK Command-Line Tools

echo "1. Installing @bubblewrap/cli globally..."
npm install -g @bubblewrap/cli

echo "2. Initializing TWA project from https://ais-dev-dm7bvebctq4eb3cfvae777-935961163438.asia-east1.run.app/manifest.json"
echo "   (Or place the downloaded twa-manifest.json in this folder and run: bubblewrap build)"
mkdir -p chargebattery-android
cd chargebattery-android

if [ -f ../twa-manifest.json ]; then
  cp ../twa-manifest.json ./twa-manifest.json
  bubblewrap update --skipVersionUpgrade || true
else
  bubblewrap init --manifest="https://ais-dev-dm7bvebctq4eb3cfvae777-935961163438.asia-east1.run.app/manifest.json"
fi

echo "3. Building signed APK and AAB..."
bubblewrap build

echo ""
echo "Done! Artifacts generated:"
echo "  - app-release-signed.apk (direct sideload install on Android)"
echo "  - app-release-bundle.aab (Google Play Console upload)"
echo ""
echo "Remember to host /.well-known/assetlinks.json with your keystore SHA-256 fingerprint"
echo "so Chrome hides the browser address bar inside the installed app."

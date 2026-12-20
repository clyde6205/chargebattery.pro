# ChargeBattery.pro™ — Native Android Studio Project

Open this folder directly in **Android Studio Ladybug (2024.2+)** with JDK 17, or push to GitHub to run the included **.github/workflows/build-apk.yml** pipeline and download your compiled `.apk` artifact automatically.

## Included Enterprise Modules
- **FlashlightController.kt**: Zero-latency Camera2 LED torch + SOS Morse strobe.
- **BatteryMonitorService.kt + BatteryMathHelper.java**: Kotlin/Java interop live battery telemetry & thermal alarms.
- **PaymentGatewayRegistry.kt**: Plug-and-play gateway adapter wired for **PayPal $1.00 one-time checkout**.
- **QrCodeGenerator.kt**: Scalable vector SVG & high-res Bitmap QR payment codes (Error Correction H).
- **QrShareManager.kt**: QR-first sharing manager targeting WhatsApp, Telegram, and Android system share sheets.
- **LocaleManager.kt**: Automatic per-app translation across 20 global languages (5.6B+ reach) with RTL support.

## Building an Installable APK
1. **Cloud (No local install):** Push this folder to a GitHub repo -> open **Actions** -> download **ChargeBatteryPro-APK**.
2. **Local (Android Studio):** Open folder -> **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.
3. Paste the published HTTPS APK URL inside ChargeBattery.pro™ **Founder Console -> Flight Controls -> APK Release URL** to enable instant 1-tap APK downloads and QR sharing worldwide.

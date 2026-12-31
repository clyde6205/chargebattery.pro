# ChargeBattery.pro™ — Native Android rebuild

A lightweight native Android utility app combining battery telemetry, a camera LED torch, an OLED-style local clock, QR/link sharing and a currency converter.

## Included source

- Native Kotlin Android app; minSdk 24, targetSdk 35.
- Battery percentage, voltage, temperature, current, instantaneous power and battery health from Android system APIs. Hardware-dependent readings can be unavailable.
- Camera2 torch toggle with runtime camera permission.
- Local date/time clock and immersive display mode.
- Currency conversion using Frankfurter reference rates (ECB data); not a trading quote.
- QR generation with ZXing and Android share-sheet integration.
- Google Play Billing one-time product integration. Product ID: `chargebattery_pro_lifetime_299`.

## Build and test

GitHub Actions workflow: **ChargeBattery Android CI**. It runs unit tests and builds debug and release APKs. Download the artifact from the workflow run after a successful build.

The workflow's release APK is not Play-store signed. Configure a protected signing workflow and upload key before public distribution.

## Play Console setup

Create a one-time, non-consumable in-app product with ID `chargebattery_pro_lifetime_299`, set its price to USD $2.99, and publish it to an eligible testing track. Billing checkout works only for eligible Play-distributed builds and configured Play test accounts.

## Payment architecture

This release uses Google Play Billing for the digital Pro unlock. Crypto checkout is intentionally deferred: a production Solana/USDC/USDT payment needs a secure backend to create unique invoices, verify on-chain settlement, prevent replay/double-credit, define chain/network selection and provide a defensible refund process. Never put wallet seed phrases or private keys in the Android app.

## Privacy and security

No account is required. Battery telemetry is read locally and is not uploaded. Currency requests send only the entered amount and currency codes to Frankfurter. No API key or private credential is embedded.

## Release checklist

- [ ] GitHub Actions build and tests pass.
- [ ] Test on multiple Android versions and manufacturers, including devices without flash/current sensors.
- [ ] Configure Play product, price, tester accounts, app signing and refund support.
- [ ] Add server-side purchase-token validation and entitlement revocation synchronization.
- [ ] Complete Play policy, privacy, accessibility, localization and store listing review.
- [ ] Publish a signed release through Google Play.

This repository contains source code and a CI pipeline; it is not a claim that Play Console configuration or production certification is complete.

# ChargeBattery.pro — Fresh Rebuild Acceptance Contract

This branch is the clean implementation track for the user's six mandatory requirements. Do not merge to main until every release gate below is met.

## Mandatory product scope

1. Native Android application (Kotlin; minSdk 24) with live battery percentage and truthful device-supported diagnostics: voltage, temperature, current, power, charging source and health. Unsupported sensors must be explicitly reported as unavailable.
2. Adjustable night clock: 12/24-hour format, date, adjustable size, drag-to-position, position presets, persistent lock/unlock and immersive display.
3. Working currency converter: numeric amount, source/target currency selection, swap, live dated reference rate retrieval, timeout/error states, and no fabricated/stale-as-live rates.
4. 100 genuinely localized interface languages. Every visible app string must be resource-backed/localizable; language selection and persistence required. A list of language names or translated settings labels alone does not satisfy this gate.
5. Lifetime Pro purchase for USD $2.99: Google Play Billing plus Solana, USDT and USDC payment options. Each payment must be verified server-side before entitlement is granted. Restore purchases and durable entitlement recovery required. No local-only unlock.
6. Production-signed, installable APK, built with a protected signing key. Never commit signing keys or passwords. CI must fail rather than silently produce an unsigned release artifact when production signing is expected.

## Supporting required utilities

- One-tap flashlight, with permission and no-flash-device handling.
- Product QR generation and Android share-sheet integration.
- Lightweight UI and dependencies suitable for lower-end Android devices.
- No subscription, usage cap or recurring charge.

## Release gates (all required)

- Unit tests for battery conversions, unavailable sensor values, currency parsing and formatting, payment amount/currency validation, entitlement state transitions and localization fallback.
- CI runs unit tests, lint/static checks and debug/release assembly.
- Validate all 100 locale resource sets for identical required string keys and non-empty translations.
- Verify currency provider response dates, supported pairs, malformed payloads, offline mode and request timeouts.
- Verify payment callbacks against provider/server verification; client callbacks alone must never unlock Pro.
- Verify signed APK certificate and package ID; install and smoke-test on Android 7+ and a current Android version.
- Publish the actual APK as a direct release asset. A ZIP of build files is not an APK.

## External release prerequisites (do not fabricate)

- Google Play Console product configured with product ID `chargebattery_pro_lifetime_299`, plus server-side purchase verification credentials.
- Crypto processor account/API credentials, webhook/IPN secret, configured database and deployed verification endpoint. Confirm provider support for the requested Solana, USDT and USDC networks before enabling each option.
- Android upload/release keystore and passwords stored only as GitHub Actions secrets.

## Honesty rule

A build passing CI is not the same as feature acceptance. Mark each gate as implemented, tested, blocked by credentials, or not done. Never call an unsigned APK production-signed, a placeholder payment flow live, or a partial locale set 100-language support.

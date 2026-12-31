# Payments and worldwide release

## Google Play — $2.99 lifetime

The current Android app integrates Google Play Billing for a non-consumable Pro unlock. Configure the exact product ID `chargebattery_pro_lifetime_299` in Play Console and set its price to USD $2.99. Publish to an internal testing track and use Play license testers to exercise purchase, cancellation, restore and refund scenarios.

Google Play handles checkout and supported payment methods for eligible Play-distributed builds. The app currently acknowledges purchases and queries prior purchases locally. Before a commercial launch, add secure server-side purchase-token verification and entitlement revocation synchronization so refunds and chargebacks cannot leave Pro permanently unlocked.

## Crypto

Crypto is not enabled in this release. USDC and USDT exist on several chains and tokens; accepting transfers without a backend verifier creates payment attribution, replay, fake-confirmation and refund-support risks. A future implementation should use a server-generated invoice, unique order ID, selected chain/token contract, confirmation policy, verified on-chain transaction, idempotent ledger and customer support/refund process. Never embed private keys or seed phrases in the app.

## Secrets

The current implementation requires no secret API key. Keep Play service-account credentials, signing keys and future provider secrets out of Git. Store them in GitHub Actions encrypted secrets or a secure backend secret manager.

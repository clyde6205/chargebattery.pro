# ChargeBattery.pro crypto checkout service

This is a server-side NOWPayments integration foundation for the fixed one-time $2.99 USD Pro purchase. It supports Solana (SOL) and configured USDT/USDC network identifiers. Provider credentials stay on the server and are never placed in the Android APK.

## Required setup
1. Create a NOWPayments merchant account and enable the desired coins/networks.
2. Create a Cloudflare D1 database and apply schema.sql.
3. Replace the D1 database ID in wrangler.toml.
4. Configure NOWPAYMENTS_API_KEY and NOWPAYMENTS_IPN_SECRET as Cloudflare Worker secrets.
5. Deploy the Worker and configure its public webhook URL with NOWPayments.
6. Set a production HTTPS domain.

## API
- POST /api/crypto/create body: {"asset":"sol","installationId":"..."}
- GET /api/crypto/status?orderId=...&installationId=...
- POST /api/crypto/webhook receives signed NOWPayments IPNs.
- GET /health

The Worker verifies the IPN HMAC-SHA512 signature, retrieves the payment independently from NOWPayments, and checks the exact $2.99 USD order, payment ID, order ID and selected asset. Only a verified "finished" payment is eligible to unlock Pro.

## Release blockers — not yet production-ready
This source is not a deployed service. No provider credentials are included. The Android app is not yet wired to this Worker. The current schema associates orders with an installation ID; lifetime restoration after reinstall or device change still requires a durable customer identity or secure recovery credential. Do not advertise crypto checkout as live until the Worker is deployed, D1 configured, provider keys set, and test payments/webhooks pass.

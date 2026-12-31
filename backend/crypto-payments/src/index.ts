interface Env {
  DB: D1Database;
  NOWPAYMENTS_API_KEY: string;
  NOWPAYMENTS_IPN_SECRET: string;
  NOWPAYMENTS_API_BASE?: string;
}
const PRICE = "2.99";
const ALLOWED_ASSETS = new Set(["sol","usdttrc20","usdtbsc","usdterc20","usdtsol","usdtmatic","usdc","usdcsol","usdcmatic"]);
function json(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data), { status, headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" } });
}
function canonical(value: unknown): string {
  if (Array.isArray(value)) return "[" + value.map(canonical).join(",") + "]";
  if (value && typeof value === "object") {
    const obj = value as Record<string, unknown>;
    return "{" + Object.keys(obj).sort().map(k => JSON.stringify(k) + ":" + canonical(obj[k])).join(",") + "}";
  }
  return JSON.stringify(value);
}
async function hmacSha512(secret: string, value: string): Promise<string> {
  const key = await crypto.subtle.importKey("raw", new TextEncoder().encode(secret), { name: "HMAC", hash: "SHA-512" }, false, ["sign"]);
  const sig = await crypto.subtle.sign("HMAC", key, new TextEncoder().encode(value));
  return Array.from(new Uint8Array(sig), b => b.toString(16).padStart(2, "0")).join("");
}
function safeEqual(a: string, b: string): boolean {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return diff === 0;
}
async function createPayment(request: Request, env: Env): Promise<Response> {
  const body = await request.json() as { asset?: string; installationId?: string };
  const asset = (body.asset || "").toLowerCase();
  const installationId = (body.installationId || "").trim();
  if (!ALLOWED_ASSETS.has(asset)) return json({ error: "Unsupported crypto asset/network" }, 400);
  if (!/^[a-f0-9-]{16,80}$/i.test(installationId)) return json({ error: "Invalid installation ID" }, 400);
  const orderId = crypto.randomUUID();
  const base = env.NOWPAYMENTS_API_BASE || "https://api.nowpayments.io/v1";
  const response = await fetch(base + "/payment", {
    method: "POST",
    headers: { "x-api-key": env.NOWPAYMENTS_API_KEY, "content-type": "application/json" },
    body: JSON.stringify({ price_amount: Number(PRICE), price_currency: "usd", pay_currency: asset,
      ipn_callback_url: new URL("/api/crypto/webhook", request.url).toString(), order_id: orderId,
      order_description: "ChargeBattery.pro lifetime Pro — one-time $2.99", is_fixed_rate: true, is_fee_paid_by_user: true })
  });
  const provider = await response.json() as Record<string, unknown>;
  if (!response.ok || !provider.payment_id || !provider.pay_address || !provider.pay_amount)
    return json({ error: "Payment provider could not create checkout", providerStatus: response.status }, 502);
  await env.DB.prepare("INSERT INTO crypto_orders (order_id, installation_id, provider_payment_id, pay_currency, price_amount, payment_status) VALUES (?, ?, ?, ?, 2.99, 'waiting')")
    .bind(orderId, installationId, String(provider.payment_id), asset).run();
  return json({ orderId, paymentId: provider.payment_id, payAddress: provider.pay_address,
    payAmount: provider.pay_amount, payCurrency: provider.pay_currency, priceUsd: PRICE,
    expiresAt: provider.expiration_estimate_date || null }, 201);
}
async function webhook(request: Request, env: Env): Promise<Response> {
  const signature = request.headers.get("x-nowpayments-sig") || "";
  const payload = await request.json() as Record<string, unknown>;
  const expected = await hmacSha512(env.NOWPAYMENTS_IPN_SECRET, canonical(payload));
  if (!signature || !safeEqual(signature.toLowerCase(), expected)) return json({ error: "Invalid webhook signature" }, 401);
  const orderId = String(payload.order_id || "");
  const paymentId = String(payload.payment_id || "");
  if (!orderId || !paymentId) return json({ error: "Missing order/payment reference" }, 400);
  const order = await env.DB.prepare("SELECT order_id, provider_payment_id, pay_currency FROM crypto_orders WHERE order_id = ?")
    .bind(orderId).first<Record<string, unknown>>();
  if (!order || String(order.provider_payment_id) !== paymentId) return json({ error: "Unknown payment" }, 404);
  const base = env.NOWPAYMENTS_API_BASE || "https://api.nowpayments.io/v1";
  const verifyResponse = await fetch(base + "/payment/" + encodeURIComponent(paymentId), { headers: { "x-api-key": env.NOWPAYMENTS_API_KEY } });
  if (!verifyResponse.ok) return json({ error: "Provider verification unavailable" }, 502);
  const verified = await verifyResponse.json() as Record<string, unknown>;
  const status = String(verified.payment_status || "");
  const valid = Number(verified.price_amount) === 2.99 &&
    String(verified.price_currency).toLowerCase() === "usd" &&
    String(verified.pay_currency).toLowerCase() === String(order.pay_currency).toLowerCase() &&
    String(verified.order_id || "") === orderId;
  if (!valid) return json({ error: "Payment details did not match order" }, 409);
  await env.DB.prepare("UPDATE crypto_orders SET payment_status = ?, updated_at = CURRENT_TIMESTAMP WHERE order_id = ?")
    .bind(status, orderId).run();
  return json({ accepted: true, status, lifetimeUnlockEligible: status === "finished" });
}
async function status(request: Request, env: Env): Promise<Response> {
  const url = new URL(request.url);
  const orderId = url.searchParams.get("orderId") || "";
  const installationId = url.searchParams.get("installationId") || "";
  if (!orderId || !installationId) return json({ error: "Missing orderId or installationId" }, 400);
  const row = await env.DB.prepare("SELECT order_id, payment_status, price_amount, price_currency, pay_currency FROM crypto_orders WHERE order_id = ? AND installation_id = ?")
    .bind(orderId, installationId).first<Record<string, unknown>>();
  if (!row) return json({ error: "Order not found" }, 404);
  return json({ ...row, lifetimeUnlockEligible: row.payment_status === "finished" });
}
export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);
    if (request.method === "POST" && url.pathname === "/api/crypto/create") return createPayment(request, env);
    if (request.method === "POST" && url.pathname === "/api/crypto/webhook") return webhook(request, env);
    if (request.method === "GET" && url.pathname === "/api/crypto/status") return status(request, env);
    if (request.method === "GET" && url.pathname === "/health") return json({ ok: true, service: "chargebattery-crypto-payments" });
    return json({ error: "Not found" }, 404);
  }
};

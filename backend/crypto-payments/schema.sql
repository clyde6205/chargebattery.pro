CREATE TABLE IF NOT EXISTS crypto_orders (
  order_id TEXT PRIMARY KEY,
  installation_id TEXT NOT NULL,
  provider_payment_id TEXT UNIQUE,
  pay_currency TEXT NOT NULL,
  price_amount REAL NOT NULL CHECK (price_amount = 2.99),
  price_currency TEXT NOT NULL DEFAULT 'usd',
  payment_status TEXT NOT NULL DEFAULT 'waiting',
  created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_crypto_orders_installation ON crypto_orders(installation_id);

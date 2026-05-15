CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE accounts (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID NOT NULL,
    name         VARCHAR(100) NOT NULL,
    cash_balance NUMERIC(18,4) NOT NULL DEFAULT 0,
    reserved_cash NUMERIC(18,4) NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE holdings (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID REFERENCES accounts(id) ON DELETE CASCADE,
    ticker     VARCHAR(10) NOT NULL,
    quantity   NUMERIC(18,6) NOT NULL,
    avg_cost   NUMERIC(18,4) NOT NULL,
    UNIQUE(account_id, ticker)
);

CREATE TABLE trades (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id   UUID REFERENCES accounts(id) ON DELETE CASCADE,
    ticker       VARCHAR(10) NOT NULL,
    side         VARCHAR(4) CHECK (side IN ('BUY','SELL')),
    quantity     NUMERIC(18,6) NOT NULL,
    price        NUMERIC(18,4) NOT NULL,
    status       VARCHAR(20) DEFAULT 'PENDING',
    submitted_at TIMESTAMPTZ DEFAULT NOW(),
    settled_at   TIMESTAMPTZ
);

CREATE TABLE pnl_snapshots (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id   UUID REFERENCES accounts(id) ON DELETE CASCADE,
    total_value  NUMERIC(18,4) NOT NULL,
    total_pnl    NUMERIC(18,4) NOT NULL,
    snapshot_date DATE NOT NULL,
    created_at   TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE(account_id, snapshot_date)
);

CREATE INDEX idx_trades_account ON trades(account_id);
CREATE INDEX idx_holdings_account ON holdings(account_id);
CREATE INDEX idx_pnl_account ON pnl_snapshots(account_id);

CREATE TABLE settlement_records (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trade_id        UUID NOT NULL UNIQUE,
    account_id      UUID NOT NULL,
    ticker          VARCHAR(10) NOT NULL,
    side            VARCHAR(4) NOT NULL,
    quantity        NUMERIC(18,6) NOT NULL,
    price           NUMERIC(18,4) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reserved_amount NUMERIC(18,4),
    created_at      TIMESTAMPTZ DEFAULT NOW(),
    updated_at      TIMESTAMPTZ DEFAULT NOW()
);

-- Seed demo account
INSERT INTO accounts (id, user_id, name, cash_balance)
VALUES (
    'a1111111-1111-1111-1111-111111111111',
    'u1111111-1111-1111-1111-111111111111',
    'Primary Portfolio',
    50000.0000
);

INSERT INTO holdings (account_id, ticker, quantity, avg_cost) VALUES
    ('a1111111-1111-1111-1111-111111111111', 'AAPL', 50.000000, 180.0000),
    ('a1111111-1111-1111-1111-111111111111', 'MSFT', 30.000000, 350.0000),
    ('a1111111-1111-1111-1111-111111111111', 'GOOGL', 10.000000, 140.0000),
    ('a1111111-1111-1111-1111-111111111111', 'JPM', 25.000000, 155.0000),
    ('a1111111-1111-1111-1111-111111111111', 'GS', 15.000000, 380.0000);

INSERT INTO pnl_snapshots (account_id, total_value, total_pnl, snapshot_date) VALUES
    ('a1111111-1111-1111-1111-111111111111', 98500.00, 2500.00, CURRENT_DATE - 7),
    ('a1111111-1111-1111-1111-111111111111', 99200.00, 3200.00, CURRENT_DATE - 6),
    ('a1111111-1111-1111-1111-111111111111', 98800.00, 2800.00, CURRENT_DATE - 5),
    ('a1111111-1111-1111-1111-111111111111', 100100.00, 4100.00, CURRENT_DATE - 4),
    ('a1111111-1111-1111-1111-111111111111', 100800.00, 4800.00, CURRENT_DATE - 3),
    ('a1111111-1111-1111-1111-111111111111', 101200.00, 5200.00, CURRENT_DATE - 2),
    ('a1111111-1111-1111-1111-111111111111', 101800.00, 5800.00, CURRENT_DATE - 1),
    ('a1111111-1111-1111-1111-111111111111', 102400.00, 6400.00, CURRENT_DATE);

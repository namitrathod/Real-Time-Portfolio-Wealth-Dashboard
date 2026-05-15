# API Contracts

## Portfolio Service (8080)

### GET /api/accounts/{id}/summary

```json
{
  "accountId": "uuid",
  "accountName": "Primary Portfolio",
  "cashBalance": 50000.00,
  "holdingsValue": 52400.00,
  "totalValue": 102400.00,
  "totalCost": 48000.00,
  "totalPnl": 6400.00,
  "totalPnlPct": 13.33,
  "holdings": []
}
```

### POST /api/trades

Request:
```json
{
  "accountId": "uuid",
  "ticker": "AAPL",
  "side": "BUY",
  "quantity": 10,
  "price": 213.45
}
```

### GET /api/trades/{accountId}

Returns array of trades with `status`: PENDING | SETTLED | FAILED.

## Market Data (8081)

- `GET /health` — health check
- `WS /ws/prices` — streaming price JSON (see kafka-events.md)

## Audit Service (8083)

### GET /api/audit/logs

Returns last 50 audit events.

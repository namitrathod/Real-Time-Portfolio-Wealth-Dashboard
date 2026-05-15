# Architecture

## Services

| Service | Stack | Port | Responsibility |
|---------|-------|------|----------------|
| portfolio-service | Spring Boot 3, JPA, Kafka | 8080 | Accounts, holdings, trades, P&L valuation |
| market-data-service | Vert.x 4, Kafka | 8081 | Simulated exchange feed, WebSocket broadcast |
| settlement-service | Spring Boot 3, Saga | 8082 | Trade settlement orchestration |
| audit-service | Spring Boot 3, MongoDB | 8083 | Async audit log persistence |

## Data Flow

### Live Prices
1. `PriceFeedVerticle` emits ticks every 1s on Vert.x event loop
2. Publishes to Kafka `price.updates` and Vert.x event bus `price.feed`
3. `WebSocketBroadcastVerticle` fans out to connected browsers
4. `portfolio-service` updates in-memory `PriceCache` for REST valuation

### Trade Settlement
1. User submits trade via React → `POST /api/trades`
2. Portfolio persists `PENDING` trade, publishes `trade.submitted`
3. Settlement saga: reserve → exchange confirm → commit or compensate
4. On success: `trade.confirmed` → portfolio updates holdings/cash
5. On failure: `trade.failed` → portfolio marks trade failed

## Databases

- **PostgreSQL:** accounts, holdings, trades, pnl_snapshots, settlement_records
- **MongoDB:** audit_logs (append-only event store)

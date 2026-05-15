# Real-Time Portfolio & Wealth Dashboard

A full-stack financial platform simulating core Goldman Sachs-style wealth management infrastructure. Built with Java Spring Boot microservices, Vert.X reactive event processing, Kafka-driven settlement, and a React dashboard with live P&L.

> **Resume framing:** Built a real-time wealth management platform with Spring Boot microservices, Vert.X reactive event processing, Kafka-driven settlement, and a React dashboard — simulating portfolio P&L, multi-asset holdings, and transactional trade settlement at scale.

## Architecture

```
React Frontend  ──REST/WebSocket──►  Portfolio (8080) | Market Data (8081) | Settlement (8082) | Audit (8083)
                                           │                    │                    │
                                           └────────────────────┴────────────────────┘
                                                              Kafka
                                           PostgreSQL (positions)    MongoDB (audit)
```

## Quick Start (Docker)

```bash
cp .env.example .env
docker-compose up --build
```

| Service | URL |
|---------|-----|
| Dashboard | http://localhost:3000 |
| Portfolio API | http://localhost:8080 |
| Market Data WS | ws://localhost:8081/ws/prices |
| Audit API | http://localhost:8083/api/audit/logs |

**Demo account ID:** `a1111111-1111-1111-1111-111111111111` (seeded with holdings + $50k cash)

> **Windows note:** If the project folder name contains `&`, use Docker or quote paths when running npm/Maven locally. The frontend `package.json` uses `node ./node_modules/...` scripts to avoid shell issues.

## Local Development

```bash
# Infrastructure only
docker-compose up -d postgres mongo kafka zookeeper

# Backend (separate terminals, Java 17 + Maven)
cd services/market-data-service && mvn exec:java -Dexec.mainClass=com.marketdata.MarketDataApplication
cd services/portfolio-service   && mvn spring-boot:run
cd services/settlement-service  && mvn spring-boot:run
cd services/audit-service       && mvn spring-boot:run

# Frontend
cd frontend && npm install && npm start
```

## Kafka Topics

| Topic | Producer | Consumer |
|-------|----------|----------|
| `trade.submitted` | portfolio | settlement |
| `trade.confirmed` | settlement | portfolio |
| `trade.failed` | settlement | portfolio |
| `price.updates` | market-data | portfolio |
| `audit.events` | settlement | audit |

## API Reference (Portfolio)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/accounts/{id}/summary` | Portfolio value + P&L |
| GET | `/api/accounts/{id}/holdings` | Holdings with live prices |
| POST | `/api/trades` | Submit BUY/SELL |
| GET | `/api/trades/{accountId}` | Trade history |
| GET | `/api/accounts/{id}/pnl/history` | Daily P&L series |

## Settlement Saga

```
BUY: Reserve cash → Exchange confirm → Commit (consume reserve, add holding)
                  └─ fail → Compensate (return cash from reserve)
```

Settlement simulates ~5% exchange failures (`settlement.failure-rate` in `application.yml`).

## Project Structure

See `docs/architecture.md`, `docs/api-contracts.md`, and `docs/kafka-events.md`.

## Resume Bullets

- Designed a real-time wealth management platform with Java Spring Boot microservices, Vert.X Verticles for non-blocking market price feeds via Kafka, saga-pattern settlement, and a React dashboard with live WebSocket P&L — backed by PostgreSQL and MongoDB.
- Implemented a Kafka-driven trade settlement saga (reserve → confirm/compensate) across microservices with full compensation rollback on failure.
- Built reactive market data Verticles in Vert.X that broadcast real-time price updates to WebSocket clients without thread blocking.

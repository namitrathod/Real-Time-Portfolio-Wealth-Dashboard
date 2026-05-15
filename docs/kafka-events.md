# Kafka Event Schemas

## price.updates

```json
{
  "ticker": "AAPL",
  "price": 213.45,
  "change": 1.23,
  "changePct": 0.58,
  "timestamp": "2026-05-15T14:32:00Z"
}
```

## trade.submitted

```json
{
  "tradeId": "uuid",
  "accountId": "uuid",
  "ticker": "AAPL",
  "side": "BUY",
  "quantity": 10,
  "requestedPrice": 213.45,
  "submittedAt": "2026-05-15T14:32:00Z"
}
```

## trade.confirmed

```json
{
  "tradeId": "uuid",
  "accountId": "uuid",
  "ticker": "AAPL",
  "side": "BUY",
  "quantity": 10,
  "price": 213.45
}
```

## trade.failed

```json
{
  "tradeId": "uuid",
  "accountId": "uuid",
  "ticker": "AAPL",
  "side": "BUY",
  "quantity": 10,
  "price": 213.45,
  "reason": "Exchange confirmation failed",
  "reservedAmount": 2134.50
}
```

## audit.events

```json
{
  "eventType": "TRADE_CONFIRMED",
  "tradeId": "uuid",
  "accountId": "uuid",
  "service": "settlement-service",
  "timestamp": "2026-05-15T14:32:05Z",
  "details": { "ticker": "AAPL", "side": "BUY" }
}
```

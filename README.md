# Payment Microservice

A Spring Boot 3 payment microservice with MySQL. It provides payment records and local capture/refund state transitions; no external payment provider is configured.

## Run

```powershell
docker compose up --build
```

## API

Create a payment:

```powershell
curl -X POST http://localhost:8080/api/payments `
  -H "Content-Type: application/json" `
  -H "Idempotency-Key: payment-001" `
  -d '{\"amount\":100.00,\"currency\":\"USD\",\"externalReference\":\"order-123\"}'
```

Capture:

```powershell
curl -X POST http://localhost:8080/api/payments/{id}/capture
```

Partial or full refund:

```powershell
curl -X POST "http://localhost:8080/api/payments/{id}/refund?amount=25.00"
```

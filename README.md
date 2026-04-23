# Shipment API

This service records shipment events from carriers and exposes:
- event history
- current shipment status
- webhook notifications for status changes

It is a straightforward Spring Boot app with JWT auth and tenant isolation by `companyId`.

## Stack

- Java 17
- Spring Boot 2.7
- Spring Security + JWT (single bearer token flow)
- PostgreSQL 12+
- Maven 3.8+

## Local Setup

1) Create the database:

```sql
CREATE DATABASE shipment_api;
```

2) Apply schema:

```bash
psql -U postgres -d shipment_api -f db/schema.sql
```

3) Check config in `src/main/resources/application.yml`:
- `spring.datasource.*`
- `app.jwt.secret`
- `app.rate-limit.per-minute`

## Start the API

```bash
mvn spring-boot:run
```

Default base URL: `http://localhost:8080`

## Run Tests

```bash
mvn test
```

## Auth

Every `/api/**` route expects:

```http
Authorization: Bearer <jwt>
```

Required claims in JWT payload:
- `sub`
- `companyId`

## Main Endpoints

- `POST /api/v1/shipments/{shipmentId}/events`
- `GET /api/v1/shipments/{shipmentId}/events?page=0&size=50`
- `GET /api/v1/shipments/{shipmentId}/status`
- `POST /api/v1/webhooks`
- `DELETE /api/v1/webhooks/{webhookId}`

## Quick Check

Create an event:

```bash
curl -X POST "http://localhost:8080/api/v1/shipments/SHP-123/events" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "eventType": "IN_TRANSIT",
    "timestamp": "2026-04-17T14:30:00Z",
    "location": {
      "latitude": 40.7128,
      "longitude": -74.0060,
      "address": "New York, NY"
    },
    "metadata": {
      "carrier": "RapidFreight",
      "vehicle": "TRUCK-88"
    }
  }'
```

Fetch current status:

```bash
curl "http://localhost:8080/api/v1/shipments/SHP-123/status" \
  -H "Authorization: Bearer <token>"
```

## Notes

- Events are append-only in `shipment_events`.
- Rate limit is per tenant (`companyId`) and returns `429` on breach.
- Webhook calls are async and logged in `webhook_delivery_logs`.

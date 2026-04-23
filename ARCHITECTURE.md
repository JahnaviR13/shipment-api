# Architecture

## Goal

Handle frequent shipment updates from carriers while giving each company:
- current shipment status
- full event timeline
- webhook callbacks on status change

The design keeps things simple: controller -> service -> repository.

## Components

- `web` package: HTTP endpoints and request validation.
- `service` package: business flow (event write, status snapshot, webhook send, rate limit check).
- `repository` package: JPA access to PostgreSQL.
- `security` package: JWT parsing and tenant context extraction from `companyId`.
- `db/schema.sql`: table definitions, indexes, partition setup, immutability trigger.

## Request Lifecycle

1. Request hits `/api/**` with bearer token.
2. `JwtAuthFilter` parses token and sets tenant context.
3. `RateLimitInterceptor` increments minute window counter for that tenant.
4. Controller forwards to service using tenant id.
5. Service writes event, updates shipment snapshot, triggers webhook dispatch.

## Data Model Choices

- `shipment_events` is append-only and partitioned by `event_timestamp`.
- `shipments` holds latest state for fast status lookup.
- `webhooks` stores active webhook destinations by tenant.
- `webhook_delivery_logs` keeps success/failure records per delivery attempt.
- `api_rate_limits` tracks per-minute counters per tenant.

## Tenant Isolation

- Every tenant-owned table has `company_id`.
- Reads and writes are always filtered by `company_id`.
- If a shipment or webhook is missing for that tenant, API returns `404`.

## Throughput and Query Strategy

- Hot query path: event history by `(company_id, shipment_id, event_timestamp DESC)`.
- JSONB fields (`location`, `metadata`) keep event payload flexible.
- Time partitions keep event table manageable for archive/cleanup operations.

## Security Notes

- JWT is intentionally simple (no OAuth flow in this project).
- Required claims: `sub`, `companyId`.
- Missing/invalid token leads to `401`.
- Rate limit breaches return `429`.

# API Design

This file is the contract for the `shipment-api` service.

## OpenAPI 3.0 Specification

```yaml
openapi: 3.0.3
info:
  title: shipment-api
  version: 1.0.0
  description: Shipment tracking API with multi-tenant isolation and webhook notifications.
servers:
  - url: http://localhost:8080
security:
  - bearerAuth: []
tags:
  - name: Shipments
  - name: Webhooks
paths:
  /api/v1/shipments/{shipmentId}/events:
    post:
      tags: [Shipments]
      summary: Record a shipment event
      operationId: createShipmentEvent
      parameters:
        - name: shipmentId
          in: path
          required: true
          schema:
            type: string
          example: SHP-12345
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateShipmentEventRequest'
            examples:
              inTransit:
                value:
                  eventType: IN_TRANSIT
                  timestamp: 2026-04-17T14:30:00Z
                  location:
                    latitude: 40.7128
                    longitude: -74.0060
                    address: New York, NY
                  metadata:
                    carrier: RapidFreight
                    vehicle: TRUCK-88
      responses:
        '201':
          description: Event created
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ShipmentEventResponse'
        '400':
          $ref: '#/components/responses/BadRequest'
        '401':
          $ref: '#/components/responses/Unauthorized'
        '404':
          $ref: '#/components/responses/NotFound'
        '429':
          $ref: '#/components/responses/TooManyRequests'
        '500':
          $ref: '#/components/responses/InternalError'
    get:
      tags: [Shipments]
      summary: Get shipment event history
      operationId: listShipmentEvents
      parameters:
        - name: shipmentId
          in: path
          required: true
          schema:
            type: string
        - name: page
          in: query
          schema:
            type: integer
            minimum: 0
            default: 0
        - name: size
          in: query
          schema:
            type: integer
            minimum: 1
            maximum: 200
            default: 50
      responses:
        '200':
          description: Paginated events
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ShipmentEventsPage'
        '401':
          $ref: '#/components/responses/Unauthorized'
        '429':
          $ref: '#/components/responses/TooManyRequests'
        '500':
          $ref: '#/components/responses/InternalError'
  /api/v1/shipments/{shipmentId}/status:
    get:
      tags: [Shipments]
      summary: Get current shipment status snapshot
      operationId: getShipmentStatus
      parameters:
        - name: shipmentId
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: Current status
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ShipmentStatusResponse'
        '401':
          $ref: '#/components/responses/Unauthorized'
        '404':
          $ref: '#/components/responses/NotFound'
        '429':
          $ref: '#/components/responses/TooManyRequests'
        '500':
          $ref: '#/components/responses/InternalError'
  /api/v1/webhooks:
    post:
      tags: [Webhooks]
      summary: Register webhook endpoint
      operationId: registerWebhook
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateWebhookRequest'
      responses:
        '201':
          description: Webhook registered
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/WebhookResponse'
        '400':
          $ref: '#/components/responses/BadRequest'
        '401':
          $ref: '#/components/responses/Unauthorized'
        '429':
          $ref: '#/components/responses/TooManyRequests'
        '500':
          $ref: '#/components/responses/InternalError'
  /api/v1/webhooks/{webhookId}:
    delete:
      tags: [Webhooks]
      summary: Disable webhook endpoint
      operationId: deleteWebhook
      parameters:
        - name: webhookId
          in: path
          required: true
          schema:
            type: string
            format: uuid
      responses:
        '204':
          description: Webhook disabled
        '401':
          $ref: '#/components/responses/Unauthorized'
        '404':
          $ref: '#/components/responses/NotFound'
        '429':
          $ref: '#/components/responses/TooManyRequests'
        '500':
          $ref: '#/components/responses/InternalError'
components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
  schemas:
    CreateShipmentEventRequest:
      type: object
      required:
        - eventType
        - timestamp
        - location
      properties:
        eventType:
          type: string
          enum: [PICKUP, IN_TRANSIT, DELIVERED]
        timestamp:
          type: string
          format: date-time
        location:
          type: object
          required: [latitude, longitude, address]
          properties:
            latitude:
              type: number
              minimum: -90
              maximum: 90
            longitude:
              type: number
              minimum: -180
              maximum: 180
            address:
              type: string
              minLength: 1
        metadata:
          type: object
          additionalProperties: true
    ShipmentEventResponse:
      type: object
      properties:
        eventId:
          type: string
          format: uuid
        shipmentId:
          type: string
        eventType:
          type: string
        timestamp:
          type: string
          format: date-time
    ShipmentStatusResponse:
      type: object
      properties:
        shipmentId:
          type: string
        status:
          type: string
        latestLocation:
          type: string
          description: JSON string snapshot of location
        eta:
          type: string
          format: date-time
          nullable: true
        condition:
          type: string
          nullable: true
    ShipmentEventsPage:
      type: object
      properties:
        content:
          type: array
          items:
            $ref: '#/components/schemas/ShipmentEventResponse'
        number:
          type: integer
        size:
          type: integer
        totalElements:
          type: integer
        totalPages:
          type: integer
    CreateWebhookRequest:
      type: object
      required:
        - targetUrl
      properties:
        targetUrl:
          type: string
          example: https://client-system.example.com/hooks/shipment
        secret:
          type: string
          nullable: true
    WebhookResponse:
      type: object
      properties:
        webhookId:
          type: string
          format: uuid
        targetUrl:
          type: string
        active:
          type: boolean
    ErrorResponse:
      type: object
      properties:
        code:
          type: string
        message:
          type: string
        timestamp:
          type: string
          format: date-time
  responses:
    BadRequest:
      description: Request validation failed
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/ErrorResponse'
    Unauthorized:
      description: Missing or invalid bearer token
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/ErrorResponse'
    NotFound:
      description: Shipment or webhook not found
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/ErrorResponse'
    TooManyRequests:
      description: Rate limit exceeded for this tenant
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/ErrorResponse'
    InternalError:
      description: Unexpected server error
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/ErrorResponse'
```

## Endpoint Examples

### Create event

`POST /api/v1/shipments/SHP-12345/events`

Request:

```json
{
  "eventType": "IN_TRANSIT",
  "timestamp": "2026-04-17T14:30:00Z",
  "location": {
    "latitude": 40.7128,
    "longitude": -74.0060,
    "address": "New York, NY"
  },
  "metadata": {
    "carrier": "RapidFreight",
    "vehicle": "TRUCK-88",
    "eta": "2026-04-17T16:30:00Z"
  }
}
```

Response `201`:

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "shipmentId": "SHP-12345",
  "eventType": "IN_TRANSIT",
  "timestamp": "2026-04-17T14:30:00Z"
}
```

### List events

`GET /api/v1/shipments/SHP-12345/events?page=0&size=50`

### Get status

`GET /api/v1/shipments/SHP-12345/status`

Response `200`:

```json
{
  "shipmentId": "SHP-12345",
  "status": "IN_TRANSIT",
  "latestLocation": "{\"address\":\"New York, NY\"}",
  "eta": "2026-04-17T16:30:00Z",
  "condition": "GOOD"
}
```

### Register webhook

`POST /api/v1/webhooks`

Request:

```json
{
  "targetUrl": "https://client-system.example.com/hooks/shipment",
  "secret": "top-secret"
}
```

Response `201`:

```json
{
  "webhookId": "f5c0d01a-f6df-4f84-8a9d-627b6e793f3c",
  "targetUrl": "https://client-system.example.com/hooks/shipment",
  "active": true
}
```

### Delete webhook

`DELETE /api/v1/webhooks/{webhookId}`

Response `204` with empty body.

## Error Codes

- `400` invalid payload or failed validation
- `401` missing/invalid JWT, missing claims
- `404` shipment/webhook not found for tenant
- `429` tenant crossed per-minute request limit
- `500` unhandled server-side failure

## JWT Authentication Flow

```mermaid
flowchart TD
    clientSystem[ClientSystem] -->|AuthorizationBearerJWT| jwtFilter[JwtAuthFilter]
    jwtFilter --> tokenService[JwtTokenService]
    tokenService -->|sub_and_companyId| tenantContext[SecurityContext]
    tenantContext --> rateCheck[RateLimitInterceptor]
    rateCheck --> apiLayer[ControllerLayer]
```

## Rate Limiting

- Strategy: DB-backed counter per `companyId` per minute.
- Default limit: `1000 requests/minute/company`.
- Storage table: `api_rate_limits`.
- On limit breach API returns `429` and error code `RATE_LIMITED`.

## Validation Rules

- `eventType` must be `PICKUP`, `IN_TRANSIT`, or `DELIVERED`.
- `timestamp` must be ISO-8601 date-time.
- `location.latitude` range is `-90..90`.
- `location.longitude` range is `-180..180`.
- `location.address` must be non-empty.
- `targetUrl` must begin with `http://` or `https://`.

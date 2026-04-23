CREATE TABLE IF NOT EXISTS shipments (
    id BIGSERIAL PRIMARY KEY,
    shipment_id VARCHAR(64) NOT NULL,
    company_id VARCHAR(64) NOT NULL,
    current_status VARCHAR(32) NOT NULL,
    carrier VARCHAR(100),
    condition_text VARCHAR(64),
    eta TIMESTAMPTZ,
    latest_location TEXT,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_shipments_tenant_shipment UNIQUE (company_id, shipment_id)
);

CREATE TABLE IF NOT EXISTS shipment_events (
    event_id UUID NOT NULL,
    id BIGSERIAL NOT NULL,
    shipment_id VARCHAR(64) NOT NULL,
    company_id VARCHAR(64) NOT NULL,
    event_timestamp TIMESTAMPTZ NOT NULL,
    event_type VARCHAR(32) NOT NULL,
    metadata TEXT,
    location TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_event_id_ts UNIQUE (event_id, event_timestamp),
    PRIMARY KEY (id, event_timestamp)
) PARTITION BY RANGE (event_timestamp);

CREATE TABLE IF NOT EXISTS shipment_events_2026_q2
    PARTITION OF shipment_events
    FOR VALUES FROM ('2026-04-01') TO ('2026-07-01');

CREATE TABLE IF NOT EXISTS webhooks (
    id BIGSERIAL PRIMARY KEY,
    target_url VARCHAR(1024) NOT NULL,
    company_id VARCHAR(64) NOT NULL,
    webhook_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    secret VARCHAR(255),
    CONSTRAINT uk_webhook_id UNIQUE (webhook_id)
);

CREATE TABLE IF NOT EXISTS webhook_delivery_logs (
    id BIGSERIAL PRIMARY KEY,
    company_id VARCHAR(64) NOT NULL,
    webhook_id UUID NOT NULL,
    event_id UUID NOT NULL,
    shipment_id VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    response_code INT,
    response_body TEXT
);

CREATE TABLE IF NOT EXISTS api_rate_limits (
    id BIGSERIAL PRIMARY KEY,
    window_start TIMESTAMPTZ NOT NULL,
    company_id VARCHAR(64) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    request_count INT NOT NULL DEFAULT 0,
    CONSTRAINT uk_rate_window UNIQUE (company_id, window_start)
);

CREATE INDEX IF NOT EXISTS idx_events_tenant_shipment_time
    ON shipment_events (company_id, shipment_id, event_timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_shipments_tenant_status
    ON shipments (company_id, current_status);
CREATE INDEX IF NOT EXISTS idx_webhooks_tenant_active
    ON webhooks (company_id, active);
CREATE INDEX IF NOT EXISTS idx_logs_tenant_event
    ON webhook_delivery_logs (company_id, event_id);

CREATE OR REPLACE FUNCTION deny_event_changes() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'shipment_events is immutable';
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS tr_no_event_updates ON shipment_events;
CREATE TRIGGER tr_no_event_updates
    BEFORE UPDATE OR DELETE ON shipment_events
    FOR EACH ROW
EXECUTE FUNCTION deny_event_changes();

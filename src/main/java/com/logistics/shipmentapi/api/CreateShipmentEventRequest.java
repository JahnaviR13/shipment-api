package com.logistics.shipmentapi.api;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.Map;

public class CreateShipmentEventRequest {
    @NotBlank
    private String eventType;
    @NotNull
    private OffsetDateTime timestamp;
    @NotNull @Valid
    private LocationPayload location;
    private Map<String, Object> metadata;

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }
    public LocationPayload getLocation() { return location; }
    public void setLocation(LocationPayload location) { this.location = location; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}

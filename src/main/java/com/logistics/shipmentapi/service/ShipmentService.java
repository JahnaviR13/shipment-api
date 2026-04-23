package com.logistics.shipmentapi.service;

import com.logistics.shipmentapi.api.CreateShipmentEventRequest;
import com.logistics.shipmentapi.api.ShipmentEventResponse;
import com.logistics.shipmentapi.api.ShipmentStatusResponse;
import com.logistics.shipmentapi.domain.Shipment;
import com.logistics.shipmentapi.domain.ShipmentEvent;
import com.logistics.shipmentapi.domain.ShipmentState;
import com.logistics.shipmentapi.error.DomainException;
import com.logistics.shipmentapi.repository.ShipmentEventRepository;
import com.logistics.shipmentapi.repository.ShipmentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class ShipmentService {
    private final ShipmentRepository shipmentRepository;
    private final ShipmentEventRepository shipmentEventRepository;
    private final WebhookService webhookService;
    private final ObjectMapper objectMapper;

    public ShipmentService(ShipmentRepository shipmentRepository,
                           ShipmentEventRepository shipmentEventRepository,
                           WebhookService webhookService,
                           ObjectMapper objectMapper) {
        this.shipmentRepository = shipmentRepository;
        this.shipmentEventRepository = shipmentEventRepository;
        this.webhookService = webhookService;
        this.objectMapper = objectMapper;
    }

    public ShipmentEventResponse addEvent(String companyId, String shipmentId, CreateShipmentEventRequest request) {
        ShipmentState state = parseEventType(request.getEventType());
        Shipment shipment = getOrCreateShipment(companyId, shipmentId);

        ShipmentEvent event = buildEvent(companyId, shipmentId, request, state);
        shipmentEventRepository.save(event);

        updateCurrentShipmentSnapshot(shipment, request.getMetadata(), event);
        shipmentRepository.save(shipment);

        webhookService.notifyWebhookTargets(companyId, event);
        return new ShipmentEventResponse(event.getEventId(), event.getShipmentId(), event.getEventType().name(), event.getEventTimestamp());
    }

    public Page<ShipmentEventResponse> getEvents(String companyId, String shipmentId, Pageable pageable) {
        return shipmentEventRepository.findByCompanyIdAndShipmentIdOrderByEventTimestampDesc(companyId, shipmentId, pageable)
                .map(it -> new ShipmentEventResponse(it.getEventId(), it.getShipmentId(), it.getEventType().name(), it.getEventTimestamp()));
    }

    public ShipmentStatusResponse getStatus(String companyId, String shipmentId) {
        Shipment shipment = shipmentRepository.findByCompanyIdAndShipmentId(companyId, shipmentId)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "SHIPMENT_NOT_FOUND", "Shipment not found"));
        return new ShipmentStatusResponse(shipment.getShipmentId(), shipment.getCurrentStatus().name(), shipment.getLatestLocation(), shipment.getEta(), shipment.getCondition());
    }

    private ShipmentEvent buildEvent(String companyId, String shipmentId, CreateShipmentEventRequest request, ShipmentState state) {
        ShipmentEvent event = new ShipmentEvent();
        event.setEventId(UUID.randomUUID());
        event.setCompanyId(companyId);
        event.setShipmentId(shipmentId);
        event.setEventType(state);
        event.setEventTimestamp(request.getTimestamp());
        event.setLocation(toJson(request.getLocation()));
        event.setMetadata(toJson(request.getMetadata()));
        event.setCreatedAt(OffsetDateTime.now());
        return event;
    }

    private void updateCurrentShipmentSnapshot(Shipment shipment, Map<String, Object> metadata, ShipmentEvent event) {
        shipment.setCurrentStatus(event.getEventType());
        shipment.setLatestLocation(event.getLocation());
        shipment.setEta(readEta(metadata));
        shipment.setCondition(readCondition(metadata));
        readCarrier(metadata).ifPresent(shipment::setCarrier);
    }

    private ShipmentState parseEventType(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "INVALID_EVENT_TYPE", "eventType is required");
        }
        try {
            return ShipmentState.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "INVALID_EVENT_TYPE", "eventType must be PICKUP, IN_TRANSIT or DELIVERED");
        }
    }

    private Shipment getOrCreateShipment(String companyId, String shipmentId) {
        Optional<Shipment> existing = shipmentRepository.findByCompanyIdAndShipmentId(companyId, shipmentId);
        if (existing.isPresent()) {
            return existing.get();
        }
        Shipment shipment = new Shipment();
        shipment.setCompanyId(companyId);
        shipment.setShipmentId(shipmentId);
        shipment.setCurrentStatus(ShipmentState.PICKUP);
        return shipment;
    }

    private String toJson(Object value) {
        if (value == null) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "INVALID_JSON", "Could not serialize payload");
        }
    }

    private OffsetDateTime readEta(Map<String, Object> metadata) {
        if (metadata == null || metadata.get("eta") == null) {
            return null;
        }
        try {
            return OffsetDateTime.parse(metadata.get("eta").toString());
        } catch (Exception ex) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "INVALID_ETA", "metadata.eta must be ISO date time");
        }
    }

    private String readCondition(Map<String, Object> metadata) {
        if (metadata == null || metadata.get("condition") == null) {
            return null;
        }
        return metadata.get("condition").toString();
    }

    private Optional<String> readCarrier(Map<String, Object> metadata) {
        if (metadata == null || metadata.get("carrier") == null) {
            return Optional.empty();
        }
        return Optional.of(metadata.get("carrier").toString());
    }
}

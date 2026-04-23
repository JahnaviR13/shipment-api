package com.logistics.shipmentapi.service;

import com.logistics.shipmentapi.api.CreateShipmentEventRequest;
import com.logistics.shipmentapi.api.LocationPayload;
import com.logistics.shipmentapi.domain.Shipment;
import com.logistics.shipmentapi.domain.ShipmentEvent;
import com.logistics.shipmentapi.domain.ShipmentState;
import com.logistics.shipmentapi.repository.ShipmentEventRepository;
import com.logistics.shipmentapi.repository.ShipmentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ShipmentServiceTest {

    @Test
    void addEvent_updatesShipmentState() {
        ShipmentRepository shipmentRepository = mock(ShipmentRepository.class);
        ShipmentEventRepository eventRepository = mock(ShipmentEventRepository.class);
        WebhookService webhookService = mock(WebhookService.class);
        ShipmentService service = new ShipmentService(shipmentRepository, eventRepository, webhookService, new ObjectMapper());

        Shipment shipment = new Shipment();
        shipment.setCompanyId("northstar");
        shipment.setShipmentId("SHP-1");
        shipment.setCurrentStatus(ShipmentState.PICKUP);
        when(shipmentRepository.findByCompanyIdAndShipmentId("northstar", "SHP-1")).thenReturn(Optional.of(shipment));

        CreateShipmentEventRequest request = new CreateShipmentEventRequest();
        request.setEventType("DELIVERED");
        request.setTimestamp(OffsetDateTime.now());
        LocationPayload location = new LocationPayload();
        location.setLatitude(1.0);
        location.setLongitude(2.0);
        location.setAddress("Address");
        request.setLocation(location);

        service.addEvent("northstar", "SHP-1", request);

        assertEquals(ShipmentState.DELIVERED, shipment.getCurrentStatus());
        verify(eventRepository, times(1)).save(any(ShipmentEvent.class));
    }
}

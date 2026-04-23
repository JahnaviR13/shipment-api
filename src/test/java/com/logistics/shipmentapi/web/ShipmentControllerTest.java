package com.logistics.shipmentapi.web;

import com.logistics.shipmentapi.api.CreateShipmentEventRequest;
import com.logistics.shipmentapi.api.LocationPayload;
import com.logistics.shipmentapi.api.ShipmentEventResponse;
import com.logistics.shipmentapi.api.ShipmentStatusResponse;
import com.logistics.shipmentapi.error.GlobalApiExceptionHandler;
import com.logistics.shipmentapi.security.TenantPrincipal;
import com.logistics.shipmentapi.service.ShipmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ShipmentControllerTest {
    private MockMvc mockMvc;
    private ShipmentService shipmentService;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        shipmentService = mock(ShipmentService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ShipmentController(shipmentService))
                .setControllerAdvice(new GlobalApiExceptionHandler())
                .build();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new TenantPrincipal("user-1", "northstar"), null, List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getStatus_ok() throws Exception {
        when(shipmentService.getStatus("northstar", "SHP-1"))
                .thenReturn(new ShipmentStatusResponse("SHP-1", "IN_TRANSIT", "{}", null, null));
        mockMvc.perform(get("/api/v1/shipments/SHP-1/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shipmentId").value("SHP-1"));
    }

    @Test
    void addEvent_created() throws Exception {
        CreateShipmentEventRequest request = new CreateShipmentEventRequest();
        request.setEventType("IN_TRANSIT");
        request.setTimestamp(OffsetDateTime.parse("2026-04-17T14:30:00Z"));
        LocationPayload location = new LocationPayload();
        location.setLatitude(40.7);
        location.setLongitude(-74.0);
        location.setAddress("NY");
        request.setLocation(location);

        when(shipmentService.addEvent(eq("northstar"), eq("SHP-1"), any(CreateShipmentEventRequest.class)))
                .thenReturn(new ShipmentEventResponse(UUID.randomUUID(), "SHP-1", "IN_TRANSIT", request.getTimestamp()));

        mockMvc.perform(post("/api/v1/shipments/SHP-1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventType").value("IN_TRANSIT"));
    }
}

package com.logistics.shipmentapi.web;

import com.logistics.shipmentapi.api.CreateShipmentEventRequest;
import com.logistics.shipmentapi.api.ShipmentEventResponse;
import com.logistics.shipmentapi.api.ShipmentStatusResponse;
import com.logistics.shipmentapi.security.AuthContext;
import com.logistics.shipmentapi.service.ShipmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@Validated
@RequestMapping("/api/v1/shipments")
public class ShipmentController {
    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @PostMapping("/{shipmentId}/events")
    @ResponseStatus(HttpStatus.CREATED)
    public ShipmentEventResponse addEvent(@PathVariable String shipmentId, @Valid @RequestBody CreateShipmentEventRequest request) {
        return shipmentService.addEvent(AuthContext.companyId(), shipmentId, request);
    }

    @GetMapping("/{shipmentId}/events")
    public Page<ShipmentEventResponse> getEvents(@PathVariable String shipmentId,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "50") int size) {
        int pageNumber = Math.max(page, 0);
        int pageSize = Math.min(Math.max(size, 1), 200);
        return shipmentService.getEvents(AuthContext.companyId(), shipmentId, PageRequest.of(pageNumber, pageSize));
    }

    @GetMapping("/{shipmentId}/status")
    public ShipmentStatusResponse getStatus(@PathVariable String shipmentId) {
        return shipmentService.getStatus(AuthContext.companyId(), shipmentId);
    }
}

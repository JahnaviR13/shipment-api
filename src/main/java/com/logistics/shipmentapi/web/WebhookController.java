package com.logistics.shipmentapi.web;

import com.logistics.shipmentapi.api.CreateWebhookRequest;
import com.logistics.shipmentapi.api.WebhookResponse;
import com.logistics.shipmentapi.security.AuthContext;
import com.logistics.shipmentapi.service.WebhookService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/webhooks")
public class WebhookController {
    private final WebhookService webhookService;

    public WebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WebhookResponse create(@Valid @RequestBody CreateWebhookRequest request) {
        return webhookService.register(AuthContext.companyId(), request);
    }

    @DeleteMapping("/{webhookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID webhookId) {
        webhookService.unregister(AuthContext.companyId(), webhookId);
    }
}

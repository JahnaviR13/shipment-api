package com.logistics.shipmentapi.service;

import com.logistics.shipmentapi.api.CreateWebhookRequest;
import com.logistics.shipmentapi.api.WebhookResponse;
import com.logistics.shipmentapi.domain.ShipmentEvent;
import com.logistics.shipmentapi.domain.Webhook;
import com.logistics.shipmentapi.domain.WebhookDeliveryLog;
import com.logistics.shipmentapi.error.DomainException;
import com.logistics.shipmentapi.repository.WebhookDeliveryLogRepository;
import com.logistics.shipmentapi.repository.WebhookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.UUID;

@Service
public class WebhookService {
    private final WebhookRepository webhookRepository;
    private final WebhookDeliveryLogRepository deliveryLogRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public WebhookService(WebhookRepository webhookRepository, WebhookDeliveryLogRepository deliveryLogRepository) {
        this.webhookRepository = webhookRepository;
        this.deliveryLogRepository = deliveryLogRepository;
    }

    public WebhookResponse register(String companyId, CreateWebhookRequest request) {
        Webhook webhook = new Webhook();
        webhook.setWebhookId(UUID.randomUUID());
        webhook.setCompanyId(companyId);
        webhook.setTargetUrl(request.getTargetUrl());
        webhook.setSecret(request.getSecret());
        webhook.setActive(true);
        webhook.setCreatedAt(OffsetDateTime.now());
        webhookRepository.save(webhook);
        return new WebhookResponse(webhook.getWebhookId(), webhook.getTargetUrl(), webhook.isActive());
    }

    public void unregister(String companyId, UUID webhookId) {
        Webhook webhook = webhookRepository.findByWebhookIdAndCompanyId(webhookId, companyId)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "WEBHOOK_NOT_FOUND", "Webhook not found"));
        webhook.setActive(false);
        webhookRepository.save(webhook);
    }

    @Async
    public void notifyWebhookTargets(String companyId, ShipmentEvent event) {
        List<Webhook> hooks = webhookRepository.findByCompanyIdAndActiveTrue(companyId);
        if (hooks.isEmpty()) {
            return;
        }

        LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
        payload.put("eventId", event.getEventId());
        payload.put("shipmentId", event.getShipmentId());
        payload.put("eventType", event.getEventType().name());
        payload.put("timestamp", event.getEventTimestamp());
        payload.put("companyId", companyId);

        for (Webhook hook : hooks) {
            try {
                ResponseEntity<String> response = restTemplate.postForEntity(hook.getTargetUrl(), payload, String.class);
                deliveryLogRepository.save(WebhookDeliveryLog.of(hook.getWebhookId(), companyId, event.getShipmentId(), event.getEventId(), "SUCCESS", response.getStatusCodeValue(), response.getBody()));
            } catch (Exception ex) {
                deliveryLogRepository.save(WebhookDeliveryLog.of(hook.getWebhookId(), companyId, event.getShipmentId(), event.getEventId(), "FAILED", null, ex.getMessage()));
            }
        }
    }
}

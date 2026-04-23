package com.logistics.shipmentapi.domain;

import javax.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "webhook_delivery_logs")
public class WebhookDeliveryLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "webhook_id", nullable = false)
    private UUID webhookId;
    @Column(name = "company_id", nullable = false, length = 64)
    private String companyId;
    @Column(name = "shipment_id", nullable = false, length = 64)
    private String shipmentId;
    @Column(name = "event_id", nullable = false)
    private UUID eventId;
    @Column(name = "status", nullable = false, length = 32)
    private String status;
    @Column(name = "response_code")
    private Integer responseCode;
    @Column(name = "response_body")
    private String responseBody;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public static WebhookDeliveryLog of(UUID webhookId, String companyId, String shipmentId, UUID eventId, String status, Integer responseCode, String responseBody) {
        WebhookDeliveryLog log = new WebhookDeliveryLog();
        log.webhookId = webhookId;
        log.companyId = companyId;
        log.shipmentId = shipmentId;
        log.eventId = eventId;
        log.status = status;
        log.responseCode = responseCode;
        log.responseBody = responseBody;
        log.createdAt = OffsetDateTime.now();
        return log;
    }
}

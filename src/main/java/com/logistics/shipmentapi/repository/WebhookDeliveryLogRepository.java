package com.logistics.shipmentapi.repository;

import com.logistics.shipmentapi.domain.WebhookDeliveryLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookDeliveryLogRepository extends JpaRepository<WebhookDeliveryLog, Long> {
}

package com.logistics.shipmentapi.repository;

import com.logistics.shipmentapi.domain.Webhook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WebhookRepository extends JpaRepository<Webhook, Long> {
    List<Webhook> findByCompanyIdAndActiveTrue(String companyId);
    Optional<Webhook> findByWebhookIdAndCompanyId(UUID webhookId, String companyId);
}

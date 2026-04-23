package com.logistics.shipmentapi.domain;

import javax.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "shipments", uniqueConstraints = @UniqueConstraint(name = "uk_shipments_tenant_shipment", columnNames = {"company_id", "shipment_id"}))
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false, length = 64)
    private String companyId;

    @Column(name = "shipment_id", nullable = false, length = 64)
    private String shipmentId;

    @Column(name = "carrier", length = 100)
    private String carrier;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_status", nullable = false, length = 32)
    private ShipmentState currentStatus;

    @Column(name = "latest_location", columnDefinition = "TEXT")
    private String latestLocation;

    @Column(name = "eta")
    private OffsetDateTime eta;

    @Column(name = "condition_text", length = 64)
    private String condition;

    public Long getId() { return id; }
    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getShipmentId() { return shipmentId; }
    public void setShipmentId(String shipmentId) { this.shipmentId = shipmentId; }
    public String getCarrier() { return carrier; }
    public void setCarrier(String carrier) { this.carrier = carrier; }
    public ShipmentState getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(ShipmentState currentStatus) { this.currentStatus = currentStatus; }
    public String getLatestLocation() { return latestLocation; }
    public void setLatestLocation(String latestLocation) { this.latestLocation = latestLocation; }
    public OffsetDateTime getEta() { return eta; }
    public void setEta(OffsetDateTime eta) { this.eta = eta; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
}

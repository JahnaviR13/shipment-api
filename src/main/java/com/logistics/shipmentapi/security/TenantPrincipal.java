package com.logistics.shipmentapi.security;

public class TenantPrincipal {
    private final String userId;
    private final String companyId;

    public TenantPrincipal(String userId, String companyId) {
        this.userId = userId;
        this.companyId = companyId;
    }

    public String getUserId() { return userId; }
    public String getCompanyId() { return companyId; }
}

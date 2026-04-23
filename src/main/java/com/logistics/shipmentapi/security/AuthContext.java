package com.logistics.shipmentapi.security;

import com.logistics.shipmentapi.error.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthContext {
    private AuthContext() {}

    public static String companyId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof TenantPrincipal)) {
            throw new DomainException(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED", "Valid bearer token is required");
        }
        return ((TenantPrincipal) auth.getPrincipal()).getCompanyId();
    }
}

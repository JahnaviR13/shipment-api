package com.logistics.shipmentapi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class JwtTokenService {
    private final byte[] key;

    public JwtTokenService(@Value("${app.jwt.secret}") String secret) {
        this.key = secret.getBytes(StandardCharsets.UTF_8);
    }

    public TenantPrincipal parseToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(key))
                .build()
                .parseClaimsJws(token)
                .getBody();
        String sub = claims.getSubject();
        String companyId = claims.get("companyId", String.class);
        if (sub == null || sub.isBlank() || companyId == null || companyId.isBlank()) {
            throw new IllegalArgumentException("Token must contain sub and companyId");
        }
        return new TenantPrincipal(sub, companyId);
    }
}

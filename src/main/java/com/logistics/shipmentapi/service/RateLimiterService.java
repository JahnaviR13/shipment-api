package com.logistics.shipmentapi.service;

import com.logistics.shipmentapi.error.DomainException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
public class RateLimiterService {
    private final JdbcTemplate jdbcTemplate;
    private final int perMinute;

    public RateLimiterService(JdbcTemplate jdbcTemplate, @Value("${app.rate-limit.per-minute}") int perMinute) {
        this.jdbcTemplate = jdbcTemplate;
        this.perMinute = perMinute;
    }

    public void check(String companyId) {
        OffsetDateTime window = OffsetDateTime.now(ZoneOffset.UTC).withSecond(0).withNano(0);
        jdbcTemplate.update("INSERT INTO api_rate_limits (company_id, window_start, request_count, updated_at) VALUES (?, ?, 0, now()) ON CONFLICT (company_id, window_start) DO NOTHING",
                companyId, Timestamp.from(window.toInstant()));
        int updated = jdbcTemplate.update("UPDATE api_rate_limits SET request_count = request_count + 1, updated_at = now() WHERE company_id = ? AND window_start = ? AND request_count < ?",
                companyId, Timestamp.from(window.toInstant()), perMinute);
        if (updated == 0) {
            throw new DomainException(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMITED", "Rate limit exceeded");
        }
    }
}

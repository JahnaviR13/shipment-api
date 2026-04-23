package com.logistics.shipmentapi.service;

import com.logistics.shipmentapi.error.DomainException;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class RateLimiterServiceTest {

    @Test
    void throwsWhenLimitIsExceeded() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.update(startsWith("INSERT"), any(), any())).thenReturn(1);
        when(jdbcTemplate.update(startsWith("UPDATE"), anyString(), any(), anyInt())).thenReturn(0);
        RateLimiterService service = new RateLimiterService(jdbcTemplate, 1000);
        assertThrows(DomainException.class, () -> service.check("northstar"));
    }
}

package com.example.claims.metrics;

import com.example.claims.metrics.dto.MetricsResponse;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasRole('OFFICER')")
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/api/staff/metrics")
    public MetricsResponse getMetrics(@AuthenticationPrincipal Jwt jwt) {
        return metricsService.getMetrics(UUID.fromString(jwt.getSubject()));
    }
}

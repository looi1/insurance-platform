package com.example.claims.metrics;

import com.example.claims.metrics.dto.MetricsResponse;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MetricsService {

    private final MetricsRepository metricsRepository;

    public MetricsService(MetricsRepository metricsRepository) {
        this.metricsRepository = metricsRepository;
    }

    @Transactional(readOnly = true)
    public MetricsResponse getMetrics(UUID officerId) {
        return metricsRepository.countTasks(officerId);
    }
}

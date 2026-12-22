package com.example.claims.metrics;

import com.example.claims.metrics.dto.MetricsResponse;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Plain SQL, so all five counts come from one query. */
@Repository
public class MetricsRepository {

    private final JdbcClient jdbcClient;

    public MetricsRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public MetricsResponse countTasks(UUID officerId) {
        return jdbcClient.sql("""
                        SELECT COUNT(*) FILTER (WHERE stage = 'OPEN') AS open_tasks,
                               COUNT(*) FILTER (WHERE stage = 'PENDING') AS pending_tasks,
                               COUNT(*) FILTER (WHERE stage = 'PENDING' AND officer_id = :officerId) AS my_pending_tasks,
                               COUNT(*) FILTER (WHERE stage = 'COMPLETED') AS completed_tasks,
                               COUNT(*) FILTER (WHERE stage = 'COMPLETED' AND officer_id = :officerId) AS my_completed_tasks
                        FROM (SELECT s.officer_id,
                                     CASE WHEN c.status = 'SUBMITTED' THEN 'OPEN'
                                          WHEN c.status IN ('REJECTED', 'SETTLED') THEN 'COMPLETED'
                                          ELSE 'PENDING' END AS stage
                              FROM claims.claims c
                              LEFT JOIN claims.assignments s ON s.claim_id = c.id) AS tasks
                        """)
                .param("officerId", officerId)
                .query(MetricsResponse.class)
                .single();
    }
}

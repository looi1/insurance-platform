package com.example.claims.dashboard;

import com.example.claims.dashboard.dto.OfficerSummary;
import com.example.claims.dashboard.dto.QueueSummary;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Plain SQL, because these are totals across several tables and not entities.
 * Exposure is what a claim may cost: the approved amount, or the reserve, or else the claimant's estimate.
 */
@Repository
public class DashboardRepository {

    private static final String OFFICER_SUMMARIES = """
            SELECT t.name AS team,
                   u.full_name AS officer,
                   COUNT(c.id) FILTER (WHERE c.status NOT IN ('REJECTED', 'SETTLED')) AS open_claims,
                   COALESCE(SUM(COALESCE(a.approved_amount, a.reserve_amount, c.estimated_amount))
                       FILTER (WHERE c.status NOT IN ('REJECTED', 'SETTLED')), 0) AS exposure,
                   COUNT(c.id) FILTER (WHERE c.status IN ('REJECTED', 'SETTLED')) AS closed_claims,
                   ROUND(AVG(EXTRACT(EPOCH FROM a.decided_at - s.assigned_at) / 86400), 1) AS average_days_to_decide
            FROM claims.users u
            JOIN claims.teams t ON t.id = u.team_id
            LEFT JOIN claims.assignments s ON s.officer_id = u.id
            LEFT JOIN claims.claims c ON c.id = s.claim_id
            LEFT JOIN claims.assessments a ON a.claim_id = c.id
            WHERE u.role = 'OFFICER' %s
            GROUP BY t.name, u.id, u.full_name
            ORDER BY t.name, u.full_name
            """;

    private final JdbcClient jdbcClient;

    public DashboardRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<OfficerSummary> findAllOfficers() {
        return jdbcClient.sql(OFFICER_SUMMARIES.formatted(""))
                .query(OfficerSummary.class)
                .list();
    }

    public List<OfficerSummary> findOfficersInTeamOf(UUID officerId) {
        return jdbcClient.sql(OFFICER_SUMMARIES.formatted(
                        "AND u.team_id = (SELECT team_id FROM claims.users WHERE id = :officerId)"))
                .param("officerId", officerId)
                .query(OfficerSummary.class)
                .list();
    }

    public QueueSummary findQueue() {
        return jdbcClient.sql("""
                        SELECT COUNT(*) AS claims,
                               COALESCE(SUM(COALESCE(a.reserve_amount, c.estimated_amount)), 0) AS exposure
                        FROM claims.claims c
                        LEFT JOIN claims.assessments a ON a.claim_id = c.id
                        WHERE c.status = 'SUBMITTED'
                        """)
                .query(QueueSummary.class)
                .single();
    }
}

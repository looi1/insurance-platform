package com.example.claims.dashboard;

import com.example.claims.dashboard.dto.DashboardResponse;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    public DashboardService(DashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    /** Officers see their own team. */
    @Transactional(readOnly = true)
    public DashboardResponse getTeamDashboard(UUID officerId) {
        return new DashboardResponse(
                dashboardRepository.findQueue(), dashboardRepository.findOfficersInTeamOf(officerId));
    }

    /** Managers see every team. */
    @Transactional(readOnly = true)
    public DashboardResponse getFullDashboard() {
        return new DashboardResponse(dashboardRepository.findQueue(), dashboardRepository.findAllOfficers());
    }
}

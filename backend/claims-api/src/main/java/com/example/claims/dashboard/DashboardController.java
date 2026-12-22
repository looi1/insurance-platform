package com.example.claims.dashboard;

import com.example.claims.dashboard.dto.DashboardResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasAnyRole('OFFICER', 'MANAGER')")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/staff/dashboard")
    public DashboardResponse getDashboard(@AuthenticationPrincipal Jwt jwt, HttpServletRequest request) {
        return request.isUserInRole("MANAGER")
                ? dashboardService.getFullDashboard()
                : dashboardService.getTeamDashboard(UUID.fromString(jwt.getSubject()));
    }
}

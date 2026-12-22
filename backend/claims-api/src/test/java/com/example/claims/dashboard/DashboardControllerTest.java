package com.example.claims.dashboard;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.claims.config.JwtConfig;
import com.example.claims.config.JwtProperties;
import com.example.claims.config.SecurityConfig;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(DashboardController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class DashboardControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    void officersSeeTheirOwnTeam() throws Exception {
        mockMvc.perform(get("/api/staff/dashboard").with(userWithRole("OFFICER"))).andExpect(status().isOk());

        verify(dashboardService).getTeamDashboard(USER_ID);
    }

    @Test
    void managersSeeEveryTeam() throws Exception {
        mockMvc.perform(get("/api/staff/dashboard").with(userWithRole("MANAGER"))).andExpect(status().isOk());

        verify(dashboardService).getFullDashboard();
    }

    @Test
    void claimantsCannotSeeTheDashboard() throws Exception {
        mockMvc.perform(get("/api/staff/dashboard").with(userWithRole("CLAIMANT")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(dashboardService);
    }

    private static RequestPostProcessor userWithRole(String role) {
        return jwt().jwt(token -> token.subject(USER_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}

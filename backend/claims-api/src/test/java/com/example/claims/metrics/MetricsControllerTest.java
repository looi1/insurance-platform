package com.example.claims.metrics;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.claims.config.JwtConfig;
import com.example.claims.config.JwtProperties;
import com.example.claims.config.SecurityConfig;
import com.example.claims.metrics.dto.MetricsResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(MetricsController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class MetricsControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MetricsService metricsService;

    @Test
    void officersSeeTheCounts() throws Exception {
        when(metricsService.getMetrics(USER_ID)).thenReturn(new MetricsResponse(5, 4, 3, 2, 1));

        mockMvc.perform(get("/api/staff/metrics").with(userWithRole("OFFICER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openTasks").value(5))
                .andExpect(jsonPath("$.myCompletedTasks").value(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"CLAIMANT", "MANAGER"})
    void onlyOfficersSeeTheCounts(String role) throws Exception {
        mockMvc.perform(get("/api/staff/metrics").with(userWithRole(role)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(metricsService);
    }

    private static RequestPostProcessor userWithRole(String role) {
        return jwt().jwt(token -> token.subject(USER_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}

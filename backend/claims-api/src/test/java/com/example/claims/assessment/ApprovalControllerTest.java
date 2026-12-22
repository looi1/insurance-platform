package com.example.claims.assessment;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.claims.config.JwtConfig;
import com.example.claims.config.JwtProperties;
import com.example.claims.config.SecurityConfig;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(ApprovalController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class ApprovalControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApprovalService approvalService;

    @Test
    void managerCanApprove() throws Exception {
        mockMvc.perform(approval().with(userWithRole("MANAGER")))
                .andExpect(status().isNoContent());

        verify(approvalService).approve(USER_ID, CLAIM_ID, new BigDecimal("120000"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"CLAIMANT", "OFFICER"})
    void onlyManagersCanApprove(String role) throws Exception {
        mockMvc.perform(approval().with(userWithRole(role)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(approvalService);
    }

    @Test
    void onlyManagersCanListApprovals() throws Exception {
        mockMvc.perform(get("/api/staff/approvals").with(userWithRole("OFFICER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void sendingBackNeedsAReason() throws Exception {
        mockMvc.perform(post("/api/staff/claims/{id}/send-back", CLAIM_ID)
                        .with(userWithRole("MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reason").exists());

        verifyNoInteractions(approvalService);
    }

    private static MockHttpServletRequestBuilder approval() {
        return post("/api/staff/claims/{id}/manager-approve", CLAIM_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"approvedAmount\": 120000}");
    }

    private static RequestPostProcessor userWithRole(String role) {
        return jwt().jwt(token -> token.subject(USER_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}

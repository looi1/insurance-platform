package com.example.claims.assessment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.claims.config.JwtConfig;
import com.example.claims.config.JwtProperties;
import com.example.claims.config.SecurityConfig;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(AssessmentController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class AssessmentControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();
    private static final String APPROVAL = """
            {"approvedAmount": 2000.00}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssessmentService assessmentService;

    @Test
    void managerCanViewAnyClaim() throws Exception {
        mockMvc.perform(get("/api/staff/claims/{id}", CLAIM_ID).with(userWithRole("MANAGER")))
                .andExpect(status().isOk());

        verify(assessmentService).getClaimAsManager(CLAIM_ID);
    }

    @Test
    void officerViewIsCheckedAgainstTheirAssignments() throws Exception {
        mockMvc.perform(get("/api/staff/claims/{id}", CLAIM_ID).with(userWithRole("OFFICER")))
                .andExpect(status().isOk());

        verify(assessmentService).getClaimAsOfficer(USER_ID, CLAIM_ID);
    }

    @ParameterizedTest
    @ValueSource(strings = {"CLAIMANT", "MANAGER"})
    void onlyOfficersCanApprove(String role) throws Exception {
        send("approve", role, APPROVAL).andExpect(status().isForbidden());

        verifyNoInteractions(assessmentService);
    }

    @Test
    void rejectingNeedsAReason() throws Exception {
        send("reject", "OFFICER", """
                {"reason": " "}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reason").exists());

        verifyNoInteractions(assessmentService);
    }

    @Test
    void returns409WhenTheAssessmentIsNotReady() throws Exception {
        when(assessmentService.approve(eq(USER_ID), eq(CLAIM_ID), any()))
                .thenThrow(new AssessmentIncompleteException("Confirm coverage"));

        send("approve", "OFFICER", APPROVAL)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Confirm coverage"));
    }

    private ResultActions send(String action, String role, String body) throws Exception {
        return mockMvc.perform(post("/api/staff/claims/{id}/" + action, CLAIM_ID)
                .with(userWithRole(role))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private static RequestPostProcessor userWithRole(String role) {
        return jwt().jwt(token -> token.subject(USER_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}

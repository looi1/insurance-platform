package com.example.claims.assignment;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.claims.assignment.dto.AssignmentResponse;
import com.example.claims.assignment.dto.MyClaimResponse;
import com.example.claims.assignment.dto.QueueClaimResponse;
import com.example.claims.claim.ClaimStatusEnum;
import com.example.claims.claim.ClaimTypeEnum;
import com.example.claims.claim.InvalidClaimStatusException;
import com.example.claims.config.JwtConfig;
import com.example.claims.config.JwtProperties;
import com.example.claims.config.SecurityConfig;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(AssignmentController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class AssignmentControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssignmentService assignmentService;

    @Test
    void officerSeesTheQueue() throws Exception {
        var claim = new QueueClaimResponse(CLAIM_ID, "CLM-1001", ClaimTypeEnum.MOTOR,
                new BigDecimal("2500.00"), LocalDate.of(2026, 1, 15), Instant.now());
        when(assignmentService.getQueue(0)).thenReturn(new PageImpl<>(List.of(claim)));

        mockMvc.perform(get("/api/staff/queue").with(userWithRole("OFFICER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].claimNumber").value("CLM-1001"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void rejectsANegativePage() throws Exception {
        mockMvc.perform(get("/api/staff/queue").param("page", "-1").with(userWithRole("OFFICER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void officerSeesTheirOwnClaims() throws Exception {
        var claim = new MyClaimResponse(CLAIM_ID, "CLM-1001", ClaimTypeEnum.MOTOR, ClaimStatusEnum.UNDER_REVIEW,
                new BigDecimal("2500.00"), Instant.now(), Instant.now(), Instant.now());
        when(assignmentService.getMyClaims(USER_ID)).thenReturn(List.of(claim));

        mockMvc.perform(get("/api/staff/claims/mine").with(userWithRole("OFFICER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].claimNumber").value("CLM-1001"))
                .andExpect(jsonPath("$[0].lastUpdatedAt").exists());
    }

    @Test
    void officerPicksUpAClaim() throws Exception {
        when(assignmentService.pickUp(USER_ID, CLAIM_ID)).thenReturn(
                new AssignmentResponse(CLAIM_ID, "CLM-1001", ClaimStatusEnum.UNDER_REVIEW, Instant.now()));

        mockMvc.perform(post("/api/staff/claims/{id}/pickup", CLAIM_ID).with(userWithRole("OFFICER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
    }

    @Test
    void returns409WhenTheClaimIsAlreadyTaken() throws Exception {
        when(assignmentService.pickUp(USER_ID, CLAIM_ID)).thenThrow(new InvalidClaimStatusException("Already taken"));

        mockMvc.perform(post("/api/staff/claims/{id}/pickup", CLAIM_ID).with(userWithRole("OFFICER")))
                .andExpect(status().isConflict());
    }

    @Test
    void officerDropsAClaim() throws Exception {
        mockMvc.perform(post("/api/staff/claims/{id}/drop", CLAIM_ID).with(userWithRole("OFFICER")))
                .andExpect(status().isNoContent());

        verify(assignmentService).drop(USER_ID, CLAIM_ID);
    }

    @Test
    void returns403WhenDroppingSomeoneElsesClaim() throws Exception {
        doThrow(new NotAssignedException()).when(assignmentService).drop(USER_ID, CLAIM_ID);

        mockMvc.perform(post("/api/staff/claims/{id}/drop", CLAIM_ID).with(userWithRole("OFFICER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("This claim is not assigned to you"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"CLAIMANT", "MANAGER"})
    void onlyOfficersCanPickUpClaims(String role) throws Exception {
        mockMvc.perform(post("/api/staff/claims/{id}/pickup", CLAIM_ID).with(userWithRole(role)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(assignmentService);
    }

    private static RequestPostProcessor userWithRole(String role) {
        return jwt().jwt(token -> token.subject(USER_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}

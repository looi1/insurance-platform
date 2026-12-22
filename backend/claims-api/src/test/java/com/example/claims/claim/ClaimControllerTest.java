package com.example.claims.claim;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.claims.config.JwtConfig;
import com.example.claims.config.JwtProperties;
import com.example.claims.config.SecurityConfig;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(ClaimController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class ClaimControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClaimService claimService;

    @Test
    void submitsAClaimForTheLoggedInClaimant() throws Exception {
        submit("CLAIMANT", claimJson("MOTOR", "2026-01-15", "SGX1234A")).andExpect(status().isCreated());

        verify(claimService).submit(eq(USER_ID), any());
    }

    @Test
    void rejectsAMotorClaimWithoutAVehicle() throws Exception {
        submit("CLAIMANT", claimJson("MOTOR", "2026-01-15", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.vehicleRegistrationProvided")
                        .value("Vehicle registration is required for a motor claim"));

        verifyNoInteractions(claimService);
    }

    @Test
    void rejectsAPropertyClaimWithoutAnAddressAndPostcode() throws Exception {
        submit("CLAIMANT", claimJson("PROPERTY", "2026-01-15", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.propertyAddressProvided")
                        .value("Property address is required for a property claim"))
                .andExpect(jsonPath("$.errors.propertyPostcodeProvided")
                        .value("Property postcode is required for a property claim"));
    }

    @Test
    void rejectsAnIncidentInTheFuture() throws Exception {
        String nextWeek = LocalDate.now().plusWeeks(1).toString();

        submit("CLAIMANT", claimJson("MOTOR", nextWeek, "SGX1234A"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.incidentDate").exists());
    }

    @Test
    void staffCannotSubmitAClaim() throws Exception {
        submit("OFFICER", claimJson("MOTOR", "2026-01-15", "SGX1234A")).andExpect(status().isForbidden());

        verifyNoInteractions(claimService);
    }

    @Test
    void returns404WhenTheClaimIsNotFound() throws Exception {
        UUID claimId = UUID.randomUUID();
        when(claimService.getOwnClaim(USER_ID, claimId)).thenThrow(new ClaimNotFoundException(claimId));

        mockMvc.perform(get("/api/claims/{id}", claimId).with(userWithRole("CLAIMANT")))
                .andExpect(status().isNotFound());
    }

    @Test
    void returns403WhenTheAnswerIsWrong() throws Exception {
        UUID claimId = UUID.randomUUID();
        when(claimService.revealPolicyNumber(USER_ID, claimId, "SGX9999Z")).thenThrow(new WrongAnswerException());

        mockMvc.perform(post("/api/claims/{id}/policy-number", claimId)
                        .with(userWithRole("CLAIMANT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answer": "SGX9999Z"}"""))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("The answer does not match our records"));
    }

    @Test
    void returns409WhenEditingAfterPickup() throws Exception {
        when(claimService.edit(eq(USER_ID), any(), any())).thenThrow(new InvalidClaimStatusException("Too late"));

        edit("").andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Too late"));
    }

    @Test
    void returns409WhenSomeoneElseChangedTheClaimFirst() throws Exception {
        when(claimService.edit(eq(USER_ID), any(), any()))
                .thenThrow(new ObjectOptimisticLockingFailureException(Claim.class, USER_ID));

        edit("").andExpect(status().isConflict());
    }

    @Test
    void rejectsAMaskedValueWhenEditing() throws Exception {
        edit("***123").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.policyNumber").exists());

        verifyNoInteractions(claimService);
    }

    private ResultActions edit(String policyNumber) throws Exception {
        return mockMvc.perform(put("/api/claims/{id}", UUID.randomUUID())
                .with(userWithRole("CLAIMANT"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "answer": "SGX1234A",
                          "estimatedAmount": 3000.00,
                          "incidentDate": "2026-01-15",
                          "incidentLocation": "Orchard Road",
                          "description": "New description",
                          "policyNumber": "%s"
                        }""".formatted(policyNumber)));
    }

    private ResultActions submit(String role, String body) throws Exception {
        return mockMvc.perform(post("/api/claims")
                .with(userWithRole(role))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private static RequestPostProcessor userWithRole(String role) {
        return jwt().jwt(token -> token.subject(USER_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private static String claimJson(String type, String incidentDate, String vehicleRegistration) {
        return """
                {
                  "type": "%s",
                  "policyNumber": "POL-123",
                  "estimatedAmount": 2500.00,
                  "incidentDate": "%s",
                  "incidentLocation": "Orchard Road",
                  "description": "Rear-ended at a traffic light",
                  "vehicleRegistration": "%s"
                }""".formatted(type, incidentDate, vehicleRegistration);
    }
}

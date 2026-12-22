package com.example.claims.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(SecurityConfigTest.TestController.class)
@Import({SecurityConfig.class, JwtConfig.class, SecurityConfigTest.TestController.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void otherRequestsNeedAToken() throws Exception {
        mockMvc.perform(get("/test/officer")).andExpect(status().isUnauthorized());
    }

    @Test
    void matchingRoleIsAllowed() throws Exception {
        mockMvc.perform(get("/test/officer").header("Authorization", bearerToken("OFFICER")))
                .andExpect(status().isOk());
    }

    @Test
    void otherRoleIsForbidden() throws Exception {
        mockMvc.perform(get("/test/officer").header("Authorization", bearerToken("CLAIMANT")))
                .andExpect(status().isForbidden());
    }

    private String bearerToken(String role) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject("user-1")
                .claim("role", role)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return "Bearer " + jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @RestController
    static class TestController {

        @GetMapping("/actuator/health")
        String health() {
            return "UP";
        }

        @GetMapping("/test/officer")
        @PreAuthorize("hasRole('OFFICER')")
        String officerOnly() {
            return "ok";
        }
    }
}

package com.example.claims.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.claims.auth.dto.LoginRequest;
import com.example.claims.auth.dto.LoginResponse;
import com.example.claims.config.JwtConfig;
import com.example.claims.config.JwtProperties;
import com.example.claims.config.SecurityConfig;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
@TestPropertySource(properties = "app.jwt.secret=test-secret-that-is-at-least-32-bytes")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void returnsTokenAndStaffFlagWithoutTheRole() throws Exception {
        when(authService.login(new LoginRequest("officer@example.com", "password")))
                .thenReturn(new LoginResponse("signed-token", Instant.parse("2026-01-01T10:00:00Z"), "Mei Tan", true, false));

        login("""
                {"email": "officer@example.com", "password": "password"}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("signed-token"))
                .andExpect(jsonPath("$.expiresAt").value("2026-01-01T10:00:00Z"))
                .andExpect(jsonPath("$.fullName").value("Mei Tan"))
                .andExpect(jsonPath("$.staff").value(true))
                .andExpect(jsonPath("$.role").doesNotExist());
    }

    @Test
    void returns400WithFieldErrorsWhenFieldsAreBlank() throws Exception {
        login("""
                {"email": "", "password": ""}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());

        verifyNoInteractions(authService);
    }

    @Test
    void returns401WhenCredentialsAreWrong() throws Exception {
        when(authService.login(any())).thenThrow(new BadCredentialsException("Invalid email or password"));

        login("""
                {"email": "officer@example.com", "password": "wrong"}""")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }

    private ResultActions login(String body) throws Exception {
        return mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}

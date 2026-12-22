package com.example.claims.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.claims.auth.dto.LoginRequest;
import com.example.claims.auth.dto.LoginResponse;
import com.example.claims.config.JwtProperties;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String EMAIL = "officer@example.com";
    private static final String PASSWORD = "correct-password";

    /** Strength 4 is the lowest BCrypt allows, which keeps the tests fast. */
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtEncoder jwtEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        var jwtProperties = new JwtProperties("test-secret-that-is-at-least-32-bytes", Duration.ofHours(1));
        authService = new AuthService(userRepository, passwordEncoder, jwtEncoder, jwtProperties);
    }

    @Test
    void returnsTokenWithUserIdAndRoleWhenCredentialsAreCorrect() {
        UUID userId = UUID.randomUUID();
        givenSuccessfulLogin(userId);

        LoginResponse response = authService.login(new LoginRequest(EMAIL, PASSWORD));

        assertThat(response.token()).isEqualTo("signed-token");
        assertThat(response.fullName()).isEqualTo("Mei Tan");
        assertThat(response.staff()).isTrue();
        assertThat(response.manager()).isFalse();

        JwtClaimsSet claims = encodedClaims();
        assertThat(claims.getSubject()).isEqualTo(userId.toString());
        assertThat(claims.getClaimAsString("role")).isEqualTo("OFFICER");
        assertThat(claims.getExpiresAt()).isEqualTo(response.expiresAt());
        assertThat(Duration.between(claims.getIssuedAt(), claims.getExpiresAt())).isEqualTo(Duration.ofHours(1));
    }

    @Test
    void ignoresCaseAndSpacesAroundEmail() {
        givenSuccessfulLogin(UUID.randomUUID());

        LoginResponse response = authService.login(new LoginRequest(" Officer@Example.com ", PASSWORD));

        assertThat(response.token()).isEqualTo("signed-token");
    }

    @Test
    void rejectsWrongPassword() {
        User user = userWithPassword();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertLoginRejected(new LoginRequest(EMAIL, "wrong-password"));
    }

    @Test
    void rejectsUnknownEmailWithTheSameMessage() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertLoginRejected(new LoginRequest(EMAIL, PASSWORD));
    }

    private void assertLoginRejected(LoginRequest request) {
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password");
        verifyNoInteractions(jwtEncoder);
    }

    private void givenSuccessfulLogin(UUID userId) {
        User user = userWithPassword();
        when(user.getId()).thenReturn(userId);
        when(user.getFullName()).thenReturn("Mei Tan");
        when(user.getRole()).thenReturn(RoleEnum.OFFICER);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        Jwt jwt = Jwt.withTokenValue("signed-token").header("alg", "HS256").subject(userId.toString()).build();
        when(jwtEncoder.encode(any())).thenReturn(jwt);
    }

    private User userWithPassword() {
        User user = mock(User.class);
        when(user.getPasswordHash()).thenReturn(passwordEncoder.encode(PASSWORD));
        return user;
    }

    private JwtClaimsSet encodedClaims() {
        var parameters = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(parameters.capture());
        return parameters.getValue().getClaims();
    }
}

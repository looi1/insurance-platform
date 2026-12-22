package com.example.claims.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;

class JwtConfigTest {

    private final JwtConfig config = new JwtConfig();
    private final JwtProperties properties = propertiesWithSecret("test-secret-that-is-at-least-32-bytes");
    private final JwtDecoder decoder = config.jwtDecoder(properties);

    @Test
    void acceptsValidToken() {
        String token = createToken(properties, Instant.now());

        assertThat(decoder.decode(token).getClaimAsString("role")).isEqualTo("OFFICER");
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        String token = createToken(propertiesWithSecret("another-secret-that-is-at-least-32-bytes"), Instant.now());

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsExpiredToken() {
        String token = createToken(properties, Instant.now().minus(Duration.ofHours(2)));

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    private String createToken(JwtProperties signingProperties, Instant issuedAt) {
        var claims = JwtClaimsSet.builder()
                .subject("user-1")
                .claim("role", "OFFICER")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(signingProperties.expiry()))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return config.jwtEncoder(signingProperties)
                .encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();
    }

    private static JwtProperties propertiesWithSecret(String secret) {
        return new JwtProperties(secret, Duration.ofHours(1));
    }
}

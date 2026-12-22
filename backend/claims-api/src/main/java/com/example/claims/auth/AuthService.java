package com.example.claims.auth;

import com.example.claims.auth.dto.LoginRequest;
import com.example.claims.auth.dto.LoginResponse;
import com.example.claims.config.JwtProperties;
import java.time.Instant;
import java.util.Locale;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    /** Compared against when the email is unknown, so both failures take a similar time. */
    private final String unknownUserHash;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            JwtProperties jwtProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
        this.unknownUserHash = passwordEncoder.encode("unknown-user");
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalise(request.email())).orElse(null);
        String passwordHash = user == null ? unknownUserHash : user.getPasswordHash();
        boolean passwordMatches = passwordEncoder.matches(request.password(), passwordHash);

        if (user == null || !passwordMatches) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return createResponse(user);
    }

    private LoginResponse createResponse(User user) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(jwtProperties.expiry());

        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim("role", user.getRole().name())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new LoginResponse(
                token, expiresAt, user.getFullName(), user.getRole().isStaff(), user.getRole().isManager());
    }

    /** Emails are stored in lower case. */
    private String normalise(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.config.JwtProperties;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Issues the signed JWTs.
 */
@Service
public class JwtService {
    private final JwtEncoder jwtEncoder;
    private final long expirationSeconds;

    public JwtService(JwtEncoder jwtEncoder, JwtProperties properties) {
        this.jwtEncoder = jwtEncoder;
        this.expirationSeconds = properties.expiration();
    }

    /**
     * Generates a signed JWT (HS256) for the given user.
     * <p>
     * The {@code sub} claim contains the user id converted to text; it is the value
     * {@code /api/auth/me} reads back to find the user. The token expires after the
     * number of seconds set by the {@code jwt.expiration} property.
     *
     * @param userId the id of the user the token is issued for
     * @return the token in its compact form, ready to be sent as a Bearer token
     */
    public String generateToken(int userId) {
        final String subject = Integer.toString(userId);
        final Instant now = Instant.now();
        final Instant expiresAt = now.plusSeconds(expirationSeconds);
        final JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        final JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(subject)
                .issuedAt(now)
                .expiresAt(expiresAt)
                .build();
        final Jwt jwt = jwtEncoder.encode(JwtEncoderParameters.from(header, claims));

        return jwt.getTokenValue();
    }
}

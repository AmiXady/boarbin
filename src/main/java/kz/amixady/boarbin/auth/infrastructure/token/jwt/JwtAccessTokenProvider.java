package kz.amixady.boarbin.auth.infrastructure.token.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import kz.amixady.boarbin.auth.infrastructure.AccessTokenProvider;
import kz.amixady.boarbin.auth.infrastructure.token.JwtProperties;
import kz.amixady.boarbin.user.domain.Role;
import kz.amixady.boarbin.user.domain.User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtAccessTokenProvider implements AccessTokenProvider {
    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_ROLE = "role";

    private final SecretKey signingKey;
    private final JwtProperties properties;
    private final Clock clock;

    public JwtAccessTokenProvider(JwtProperties properties, Clock clock) {
        byte[] keyBytes = properties.secret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 bytes (256 bits) long");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public String generate(User user) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(properties.accessTokenTtl());

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim(CLAIM_EMAIL, user.getEmail().value())
                .claim(CLAIM_ROLE, user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    @Override
    public AccessTokenClaims parseAndValidate(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .clock(() -> Date.from(clock.instant()))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        try {
            Long userId = Long.valueOf(claims.getSubject());
            String email = claims.get(CLAIM_EMAIL, String.class);
            String roleRaw = claims.get(CLAIM_ROLE, String.class);

            if (email == null || roleRaw == null) {
                throw new JwtException("Missing required claims in access token");
            }

            return new AccessTokenClaims(userId, email, Role.valueOf(roleRaw));
        } catch (IllegalArgumentException e) {
            throw new JwtException("Malformed claims in access token", e);
        }
    }
}

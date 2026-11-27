package kz.amixady.boarbin.auth.infrastructure.token.refresh;

import kz.amixady.boarbin.auth.domain.RawRefreshToken;
import kz.amixady.boarbin.auth.port.RefreshTokenGenerator;
import kz.amixady.boarbin.auth.port.model.GeneratedRefreshToken;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;

@Component
public class OpaqueRefreshTokenGenerator implements RefreshTokenGenerator {

    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final HexFormat HEX_FORMAT = HexFormat.of();

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public GeneratedRefreshToken generate() {
        byte[] bytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(bytes);

        var rawToken = new RawRefreshToken(ENCODER.encodeToString(bytes));

        return new GeneratedRefreshToken(rawToken, hash(rawToken));
    }

    @Override
    public String hash(RawRefreshToken rawToken) {
        Objects.requireNonNull(rawToken, "Refresh token must not be null");

        try {
            var digest = MessageDigest.getInstance(HASH_ALGORITHM);
            return HEX_FORMAT.formatHex(
                    digest.digest(rawToken.value().getBytes(StandardCharsets.UTF_8))
            );
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm not available", ex);
        }
    }
}
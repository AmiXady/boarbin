package kz.amixady.boarbin.auth.infrastructure.token.refresh;

public record GeneratedRefreshToken(
        String rawToken,
        String tokenHash
) {
}
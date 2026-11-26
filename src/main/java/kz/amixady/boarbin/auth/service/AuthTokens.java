package kz.amixady.boarbin.auth.service;

public record AuthTokens(
        String accessToken,
        String refreshToken
) {
}
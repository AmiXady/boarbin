package kz.amixady.boarbin.auth.service;

import kz.amixady.boarbin.auth.domain.RawRefreshToken;

public record AuthTokens(
        String accessToken,
        RawRefreshToken refreshToken
) {
}
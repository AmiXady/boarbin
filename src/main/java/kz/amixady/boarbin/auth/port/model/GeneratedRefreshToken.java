package kz.amixady.boarbin.auth.port.model;

import kz.amixady.boarbin.auth.domain.RawRefreshToken;

public record GeneratedRefreshToken(
        RawRefreshToken token,
        String tokenHash
) {
}
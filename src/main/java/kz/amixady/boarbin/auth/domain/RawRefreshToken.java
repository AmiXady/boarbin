package kz.amixady.boarbin.auth.domain;

import kz.amixady.boarbin.auth.domain.exception.InvalidCredentialsException;

public record RawRefreshToken(String value) {

    public RawRefreshToken {
        if (value == null || value.isBlank()) {
            throw new InvalidCredentialsException();
        }
    }

    @Override
    public String toString() {
        return "RawRefreshToken[REDACTED]";
    }
}
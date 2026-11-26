package kz.amixady.boarbin.auth.domain;

public record UserAgent(String value) {

    private static final int MAX_LENGTH = 512;

    public UserAgent {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("User-Agent must not be blank");
        }
        String trimmed = value.strip();
        value = trimmed.length() > MAX_LENGTH ? trimmed.substring(0, MAX_LENGTH) : trimmed;
    }

    public static UserAgent ofNullable(String raw) {
        return (raw == null || raw.isBlank()) ? null : new UserAgent(raw);
    }

    @Override
    public String toString() {
        return value;
    }
}

package kz.amixady.boarbin.note.web.dto;

import kz.amixady.boarbin.common.pagination.Cursor;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Base64;

public record NoteCursor(
        Instant pinnedAt,
        Instant createdAt,
        Long id
) implements Cursor {

    @Override
    public String encode() {
        String raw = (pinnedAt != null ? pinnedAt : "null")
                + "|" + createdAt
                + "|" + id;

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static NoteCursor decode(String cursor) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(cursor);
            String raw = new String(decoded, StandardCharsets.UTF_8);

            String[] parts = raw.split("\\|", -1);

            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid cursor format");
            }

            Instant pinnedAt = "null".equals(parts[0])
                    ? null
                    : Instant.parse(parts[0]);

            Instant createdAt = Instant.parse(parts[1]);
            Long id = Long.parseLong(parts[2]);

            return new NoteCursor(pinnedAt, createdAt, id);

        } catch (IllegalArgumentException | DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid cursor", ex);
        }
    }
}
package kz.amixady.boarbin.note.web.dto;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

public record NoteCursor(
        Instant createdAt,
        Long id
) {

    public static String encode(Instant createdAt, Long id) {
        String raw = createdAt.toEpochMilli() + ":" + id;
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static NoteCursor decode(String cursor) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(cursor);
            String raw = new String(decoded, StandardCharsets.UTF_8);
            String[] parts = raw.split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid cursor format");
            }
            Instant createdAt = Instant.ofEpochMilli(Long.parseLong(parts[0]));
            Long id = Long.parseLong(parts[1]);
            return new NoteCursor(createdAt, id);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid cursor: " + cursor, ex);
        }
    }
}
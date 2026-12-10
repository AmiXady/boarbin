package kz.amixady.boarbin.comment.web.dto;

import kz.amixady.boarbin.common.pagination.Cursor;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

public record CommentCursor(
        Instant createdAt,
        Long id
) implements Cursor {

    private static final String DELIMITER = ":";

    @Override
    public String encode() {
        String raw = createdAt + "|" + id;

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static CommentCursor decode(String cursor) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(cursor);
            String raw = new String(decoded, StandardCharsets.UTF_8);

            String[] parts = raw.split("\\|", -1);

            if (parts.length != 2) {
                throw new IllegalArgumentException(
                        "Invalid comment cursor format"
                );
            }

            Instant createdAt = Instant.parse(parts[0]);
            Long id = Long.parseLong(parts[1]);

            return new CommentCursor(createdAt, id);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid comment cursor", ex);
        }
    }
}

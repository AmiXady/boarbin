package kz.amixady.boarbin.note.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MyNotesFilter(
        @Size(max = 32, message = "Syntax must not exceed 32 characters")
        @Pattern(regexp = "^[a-zA-Z0-9_+-]+$", message = "Invalid syntax format")
        String syntax,

        @Size(max = 100, message = "Query must not exceed 100 characters")
        String query,

        String cursor,

        @Min(value = 1, message = "Limit must be at least 1")
        @Max(value = 100, message = "Limit must not exceed 100")
        Integer limit
) {
    public static final int DEFAULT_LIMIT = 50;


    public MyNotesFilter {
        syntax = (syntax == null || syntax.isBlank()) ? null : syntax.trim().toLowerCase();
        query = (query == null || query.isBlank()) ? null : query.trim();
        cursor = (cursor == null || cursor.isBlank()) ? null : cursor.trim();
        limit = (limit != null) ? limit : DEFAULT_LIMIT;
    }

    public boolean hasSyntax() {
        return syntax != null;
    }

    public boolean hasQuery() {
        return query != null;
    }

    public NoteCursor decodedCursor() {
        return cursor != null ? NoteCursor.decode(cursor) : null;
    }
}
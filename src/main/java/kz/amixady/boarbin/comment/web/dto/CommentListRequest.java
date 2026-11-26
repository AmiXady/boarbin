package kz.amixady.boarbin.comment.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CommentListRequest(
        String cursor,
        @Min(value = 1, message = "Limit must be at least 1")
        @Max(value = 100, message = "Limit must not exceed 100")
        Integer limit
) {
    public static final int DEFAULT_LIMIT = 50;

    public CommentListRequest {
        cursor = (cursor == null || cursor.isBlank()) ? null : cursor.trim();
        limit = (limit != null) ? limit : DEFAULT_LIMIT;
    }

    public boolean hasCursor() {
        return cursor != null;
    }
}

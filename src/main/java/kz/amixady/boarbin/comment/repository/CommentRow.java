package kz.amixady.boarbin.comment.repository;

import java.time.Instant;

public record CommentRow(
        Long id,
        Long authorId,
        String content,
        Instant createdAt
) {
}

package kz.amixady.boarbin.comment.web.dto;

import java.time.Instant;

public record CommentResponse(
        Long id,
        Long authorId,
        String content,
        Instant createdAt
) {
}

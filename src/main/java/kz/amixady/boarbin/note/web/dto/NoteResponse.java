package kz.amixady.boarbin.note.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

public record NoteResponse(
        String slug,
        String title,
        String content,
        String syntax,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        Long folderId,
        Integer viewsLeft,
        Instant expiresAt,
        Instant createdAt
) {
}

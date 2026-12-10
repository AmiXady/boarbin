package kz.amixady.boarbin.note.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import kz.amixady.boarbin.note.domain.NoteStatus;

import java.time.Instant;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MyNoteItemResponse(
        String slug,
        String title,
        String syntax,
        Long folderId,
        Set<String> tags,
        Set<NoteStatus> statuses,
        Integer viewsLeft,
        Instant expiresAt,
        Instant archivedAt,
        Instant pinnedAt,
        Instant createdAt
) {
}
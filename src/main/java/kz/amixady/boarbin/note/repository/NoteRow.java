package kz.amixady.boarbin.note.repository;

import java.time.Instant;
import java.util.Set;

public record NoteRow(
        Long id,
        String slug,
        String title,
        String syntax,
        Long folderId,
        Set<String> tags,
        Integer viewsLeft,
        Instant expiresAt,
        Instant archivedAt,
        Instant pinnedAt,
        Instant createdAt
) {
}
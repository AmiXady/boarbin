package kz.amixady.boarbin.note.repository;

import java.time.Instant;

public record NoteRow(
        Long id,
        String slug,
        String title,
        String syntax,
        Long folderId,
        Integer viewsLeft,
        Instant expiresAt,
        Instant createdAt
) {
}
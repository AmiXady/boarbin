package kz.amixady.boarbin.note.mapper;

import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.domain.NoteStatusResolver;
import kz.amixady.boarbin.note.domain.NoteTag;
import kz.amixady.boarbin.note.repository.NoteRow;
import kz.amixady.boarbin.note.web.dto.MyNoteItemResponse;
import kz.amixady.boarbin.note.web.dto.NoteResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class NoteMapper {

    public NoteResponse toResponse(Note note) {
        if (note == null) {
            return null;
        }

        Set<String> tags = note.getTags().stream()
                .map(NoteTag::value)
                .collect(Collectors.toUnmodifiableSet());

        return new NoteResponse(
                note.getSlug(),
                note.getTitle(),
                note.getContent(),
                note.getSyntax(),
                note.getFolderId(),
                tags,
                note.getViewsLeft(),
                note.getExpiresAt(),
                note.getCreatedAt()
        );
    }

    public MyNoteItemResponse toMyItemResponse(NoteRow row, Instant now) {
        if (row == null) {
            return null;
        }

        return new MyNoteItemResponse(
                row.slug(),
                row.title(),
                row.syntax(),
                row.folderId(),
                row.tags(),
                NoteStatusResolver.resolve(
                        row.archivedAt(),
                        row.expiresAt(),
                        row.viewsLeft(),
                        now
                ),
                row.viewsLeft(),
                row.expiresAt(),
                row.archivedAt(),
                row.pinnedAt(),
                row.createdAt()
        );
    }

    public List<MyNoteItemResponse> toMyItemResponses(
            List<NoteRow> rows,
            Instant now
    ) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }

        return rows.stream()
                .map(row -> toMyItemResponse(row, now))
                .toList();
    }
}
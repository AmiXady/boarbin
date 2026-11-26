package kz.amixady.boarbin.note.mapper;

import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.repository.NoteRow;
import kz.amixady.boarbin.note.web.dto.MyNoteItemResponse;
import kz.amixady.boarbin.note.web.dto.NoteResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NoteMapper {

    public NoteResponse toResponse(Note note) {
        if (note == null) {
            return null;
        }
        return new NoteResponse(
                note.getSlug(),
                note.getTitle(),
                note.getContent(),
                note.getSyntax(),
                note.getFolderId(),
                note.getViewsLeft(),
                note.getExpiresAt(),
                note.getCreatedAt()
        );
    }


    public MyNoteItemResponse toMyItemResponse(NoteRow row) {
        if (row == null) {
            return null;
        }
        return new MyNoteItemResponse(
                row.slug(),
                row.title(),
                row.syntax(),
                row.folderId(),
                row.viewsLeft(),
                row.expiresAt(),
                row.createdAt()
        );
    }

    public List<MyNoteItemResponse> toMyItemResponses(List<NoteRow> rows) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        return rows.stream()
                .map(this::toMyItemResponse)
                .toList();
    }
}

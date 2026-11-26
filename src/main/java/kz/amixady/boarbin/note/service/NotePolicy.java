package kz.amixady.boarbin.note.service;

import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.domain.exception.NoteAccessDeniedException;
import kz.amixady.boarbin.note.domain.exception.NoteNotFoundException;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class NotePolicy {

    public void assertCanEdit(Note note, Long authorId, Instant now) {
        assertAvailable(note, now);
        assertOwner(note, authorId);
    }

    public void assertCanArchive(Note note, Long authorId, Instant now) {
        assertAvailable(note, now);
        assertOwner(note, authorId);
    }

    public void assertCanManage(Note note, Long authorId) {
        assertOwner(note, authorId);
    }

    public void assertAvailable(Note note, Instant now) {
        if (!note.isAvailable(now)) {
            throw new NoteNotFoundException(note.getSlug());
        }
    }

    public void assertOwner(Note note, Long authorId) {
        if (!note.isOwnedBy(authorId)) {
            throw new NoteAccessDeniedException(note.getSlug());
        }
    }
}

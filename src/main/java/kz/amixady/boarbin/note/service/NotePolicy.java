package kz.amixady.boarbin.note.service;

import kz.amixady.boarbin.security.AuthenticatedUser;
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

    public void assertCanCreateAnonymous(Long folderId, boolean hasTags) {
        if (folderId != null) {
            throw NoteAccessDeniedException.anonymousFolderAssignment();
        }

        if (hasTags) {
            throw NoteAccessDeniedException.anonymousTagAssignment();
        }
    }

    public void assertCanUnarchive(Note note, Long authorId) {
        assertOwner(note, authorId);
    }

    public void assertCanDelete(Note note, AuthenticatedUser user) {
        if (user == null) {
            throw NoteAccessDeniedException.forNote(note.getSlug());
        }

        if (user.isAdmin()) {
            return;
        }

        assertOwner(note, user.id());
    }

    public void assertAvailable(Note note, Instant now) {
        if (!note.isAvailable(now)) {
            throw new NoteNotFoundException(note.getSlug());
        }
    }

    public void assertCanPin(Note note, Long userId, Instant now) {
        assertOwner(note, userId);

        if (!note.isPinned()) {
            assertAvailable(note, now);
        }
    }

    public void assertCanUnpin(Note note, Long userId){
        assertOwner(note, userId);
    }

    private void assertOwner(Note note, Long authorId) {
        if (!note.isOwnedBy(authorId)) {
            throw NoteAccessDeniedException.forNote(note.getSlug());
        }
    }
}
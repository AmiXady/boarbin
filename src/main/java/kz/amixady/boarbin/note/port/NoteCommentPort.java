package kz.amixady.boarbin.note.port;

public interface NoteCommentPort {

    Long getNoteId(String slug);

    NoteRef getNoteForCommentDeletion(String slug);

    record NoteRef(Long noteId, Long authorId) {
    }
}

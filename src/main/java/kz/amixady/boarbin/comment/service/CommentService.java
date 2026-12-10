package kz.amixady.boarbin.comment.service;

import kz.amixady.boarbin.comment.domain.Comment;
import kz.amixady.boarbin.comment.domain.exception.CommentNotFoundException;
import kz.amixady.boarbin.comment.repository.CommentQueryRepository;
import kz.amixady.boarbin.comment.repository.CommentRepository;
import kz.amixady.boarbin.comment.repository.CommentRow;
import kz.amixady.boarbin.comment.web.dto.CommentCursor;
import kz.amixady.boarbin.comment.web.dto.CommentListRequest;
import kz.amixady.boarbin.comment.web.dto.CommentResponse;
import kz.amixady.boarbin.comment.web.dto.CreateCommentRequest;
import kz.amixady.boarbin.security.AuthenticatedUser;
import kz.amixady.boarbin.common.web.CursorResponse;
import kz.amixady.boarbin.note.port.NoteCommentPort;
import kz.amixady.boarbin.note.port.NoteCommentPort.NoteRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository repository;
    private final CommentQueryRepository queryRepository;
    private final NoteCommentPort noteCommentPort;
    private final CommentPolicy policy;
    private final Clock clock;

    @Transactional
    public CommentResponse create(String slug, Long userId, CreateCommentRequest request) {
        Long noteId = noteCommentPort.getNoteId(slug);
        Comment comment = Comment.create(noteId, userId, request.content(), clock.instant());
        return toResponse(repository.save(comment));
    }

    @Transactional
    public void delete(String slug, Long commentId, AuthenticatedUser user) {
        Comment comment = repository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        NoteRef ref = noteCommentPort.getNoteForCommentDeletion(slug);
        if (!comment.belongsToNote(ref.noteId())) {
            throw new CommentNotFoundException(commentId);
        }

        policy.assertCanDelete(comment, ref.authorId(), user);
        repository.delete(comment);
    }

    @Transactional(readOnly = true)
    public CursorResponse<CommentResponse> getByNoteSlug(String slug, CommentListRequest request) {
        Long noteId = noteCommentPort.getNoteId(slug);
        int limit = request.limit();

        List<CommentRow> rows = queryRepository.findByNoteId(noteId, request);
        boolean hasNext = rows.size() > limit;
        List<CommentRow> pageRows = hasNext ? rows.subList(0, limit) : rows;

        List<CommentResponse> items = pageRows.stream()
                .map(CommentService::toResponse)
                .toList();

        return CursorResponse.of(
                items,
                resolveNextCursor(pageRows, hasNext),
                hasNext
        );
    }

    private static CommentCursor resolveNextCursor(
            List<CommentRow> pageRows,
            boolean hasNext
    ) {
        if (!hasNext || pageRows.isEmpty()) {
            return null;
        }

        CommentRow last = pageRows.getLast();

        return new CommentCursor(last.createdAt(), last.id());
    }

    private static CommentResponse toResponse(Comment comment) {
        if (comment == null) {
            return null;
        }
        return new CommentResponse(
                comment.getId(),
                comment.getAuthorId(),
                comment.getContent(),
                comment.getCreatedAt()
        );
    }

    private static CommentResponse toResponse(CommentRow row) {
        if (row == null) {
            return null;
        }
        return new CommentResponse(
                row.id(),
                row.authorId(),
                row.content(),
                row.createdAt()
        );
    }
}

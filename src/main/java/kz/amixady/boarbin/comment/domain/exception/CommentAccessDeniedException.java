package kz.amixady.boarbin.comment.domain.exception;

public class CommentAccessDeniedException extends RuntimeException {

    public CommentAccessDeniedException(Long commentId) {
        super("Access denied to comment: " + commentId);
    }
}

package kz.amixady.boarbin.comment.domain.exception;

public class CommentNotFoundException extends RuntimeException {

    public CommentNotFoundException(Long commentId) {
        super("Comment not found: " + commentId);
    }
}

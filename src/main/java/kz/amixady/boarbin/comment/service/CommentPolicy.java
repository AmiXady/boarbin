package kz.amixady.boarbin.comment.service;

import kz.amixady.boarbin.comment.domain.Comment;
import kz.amixady.boarbin.comment.domain.exception.CommentAccessDeniedException;
import kz.amixady.boarbin.common.security.AuthenticatedUser;
import org.springframework.stereotype.Component;

@Component
public class CommentPolicy {

    public void assertCanDelete(Comment comment, Long noteOwnerId, AuthenticatedUser user) {
        if (user == null) {
            throw new CommentAccessDeniedException(comment.getId());
        }

        if (user.isAdmin()) {
            return;
        }

        if (comment.isOwnedBy(user.id())) {
            return;
        }

        if (noteOwnerId != null && noteOwnerId.equals(user.id())) {
            return; //author note
        }

        throw new CommentAccessDeniedException(comment.getId());
    }
}

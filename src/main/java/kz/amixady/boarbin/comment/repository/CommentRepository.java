package kz.amixady.boarbin.comment.repository;

import kz.amixady.boarbin.comment.domain.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}

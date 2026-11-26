package kz.amixady.boarbin.comment.web;

import kz.amixady.boarbin.comment.domain.exception.CommentAccessDeniedException;
import kz.amixady.boarbin.comment.domain.exception.CommentNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CommentExceptionHandler {

    @ExceptionHandler(CommentNotFoundException.class)
    public ProblemDetail handleNotFound(CommentNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Comment Not Found");
        return problem;
    }

    @ExceptionHandler(CommentAccessDeniedException.class)
    public ProblemDetail handleAccessDenied(CommentAccessDeniedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        problem.setTitle("Forbidden");
        return problem;
    }
}

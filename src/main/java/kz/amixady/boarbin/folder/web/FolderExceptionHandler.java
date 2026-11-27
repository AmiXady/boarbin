package kz.amixady.boarbin.folder.web;

import kz.amixady.boarbin.folder.domain.exception.*;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FolderExceptionHandler {

    @ExceptionHandler(FolderNotFoundException.class)
    public ProblemDetail handleNotFound(FolderNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Folder Not Found");
        return problem;
    }

    @ExceptionHandler(FolderAccessDeniedException.class)
    public ProblemDetail handleAccessDenied(FolderAccessDeniedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        problem.setTitle("Forbidden");
        return problem;
    }

    @ExceptionHandler(DuplicateFolderNameException.class)
    public ProblemDetail handleDuplicateName(DuplicateFolderNameException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflict");
        return problem;
    }

    @ExceptionHandler(FolderLimitExceededException.class)
    public ProblemDetail handleLimitExceeded(FolderLimitExceededException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Bad Request");
        return problem;
    }

    @ExceptionHandler(InvalidFolderException.class)
    public ProblemDetail handleInvalidFolder(InvalidFolderException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid Folder");
        return problem;
    }
}
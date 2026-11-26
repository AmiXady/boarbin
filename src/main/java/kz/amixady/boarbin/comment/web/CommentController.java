package kz.amixady.boarbin.comment.web;

import jakarta.validation.Valid;
import kz.amixady.boarbin.comment.service.CommentService;
import kz.amixady.boarbin.comment.web.dto.CommentListRequest;
import kz.amixady.boarbin.comment.web.dto.CommentResponse;
import kz.amixady.boarbin.comment.web.dto.CreateCommentRequest;
import kz.amixady.boarbin.common.security.AuthenticatedUser;
import kz.amixady.boarbin.common.security.CurrentUser;
import kz.amixady.boarbin.common.web.CursorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notes/{slug}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public CursorResponse<CommentResponse> list(
            @PathVariable String slug,
            @Valid CommentListRequest request
    ) {
        return commentService.getByNoteSlug(slug, request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(
            @PathVariable String slug,
            @Valid @RequestBody CreateCommentRequest request,
            @CurrentUser AuthenticatedUser user
    ) {
        return commentService.create(slug, user.id(), request);
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable String slug,
            @PathVariable Long commentId,
            @CurrentUser AuthenticatedUser user
    ) {
        commentService.delete(slug, commentId, user);
    }
}

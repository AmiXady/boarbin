package kz.amixady.boarbin.comment.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        @NotBlank(message = "Comment content must not be blank")
        @Size(
                max = MAX_CONTENT_LENGTH,
                message = "Comment content must not exceed " + MAX_CONTENT_LENGTH + " characters"
        )
        String content
) {
    public static final int MAX_CONTENT_LENGTH = 2000;

    public CreateCommentRequest {
        if (content != null) {
            content = content.strip();
        }
    }
}

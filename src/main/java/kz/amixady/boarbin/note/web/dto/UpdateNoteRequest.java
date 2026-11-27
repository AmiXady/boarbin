package kz.amixady.boarbin.note.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Locale;

public record UpdateNoteRequest(
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,

        @NotBlank(message = "Content must not be blank")
        @Size(max = 524_288, message = "Content must not exceed 512 KB")
        String content,

        @Size(max = 32, message = "Syntax must not exceed 32 characters")
        @Pattern(regexp = "^[a-zA-Z0-9_+-]+$", message = "Invalid syntax format")
        String syntax,

        @Size(max = 10, message = "Maximum 10 tags are allowed")
        List<@NotBlank(message = "Tag must not be blank") String> tags
) {
    public UpdateNoteRequest {
        title = (title == null || title.isBlank()) ? null : title.trim();

        syntax = (syntax == null || syntax.isBlank())
                ? "plaintext"
                : syntax.trim().toLowerCase(Locale.ROOT);
    }

    public boolean hasTags() {
        return tags != null;
    }
}
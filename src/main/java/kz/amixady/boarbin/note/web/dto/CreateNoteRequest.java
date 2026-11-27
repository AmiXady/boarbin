package kz.amixady.boarbin.note.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

import java.util.List;

public record CreateNoteRequest(
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,

        @NotBlank(message = "Content must not be blank")
        @Size(max = 524_288, message = "Content must not exceed 512 KB")
        String content,

        @Size(max = 32, message = "Syntax must not exceed 32 characters")
        String syntax,

        @Positive(message = "Folder ID must be positive")
        Long folderId,

        @Size(max = 10, message = "Maximum 10 tags are allowed")
        List<@NotBlank(message = "Tag must not be blank") String> tags,

        @Min(value = 10, message = "TTL must be at least 10 seconds")
        @Max(value = 2_592_000, message = "TTL must not exceed 30 days")
        Long ttlSeconds,

        @Min(value = 1, message = "Max views must be at least 1")
        @Max(value = 100_000, message = "Max views must not exceed 100,000")
        Integer maxViews,

        Boolean burnAfterRead
) {
    public CreateNoteRequest {
        if (syntax == null || syntax.isBlank()) {
            syntax = "plaintext";
        }

        burnAfterRead = Boolean.TRUE.equals(burnAfterRead);
        tags = tags == null ? List.of() : tags;
    }

    @JsonIgnore
    @AssertTrue(message = "burnAfterRead cannot be true when maxViews is greater than 1")
    public boolean isViewsPolicyValid() {
        return !burnAfterRead || maxViews == null || maxViews == 1;
    }

    public boolean hasFolderId() {
        return folderId != null;
    }

    public boolean hasTags() {
        return !tags.isEmpty();
    }
}
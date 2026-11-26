package kz.amixady.boarbin.folder.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameFolderRequest(
        @NotBlank(message = "Folder name must not be blank")
        @Size(max = 64, message = "Folder name must not exceed 64 characters")
        String name
) {
    public RenameFolderRequest {
        name = name == null ? null : name.trim();
    }
}

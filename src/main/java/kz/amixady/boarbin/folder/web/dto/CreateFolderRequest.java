package kz.amixady.boarbin.folder.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateFolderRequest(
        @NotBlank(message = "Folder name must not be blank")
        @Size(max = 64, message = "Folder name must not exceed 64 characters")
        String name
) {
    public CreateFolderRequest {
        if (name != null) {
            name = name.strip();
        }
    }
}

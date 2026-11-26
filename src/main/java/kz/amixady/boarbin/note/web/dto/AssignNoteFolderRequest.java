package kz.amixady.boarbin.note.web.dto;

import jakarta.validation.constraints.Positive;

public record AssignNoteFolderRequest(
        @Positive(message = "Folder ID must be positive")
        Long folderId
) {

    public boolean hasFolderId(){
        return folderId != null;
    }
}
package kz.amixady.boarbin.folder.web.dto;

import java.time.Instant;

public record FolderResponse(
        Long id,
        String name,
        Instant createdAt
) {
}

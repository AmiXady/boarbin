package kz.amixady.boarbin.folder.mapper;

import kz.amixady.boarbin.folder.domain.Folder;
import kz.amixady.boarbin.folder.web.dto.FolderResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FolderMapper {

    public FolderResponse toResponse(Folder folder) {
        if (folder == null) {
            return null;
        }
        return new FolderResponse(
                folder.getId(),
                folder.getName().value(),
                folder.getCreatedAt()
        );
    }

    public List<FolderResponse> toResponses(List<Folder> folders) {
        if (folders == null || folders.isEmpty()) {
            return List.of();
        }
        return folders.stream()
                .map(this::toResponse)
                .toList();
    }
}

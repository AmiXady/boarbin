package kz.amixady.boarbin.folder.web;

import jakarta.validation.Valid;
import kz.amixady.boarbin.common.security.AuthenticatedUser;
import kz.amixady.boarbin.common.security.CurrentUser;
import kz.amixady.boarbin.folder.service.FolderService;
import kz.amixady.boarbin.folder.web.dto.CreateFolderRequest;
import kz.amixady.boarbin.folder.web.dto.FolderResponse;
import kz.amixady.boarbin.folder.web.dto.RenameFolderRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/folders")
@RequiredArgsConstructor
public class FolderController {

    private final FolderService folderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FolderResponse create(
            @Valid @RequestBody CreateFolderRequest request,
            @CurrentUser AuthenticatedUser user
    ) {
        return folderService.create(user.id(), request);
    }

    @GetMapping
    public List<FolderResponse> getMyFolders(
            @CurrentUser AuthenticatedUser user
    ) {
        return folderService.getMyFolders(user.id());
    }

    @PatchMapping("/{folderId}/rename")
    public FolderResponse rename(
            @PathVariable Long folderId,
            @Valid @RequestBody RenameFolderRequest request,
            @CurrentUser AuthenticatedUser user
    ) {
        return folderService.rename(folderId, user.id(), request);
    }

    @DeleteMapping("/{folderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long folderId,
            @CurrentUser AuthenticatedUser user
    ) {
        folderService.delete(folderId, user);
    }
}
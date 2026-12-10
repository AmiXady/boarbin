package kz.amixady.boarbin.note.web;

import jakarta.validation.Valid;
import kz.amixady.boarbin.security.AuthenticatedUser;
import kz.amixady.boarbin.security.CurrentUser;
import kz.amixady.boarbin.common.web.CursorResponse;
import kz.amixady.boarbin.note.service.NoteQueryService;
import kz.amixady.boarbin.note.service.NoteService;
import kz.amixady.boarbin.note.web.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notes")
@RequiredArgsConstructor
public class AuthorNoteController {

    private final NoteService noteService;
    private final NoteQueryService noteQueryService;


    @GetMapping("/my")
    public CursorResponse<MyNoteItemResponse> getMyNotes(
            @Valid MyNotesFilter filter,
            @CurrentUser AuthenticatedUser user
    ) {
        return noteQueryService.getMyNotes(user.id(), filter);
    }

    @PutMapping("/{slug}")
    public NoteResponse update(
            @PathVariable String slug,
            @Valid @RequestBody UpdateNoteRequest request,
            @CurrentUser AuthenticatedUser user
    ) {
        return noteService.update(slug, user.id(), request);
    }

    @PostMapping("/{slug}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(
            @PathVariable String slug,
            @CurrentUser AuthenticatedUser user
    ) {
        noteService.archive(slug, user.id());
    }

    @PostMapping("/{slug}/unarchive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unarchive(
            @PathVariable String slug,
            @CurrentUser AuthenticatedUser user
    ) {
        noteService.unarchive(slug, user.id());
    }

    @DeleteMapping("/{slug}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable String slug,
            @CurrentUser AuthenticatedUser user
    ) {
        noteService.delete(slug, user);
    }

    @PutMapping("/{slug}/pin")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pin(
            @PathVariable String slug,
            @CurrentUser AuthenticatedUser user
    ) {
        noteService.pin(slug, user.id());
    }

    @DeleteMapping("/{slug}/pin")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unpin(
            @PathVariable String slug,
            @CurrentUser AuthenticatedUser user
    ) {
        noteService.unpin(slug, user.id());
    }

    @PatchMapping("/{slug}/folder")
    public NoteResponse assignFolder(
            @PathVariable String slug,
            @Valid @RequestBody AssignNoteFolderRequest request,
            @CurrentUser AuthenticatedUser user
    ) {
        return noteService.assignFolder(slug, user.id(), request);
    }
}
package kz.amixady.boarbin.note.web;

import jakarta.validation.Valid;
import kz.amixady.boarbin.common.security.AuthenticatedUser;
import kz.amixady.boarbin.common.security.CurrentUser;
import kz.amixady.boarbin.note.service.NoteService;
import kz.amixady.boarbin.note.web.dto.CreateNoteRequest;
import kz.amixady.boarbin.note.web.dto.NoteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse create(@Valid @RequestBody CreateNoteRequest request,
                               @CurrentUser AuthenticatedUser user) {
        if (user == null) {
            return noteService.create(request);
        }

        return noteService.create(request, user.id());
    }

    @GetMapping("/{slug}")
    public NoteResponse open(@PathVariable String slug) {
        return noteService.open(slug);
    }
}

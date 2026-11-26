package kz.amixady.boarbin.note.port.impl;

import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.domain.exception.NoteNotFoundException;
import kz.amixady.boarbin.note.port.NoteCommentPort;
import kz.amixady.boarbin.note.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Component
@RequiredArgsConstructor
public class NoteCommentPortImpl implements NoteCommentPort {

    private final NoteRepository repository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Long getNoteId(String slug) {
        Note note = repository.findBySlug(slug)
                .filter(n -> n.isAvailable(clock.instant()))
                .filter(Note::hasNoViewLimit)
                .orElseThrow(() -> new NoteNotFoundException(slug));

        return note.getId();
    }

    @Override
    public NoteRef getNoteForCommentDeletion(String slug) {
        Note note = repository.findBySlug(slug)
                .orElseThrow(()->new NoteNotFoundException(slug));
        return new NoteRef(note.getId(), note.getAuthorId());
    }
}

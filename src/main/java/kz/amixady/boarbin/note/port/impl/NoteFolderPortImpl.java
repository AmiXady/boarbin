package kz.amixady.boarbin.note.port.impl;


import kz.amixady.boarbin.note.port.NoteFolderPort;
import kz.amixady.boarbin.note.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class NoteFolderPortImpl implements NoteFolderPort {

    private final NoteRepository noteRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void detachFolder(Long folderId) {
        noteRepository.clearFolderId(folderId);
    }
}

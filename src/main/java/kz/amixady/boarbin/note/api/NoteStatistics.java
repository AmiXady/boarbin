package kz.amixady.boarbin.note.api;


import kz.amixady.boarbin.note.repository.NoteQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class NoteStatistics implements NoteStatisticsApi {

    private final NoteQueryRepository repository;

    @Override
    public NoteStatistics getStatistics(Long userId, Instant now) {
        return repository.getStatistics(userId, now);
    }
}

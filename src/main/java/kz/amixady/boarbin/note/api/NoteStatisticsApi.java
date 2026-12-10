package kz.amixady.boarbin.note.api;

import java.time.Instant;

public interface NoteStatisticsApi {

    NoteStatistics getStatistics(Long userId, Instant now);

    record NoteStatistics(
            long totalNotes,
            long activeNotes,
            long archivedNotes,
            long expiredNotes,
            long exhaustedNotes,
            long notesWithoutFolder
    ) {
    }
}
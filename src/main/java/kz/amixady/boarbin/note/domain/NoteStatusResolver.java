package kz.amixady.boarbin.note.domain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NoteStatusResolver {

    public static Set<NoteStatus> resolve(
            Instant archivedAt,
            Instant expiresAt,
            Integer viewsLeft,
            Instant now
    ) {
        Set<NoteStatus> statuses = EnumSet.noneOf(NoteStatus.class);

        if (archivedAt != null) {
            statuses.add(NoteStatus.ARCHIVED);
        }

        if (expiresAt != null && !expiresAt.isAfter(now)) {
            statuses.add(NoteStatus.EXPIRED);
        }

        if (viewsLeft != null && viewsLeft == 0) {
            statuses.add(NoteStatus.EXHAUSTED);
        }

        if (statuses.isEmpty()) {
            statuses.add(NoteStatus.ACTIVE);
        }

        return statuses;
    }
}
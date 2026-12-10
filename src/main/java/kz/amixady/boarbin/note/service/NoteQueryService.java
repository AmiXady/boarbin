package kz.amixady.boarbin.note.service;

import kz.amixady.boarbin.common.web.CursorResponse;
import kz.amixady.boarbin.note.mapper.NoteMapper;
import kz.amixady.boarbin.note.repository.NoteQueryRepository;
import kz.amixady.boarbin.note.repository.NoteRow;
import kz.amixady.boarbin.note.web.dto.MyNoteItemResponse;
import kz.amixady.boarbin.note.web.dto.MyNotesFilter;
import kz.amixady.boarbin.note.web.dto.NoteCursor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoteQueryService {

    private final Clock clock;
    private final NoteMapper mapper;
    private final NoteQueryRepository queryRepository;

    public CursorResponse<MyNoteItemResponse> getMyNotes(Long authorId, MyNotesFilter filter) {
        Instant now = clock.instant();
        int limit = filter.limit();
        List<NoteRow> rows = queryRepository.findMyNotes(authorId, filter, now);

        boolean hasNext = rows.size() > limit;
        List<NoteRow> pageRows = hasNext ? rows.subList(0, limit) : rows;
        NoteCursor nextCursor = resolveNextCursor(pageRows, hasNext);
        List<MyNoteItemResponse> items = mapper.toMyItemResponses(pageRows, now);

        return CursorResponse.of(items, nextCursor, hasNext);
    }

    private static NoteCursor resolveNextCursor(
            List<NoteRow> pageRows,
            boolean hasNext
    ) {
        if (!hasNext || pageRows.isEmpty()) {
            return null;
        }

        NoteRow last = pageRows.getLast();

        return new NoteCursor(
                last.pinnedAt(),
                last.createdAt(),
                last.id()
        );
    }
}

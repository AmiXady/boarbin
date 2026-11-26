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
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoteQueryService {

    private final Clock clock;
    private final NoteMapper mapper;
    private final NoteQueryRepository queryRepository;

    public CursorResponse<MyNoteItemResponse> getMyActiveNotes(Long authorId, MyNotesFilter filter) {
        int limit = filter.limit();
        List<NoteRow> rows = queryRepository.findMyActiveNotes(authorId, filter, clock.instant());

        boolean hasNext = rows.size() > limit;
        List<NoteRow> pageRows = hasNext ? rows.subList(0, limit) : rows;
        String nextCursor = resolveNextCursor(pageRows, hasNext);
        List<MyNoteItemResponse> items = mapper.toMyItemResponses(pageRows);

        return new CursorResponse<>(items, nextCursor, hasNext);
    }

    private static String resolveNextCursor(List<NoteRow> pageRows, boolean hasNext) {
        if (!hasNext || pageRows.isEmpty()) {
            return null;
        }
        NoteRow last = pageRows.getLast();
        return NoteCursor.encode(last.createdAt(), last.id());
    }
}

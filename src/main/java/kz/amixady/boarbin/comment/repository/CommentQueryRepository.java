package kz.amixady.boarbin.comment.repository;

import kz.amixady.boarbin.comment.web.dto.CommentCursor;
import kz.amixady.boarbin.comment.web.dto.CommentListRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class CommentQueryRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public List<CommentRow> findByNoteId(Long noteId, CommentListRequest request) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, author_id, content, created_at
                FROM comments
                WHERE note_id = :noteId
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("noteId", noteId);

        if (request.hasCursor()) {
            CommentCursor cursor = CommentCursor.decode(request.cursor());
            sql.append(" AND (created_at, id) > (:cursorCreatedAt, :cursorId)");
            params.addValue("cursorCreatedAt", ts(cursor.createdAt()))
                    .addValue("cursorId", cursor.id());
        }

        sql.append(" ORDER BY created_at ASC, id ASC LIMIT :limit");
        params.addValue("limit", request.limit() + 1);

        return jdbc.query(sql.toString(), params, ROW_MAPPER);
    }

    private static final RowMapper<CommentRow> ROW_MAPPER = (rs, rowNum) -> new CommentRow(
            rs.getLong("id"),
            rs.getObject("author_id", Long.class),
            rs.getString("content"),
            toInstant(rs.getTimestamp("created_at"))
    );

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }

    private static Timestamp ts(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }
}

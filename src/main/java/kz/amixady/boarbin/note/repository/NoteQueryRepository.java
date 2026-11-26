package kz.amixady.boarbin.note.repository;

import kz.amixady.boarbin.note.web.dto.MyNotesFilter;
import kz.amixady.boarbin.note.web.dto.NoteCursor;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class NoteQueryRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public List<NoteRow> findMyActiveNotes(Long authorId, MyNotesFilter filter, Instant now) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, slug, title, syntax, folder_id, views_left, expires_at, created_at
                FROM notes
                WHERE author_id = :authorId
                  AND (expires_at IS NULL OR expires_at > :now)
                  AND (views_left IS NULL OR views_left > 0)
                  AND archived_at IS NULL
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("authorId", authorId)
                .addValue("now", ts(now));

        if (filter.hasSyntax()) {
            sql.append(" AND syntax = :syntax");
            params.addValue("syntax", filter.syntax());
        }

        if (filter.hasQuery()) {
            sql.append(" AND lower(title) LIKE :query ESCAPE '\\'");
            params.addValue("query", "%" + escapeLike(filter.query().toLowerCase(Locale.ROOT)) + "%");
        }

        NoteCursor cursor = filter.decodedCursor();
        if (cursor != null) {
            sql.append(" AND (created_at, id) < (:cursorCreatedAt, :cursorId)");
            params.addValue("cursorCreatedAt", ts(cursor.createdAt()))
                    .addValue("cursorId", cursor.id());
        }

        sql.append(" ORDER BY created_at DESC, id DESC LIMIT :limit");
        params.addValue("limit", filter.limit() + 1);

        return jdbc.query(sql.toString(), params, ROW_MAPPER);
    }

    private static final RowMapper<NoteRow> ROW_MAPPER = (rs, rowNum) -> new NoteRow(
            rs.getLong("id"),
            rs.getString("slug"),
            rs.getString("title"),
            rs.getString("syntax"),
            rs.getObject("folder_id", Long.class),
            rs.getObject("views_left", Integer.class),
            toInstant(rs.getTimestamp("expires_at")),
            rs.getTimestamp("created_at").toInstant()
    );

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }

    private static Timestamp ts(Instant instant) {
        return Timestamp.from(instant);
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}

package kz.amixady.boarbin.note.repository;

import kz.amixady.boarbin.note.api.NoteStatisticsApi.NoteStatistics;
import kz.amixady.boarbin.note.domain.NoteStatus;
import kz.amixady.boarbin.note.domain.NoteTag;
import kz.amixady.boarbin.note.web.dto.MyNotesFilter;
import kz.amixady.boarbin.note.web.dto.NoteCursor;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class NoteQueryRepository {

    private static final String STATISTICS_SQL = """
            SELECT
                COUNT(*) AS total_notes,
                COUNT(*) FILTER (
                    WHERE archived_at IS NULL
                      AND (expires_at IS NULL OR expires_at > :now)
                      AND (views_left IS NULL OR views_left > 0)
                ) AS active_notes,
                COUNT(*) FILTER (
                    WHERE archived_at IS NOT NULL
                ) AS archived_notes,
                COUNT(*) FILTER (
                    WHERE expires_at <= :now
                ) AS expired_notes,
                COUNT(*) FILTER (
                    WHERE views_left = 0
                ) AS exhausted_notes,
                COUNT(*) FILTER (
                    WHERE folder_id IS NULL
                ) AS notes_without_folder
            FROM notes
            WHERE user_id = :userId
            """;

    private static final String MY_NOTES_SQL = """
            SELECT id,
                   slug,
                   title,
                   syntax,
                   folder_id,
                   views_left,
                   expires_at,
                   archived_at,
                   pinned_at,
                   created_at,
                   ARRAY(
                       SELECT nt.tag
                       FROM note_tags nt
                       WHERE nt.note_id = notes.id
                   ) AS tags
            FROM notes
            WHERE user_id = :userId
            """;

    private static final String MY_NOTES_ORDER_SQL = """
             ORDER BY pinned_at DESC NULLS LAST,
                      created_at DESC,
                      id DESC
             LIMIT :limit
            """;

    private static final RowMapper<NoteRow> ROW_MAPPER = (rs, rowNum) ->
            new NoteRow(
                    rs.getLong("id"),
                    rs.getString("slug"),
                    rs.getString("title"),
                    rs.getString("syntax"),
                    rs.getObject("folder_id", Long.class),
                    Set.of((String[]) rs.getArray("tags").getArray()),
                    rs.getObject("views_left", Integer.class),
                    toInstant(rs.getTimestamp("expires_at")),
                    toInstant(rs.getTimestamp("archived_at")),
                    toInstant(rs.getTimestamp("pinned_at")),
                    rs.getTimestamp("created_at").toInstant()
            );

    private final NamedParameterJdbcTemplate jdbc;

    public NoteStatistics getStatistics(Long userId, Instant now) {
        var params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("now", ts(now));

        return jdbc.queryForObject(
                STATISTICS_SQL,
                params,
                (rs, rowNum) -> new NoteStatistics(
                        rs.getLong("total_notes"),
                        rs.getLong("active_notes"),
                        rs.getLong("archived_notes"),
                        rs.getLong("expired_notes"),
                        rs.getLong("exhausted_notes"),
                        rs.getLong("notes_without_folder")
                )
        );
    }

    public List<NoteRow> findMyNotes(
            Long userId,
            MyNotesFilter filter,
            Instant now
    ) {
        var sql = new StringBuilder(MY_NOTES_SQL);

        var params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("now", ts(now));

        applyStatusFilter(sql, filter.status());
        applySyntaxFilter(sql, params, filter);
        applyQueryFilter(sql, params, filter);
        applyFolderFilter(sql, params, filter);
        applyTagsFilter(sql, params, filter);
        applyCursor(sql, params, filter.decodedCursor());

        sql.append(MY_NOTES_ORDER_SQL);
        params.addValue("limit", filter.limit() + 1);

        return jdbc.query(sql.toString(), params, ROW_MAPPER);
    }

    private static void applyStatusFilter(
            StringBuilder sql,
            NoteStatus status
    ) {
        if (status == null) {
            return;
        }

        switch (status) {
            case ACTIVE -> sql.append("""
                     AND archived_at IS NULL
                     AND (expires_at IS NULL OR expires_at > :now)
                     AND (views_left IS NULL OR views_left > 0)
                    """);

            case ARCHIVED -> sql.append("""
                     AND archived_at IS NOT NULL
                    """);

            case EXPIRED -> sql.append("""
                     AND expires_at <= :now
                    """);

            case EXHAUSTED -> sql.append("""
                     AND views_left = 0
                    """);
        }
    }

    private static void applySyntaxFilter(
            StringBuilder sql,
            MapSqlParameterSource params,
            MyNotesFilter filter
    ) {
        if (!filter.hasSyntax()) {
            return;
        }

        sql.append(" AND syntax = :syntax");
        params.addValue("syntax", filter.syntax());
    }

    private static void applyQueryFilter(
            StringBuilder sql,
            MapSqlParameterSource params,
            MyNotesFilter filter
    ) {
        if (!filter.hasQuery()) {
            return;
        }

        String query = escapeLike(
                filter.query().toLowerCase(Locale.ROOT)
        );

        sql.append(" AND lower(title) LIKE :query ESCAPE '\\'");
        params.addValue("query", "%" + query + "%");
    }

    private static void applyFolderFilter(
            StringBuilder sql,
            MapSqlParameterSource params,
            MyNotesFilter filter
    ) {
        if (!filter.hasFolderId()) {
            return;
        }

        sql.append(" AND folder_id = :folderId");
        params.addValue("folderId", filter.folderId());
    }

    private static void applyTagsFilter(
            StringBuilder sql,
            MapSqlParameterSource params,
            MyNotesFilter filter
    ) {
        if (!filter.hasTags()) {
            return;
        }

        Set<String> tags = filter.tags().stream()
                .map(NoteTag::new)
                .map(NoteTag::value)
                .collect(Collectors.toSet());

        sql.append("""
                 AND (
                     SELECT COUNT(*)
                     FROM note_tags nt
                     WHERE nt.note_id = notes.id
                       AND nt.tag IN (:tags)
                 ) = :tagCount
                """);

        params.addValue("tags", tags)
                .addValue("tagCount", tags.size());
    }

    private static void applyCursor(
            StringBuilder sql,
            MapSqlParameterSource params,
            NoteCursor cursor
    ) {
        if (cursor == null) {
            return;
        }

        if (cursor.pinnedAt() != null) {
            sql.append("""
                     AND (
                         (pinned_at, created_at, id) <
                         (:cursorPinnedAt, :cursorCreatedAt, :cursorId)
                         OR pinned_at IS NULL
                     )
                    """);

            params.addValue("cursorPinnedAt", ts(cursor.pinnedAt()));
        } else {
            sql.append("""
                     AND pinned_at IS NULL
                     AND (created_at, id) <
                         (:cursorCreatedAt, :cursorId)
                    """);
        }

        params.addValue("cursorCreatedAt", ts(cursor.createdAt()))
                .addValue("cursorId", cursor.id());
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }

    private static Timestamp ts(Instant instant) {
        return Timestamp.from(instant);
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
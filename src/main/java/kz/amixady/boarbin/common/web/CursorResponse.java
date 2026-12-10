package kz.amixady.boarbin.common.web;

import kz.amixady.boarbin.common.pagination.Cursor;

import java.util.List;

public record CursorResponse<T>(
        List<T> items,
        String nextCursor,
        boolean hasNext
) {

    public static <T> CursorResponse<T> of(
            List<T> items,
            Cursor nextCursor,
            boolean hasNext
    ) {
        return new CursorResponse<>(
                items,
                nextCursor != null ? nextCursor.encode() : null,
                hasNext
        );
    }
}
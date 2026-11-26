package kz.amixady.boarbin.common.web;

import java.util.List;

public record CursorResponse<T>(
        List<T> items,
        String nextCursor,
        boolean hasNext
) {
}
package com.sentiexception.common.page;

import java.util.List;

public record CursorPageResult<T> (
        List<T> items,
        String nextCursor,
        boolean hasMore
) {
    public CursorPageResult(List<T> items, Cursor nextCursor, boolean hasMore) {
        this(
                items,
                CursorUtils.encodeCursor(nextCursor),
                hasMore
        );
    }
}
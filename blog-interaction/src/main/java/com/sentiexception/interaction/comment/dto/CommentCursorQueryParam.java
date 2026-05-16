package com.sentiexception.interaction.comment.dto;

import com.sentiexception.common.page.Cursor;
import com.sentiexception.common.page.CursorUtils;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CommentCursorQueryParam(
        String cursor,
        @Max(20)@Min(1)
        Integer size
) {

    public CommentCursorQueryParam {
        if (size == null) size = 10;
    }

    public Cursor decodedCursor() {
        if (cursor == null || cursor.isBlank()) return null;
        return CursorUtils.decodeCursor(cursor);
    }
}

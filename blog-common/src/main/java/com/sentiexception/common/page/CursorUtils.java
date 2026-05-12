package com.sentiexception.common.page;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class CursorUtils {

    private static final String SEPARATOR = "_";

    private CursorUtils() {
    }

    public static String encodeCursor(Cursor cursor) {
        if (cursor == null) {
            return null;
        }
        String raw = cursor.lastSortValue() + SEPARATOR + cursor.lastId();
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static Cursor decodeCursor(String encodedCursor) {
        if (encodedCursor == null || encodedCursor.isBlank()) {
            return null;
        }

        try {
            String raw = new String(
                    Base64.getUrlDecoder().decode(encodedCursor),
                    StandardCharsets.UTF_8
            );

            int separatorIndex = raw.lastIndexOf(SEPARATOR);
            if (separatorIndex <= 0 || separatorIndex == raw.length() - 1) {
                throw new IllegalArgumentException("游标格式错误");
            }

            Long lastSortValue = Long.valueOf(raw.substring(0, separatorIndex));
            Long lastId = Long.valueOf(raw.substring(separatorIndex + 1));

            return new Cursor(lastSortValue, lastId);
        } catch (Exception e) {
            throw new IllegalArgumentException("非法游标参数", e);
        }
    }
}

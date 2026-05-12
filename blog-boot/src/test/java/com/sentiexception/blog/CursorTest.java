package com.sentiexception.blog;

import com.sentiexception.common.page.Cursor;
import com.sentiexception.common.page.CursorUtils;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

public class CursorTest {

    @Test
    public void testCursorUtils() {
        LocalDateTime now = LocalDateTime.now();
        Cursor c = new Cursor(now, 1L);

        String encoded = CursorUtils.encodeCursor(c);
        System.out.println(encoded);

        Cursor decoded = CursorUtils.decodeCursor(encoded);
        System.out.println(c.lastSortValue() + "_" + c.lastId());
        System.out.println(decoded.lastSortValue() + "_" + decoded.lastId());

        assert c.lastSortValue().equals(decoded.lastSortValue());
    }
}

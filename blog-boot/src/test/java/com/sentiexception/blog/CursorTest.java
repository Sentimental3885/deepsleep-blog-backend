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
        System.out.println(c.lastSortTime() + "_" + c.lastId());
        System.out.println(decoded.lastSortTime() + "_" + decoded.lastId());

        assert c.lastSortTime().isEqual(decoded.lastSortTime());
    }
}

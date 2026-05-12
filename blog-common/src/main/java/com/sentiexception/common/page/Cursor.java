package com.sentiexception.common.page;

import java.time.LocalDateTime;
import java.time.ZoneId;

public record Cursor(Long lastSortValue, Long lastId) {

    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Shanghai");

    public Cursor(LocalDateTime lastSortTime, Long lastId) {
        this(lastSortTime == null ? null : lastSortTime.atZone(APP_ZONE).toEpochSecond(), lastId);
    }
}

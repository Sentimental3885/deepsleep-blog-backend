package com.sentiexception.common.page;

import java.time.LocalDateTime;

public record Cursor(String lastSortValue, Long lastId) {

    public Cursor(LocalDateTime lastSortTime, Long lastId) {
        this(lastSortTime == null ? null : lastSortTime.toString(), lastId);
    }

    public LocalDateTime lastSortTime() {
        return LocalDateTime.parse(lastSortValue);
    }
}

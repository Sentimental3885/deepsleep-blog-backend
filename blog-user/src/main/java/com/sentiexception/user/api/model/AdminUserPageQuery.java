package com.sentiexception.user.api.model;

public record AdminUserPageQuery(
        String keyword,
        Integer role,
        Integer status,
        Integer page,
        Integer size
) {
    public AdminUserPageQuery {
        if (page == null) page = 1;
        if (size == null) size = 20;
    }

    public Integer offset() {
        return (page - 1) * size;
    }
}

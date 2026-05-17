package com.sentiexception.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AdminUserPageQueryParam(
        String keyword,
        Integer role,
        Integer status,
        @Min(1)
        Integer page,
        @Min(10)@Max(100)
        Integer size
) {
    public AdminUserPageQueryParam {
        if (page == null) page = 1;
        if (size == null) size = 20;
    }

    public Integer offset() {
        return (page - 1) * size;
    }
}

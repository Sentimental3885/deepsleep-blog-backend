package com.sentiexception.content.category.vo;

import com.sentiexception.content.category.domain.entity.Category;

public record CategoryDetailVO(
        Long categoryId,
        String name,
        String description,
        Boolean enabled
) {

    public static CategoryDetailVO of(Category category) {
        return new CategoryDetailVO(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getEnabled()
        );
    }
}

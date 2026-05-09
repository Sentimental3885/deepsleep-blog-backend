package com.sentiexception.content.article.dto;

import com.sentiexception.common.page.Cursor;
import com.sentiexception.common.page.CursorUtils;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record MyArticleQueryParam(
        String cursor,
        @Max(50)@Min(1)
        Integer size,
        Integer status,
        String keyword,
        Long categoryId,
        String sort
) {

    public MyArticleQueryParam {
        if (size == null) size = 10;
        if (sort == null || sort.isBlank()) sort = ArticleSortType.UPDATED_DESC.getCode();
        else sort = sort.trim();
        if (keyword != null) {
            keyword = keyword.trim();
            if (keyword.isBlank()) keyword = null;
        }
    }

    public ArticleStatus articleStatus() {
        if (status == null) return null;
        return ArticleStatus.of(status);
    }

    public ArticleSortType sortType() {
        return ArticleSortType.of(sort);
    }

    public Cursor decodedCursor() {
        if (cursor == null || cursor.isBlank()) return null;
        return CursorUtils.decodeCursor(cursor);
    }
}

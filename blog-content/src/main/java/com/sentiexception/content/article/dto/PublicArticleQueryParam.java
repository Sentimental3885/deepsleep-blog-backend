package com.sentiexception.content.article.dto;

import com.sentiexception.common.page.Cursor;
import com.sentiexception.common.page.CursorUtils;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PublicArticleQueryParam(
        String cursor,
        @Max(50)@Min(1)
        Integer size,
        String keyword,
        Long categoryId,
        Long tagId,
        Long authorId, // 作者Id：主要用于某用户点进其他用户的空间时，查询这个用户的所有文章。
        String sort
) {

    public PublicArticleQueryParam {
        if (size == null) size = 10;
        if (sort == null || sort.isBlank()) sort = ArticleSortType.LATEST.getCode();
        else sort = sort.trim();
        if (keyword != null) {
            keyword = keyword.trim();
            if (keyword.isBlank()) keyword = null;
        }
    }

    public ArticleSortType sortType() {
        return ArticleSortType.of(sort);
    }

    public Cursor decodedCursor() {
        if (cursor == null || cursor.isBlank()) return null;
        return CursorUtils.decodeCursor(cursor);
    }
}
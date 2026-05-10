package com.sentiexception.content.article.vo;

import java.time.LocalDateTime;
import java.util.List;

public record MyArticleListItemVO(
        Long id,
        String title,
        String summary,
        String coverUrl,
        Long categoryId,
        String categoryName,
        List<ArticleTagVO> tags,
        Integer status,
        String statusDesc,
        Integer visibility,
        String visibilityDesc,
        Long viewCount,
        Long likeCount,
        Long commentCount,
        LocalDateTime publishedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
package com.sentiexception.content.article.dto;

import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record MyArticleListItemRow(
        Long id,
        String title,
        String summary,
        String coverKey,
        Long categoryId,
        String categoryName,
        ArticleStatus status,
        ArticleVisibility visibility,
        Long viewCount,
        Long likeCount,
        Long commentCount,
        Long hotScore,
        LocalDateTime publishedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
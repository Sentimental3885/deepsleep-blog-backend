package com.sentiexception.content.article.dto;

import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ArticleDetailRow(
        Long id,
        String title,
        String content,
        String summary,
        String coverKey,
        Long authorId,
        String authorName,
        Long categoryId,
        String categoryName,
        ArticleStatus status,
        ArticleVisibility visibility,
        Boolean deleted,
        Long viewCount,
        Long likeCount,
        Long commentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime publishedAt
) {
}

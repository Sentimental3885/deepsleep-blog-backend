package com.sentiexception.content.article.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PublicArticleListItemRow(
        Long id,
        String title,
        String summary,
        String coverKey,
        Long authorId,
        String authorName,
        String authorAvatarKey,
        Long categoryId,
        String categoryName,
        Long viewCount,
        Long likeCount,
        Long commentCount,
        Long hotScore,
        Boolean liked,
        LocalDateTime publishedAt
) {
}

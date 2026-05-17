package com.sentiexception.interaction.like.dto;

import java.time.LocalDateTime;

public record LikedArticleListItemRow(
        Long likeId,
        Long articleId,

        Long authorId,
        String authorNickname,
        String authorAvatarKey,

        String title,
        String summary,
        String coverKey,

        Long categoryId,
        String categoryName,

        Long viewCount,
        Long likeCount,
        Long commentCount,

        LocalDateTime publishedAt,
        LocalDateTime likedAt
) {
}

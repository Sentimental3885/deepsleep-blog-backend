package com.sentiexception.interaction.like.vo;

import java.time.LocalDateTime;

public record LikedArticleListItemVO(
        Long articleId,

        Long authorId,
        String authorNickname,
        String authorAvatarUrl,

        String title,
        String summary,
        String coverUrl,

        Long categoryId,
        String categoryName,

        Long viewCount,
        Long likeCount,
        Long commentCount,

        LocalDateTime publishedAt,
        LocalDateTime likedAt
) {
}

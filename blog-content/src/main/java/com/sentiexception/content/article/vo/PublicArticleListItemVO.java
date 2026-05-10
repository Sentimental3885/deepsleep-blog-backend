package com.sentiexception.content.article.vo;

import java.time.LocalDateTime;
import java.util.List;

public record PublicArticleListItemVO(
        Long id,
        String title,
        String summary,
        String coverUrl,
        Long authorId,
        String authorName,
        String authorAvatarUrl,
        Long categoryId,
        String categoryName,
        List<ArticleTagVO> tags,
        Long viewCount,
        Long likeCount,
        Long commentCount,
        Boolean liked,
        LocalDateTime publishedAt
) {
}
package com.sentiexception.content.article.vo;

import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.tag.domain.entity.Tag;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleDetailVO(
        Long id,
        String title,
        String content,
        String summary,
        String coverKey,
        Long authorId,
        String authorName,
        Long categoryId,
        String categoryName,
        List<ArticleTagVO> tags,
        ArticleStatus status,
        Long viewCount,
        Long likeCount,
        Long commentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime publishedAt
) {

    public static ArticleDetailVO of(Article article, Category category, List<Tag> tags) {
        List<ArticleTagVO> tagVOList = tags.stream()
                .map(tag -> new ArticleTagVO(tag.getId(), tag.getName()))
                .toList();

        return new ArticleDetailVO(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getSummary(),
                article.getCoverKey(),
                article.getAuthorId(),
                null,
                article.getCategoryId(),
                category == null ? null : category.getName(),
                tagVOList,
                article.getStatus(),
                article.getViewCount(),
                article.getLikeCount(),
                article.getCommentCount(),
                article.getCreatedAt(),
                article.getUpdatedAt(),
                article.getPublishedAt()
        );
    }
}

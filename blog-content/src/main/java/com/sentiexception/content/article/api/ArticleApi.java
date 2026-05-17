package com.sentiexception.content.article.api;

public interface ArticleApi {

    void validateInteractableArticle(Long articleId);

    void increaseCommentStats(Long articleId);

    void decreaseCommentStats(Long articleId, Integer deletedCount);

    void increaseLikeStats(Long articleId);

    void decreaseLikeStats(Long articleId);
}

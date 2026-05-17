package com.sentiexception.content.article.api;

public interface ArticleApi {

    void loadInteractableArticle(Long articleId);

    void increaseCommentStats(Long articleId);

    void decreaseCommentStats(Long articleId, Integer deletedCound);

    void increaseLikeStats(Long articleId);

    void decreaseLikeStats(Long articleId);
}

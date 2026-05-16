package com.sentiexception.interaction.like.service;

public interface ArticleLikeService {

    void likeArticle(Long articleId);

    void unlikeArticle(Long articleId);
}

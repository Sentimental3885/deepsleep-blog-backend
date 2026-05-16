package com.sentiexception.interaction.like.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import com.sentiexception.content.article.mapper.ArticleMapper;
import com.sentiexception.framework.security.context.CurrentUser;
import com.sentiexception.interaction.like.domain.entity.ArticleLike;
import com.sentiexception.interaction.like.mapper.ArticleLikeMapper;
import com.sentiexception.interaction.like.service.ArticleLikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ArticleLikeServiceImpl implements ArticleLikeService {

    private final ArticleLikeMapper articleLikeMapper;
    private final ArticleMapper articleMapper;

    @Override
    @Transactional
    public void likeArticle(Long articleId) {
        loadInteractableArticle(articleId);

        Long userId = CurrentUser.id();
        boolean liked = articleLikeMapper.exists(
                new LambdaQueryWrapper<ArticleLike>()
                        .eq(ArticleLike::getArticleId, articleId)
                        .eq(ArticleLike::getUserId, userId)
        );
        if (liked) {
            return;
        }

        ArticleLike articleLike = ArticleLike.builder()
                .articleId(articleId)
                .userId(userId)
                .build();
        articleLikeMapper.insert(articleLike);
        increaseLikeCount(articleId);
    }

    @Override
    @Transactional
    public void unlikeArticle(Long articleId) {
        loadInteractableArticle(articleId);

        int deleted = articleLikeMapper.delete(
                new LambdaQueryWrapper<ArticleLike>()
                        .eq(ArticleLike::getArticleId, articleId)
                        .eq(ArticleLike::getUserId, CurrentUser.id())
        );
        if (deleted > 0) {
            decreaseLikeCount(articleId);
        }
    }

    private Article loadInteractableArticle(Long articleId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BizException(BizCode.ARTICLE_NOT_FOUND);
        }
        if (article.getStatus() == ArticleStatus.BLOCKED) {
            throw new BizException(BizCode.ARTICLE_BLOCKED);
        }
        boolean publicVisible = article.getStatus() == ArticleStatus.PUBLISHED
                && article.getVisibility() == ArticleVisibility.PUBLIC;
        if (!publicVisible) {
            throw new BizException(BizCode.ARTICLE_NOT_PUBLISHED);
        }
        return article;
    }

    private void increaseLikeCount(Long articleId) {
        articleMapper.update(
                null,
                new LambdaUpdateWrapper<Article>()
                        .eq(Article::getId, articleId)
                        .setSql("like_count = coalesce(like_count, 0) + 1")
                        .setSql("hot_score = coalesce(hot_score, 0) + 3")
        );
    }

    private void decreaseLikeCount(Long articleId) {
        articleMapper.update(
                null,
                new LambdaUpdateWrapper<Article>()
                        .eq(Article::getId, articleId)
                        .setSql("like_count = case when coalesce(like_count, 0) > 0 then like_count - 1 else 0 end")
                        .setSql("hot_score = case when coalesce(hot_score, 0) > 3 then hot_score - 3 else 0 end")
        );
    }
}

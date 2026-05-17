package com.sentiexception.content.article.api.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.content.article.api.ArticleApi;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import com.sentiexception.content.article.mapper.ArticleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ArticleApiImpl implements ArticleApi {

    private final ArticleMapper articleMapper;

    @Override
    public void validateInteractableArticle(Long articleId) {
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
    }

    @Override
    public void increaseCommentStats(Long articleId) {
        articleMapper.increaseCommentStats(articleId);
    }

    @Override
    public void decreaseCommentStats(Long articleId, Integer deletedCount) {
        if (deletedCount > 0) {
            articleMapper.decreaseCommentStats(articleId, deletedCount);
        }
    }

    @Override
    public void increaseLikeStats(Long articleId) {
        articleMapper.update(
                null,
                new LambdaUpdateWrapper<Article>()
                        .eq(Article::getId, articleId)
                        .setSql("like_count = coalesce(like_count, 0) + 1")
                        .setSql("hot_score = coalesce(hot_score, 0) + 3")
        );
    }

    @Override
    public void decreaseLikeStats(Long articleId) {
        articleMapper.update(
                null,
                new LambdaUpdateWrapper<Article>()
                        .eq(Article::getId, articleId)
                        .setSql("like_count = case when coalesce(like_count, 0) > 0 then like_count - 1 else 0 end")
                        .setSql("hot_score = case when coalesce(hot_score, 0) > 3 then hot_score - 3 else 0 end")
        );
    }
}

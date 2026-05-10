package com.sentiexception.content.article.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sentiexception.auth.context.CurrentUser;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import com.sentiexception.content.article.dto.ArticleCreateRequest;
import com.sentiexception.content.article.dto.ArticleDraftRequest;
import com.sentiexception.content.article.dto.MyArticleQueryParam;
import com.sentiexception.content.article.dto.ArticleUpdateRequest;
import com.sentiexception.content.article.mapper.ArticleMapper;
import com.sentiexception.content.article.service.ArticleService;
import com.sentiexception.content.article.vo.ArticleDetailVO;
import com.sentiexception.content.article.vo.MyArticleListItemVO;
import com.sentiexception.content.article.vo.PublicArticleListItemVO;
import com.sentiexception.content.category.api.CategoryApi;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.tag.api.TagApi;
import com.sentiexception.content.tag.domain.entity.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final CategoryApi categoryApi;
    private final TagApi tagApi;

    @Override
    @Transactional
    public ArticleDetailVO create(ArticleCreateRequest request) {
        Long authorId = CurrentUser.id();
        Category category = categoryApi.loadEnabledCategory(request.categoryId());
        List<Tag> tags = tagApi.loadOrCreateTags(request.tagNames(), authorId);

        Article article = Article.builder()
                .authorId(authorId)
                .title(request.title())
                .summary(request.summary())
                .coverKey(request.coverKey())
                .content(request.content())
                .categoryId(category.getId())
                .status(ArticleStatus.PUBLISHED)
                .visibility(request.visibility())
                .publishedAt(LocalDateTime.now())
                .build();
        articleMapper.insert(article);

        tagApi.insertArticleTags(article.getId(), tags);
        return ArticleDetailVO.of(articleMapper.selectById(article.getId()), category, tags);
    }

    @Override
    @Transactional
    public ArticleDetailVO createDraft(ArticleDraftRequest request) {
        Long authorId = CurrentUser.id();
        Category category = categoryApi.loadEnabledCategory(request.categoryId());
        List<Tag> tags = tagApi.loadOrCreateTags(request.tagNames(), authorId);

        Article article = Article.builder()
                .authorId(authorId)
                .title(request.title())
                .summary(request.summary())
                .coverKey(request.coverKey())
                .content(request.content())
                .categoryId(category.getId())
                .status(ArticleStatus.DRAFT)
                .build();
        articleMapper.insert(article);

        tagApi.insertArticleTags(article.getId(), tags);
        return ArticleDetailVO.of(articleMapper.selectById(article.getId()), category, tags);
    }

    @Override
    @Transactional
    public ArticleDetailVO update(Long articleId, ArticleUpdateRequest request) {
        Article article = loadOwnedArticle(articleId);
        if (article.getStatus() == ArticleStatus.BLOCKED && !CurrentUser.isAdmin()) {
            throw new BizException(BizCode.ARTICLE_BLOCKED);
        }

        Category category = categoryApi.loadEnabledCategory(request.categoryId());
        List<Tag> tags = tagApi.loadOrCreateTags(request.tagNames(), article.getAuthorId());

        Article updatedArticle = Article.builder()
                .id(articleId)
                .title(request.title())
                .content(request.content())
                .summary(request.summary())
                .coverKey(request.coverKey())
                .categoryId(category.getId())
                .build();
        articleMapper.updateById(updatedArticle);

        tagApi.replaceArticleTags(articleId, tags);
        return ArticleDetailVO.of(articleMapper.selectById(articleId), category, tags);
    }

    @Override
    @Transactional
    public void delete(Long articleId) {
        loadOwnedArticle(articleId);
        LocalDateTime deletedAt = LocalDateTime.now();
        Article deletedArticle = Article.builder()
                .id(articleId)
                .deleted(true)
                .deletedAt(deletedAt)
                .build();
        articleMapper.updateById(deletedArticle);
        tagApi.deleteArticleTags(articleId);
    }

    @Override
    @Transactional
    public void publish(Long articleId) {
        Article article = loadOwnedArticle(articleId);
        if (article.getStatus() == ArticleStatus.PUBLISHED) {
            throw new BizException(BizCode.ARTICLE_ALREADY_PUBLISHED);
        }
        if (article.getStatus() != ArticleStatus.DRAFT) {
            throw new BizException(BizCode.ARTICLE_STATUS_INVALID);
        }

        Article publishedArticle = Article.builder()
                .id(articleId)
                .status(ArticleStatus.PUBLISHED)
                .visibility(ArticleVisibility.PUBLIC)
                .publishedAt(article.getPublishedAt() == null ? LocalDateTime.now() : article.getPublishedAt())
                .build();
        articleMapper.updateById(publishedArticle);
    }

    @Override
    @Transactional
    public void unpublish(Long articleId) {
        Article article = loadOwnedArticle(articleId);
        if (article.getStatus() == ArticleStatus.DRAFT) {
            throw new BizException(BizCode.ARTICLE_ALREADY_DRAFT);
        }
        if (article.getStatus() != ArticleStatus.PUBLISHED) {
            throw new BizException(BizCode.ARTICLE_STATUS_INVALID);
        }

        Article draftArticle = Article.builder()
                .id(articleId)
                .status(ArticleStatus.DRAFT)
                .build();
        articleMapper.updateById(draftArticle);
    }


    private Article loadOwnedArticle(Long articleId) {
        Article article = articleMapper.selectOne(
                new LambdaQueryWrapper<Article>()
                        .eq(Article::getId, articleId)
                        .eq(Article::getDeleted, false)
                        .last("limit 1")
        );
        if (article == null) {
            throw new BizException(BizCode.ARTICLE_NOT_FOUND);
        }
        if (!CurrentUser.id().equals(article.getAuthorId())) {
            throw new BizException(BizCode.NOT_ARTICLE_AUTHOR);
        }
        return article;
    }


    @Override
    public CursorPageResult<MyArticleListItemVO> myArticles(MyArticleQueryParam queryParam) {

        return null;
    }

    @Override
    public CursorPageResult<PublicArticleListItemVO> publicArticles(MyArticleQueryParam queryParam) {

        return null;
    }

    @Override
    public ArticleDetailVO articleDetail(Integer articleId) {

        return null;
    }

}

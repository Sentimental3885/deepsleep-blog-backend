package com.sentiexception.content.article.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sentiexception.auth.context.CurrentUser;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.common.page.Cursor;
import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import com.sentiexception.content.article.dto.ArticleSortType;
import com.sentiexception.content.article.dto.ArticleCreateRequest;
import com.sentiexception.content.article.dto.ArticleDraftRequest;
import com.sentiexception.content.article.dto.MyArticleQueryParam;
import com.sentiexception.content.article.dto.ArticleUpdateRequest;
import com.sentiexception.content.article.mapper.ArticleMapper;
import com.sentiexception.content.article.service.ArticleService;
import com.sentiexception.content.article.vo.ArticleDetailVO;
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
    public CursorPageResult<ArticleDetailVO> mine(MyArticleQueryParam queryParam) {
        Long authorId = CurrentUser.id();
        ArticleStatus articleStatus = queryParam.articleStatus();
        ArticleSortType sortType = queryParam.sortType();
        if (sortType == ArticleSortType.PUBLISHED_DESC && articleStatus == ArticleStatus.DRAFT) {
            return new CursorPageResult<>(List.of(), (Cursor) null, false);
        }

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getAuthorId, authorId)
                .eq(Article::getDeleted, false);

        if (articleStatus != null) {
            wrapper.eq(Article::getStatus, articleStatus);
        }
        if (sortType == ArticleSortType.PUBLISHED_DESC) {
            wrapper.ne(Article::getStatus, ArticleStatus.DRAFT);
        }
        if (queryParam.categoryId() != null) {
            wrapper.eq(Article::getCategoryId, queryParam.categoryId());
        }
        if (queryParam.keyword() != null) {
            wrapper.and(keyword -> keyword
                    .like(Article::getTitle, queryParam.keyword())
                    .or()
                    .like(Article::getSummary, queryParam.keyword())
                    .or()
                    .like(Article::getContent, queryParam.keyword())
            );
        }

        applyCursor(wrapper, queryParam);
        sortType.applyTo(wrapper);
        wrapper.last("limit " + (queryParam.size() + 1));

        List<Article> articles = articleMapper.selectList(wrapper);
        boolean hasMore = articles.size() > queryParam.size();
        List<Article> pageItems = hasMore ? articles.subList(0, queryParam.size()) : articles;
        Cursor nextCursor = hasMore ? nextCursor(pageItems.getLast(), sortType) : null;
        List<ArticleDetailVO> items = pageItems.stream()
                .map(article -> ArticleDetailVO.of(article, null, List.of()))
                .toList();

        return new CursorPageResult<>(items, nextCursor, hasMore);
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

    private void applyCursor(LambdaQueryWrapper<Article> wrapper, MyArticleQueryParam queryParam) {
        Cursor cursor = queryParam.decodedCursor();
        if (cursor == null) {
            return;
        }

        ArticleSortType sortType = queryParam.sortType();
        Object lastSortValue = parseLastSortValue(sortType, cursor.lastSortValue());

        wrapper.and(condition -> condition
                .lt(sortType.getColumn(), lastSortValue)
                .or(tie -> tie
                        .eq(sortType.getColumn(), lastSortValue)
                        .lt(Article::getId, cursor.lastId())
                )
        );
    }

    private Object parseLastSortValue(ArticleSortType sortType, String lastSortValue) {
        if (lastSortValue == null || lastSortValue.isBlank()) {
            throw new BizException(BizCode.BAD_REQUEST);
        }

        try {
            return switch (sortType.getValueType()) {
                case TIME -> LocalDateTime.parse(lastSortValue);
                case NUMBER -> Long.valueOf(lastSortValue);
            };
        } catch (RuntimeException e) {
            throw new BizException(BizCode.BAD_REQUEST);
        }
    }

    private Cursor nextCursor(Article article, ArticleSortType sort) {
        return new Cursor(sortValue(article, sort), article.getId());
    }

    private String sortValue(Article article, ArticleSortType sort) {
        return switch (sort) {
            case UPDATED_DESC -> article.getUpdatedAt().toString();
            case CREATED_DESC -> article.getCreatedAt().toString();
            case PUBLISHED_DESC -> article.getPublishedAt().toString();
            case VIEW_DESC -> String.valueOf(article.getViewCount());
            case LIKE_DESC -> String.valueOf(article.getLikeCount());
            case COMMENT_DESC -> String.valueOf(article.getCommentCount());
        };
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
}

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
import com.sentiexception.content.article.dto.*;
import com.sentiexception.content.article.mapper.ArticleMapper;
import com.sentiexception.content.article.service.ArticleService;
import com.sentiexception.content.article.vo.ArticleDetailVO;
import com.sentiexception.content.article.vo.ArticleTagVO;
import com.sentiexception.content.article.vo.MyArticleListItemVO;
import com.sentiexception.content.article.vo.PublicArticleListItemVO;
import com.sentiexception.content.category.api.CategoryApi;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.tag.api.TagApi;
import com.sentiexception.content.tag.api.model.TagInfo;
import com.sentiexception.content.tag.domain.entity.Tag;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final FileStorage fileStorageApi;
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
        Long authorId = CurrentUser.id();

        ArticleStatus status = queryParam.articleStatus();
        ArticleSortType sortType = queryParam.sortType();
        Cursor cursor = queryParam.decodedCursor();

        Long lastSortValue = null, lastId = null;
        if (cursor != null) {
            lastSortValue = cursor.lastSortValue();
            lastId = cursor.lastId();
        }

        Integer size = queryParam.size();
        Integer limit = size + 1;

        List<MyArticleListItemRow> rows = articleMapper.selectMyArticleCursorPage(
                authorId,
                status == null ? null : status.getCode(),
                queryParam.keyword(),
                queryParam.categoryId(),
                sortType.getCode(),
                lastSortValue,
                lastId,
                limit
        );

        boolean hasMore = rows.size() > size;
        if (hasMore) rows = rows.subList(0, size);

        Cursor nextCursor = null;
        if (hasMore) {
            nextCursor = buildNextCursor(rows.getLast(), sortType);
        }

        if (rows.isEmpty()) return CursorPageResult.emptyPage();

        List<Long> articleIds = rows.stream()
                .map(MyArticleListItemRow::id).toList();
        Map<Long, List<TagInfo>> articleTagMap = tagApi.selectArticleTagsBatch(articleIds);

        List<MyArticleListItemVO> items = rows.stream()
                .map(row -> toMyArticleListItemVO(row, articleTagMap.getOrDefault(row.id(), List.of())))
                .toList();

        return new CursorPageResult<>(items, nextCursor, hasMore);
    }

    private MyArticleListItemVO toMyArticleListItemVO(MyArticleListItemRow row, List<TagInfo> articleTagInfo) {
        String coverUrl = fileStorageApi.getUrl(row.coverKey());
        List<ArticleTagVO> tags = articleTagInfo.stream()
                .map(info -> new ArticleTagVO(info.id(), info.name()))
                .toList();

        ArticleStatus status = row.status();
        ArticleVisibility visibility = row.visibility();

        return MyArticleListItemVO.builder()
                .id(row.id())
                .title(row.title())
                .summary(row.summary())
                .coverUrl(coverUrl)
                .categoryId(row.categoryId())
                .categoryName(row.categoryName())
                .tags(tags)
                .status(status.getCode())
                .statusDesc(status.getDesc())
                .visibility(visibility.getCode())
                .visibilityDesc(visibility.getDesc())
                .viewCount(row.viewCount())
                .likeCount(row.likeCount())
                .commentCount(row.commentCount())
                .publishedAt(row.publishedAt())
                .createdAt(row.createdAt())
                .updatedAt(row.updatedAt())
                .build();
    }

    private Cursor buildNextCursor(MyArticleListItemRow lastRow, ArticleSortType sortType) {
        return switch (sortType) {
            case LATEST -> new Cursor(lastRow.createdAt(), lastRow.id());
            case HOTTEST -> new Cursor(lastRow.hotScore(), lastRow.id());
        };
    }

    @Override
    public CursorPageResult<PublicArticleListItemVO> publicArticles(PublicArticleQueryParam queryParam) {
        ArticleSortType sortType = queryParam.sortType();
        Cursor cursor = queryParam.decodedCursor();

        Long lastSortValue = null, lastId = null;
        if (cursor != null) {
            lastSortValue = cursor.lastSortValue();
            lastId = cursor.lastId();
        }

        Integer size = queryParam.size();
        Integer limit = size + 1;

        List<PublicArticleListItemRow> rows = articleMapper.selectPublicArticleCursorPage(
                queryParam.keyword(),
                queryParam.categoryId(),
                queryParam.tagId(),
                queryParam.authorId(),
                sortType.getCode(),
                lastSortValue,
                lastId,
                limit
        );

        boolean hasMore = rows.size() > size;
        if (hasMore) rows = rows.subList(0, size);

        Cursor nextCursor = null;
        if (hasMore) {
            nextCursor = buildNextCursor(rows.getLast(), sortType);
        }

        if (rows.isEmpty()) return CursorPageResult.emptyPage();

        List<Long> articleIds = rows.stream()
                .map(PublicArticleListItemRow::id)
                .toList();
        Map<Long, List<TagInfo>> articleTagMap = tagApi.selectArticleTagsBatch(articleIds);

        List<PublicArticleListItemVO> items = rows.stream()
                .map(row -> toPublicArticleListItemVO(row, articleTagMap.getOrDefault(row.id(), List.of())))
                .toList();

        return new CursorPageResult<>(items, nextCursor, hasMore);
    }

    private PublicArticleListItemVO toPublicArticleListItemVO(PublicArticleListItemRow row, List<TagInfo> articleTagInfo) {
        String coverUrl = fileStorageApi.getUrl(row.coverKey());
        List<ArticleTagVO> tags = articleTagInfo.stream()
                .map(info -> new ArticleTagVO(info.id(), info.name()))
                .toList();

        return new PublicArticleListItemVO(
                row.id(),
                row.title(),
                row.summary(),
                coverUrl,
                row.authorId(),
                row.authorName(),
                row.authorAvatarUrl(),
                row.categoryId(),
                row.categoryName(),
                tags,
                row.viewCount(),
                row.likeCount(),
                row.commentCount(),
                false,
                row.publishedAt()
        );
    }

    private Cursor buildNextCursor(PublicArticleListItemRow lastRow, ArticleSortType sortType) {
        return switch (sortType) {
            case LATEST -> new Cursor(lastRow.publishedAt(), lastRow.id());
            case HOTTEST -> new Cursor(lastRow.hotScore(), lastRow.id());
        };
    }

    @Override
    public ArticleDetailVO articleDetail(Long articleId) {
        ArticleDetailRow row = articleMapper.selectArticleDetailById(articleId);
        if (row == null) {
            throw new BizException(BizCode.ARTICLE_NOT_FOUND);
        }
        if (Boolean.TRUE.equals(row.deleted())) {
            throw new BizException(BizCode.ARTICLE_DELETED);
        }
        if (!canViewArticleDetail(row)) {
            if (row.status() == ArticleStatus.BLOCKED) {
                throw new BizException(BizCode.ARTICLE_BLOCKED);
            }
            throw new BizException(BizCode.ARTICLE_NOT_PUBLISHED);
        }

        articleMapper.increaseViewCount(articleId);
        Map<Long, List<TagInfo>> articleTagMap = tagApi.selectArticleTagsBatch(List.of(articleId));
        return toArticleDetailVO(row, articleTagMap.getOrDefault(articleId, List.of()));
    }

    private boolean canViewArticleDetail(ArticleDetailRow row) {
        if (CurrentUser.isLogin() && CurrentUser.isAdmin()) {
            return true;
        }

        boolean publicVisible = row.status() == ArticleStatus.PUBLISHED
                && row.visibility() == ArticleVisibility.PUBLIC;
        if (publicVisible) {
            return true;
        }

        return CurrentUser.isLogin()
                && CurrentUser.id().equals(row.authorId())
                && row.status() != ArticleStatus.BLOCKED;
    }

    private ArticleDetailVO toArticleDetailVO(ArticleDetailRow row, List<TagInfo> articleTagInfo) {
        List<ArticleTagVO> tags = articleTagInfo.stream()
                .map(info -> new ArticleTagVO(info.id(), info.name()))
                .toList();

        Long viewCount = row.viewCount() == null ? 1L : row.viewCount() + 1;

        return new ArticleDetailVO(
                row.id(),
                row.title(),
                row.content(),
                row.summary(),
                row.coverKey(),
                row.authorId(),
                row.authorName(),
                row.categoryId(),
                row.categoryName(),
                tags,
                row.status(),
                viewCount,
                row.likeCount(),
                row.commentCount(),
                row.createdAt(),
                row.updatedAt(),
                row.publishedAt()
        );
    }

}

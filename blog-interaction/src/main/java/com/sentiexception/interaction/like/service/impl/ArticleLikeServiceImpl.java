package com.sentiexception.interaction.like.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sentiexception.common.page.Cursor;
import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.content.article.api.ArticleApi;
import com.sentiexception.framework.security.context.CurrentUser;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import com.sentiexception.interaction.like.domain.entity.ArticleLike;
import com.sentiexception.interaction.like.dto.LikedArticleListItemRow;
import com.sentiexception.interaction.like.dto.LikedArticleQueryParam;
import com.sentiexception.interaction.like.mapper.ArticleLikeMapper;
import com.sentiexception.interaction.like.service.ArticleLikeService;
import com.sentiexception.interaction.like.vo.LikedArticleListItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleLikeServiceImpl implements ArticleLikeService {

    private final ArticleLikeMapper articleLikeMapper;
    private final ArticleApi articleApi;
    private final FileStorage fileStorage;

    @Override
    @Transactional
    public void likeArticle(Long articleId) {
        articleApi.validateInteractableArticle(articleId);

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
        articleApi.increaseLikeStats(articleId);
    }

    @Override
    @Transactional
    public void unlikeArticle(Long articleId) {
        articleApi.validateInteractableArticle(articleId);

        int deleted = articleLikeMapper.delete(
                new LambdaQueryWrapper<ArticleLike>()
                        .eq(ArticleLike::getArticleId, articleId)
                        .eq(ArticleLike::getUserId, CurrentUser.id())
        );
        if (deleted > 0) {
            articleApi.decreaseLikeStats(articleId);
        }
    }

    @Override
    public CursorPageResult<LikedArticleListItemVO> getLikedArticles(LikedArticleQueryParam queryParam) {
        Cursor cursor = queryParam.decodedCursor();
        List<LikedArticleListItemRow> rows = articleLikeMapper.selectLikedArticleCursorPage(
                CurrentUser.id(),
                cursor == null ? null : cursor.lastSortValue(),
                cursor == null ? null : cursor.lastId(),
                queryParam.size() + 1
        );

        boolean hasMore = rows.size() > queryParam.size();
        if (hasMore) rows = rows.subList(0, queryParam.size());
        if (rows.isEmpty()) return CursorPageResult.emptyPage();

        List<LikedArticleListItemVO> items = rows.stream()
                .map(this::toLikedArticleListItemVO)
                .toList();
        Cursor nextCursor = hasMore ? new Cursor(rows.getLast().likedAt(), rows.getLast().likeId()) : null;
        return new CursorPageResult<>(items, nextCursor, hasMore);
    }

    private LikedArticleListItemVO toLikedArticleListItemVO(LikedArticleListItemRow row) {
        return new LikedArticleListItemVO(
                row.articleId(),
                row.authorId(),
                row.authorNickname(),
                fileStorage.getUrl(row.authorAvatarKey()),
                row.title(),
                row.summary(),
                fileStorage.getUrl(row.coverKey()),
                row.categoryId(),
                row.categoryName(),
                row.viewCount(),
                row.likeCount(),
                row.commentCount(),
                row.publishedAt(),
                row.likedAt()
        );
    }
}

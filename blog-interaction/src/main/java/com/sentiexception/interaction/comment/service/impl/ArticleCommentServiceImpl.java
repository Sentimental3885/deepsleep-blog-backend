package com.sentiexception.interaction.comment.service.impl;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.common.page.Cursor;
import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.content.article.api.ArticleApi;
import com.sentiexception.framework.security.context.CurrentUser;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import com.sentiexception.interaction.comment.domain.entity.ArticleComment;
import com.sentiexception.interaction.comment.domain.enums.CommentStatus;
import com.sentiexception.interaction.comment.dto.ArticleCommentListItemRow;
import com.sentiexception.interaction.comment.dto.CommentCursorQueryParam;
import com.sentiexception.interaction.comment.dto.CommentReplyListItemRow;
import com.sentiexception.interaction.comment.dto.PostCommentRequest;
import com.sentiexception.interaction.comment.mapper.ArticleCommentMapper;
import com.sentiexception.interaction.comment.service.ArticleCommentService;
import com.sentiexception.interaction.comment.vo.ArticleCommentListItemVO;
import com.sentiexception.interaction.comment.vo.CommentReplyListItemVO;
import com.sentiexception.interaction.comment.vo.CommentUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleCommentServiceImpl implements ArticleCommentService {

    private final ArticleCommentMapper articleCommentMapper;
    private final ArticleApi articleApi;
    private final FileStorage fileStorage;

    @Override
    @Transactional
    public void postArticleComment(Long articleId, PostCommentRequest request) {
        articleApi.validateInteractableArticle(articleId);

        ArticleComment comment = ArticleComment.builder()
                .articleId(articleId)
                .userId(CurrentUser.id())
                .rootId(0L)
                .parentId(0L)
                .replyToUserId(null)
                .content(request.content())
                .status(CommentStatus.NORMAL)
                .build();

        articleCommentMapper.insert(comment);
        articleApi.increaseCommentStats(articleId);
    }

    @Override
    @Transactional
    public void replyComment(Long commentId, PostCommentRequest request) {
        ArticleComment repliedComment = loadNormalComment(commentId);
        articleApi.validateInteractableArticle(repliedComment.getArticleId());

        ArticleComment comment = ArticleComment.builder()
                .articleId(repliedComment.getArticleId())
                .userId(CurrentUser.id())
                .rootId(resolveRootId(repliedComment))
                .parentId(repliedComment.getId())
                .replyToUserId(repliedComment.getUserId())
                .content(request.content())
                .status(CommentStatus.NORMAL)
                .build();

        articleCommentMapper.insert(comment);
        articleApi.increaseCommentStats(repliedComment.getArticleId());
    }

    private Long resolveRootId(ArticleComment repliedComment) {
        Long rootId = repliedComment.getRootId();
        if (rootId == null || rootId == 0L) {
            return repliedComment.getId();
        }
        return rootId;
    }

    @Override
    @Transactional
    public void deleteMyComment(Long commentId) {
        ArticleComment comment = loadNormalComment(commentId);
        if (!CurrentUser.id().equals(comment.getUserId())) {
            throw new BizException(BizCode.COMMENT_NO_PERMISSION);
        }

        if (isRootComment(comment)) {
            int deletedCount = articleCommentMapper.countNormalCommentTree(comment.getArticleId(), comment.getId());
            articleCommentMapper.logicalDeleteCommentTree(comment.getArticleId(), comment.getId());
            articleApi.decreaseCommentStats(comment.getArticleId(), deletedCount);
            return;
        }
        int deletedCount = articleCommentMapper.logicalDeleteById(comment.getId());
        articleApi.decreaseCommentStats(comment.getArticleId(), deletedCount);
    }

    private boolean isRootComment(ArticleComment comment) {
        return (comment.getRootId() == null || comment.getRootId() == 0L)
                && (comment.getParentId() == null || comment.getParentId() == 0L);
    }

    @Override
    public CursorPageResult<ArticleCommentListItemVO> getArticleComments(
            Long articleId,
            CommentCursorQueryParam queryParam
    ) {
        Cursor cursor = queryParam.decodedCursor();
        List<ArticleCommentListItemRow> rows = articleCommentMapper.selectArticleCommentCursorPage(
                articleId,
                cursor == null ? null : cursor.lastSortValue(),
                cursor == null ? null : cursor.lastId(),
                queryParam.size() + 1
        );

        boolean hasMore = rows.size() > queryParam.size();
        if (hasMore) rows = rows.subList(0, queryParam.size());
        if (rows.isEmpty()) return CursorPageResult.emptyPage();

        List<ArticleCommentListItemVO> items = rows.stream()
                .map(this::toArticleCommentListItemVO)
                .toList();
        Cursor nextCursor = hasMore ? new Cursor(rows.getLast().createdAt(), rows.getLast().id()) : null;
        return new CursorPageResult<>(items, nextCursor, hasMore);
    }

    @Override
    public CursorPageResult<CommentReplyListItemVO> getCommentReplies(
            Long commentId,
            CommentCursorQueryParam queryParam
    ) {
        loadNormalComment(commentId);
        Cursor cursor = queryParam.decodedCursor();
        List<CommentReplyListItemRow> rows = articleCommentMapper.selectCommentReplyCursorPage(
                commentId,
                cursor == null ? null : cursor.lastSortValue(),
                cursor == null ? null : cursor.lastId(),
                queryParam.size() + 1
        );

        boolean hasMore = rows.size() > queryParam.size();
        if (hasMore) rows = rows.subList(0, queryParam.size());
        if (rows.isEmpty()) return CursorPageResult.emptyPage();

        List<CommentReplyListItemVO> items = rows.stream()
                .map(this::toCommentReplyListItemVO)
                .toList();
        Cursor nextCursor = hasMore ? new Cursor(rows.getLast().createdAt(), rows.getLast().id()) : null;
        return new CursorPageResult<>(items, nextCursor, hasMore);
    }

    private ArticleCommentListItemVO toArticleCommentListItemVO(ArticleCommentListItemRow row) {
        return new ArticleCommentListItemVO(
                row.id(),
                toCommentUserVO(row.userId(), row.nickname(), row.avatarKey()),
                row.content(),
                row.createdAt(),
                row.replyCount(),
                canDelete(row.userId())
        );
    }

    private CommentReplyListItemVO toCommentReplyListItemVO(CommentReplyListItemRow row) {
        return new CommentReplyListItemVO(
                row.id(),
                row.articleId(),
                row.rootId(),
                row.parentId(),
                toCommentUserVO(row.userId(), row.nickname(), row.avatarKey()),
                toCommentUserVO(row.replyToUserId(), row.replyToNickname(), row.replyToAvatarKey()),
                row.content(),
                row.createdAt(),
                canDelete(row.userId())
        );
    }

    private CommentUserVO toCommentUserVO(Long userId, String nickname, String avatarKey) {
        if (userId == null) return null;
        return new CommentUserVO(userId, nickname, fileStorage.getUrl(avatarKey));
    }

    private boolean canDelete(Long userId) {
        return CurrentUser.isLogin() && CurrentUser.id().equals(userId);
    }

    private ArticleComment loadNormalComment(Long commentId) {
        ArticleComment comment = articleCommentMapper.selectById(commentId);
        if (comment == null) {
            throw new BizException(BizCode.COMMENT_NOT_FOUND);
        }
        if (comment.getStatus() == CommentStatus.DELETED) {
            throw new BizException(BizCode.COMMENT_DELETED);
        }
        if (comment.getStatus() == CommentStatus.BLOCKED) {
            throw new BizException(BizCode.COMMENT_BLOCKED);
        }
        return comment;
    }

}

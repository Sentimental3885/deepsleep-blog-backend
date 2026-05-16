package com.sentiexception.interaction.comment.service.impl;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.framework.security.context.CurrentUser;
import com.sentiexception.interaction.comment.domain.entity.ArticleComment;
import com.sentiexception.interaction.comment.domain.enums.CommentStatus;
import com.sentiexception.interaction.comment.mapper.ArticleCommentMapper;
import com.sentiexception.interaction.dto.PostCommentRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.sentiexception.interaction.comment.service.ArticleCommentService;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ArticleCommentServiceImpl implements ArticleCommentService {

    private final ArticleCommentMapper articleCommentMapper;

    @Override
    @Transactional
    public void postArticleComment(Long articleId, PostCommentRequest request) {
        ArticleComment comment = ArticleComment.builder()
                .articleId(articleId)
                .userId(CurrentUser.id())
                .content(request.content())
                .status(CommentStatus.NORMAL)
                .build();

        articleCommentMapper.insert(comment);
    }

    @Override
    @Transactional
    public void replyComment(Long commentId, PostCommentRequest request) {
        ArticleComment repliedComment = articleCommentMapper.selectById(commentId);
        if (repliedComment == null || repliedComment.getStatus() != CommentStatus.NORMAL) {
            throw new BizException(BizCode.BAD_REQUEST, "被回复的评论不存在或不可回复");
        }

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
    }

    private Long resolveRootId(ArticleComment repliedComment) {
        Long rootId = repliedComment.getRootId();
        if (rootId == null || rootId == 0L) {
            return repliedComment.getId();
        }
        return rootId;
    }
}

package com.sentiexception.interaction.comment.service;

import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.interaction.comment.dto.CommentCursorQueryParam;
import com.sentiexception.interaction.comment.dto.PostCommentRequest;
import com.sentiexception.interaction.comment.vo.ArticleCommentListItemVO;
import com.sentiexception.interaction.comment.vo.CommentReplyListItemVO;

public interface ArticleCommentService {

    void postArticleComment(Long articleId, PostCommentRequest request);

    void replyComment(Long commentId, PostCommentRequest request);

    void deleteMyComment(Long commentId);

    CursorPageResult<ArticleCommentListItemVO> getArticleComments(Long articleId, CommentCursorQueryParam queryParam);

    CursorPageResult<CommentReplyListItemVO> getCommentReplies(Long commentId, CommentCursorQueryParam queryParam);
}

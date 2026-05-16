package com.sentiexception.interaction.comment.service;

import com.sentiexception.interaction.dto.PostCommentRequest;

public interface ArticleCommentService {

    void postArticleComment(Long articleId, PostCommentRequest request);

    void replyComment(Long commentId, PostCommentRequest request);
}

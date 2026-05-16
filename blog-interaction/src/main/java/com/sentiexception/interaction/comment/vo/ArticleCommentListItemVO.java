package com.sentiexception.interaction.comment.vo;

import java.time.LocalDateTime;

public record ArticleCommentListItemVO(
        Long id,
        CommentUserVO commentUser,
        String content,
        LocalDateTime createdAt,
        Long replyCount,
        Boolean deletable
) {
}

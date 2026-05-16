package com.sentiexception.interaction.comment.vo;

import java.time.LocalDateTime;

public record CommentReplyListItemVO(
        Long id,
        Long articleId,
        Long rootId,
        Long parentId,
        CommentUserVO user,
        CommentUserVO replyToUser,
        String content,
        LocalDateTime createdAt,
        Boolean deletable
) {
}

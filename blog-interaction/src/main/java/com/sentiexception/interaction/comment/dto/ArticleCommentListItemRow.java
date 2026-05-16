package com.sentiexception.interaction.comment.dto;

import java.time.LocalDateTime;

public record ArticleCommentListItemRow(
        Long id,
        Long userId,
        String nickname,
        String avatarKey,
        String content,
        LocalDateTime createdAt,
        Long replyCount
) {
}

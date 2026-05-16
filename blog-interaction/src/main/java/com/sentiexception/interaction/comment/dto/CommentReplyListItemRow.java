package com.sentiexception.interaction.comment.dto;

import java.time.LocalDateTime;

public record CommentReplyListItemRow(
        Long id,
        Long articleId,
        Long rootId,
        Long parentId,
        Long userId,
        String nickname,
        String avatarKey,
        Long replyToUserId,
        String replyToNickname,
        String replyToAvatarKey,
        String content,
        LocalDateTime createdAt
) {
}

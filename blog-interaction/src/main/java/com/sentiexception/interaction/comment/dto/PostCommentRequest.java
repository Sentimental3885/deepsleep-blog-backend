package com.sentiexception.interaction.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostCommentRequest(
        @NotBlank(message = "评论不能为空")
        @Size(max = 150, message = "评论不能超过150个字符")
        String content
) {
}

package com.sentiexception.interaction.comment.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CommentStatus  {

    NORMAL(0, "正常"),
    BLOCKED(1, "已屏蔽"),
    DELETED(2, "已删除");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static CommentStatus of(Integer code) {
        if (code == null) return null;
        for (CommentStatus status : values()) {
            if (status.code.equals(code)) return status;
        }
        throw new IllegalArgumentException("未知的评论状态：" + code);
    }
}
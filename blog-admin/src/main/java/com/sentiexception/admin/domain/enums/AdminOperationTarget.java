package com.sentiexception.admin.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AdminOperationTarget {

    USER(1, "用户"),
    ARTICLE(2, "文章"),
    COMMENT(3, "评论"),
    SYSTEM_CONFIG(4, "系统配置"),
    SENSITIVE_WORD(5, "敏感词");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static AdminOperationTarget of(Integer code) {
        if (code == null) throw new IllegalArgumentException("操作对象类型编号不能为空");
        for (AdminOperationTarget value : values()) {
            if (value.code.equals(code)) return value;
        }
        throw new IllegalArgumentException("非法操作对象类型编号");
    }
}
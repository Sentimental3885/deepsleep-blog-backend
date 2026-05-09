package com.sentiexception.content.article.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ArticleVisibility {

    PUBLIC(0, "公开"),
    PRIVATE(1, "仅自己可见");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ArticleVisibility of(Integer code) {
        if (code == null) return PUBLIC;
        for (ArticleVisibility value : values()) {
            if (value.code.equals(code)) return value;
        }
        throw new IllegalArgumentException("无效的文章可见性编号：" + code);
    }
}
package com.sentiexception.content.article.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ArticleSortType {

    LATEST(0, "最新"),
    HOTTEST(1, "最热");

    @JsonValue
    private final Integer code;
    private final String desc;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ArticleSortType of(Integer code) {
        if (code == null) return LATEST;
        for (ArticleSortType type : values()) {
            if (type.code.equals(code)) return type;
        }
        throw new IllegalArgumentException("无效的文章排序类型：" + code);
    }

}

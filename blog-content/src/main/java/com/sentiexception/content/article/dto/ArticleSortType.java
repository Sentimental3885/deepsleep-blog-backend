package com.sentiexception.content.article.dto;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.sentiexception.content.article.domain.entity.Article;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ArticleSortType {

    LATEST("latest", "最新"),
    HOTTEST("hottest", "最热");

    @JsonValue
    private final String code;
    private final String desc;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ArticleSortType of(String code) {
        if (code == null || code.isBlank()) return LATEST;
        for (ArticleSortType type : values()) {
            if (type.code.equals(code)) return type;
        }
        throw new IllegalArgumentException("无效的文章排序类型：" + code);
    }

}

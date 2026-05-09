package com.sentiexception.content.article.dto;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.sentiexception.content.article.domain.entity.Article;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ArticleSortType {

    UPDATED_DESC("updated_desc", "按更新时间倒序", Article::getUpdatedAt, SortValueType.TIME),
    CREATED_DESC("created_desc", "按创建时间倒序", Article::getCreatedAt, SortValueType.TIME),
    PUBLISHED_DESC("published_desc", "按发布时间倒序", Article::getPublishedAt, SortValueType.TIME),
    VIEW_DESC("view_desc", "按浏览量倒序", Article::getViewCount, SortValueType.NUMBER),
    LIKE_DESC("like_desc", "按点赞数倒序", Article::getLikeCount, SortValueType.NUMBER),
    COMMENT_DESC("comment_desc", "按评论数倒序", Article::getCommentCount, SortValueType.NUMBER);

    @JsonValue
    private final String code;
    private final String desc;
    private final SFunction<Article, ?> column;
    private final SortValueType valueType;


    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ArticleSortType of(String code) {
        if (code == null || code.isBlank()) return UPDATED_DESC;
        for (ArticleSortType sortType : values()) {
            if (sortType.code.equalsIgnoreCase(code.trim())) return sortType;
        }
        throw new IllegalArgumentException("无效的文章排序类型：" + code);
    }

    public void applyTo(LambdaQueryWrapper<Article> wrapper) {
        wrapper.orderByDesc(column).orderByDesc(Article::getId);
    }

    public enum SortValueType {
        TIME,
        NUMBER
    }
}
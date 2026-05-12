package com.sentiexception.content.tag.dto;

public record ArticleTagRow(
        Long articleId,
        Long tagId,
        String tagName
) {
}

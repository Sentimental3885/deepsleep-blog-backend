package com.sentiexception.content.article.dto;

import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

import java.util.List;

public record ArticleCreateRequest(
        @NotBlank
        @Length(max = 100)
        String title,

        @NotBlank
        String content,
        String summary,
        String coverKey,

        @NotBlank
        Long categoryId,
        List<Long> tagIds,
        ArticleVisibility visibility
) {
}

package com.sentiexception.content.article.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

import java.util.List;

public record ArticleDraftRequest(
        @NotBlank
        @Length(max = 100)
        String title,
        @NotBlank
        String content,
        String summary,
        String coverKey,
        Long categoryId,
        List<Long> tagIds
) {
}

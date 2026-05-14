package com.sentiexception.content.article.dto;

import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

import java.util.List;

public record ArticleCreateRequest(
        @NotBlank(message = "标题内容不能为空")
        @Length(max = 100, message = "标题不能超过100个字符")
        String title,

        @NotBlank(message = "正文不能为空")
        String content,
        String summary,
        String coverKey,

        @NotNull(message = "文章分类不能为空")
        Long categoryId,
        List<String> tagNames,
        @NotNull(message = "文章可见性不能为空")
        ArticleVisibility visibility
) {
}

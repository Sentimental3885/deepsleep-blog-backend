package com.sentiexception.content.article.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@TableName("article")
public class Article {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long authorId;
    private String title;
    private String summary;
    private String coverKey;
    private String content;
    private Long categoryId;
    private ArticleStatus status;
    private ArticleVisibility visibility;
    @TableField("is_pinned")
    private Boolean pinned;
    private LocalDateTime pinnedAt;
    private Long viewCount;
    private Long likeCount;
    private Long commentCount;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic(value = "0", delval = "1")
    private Boolean deleted;
    private LocalDateTime deletedAt;
}
package com.sentiexception.content.article.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("article")
public class Article {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long authorId;
    private String title;
    private String summary;
    private String coverUrl;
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
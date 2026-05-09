package com.sentiexception.content.tag.domain.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sentiexception.content.tag.domain.enums.TagStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@TableName("tag")
public class Tag {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String name;
    private String normalizedName;
    private Long createdBy;
    private Long articleCount;
    private TagStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
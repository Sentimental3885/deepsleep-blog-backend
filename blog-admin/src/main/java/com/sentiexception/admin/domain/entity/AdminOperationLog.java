package com.sentiexception.admin.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sentiexception.admin.domain.enums.AdminOperationType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@TableName("admin_operation_log")
public class AdminOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long operatorId;
    private AdminOperationType operationType;
    private Integer targetType;
    private Long targetId;
    private String reason;
    private String ip;
    private String userAgent;
    private String traceId;
    private LocalDateTime createdAt;
}
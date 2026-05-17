package com.sentiexception.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminUserBanRequest(
        @NotBlank(message = "封禁理由不能为空")
        @Size(max = 200, message = "封禁原因不能超过200个字符")
        String reason
) {
}

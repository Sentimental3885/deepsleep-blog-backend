package com.sentiexception.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LogOutRequest(
        @NotBlank(message = "refreshToken不能为空")
        String refreshToken
) {
}

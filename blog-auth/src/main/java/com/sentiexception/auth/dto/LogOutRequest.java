package com.sentiexception.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LogOutRequest(
        @NotBlank
        String refreshToken
) {
}

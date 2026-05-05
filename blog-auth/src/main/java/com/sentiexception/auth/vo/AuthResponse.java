package com.sentiexception.auth.vo;

public record AuthResponse(
        String accessToken,
        String refreshToken
) {}

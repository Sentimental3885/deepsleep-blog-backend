package com.sentiexception.infrastructure.jwt.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("blog.jwt-token")
public record JwtTokenProperties(
        String secret,
        Long accessTokenExpireSeconds,
        Long refreshTokenExpireSeconds
) {}

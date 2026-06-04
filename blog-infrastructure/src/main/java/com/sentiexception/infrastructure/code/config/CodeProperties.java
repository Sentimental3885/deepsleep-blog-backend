package com.sentiexception.infrastructure.code.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("blog.code")
public record CodeProperties(
        boolean enabled,
        String smsProvider,
        Long intervalLockExpireSeconds,
        Long codeExpireSeconds,
        Long maxFailNumber,
        String targetHashSecret
) {
}

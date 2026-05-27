package com.sentiexception.infrastructure.code.email.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("blog.emailcode")
public record EmailCodeProperties (
        boolean enabled,
        Long intervalLockExpireSeconds,
        Long emailCodeExpireSeconds,
        Long maxFailNumber,
        String emailHashSecret
) {
}

package com.sentiexception.infrastructure.sms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "blog.sms")
public record SmsProperties (
        boolean enabled, // 是否启用验证码功能
        String provider, // 短信验证码服务商
        Long intervalLockExpireSeconds, // 发送间隔锁过期时长（秒）
        Long smsCodeExpireSeconds,      // 短信验证码过期时长（秒）
        Long maxFailNumber,             // 短信过期前最大失败次数（次）
        Long tokenExpireSeconds,        // 验证成功token过期时长（秒）
        String phoneHashSecret          // 手机号HMAC-SHA256摘要所用密钥
) {
    public SmsProperties {
        if (phoneHashSecret == null || phoneHashSecret.isBlank()) {
            throw new IllegalArgumentException("请设置手机号哈希密钥");
        }
    }
}

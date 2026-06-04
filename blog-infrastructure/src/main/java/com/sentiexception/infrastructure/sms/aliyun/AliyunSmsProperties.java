package com.sentiexception.infrastructure.sms.aliyun;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aliyun.sms")
public record AliyunSmsProperties(
        String accessKeyId,
        String accessKeySecret,
        String endpoint,
        String schemeName,
        String signName,
        String templateCode
) {}

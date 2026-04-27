package com.sentiexception.infrastructure.oss;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aliyun.oss")
public record AliyunOssProperties (
        String accessKeyId,
        String accessKeySecret,
        String region,
        String endpoint,
        String bucket,
        Long presignedUrlExpireSeconds
) {}

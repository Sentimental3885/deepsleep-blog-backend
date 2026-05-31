package com.sentiexception.infrastructure.oss;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.CredentialsProvider;
import com.aliyun.sdk.service.oss2.credentials.StaticCredentialsProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AliyunOssProperties.class)
public class AliyunOssConfig {

    @Bean(destroyMethod = "close")
    public OSSClient ossClient(AliyunOssProperties ossProperties) {
        CredentialsProvider provider =
                new StaticCredentialsProvider(ossProperties.accessKeyId(), ossProperties.accessKeySecret());
        return OSSClient.newBuilder()
                .credentialsProvider(provider)
                .region(ossProperties.region())
                .endpoint(ossProperties.endpoint())
                .useCName(true)
                .build();
    }

    @Bean
    public AliyunOSSOperator aliyunOSSOperator(
            OSSClient ossClient,
            AliyunOssProperties ossProperties
    ) {
        return new AliyunOSSOperator(ossClient, ossProperties);
    }
}

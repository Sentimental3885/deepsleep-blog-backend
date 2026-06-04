package com.sentiexception.infrastructure.sms.aliyun;

import com.aliyun.credentials.models.Config;
import com.aliyun.dypnsapi20170525.Client;
import com.sentiexception.infrastructure.sms.SmsSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnBooleanProperty(prefix = "blog.code", name = "enabled")
@ConditionalOnProperty(prefix = "blog.code", name = "sms-provider", havingValue = "aliyun")
@EnableConfigurationProperties(AliyunSmsProperties.class)
public class AliyunSmsConfig {

    @Bean
    public Client smsClient(AliyunSmsProperties smsProperties) throws Exception {
        Config credentialConfig = new Config();
        credentialConfig.setType("access_key");
        credentialConfig.setAccessKeyId(smsProperties.accessKeyId());
        credentialConfig.setAccessKeySecret(smsProperties.accessKeySecret());
        com.aliyun.credentials.Client credentialClient =
                new com.aliyun.credentials.Client(credentialConfig);

        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config()
                .setCredential(credentialClient);

        config.endpoint = smsProperties.endpoint();
        return new Client(config);
    }

    @Bean
    public SmsSender aliyunSmsSender(
            Client smsClient,
            AliyunSmsProperties aliyunSmsProperties
    ) {
        return new AliyunSmsSender(
                smsClient, aliyunSmsProperties
        );
    }
}

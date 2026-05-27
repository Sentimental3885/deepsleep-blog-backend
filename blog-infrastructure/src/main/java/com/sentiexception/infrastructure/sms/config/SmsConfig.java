package com.sentiexception.infrastructure.sms.config;

import com.sentiexception.infrastructure.code.utils.VerificationCodeRandomGenerator;
import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.sms.api.SmsVerificationService;
import com.sentiexception.infrastructure.sms.core.SmsVerificationServiceImpl;
import com.sentiexception.infrastructure.sms.redis.SmsRedisOperator;
import com.sentiexception.infrastructure.sms.sender.SmsSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SmsProperties.class)
@ConditionalOnProperty(prefix = "blog.sms", name = "enabled", havingValue = "true")
public class SmsConfig {

    @Bean
    public VerificationCodeRandomGenerator smsRandomGenerator() {
        return new VerificationCodeRandomGenerator();
    }

    @Bean
    public SmsRedisOperator smsRedisOperator(
            RedisClient redis,
            SmsProperties smsProperties
    ) {
        return new SmsRedisOperator(redis, smsProperties);
    }

    @Bean
    public SmsVerificationService smsVerificationService(
            SmsSender smsSender,
            VerificationCodeRandomGenerator verificationCodeRandomGenerator,
            SmsRedisOperator smsRedisOperator
    ) {
        return new SmsVerificationServiceImpl(
                smsSender, verificationCodeRandomGenerator, smsRedisOperator
        );
    }


}

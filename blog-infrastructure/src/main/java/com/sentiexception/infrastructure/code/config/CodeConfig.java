package com.sentiexception.infrastructure.code.config;

import com.sentiexception.infrastructure.code.email.EmailVerificationService;
import com.sentiexception.infrastructure.code.email.EmailVerificationServiceImpl;
import com.sentiexception.infrastructure.code.sms.SmsVerificationService;
import com.sentiexception.infrastructure.code.sms.SmsVerificationServiceImpl;
import com.sentiexception.infrastructure.code.store.CodeStore;
import com.sentiexception.infrastructure.code.store.redis.RedisCodeStore;
import com.sentiexception.infrastructure.code.utils.VerificationCodeRandomGenerator;
import com.sentiexception.infrastructure.email.api.EmailSender;
import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.sms.SmsSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnBooleanProperty(prefix = "blog.code", name = "enabled")
@EnableConfigurationProperties(CodeProperties.class)
public class CodeConfig {

    @Bean
    public VerificationCodeRandomGenerator randomGenerator() {
        return new VerificationCodeRandomGenerator();
    }

    @Bean
    public CodeStore codeStore(RedisClient redis, CodeProperties codeProperties) {
        return new RedisCodeStore(redis, codeProperties);
    }

    @Bean
    public SmsVerificationService smsVerificationService(
            SmsSender smsSender,
            VerificationCodeRandomGenerator randomGenerator,
            CodeStore codeStore
    ) {
        return new SmsVerificationServiceImpl(
                smsSender, randomGenerator, codeStore
        );
    }

    @Bean
    public EmailVerificationService emailVerificationService(
            EmailSender emailSender,
            VerificationCodeRandomGenerator randomGenerator,
            CodeStore codeStore,
            CodeProperties codeProperties
    ) {
        return new EmailVerificationServiceImpl(
                emailSender, randomGenerator, codeStore, codeProperties
        );
    }
}

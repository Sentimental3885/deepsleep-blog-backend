package com.sentiexception.infrastructure.email.config;

import com.sentiexception.infrastructure.email.api.EmailSender;
import com.sentiexception.infrastructure.email.api.impl.EmailSenderImpl;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration
@EnableConfigurationProperties(EmailProperties.class)
public class EmailConfig {

    @Bean
    public EmailSender emailSender(
            JavaMailSender javaMailSender,
            EmailProperties emailProperties
    ) {
        return new EmailSenderImpl(javaMailSender, emailProperties);
    }
}

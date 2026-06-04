package com.sentiexception.infrastructure.email.config;

import com.sentiexception.infrastructure.email.api.EmailSender;
import com.sentiexception.infrastructure.email.api.EmailTemplateRenderer;
import com.sentiexception.infrastructure.email.api.impl.EmailSenderImpl;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.spring6.SpringTemplateEngine;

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

    @Bean
    public EmailTemplateRenderer emailTemplateRenderer(
            SpringTemplateEngine templateEngine
    ) {
        return new EmailTemplateRenderer(templateEngine);
    }
}

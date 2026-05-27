package com.sentiexception.infrastructure.code.email.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(EmailCodeProperties.class)
public class EmailCodeConfig {
}

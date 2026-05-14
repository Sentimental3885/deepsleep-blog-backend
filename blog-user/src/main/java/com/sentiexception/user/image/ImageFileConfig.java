package com.sentiexception.user.image;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ImageFileProperties.class)
public class ImageFileConfig {
}

package com.sentiexception.infrastructure.jwt.config;

import com.sentiexception.infrastructure.jwt.api.JwtTokenUtils;
import com.sentiexception.infrastructure.jwt.redis.TokenRedisOperator;
import com.sentiexception.infrastructure.redis.RedisClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtTokenProperties.class)
public class JwtConfig {

    @Bean
    public TokenRedisOperator tokenRedisOperator
            (RedisClient redisClient, JwtTokenProperties jwtTokenProperties) {
        return new TokenRedisOperator(redisClient, jwtTokenProperties);
    }

    @Bean
    public JwtTokenUtils jwtTokenUtils(JwtTokenProperties jwtTokenProperties) {
        return new JwtTokenUtils(jwtTokenProperties);
    }

}

package com.sentiexception.auth.config;

import com.sentiexception.auth.interceptor.AdminRoleInterceptor;
import com.sentiexception.auth.interceptor.JwtAuthenticationInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final JwtAuthenticationInterceptor jwtAuthenticationInterceptor;
    private final AdminRoleInterceptor adminRoleInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthenticationInterceptor)
                .excludePathPatterns("/auth/**", "/ping/public")
                .order(0);

        registry.addInterceptor(adminRoleInterceptor)
                .addPathPatterns("/ping/admin")
                .order(1);
    }
}

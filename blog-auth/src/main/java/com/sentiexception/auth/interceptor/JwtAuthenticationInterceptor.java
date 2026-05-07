package com.sentiexception.auth.interceptor;

import com.sentiexception.auth.context.CurrentUser;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.infrastructure.jwt.api.JwtPayload;
import com.sentiexception.infrastructure.jwt.api.JwtTokenUtils;
import com.sentiexception.infrastructure.jwt.redis.TokenRedisOperator;
import com.sentiexception.user.api.UserAuthApi;
import com.sentiexception.user.api.model.UserAuthInfo;
import com.sentiexception.user.domain.enums.UserRole;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationInterceptor implements HandlerInterceptor {

    private final JwtTokenUtils jwtTokenUtils;
    private final TokenRedisOperator redisOperator;
    private final UserAuthApi userAuthApi;

    private static final String TOKEN_HEADER = "token";

    private Integer loadTokenVersion(Long userId) {
        return redisOperator.getTokenVersion(userId)
                .orElseGet(() -> {
                    Integer tokenVersion = userAuthApi.getTokenVersion(userId)
                            .orElseThrow(() -> new BizException(BizCode.USER_NOT_FOUND));
                    redisOperator.storeTokenVersion(userId, tokenVersion);
                    return tokenVersion;
                });
    }

    private UserAuthInfo loadUser(Long userId) {
        return userAuthApi.loadTokenById(userId)
                .orElseThrow(() -> new BizException(BizCode.USER_NOT_FOUND));
    }

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {

        String accessToken = request.getHeader(TOKEN_HEADER);
        if (accessToken == null || accessToken.isBlank()) {
            throw new BizException(BizCode.UNAUTHORIZED);
        }

        try {
            JwtPayload payload = jwtTokenUtils.parse(accessToken);
            UserAuthInfo userAuthInfo = loadUser(payload.userId());
            if (!userAuthInfo.isAvailable()) {
                throw new BizException(BizCode.USER_NOT_AVAILABLE);
            }

            Integer tokenVersion = loadTokenVersion(payload.userId());
            if (!Objects.equals(payload.tokenVersion(), tokenVersion)) {
                throw new BizException(BizCode.UNAUTHORIZED);
            }

            CurrentUser.setDetail(
                    payload.userId(), UserRole.of(payload.role())
            );
        } catch (JwtException eje) {
            CurrentUser.removeDetail();
            throw new BizException(BizCode.UNAUTHORIZED);
        }

        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception ex
    ) {
        CurrentUser.removeDetail();
    }
}

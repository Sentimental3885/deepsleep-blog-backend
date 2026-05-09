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
import io.jsonwebtoken.ExpiredJwtException;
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
                            .orElseThrow(() -> new BizException(BizCode.AUTH_USER_NOT_FOUND));
                    redisOperator.storeTokenVersion(userId, tokenVersion);
                    return tokenVersion;
                });
    }

    private UserAuthInfo loadUser(Long userId) {
        return userAuthApi.loadTokenById(userId)
                .orElseThrow(() -> new BizException(BizCode.AUTH_USER_NOT_FOUND));
    }

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {

        String accessToken = request.getHeader(TOKEN_HEADER);
        if (accessToken == null || accessToken.isBlank()) {
            if (isPublicContentRequest(request)) {
                return true;
            }
            throw new BizException(BizCode.AUTH_ACCESS_TOKEN_MISSING);
        }

        try {
            JwtPayload payload = jwtTokenUtils.parse(accessToken);
            UserAuthInfo userAuthInfo = loadUser(payload.userId());
            if (!userAuthInfo.isAvailable()) {
                throw new BizException(BizCode.AUTH_USER_NOT_AVAILABLE);
            }

            Integer tokenVersion = loadTokenVersion(payload.userId());
            if (!Objects.equals(payload.tokenVersion(), tokenVersion)) {
                throw new BizException(BizCode.AUTH_TOKEN_VERSION_EXPIRED);
            }

            CurrentUser.setDetail(
                    payload.userId(), UserRole.of(payload.role())
            );
        } catch (ExpiredJwtException eje) {
            CurrentUser.removeDetail();
            throw new BizException(BizCode.AUTH_ACCESS_TOKEN_EXPIRED);
        } catch (JwtException je) {
            CurrentUser.removeDetail();
            throw new BizException(BizCode.AUTH_ACCESS_TOKEN_INVALID);
        }

        return true;
    }

    private boolean isPublicContentRequest(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }

        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isBlank() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        return path.equals("/api/posts")
                || (path.matches("/api/posts/[^/]+") && !path.equals("/api/posts/mine"))
                || path.matches("/api/users/[^/]+/posts")
                || path.matches("/api/categories/[^/]+/posts")
                || path.matches("/api/tags/[^/]+/posts");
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

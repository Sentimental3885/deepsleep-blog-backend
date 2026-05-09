package com.sentiexception.auth.interceptor;

import com.sentiexception.auth.context.CurrentUser;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminRoleInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {
        if (!CurrentUser.isLogin()) {
            throw new BizException(BizCode.UNAUTHORIZED);
        }

        if (!CurrentUser.isAdmin()) {
            throw new BizException(BizCode.AUTH_ADMIN_REQUIRED);
        }

        return true;
    }
}

package com.sentiexception.framework.security.context;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;

public final class CurrentUser {

    private static final ThreadLocal<CurrentUserDetails> currentUser = new ThreadLocal<>();

    private CurrentUser() {
    }

    public static void setDetail(Long userId, Role role) {
        currentUser.set(
                new CurrentUserDetails(userId, role)
        );
    }

    public static boolean isLogin() {
        CurrentUserDetails details = currentUser.get();
        return details != null && details.userId != null;
    }

    private static CurrentUserDetails currentUser() {
        if (isLogin()) return currentUser.get();
        throw new BizException(BizCode.UNAUTHORIZED);
    }

    public static Long id() {
        return currentUser().userId;
    }

    public static Role role() {
        return currentUser().role;
    }

    public static boolean isAdmin() {
        return currentUser().role == Role.ADMIN;
    }

    public static void removeDetail() {
        currentUser.remove();
    }

    record CurrentUserDetails(
            Long userId,
            Role role
    ) {}
}

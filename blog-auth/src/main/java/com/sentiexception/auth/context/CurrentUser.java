package com.sentiexception.auth.context;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.user.domain.enums.UserRole;

public final class CurrentUser {

    private static final ThreadLocal<CurrentUserDetails> currentUser = new ThreadLocal<>();

    private CurrentUser() {
    }

    public static void setDetail(Long userId, UserRole role) {
        currentUser.set(
                new CurrentUserDetails(userId,  role)
        );
    }

    private static CurrentUserDetails currentUser() {
        CurrentUserDetails details = currentUser.get();
        if (details == null || details.userId == null) {
            throw new BizException(BizCode.UNAUTHORIZED);
        }
        return details;
    }

    public static Long id() {
        return currentUser().userId;
    }

    public static UserRole role() {
        return currentUser().role;
    }

    public static boolean isAdmin() {
        return currentUser().role == UserRole.ADMIN;
    }

    public static void removeDetail() {
        currentUser.remove();
    }

    record CurrentUserDetails(
            Long userId,
            UserRole role
    ) {}
}

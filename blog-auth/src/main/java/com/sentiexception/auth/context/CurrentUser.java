package com.sentiexception.auth.context;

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

    public static Long id() {
        return currentUser.get().userId;
    }

    public static UserRole role() {
        return currentUser.get().role();
    }

    public static boolean isLogin() {
        return currentUser.get() != null;
    }

    public static boolean isAdmin() {
        return currentUser.get().role() == UserRole.ADMIN;
    }

    public static void removeDetail() {
        currentUser.remove();
    }

    record CurrentUserDetails(
            Long userId,
            UserRole role
    ) {}
}

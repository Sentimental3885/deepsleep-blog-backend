package com.sentiexception.user.api.model;

import com.sentiexception.infrastructure.jwt.api.JwtPayload;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;

public record UserAuthInfo(
        Long userId,
        String username,
        String passwordHash,
        UserRole role,
        UserStatus status,
        Integer tokenVersion
) {

    public boolean isAvailable() {
        return status == UserStatus.NORMAL;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public static UserAuthInfo of(User user) {
        return new UserAuthInfo(
                user.getId(), user.getUsername(), user.getPasswordHash(),
                user.getRole(), user.getStatus(), user.getTokenVersion()
        );
    }

    public JwtPayload toJwtPayload() {
        return new JwtPayload(userId, role.getCode(), tokenVersion);
    }
}
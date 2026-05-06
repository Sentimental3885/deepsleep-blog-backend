package com.sentiexception.user.api.model;

import com.sentiexception.infrastructure.jwt.api.JwtPayload;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;

public record UserTokenInfo(
        Long userId,
        String username,
        UserRole role,
        UserStatus status,
        Integer tokenVersion
) {
    public static UserTokenInfo of(User user) {
        return new UserTokenInfo(
                user.getId(), user.getUsername(), user.getRole(), user.getStatus(), user.getTokenVersion()
        );
    }

    public JwtPayload toJwtPayload() {
        return new JwtPayload(userId, role.getCode(), tokenVersion);
    }
}

package com.sentiexception.admin.vo;

import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;

import java.time.LocalDateTime;

public record AdminUserListItemVO(
        Long id,
        String username,
        String nickname,
        String avatarUrl,
        UserRole role,
        UserStatus status,
        Long articleCount,
        Long commentCount,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt
) {
}

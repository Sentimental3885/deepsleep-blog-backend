package com.sentiexception.user.dto;

import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;

import java.time.LocalDateTime;

public record AdminUserListItemRow(
        Long id,
        String username,
        String nickname,
        String avatarKey,
        UserRole role,
        UserStatus status,
        Long articleCount,
        Long commentCount,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt
) {
}

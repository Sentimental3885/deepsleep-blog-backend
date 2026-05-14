package com.sentiexception.user.vo;

import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CurrentUserProfileVO(
        Long id,
        String username,
        String nickname,
        String avatarUrl,
        String backgroundImageUrl,
        String bio,
        UserRole role,
        UserStatus status,
        LocalDateTime createdAt
) {
}

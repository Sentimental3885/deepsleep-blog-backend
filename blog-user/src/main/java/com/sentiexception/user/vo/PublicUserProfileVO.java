package com.sentiexception.user.vo;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PublicUserProfileVO(
        Long id,
        String username,
        String nickname,
        String avatarUrl,
        String backgroundImageUrl,
        String bio,
        LocalDateTime createdAt
) {
}

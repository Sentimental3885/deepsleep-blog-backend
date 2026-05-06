package com.sentiexception.infrastructure.jwt.redis;

import com.sentiexception.infrastructure.jwt.config.JwtTokenProperties;
import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.utils.HashUtils;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@RequiredArgsConstructor
public class TokenRedisOperator {

    private final RedisClient redis;
    private final JwtTokenProperties jwtTokenProperties;

    public void storeRefreshToken(Long userId, String refreshToken) {
        String refreshTokenHash = HashUtils.sha256Hex(refreshToken);
        redis.set(
                TokenRedisKeys.refreshTokenKey(refreshTokenHash),
                userId.toString(),
                Duration.ofSeconds(jwtTokenProperties.refreshTokenExpireSeconds())
        );
    }

    public boolean validateRefreshToken(Long userId, String refreshToken) {
        String refreshTokenHash = HashUtils.sha256Hex(refreshToken);
        String idStr = redis.get(TokenRedisKeys.refreshTokenKey(refreshTokenHash));

        return idStr != null && Long.parseLong(idStr) == userId;
    }

    public void deleteRefreshToken(String refreshToken) {
        String refreshTokenHash = HashUtils.sha256Hex(refreshToken);
        redis.del(TokenRedisKeys.refreshTokenKey(refreshTokenHash));
    }

    public void storeTokenVersion(Long userId, Integer version) {
        redis.set(TokenRedisKeys.tokenVersionKey(userId), version.toString());
    }

    public void deleteTokenVersionCache(Long userId) {
        redis.del(TokenRedisKeys.tokenVersionKey(userId));
    }

}

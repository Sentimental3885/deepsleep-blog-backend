package com.sentiexception.infrastructure.jwt.redis;

import com.sentiexception.infrastructure.jwt.config.JwtTokenProperties;
import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.utils.HashUtils;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.util.Optional;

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

    public Long consumeRefreshToken(String refreshToken) {
        String refreshTokenHash = HashUtils.sha256Hex(refreshToken);
        String idStr = redis.getdel(TokenRedisKeys.refreshTokenKey(refreshTokenHash));

        return idStr == null ? null : Long.valueOf(idStr);
    }

    public void storeTokenVersion(Long userId, Integer version) {
        redis.set(TokenRedisKeys.tokenVersionKey(userId), version.toString());
    }

    public Optional<Integer> getTokenVersion(Long userId) {
        return Optional.ofNullable(redis.get(TokenRedisKeys.tokenVersionKey(userId)))
                .map(Integer::valueOf);
    }

    public void deleteTokenVersionCache(Long userId) {
        redis.del(TokenRedisKeys.tokenVersionKey(userId));
    }

}

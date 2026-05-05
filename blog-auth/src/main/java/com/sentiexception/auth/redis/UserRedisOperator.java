package com.sentiexception.auth.redis;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.infrastructure.jwt.JwtTokenProperties;
import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.utils.HashUtils;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@RequiredArgsConstructor
public class UserRedisOperator {

    private final RedisClient redis;
    private final JwtTokenProperties jwtTokenProperties;

    public void storeRefreshToken(Long userId, String refreshToken) {
        String refreshTokenHash = HashUtils.sha256Hex(refreshToken);
        redis.set(
                UserRedisKeys.refreshTokenKey(refreshTokenHash),
                userId.toString(),
                Duration.ofSeconds(jwtTokenProperties.accessTokenExpireSeconds())
        );
    }

    public void validateRefreshToken(Long userId, String refreshToken) {
        String refreshTokenHash = HashUtils.sha256Hex(refreshToken);
        String idStr = redis.get(UserRedisKeys.refreshTokenKey(refreshTokenHash));

        if (idStr == null || Long.parseLong(idStr) != userId) {
            throw new BizException(BizCode.INVALID_REFRESH_TOKEN);
        }
    }

    public void deleteRefreshToken(String refreshToken) {
        String refreshTokenHash = HashUtils.sha256Hex(refreshToken);
        redis.del(UserRedisKeys.refreshTokenKey(refreshTokenHash));
    }

    public void storeTokenVersion(Long userId, Integer version) {
        redis.set(UserRedisKeys.tokenVersionKey(userId), version.toString());
    }

    public void deleteTokenVersionCache(Long userId) {
        redis.del(UserRedisKeys.tokenVersionKey(userId));
    }

}

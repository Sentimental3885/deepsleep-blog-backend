package com.sentiexception.infrastructure.code.store.redis;

import com.sentiexception.infrastructure.code.config.CodeProperties;
import com.sentiexception.infrastructure.code.exception.VerificationException;
import com.sentiexception.infrastructure.code.store.CodeScene;
import com.sentiexception.infrastructure.code.store.CodeStore;
import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.utils.HashUtils;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

import static com.sentiexception.infrastructure.code.exception.VerificationCodeErrorCode.*;

@RequiredArgsConstructor
public class RedisCodeStore implements CodeStore {

    private final RedisClient redis;
    private final CodeProperties codeProperties;

    @Override
    public void setIntervalLock(CodeScene scene, String target) {
        boolean locked =  redis.setIfAbsent(
                CodeRedisKeys.intervalKey(scene, targetHash(target)),
                "a",
                Duration.ofSeconds(codeProperties.intervalLockExpireSeconds())
        );

        if (!locked) throw new VerificationException(SEND_TOO_FREQUENTLY);
    }

    @Override
    public void releaseIntervalLock(CodeScene scene, String target) {
        redis.del(CodeRedisKeys.intervalKey(scene, targetHash(target)));
    }

    @Override
    public void codeStorage(CodeScene scene, String target, String code) {
        redis.set(
                CodeRedisKeys.codeKey(scene, targetHash(target)),
                code,
                Duration.ofSeconds(codeProperties.codeExpireSeconds())
        );
    }

    @Override
    public void codeVerify(CodeScene scene, String target, String code) {
        String targetHash = targetHash(target);
        String correctCode = redis.get(CodeRedisKeys.codeKey(scene, targetHash));

        if (correctCode == null) {
            throw new VerificationException(CODE_NOT_EXISTS);
        }

        if (!correctCode.equals(code)) {
            recordFailAttempt(scene, target);
            throw new VerificationException(CODE_INCORRECT);
        }

        redis.del(CodeRedisKeys.codeKey(scene, targetHash));
        redis.del(CodeRedisKeys.failKey(scene, targetHash));
    }

    /**
     * 记录失败次数，达到最大失败次数后抛出异常
     * @param scene 业务场景
     * @param target 用户手机号或邮箱
     */
    void recordFailAttempt(CodeScene scene, String target) {
        String targetHash = targetHash(target);

        long fail = redis.incrWithTtl(
                CodeRedisKeys.failKey(scene, targetHash),
                Duration.ofSeconds(codeProperties.codeExpireSeconds())
        );

        if (fail >= codeProperties.maxFailNumber()) {
            redis.del(CodeRedisKeys.codeKey(scene, targetHash));
            redis.del(CodeRedisKeys.failKey(scene, targetHash));
            throw new VerificationException(FAILED_ATTEMPTS_TOO_MUCH);
        }
    }

    @Override
    public void codeDelete(CodeScene scene, String target) {
        redis.del(CodeRedisKeys.codeKey(scene, targetHash(target)));
    }

    /**
     * 手机号或邮箱哈希摘要，用于组成redis key
     */
    private String targetHash(String target) {
        return HashUtils.hmacSha256Hex(target, codeProperties.targetHashSecret());
    }
}

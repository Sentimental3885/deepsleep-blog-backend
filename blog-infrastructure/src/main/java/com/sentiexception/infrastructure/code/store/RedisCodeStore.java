package com.sentiexception.infrastructure.code.store;

import com.sentiexception.infrastructure.code.email.api.EmailCodeScene;
import com.sentiexception.infrastructure.code.email.config.EmailCodeProperties;
import com.sentiexception.infrastructure.code.exception.EmailVerificationException;
import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.sms.exception.SmsErrorCode;
import com.sentiexception.infrastructure.sms.exception.SmsVerificationException;
import com.sentiexception.infrastructure.utils.HashUtils;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

import static com.sentiexception.infrastructure.code.exception.EmailVerificationErrorCode.*;

@RequiredArgsConstructor
public class RedisCodeStore implements CodeStore {

    private final RedisClient redis;
    private final EmailCodeProperties emailCodeProperties;

    @Override
    public void setIntervalLock(EmailCodeScene scene, String email) {
        boolean locked =  redis.setIfAbsent(
                EmailCodeRedisKeys.intervalKey(scene, emailHash(email)),
                "a",
                Duration.ofSeconds(emailCodeProperties.intervalLockExpireSeconds())
        );

        if (!locked) throw new EmailVerificationException(SEND_TOO_FREQUENTLY);
    }

    @Override
    public void releaseIntervalLock(EmailCodeScene scene, String email) {
        redis.del(EmailCodeRedisKeys.intervalKey(scene, emailHash(email)));
    }

    @Override
    public void emailCodeStorage(EmailCodeScene scene, String email, String code) {
        redis.set(
                EmailCodeRedisKeys.codeKey(scene, emailHash(email)),
                code,
                Duration.ofSeconds(emailCodeProperties.emailCodeExpireSeconds())
        );
    }

    @Override
    public void emailCodeVerify(EmailCodeScene scene, String email, String code) {
        String emailHash = emailHash(email);
        String correctCode = redis.get(EmailCodeRedisKeys.codeKey(scene, emailHash));

        if (correctCode == null) {
            throw new EmailVerificationException(CODE_NOT_EXISTS);
        }

        if (!correctCode.equals(code)) {
            recordFailAttempt(scene, email);
            throw new EmailVerificationException(CODE_INCORRECT);
        }

        redis.del(EmailCodeRedisKeys.codeKey(scene, emailHash));
        redis.del(EmailCodeRedisKeys.failKey(scene, emailHash));
    }

    /**
     * 记录失败次数，达到最大失败次数后抛出异常
     * @param scene 业务场景
     * @param email 用户邮箱
     */
    void recordFailAttempt(EmailCodeScene scene, String email) {
        String emailHash = emailHash(email);

        long fail = redis.incrWithTtl(
                EmailCodeRedisKeys.failKey(scene, emailHash),
                Duration.ofSeconds(emailCodeProperties.emailCodeExpireSeconds())
        );

        if (fail >= emailCodeProperties.maxFailNumber()) {
            redis.del(EmailCodeRedisKeys.codeKey(scene, emailHash));
            redis.del(EmailCodeRedisKeys.failKey(scene, emailHash));
            throw new EmailVerificationException(FAILED_ATTEMPTS_TOO_MUCH);
        }
    }

    /**
     * 邮箱哈希摘要，用于组成redis key
     */
    private String emailHash(String email) {
        return HashUtils.hmacSha256Hex(email, emailCodeProperties.emailHashSecret());
    }
}

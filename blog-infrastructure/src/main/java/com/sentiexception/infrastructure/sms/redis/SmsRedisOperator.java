package com.sentiexception.infrastructure.sms.redis;

import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.sms.api.SmsScene;
import com.sentiexception.infrastructure.sms.config.SmsProperties;
import com.sentiexception.infrastructure.sms.exception.SmsErrorCode;
import com.sentiexception.infrastructure.sms.exception.SmsVerificationException;
import com.sentiexception.infrastructure.utils.HashUtils;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@RequiredArgsConstructor
public class SmsRedisOperator {

    private final RedisClient redis;
    private final SmsProperties smsProperties;

    /**
     * 设置验证码间隔锁，若间隔锁已存在则抛出异常
     * @param scene 业务场景
     * @param phone 用户手机号
     */
    public void setIntervalLock(SmsScene scene, String phone) {
        boolean locked = redis.setIfAbsent(
                SmsRedisKeys.intervalKey(scene, phoneHash(phone)),
                "a",
                Duration.ofSeconds(smsProperties.intervalLockExpireSeconds())
        );

        if (!locked) throw new SmsVerificationException(SmsErrorCode.SEND_TOO_FREQUENTLY);
    }

    public void releaseIntervalLock(SmsScene scene, String phone) {
        redis.del(SmsRedisKeys.intervalKey(scene, phoneHash(phone)));
    }

    /**
     * 存储验证码至redis
     * @param scene 业务场景
     * @param phone 用户手机号
     * @param smsCode 验证码
     */
    public void smsCodeStorage(SmsScene scene, String phone, String smsCode) {
        redis.set(
                SmsRedisKeys.codeKey(scene, phoneHash(phone)),
                smsCode,
                Duration.ofSeconds(smsProperties.smsCodeExpireSeconds())
        );
    }

    /**
     * 验证码校验
     * @param scene 业务场景
     * @param phone 用户手机号
     * @param smsCode 验证码
     */
    public void smsCodeVerify(SmsScene scene, String phone, String smsCode) {
        String phoneHash = phoneHash(phone);
        String correctCode = redis.get(SmsRedisKeys.codeKey(scene, phoneHash));

        if (correctCode == null) {
            throw new SmsVerificationException(SmsErrorCode.CODE_NOT_EXISTS);
        }

        if (!correctCode.equals(smsCode)) {
            recordFailAttempt(scene, phone);
            throw new SmsVerificationException(SmsErrorCode.CODE_INCORRECT);
        }

        redis.del(SmsRedisKeys.codeKey(scene, phoneHash));
        redis.del(SmsRedisKeys.failKey(scene, phoneHash));
    }

    /**
     * 记录失败次数，达到最大失败次数后抛出异常
     * @param scene 业务场景
     * @param phone 用户手机号
     */
    void recordFailAttempt(SmsScene scene, String phone) {
        String phoneHash = phoneHash(phone);

        long fail = redis.incrWithTtl(
                SmsRedisKeys.failKey(scene, phoneHash),
                Duration.ofSeconds(smsProperties.smsCodeExpireSeconds())
        );

        if (fail >= smsProperties.maxFailNumber()) {
            redis.del(SmsRedisKeys.codeKey(scene, phoneHash));
            redis.del(SmsRedisKeys.failKey(scene, phoneHash));
            throw new SmsVerificationException(SmsErrorCode.FAILED_ATTEMPTS_TOO_MUCH);
        }
    }

    /**
     * 存储验证成功token
     * @param scene 业务场景
     * @param phone 手机号
     * @param token 验证成功token
     */
    public void setToken(SmsScene scene, String phone, String token) {
        redis.set(
                SmsRedisKeys.tokenKey(scene, tokenHash(token)),
                phone,
                Duration.ofSeconds(smsProperties.tokenExpireSeconds())
        );
    }

    /**
     * 校验验证成功token，校验成功则删除之
     * @param scene 业务场景
     * @param token 验证成功token
     * @return 若校验成功，返回token对应用户手机号
     */
    public String consumeToken(SmsScene scene, String token) {
        String tokenKey = SmsRedisKeys.tokenKey(scene, tokenHash(token));

        String phone = redis.getdel(tokenKey);
        if (phone == null) {
            throw new SmsVerificationException(SmsErrorCode.INVALID_TOKEN);
        }

        return phone;
    }

    /**
     * 手机号哈希摘要，用于组成redis key
     */
    private String phoneHash(String phone) {
        return HashUtils.hmacSha256Hex(phone, smsProperties.phoneHashSecret());
    }

    /**
     * token哈希摘要，用于组成redis key
     */
    private String tokenHash(String token) {
        return HashUtils.sha256Hex(token);
    }

}

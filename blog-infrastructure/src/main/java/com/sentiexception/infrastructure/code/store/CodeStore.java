package com.sentiexception.infrastructure.code.store;

import com.sentiexception.infrastructure.code.email.api.EmailCodeScene;

public interface CodeStore {
    /**
     * 设置验证码间隔锁，若间隔锁已存在则抛出异常
     * @param scene 业务场景
     * @param email 用户邮箱
     */
    void setIntervalLock(EmailCodeScene scene, String email);

    /**
     * 释放间隔锁
     * @param scene 业务场景
     * @param email 用户邮箱
     */
    void releaseIntervalLock(EmailCodeScene scene, String email);

    /**
     * 存储验证码至redis
     * @param scene 业务场景
     * @param email 用户邮箱
     * @param code 验证码
     */
    void emailCodeStorage(EmailCodeScene scene, String email, String code);

    /**
     * 验证码校验
     * @param scene 业务场景
     * @param email 用户手机号
     * @param code 验证码
     */
    void emailCodeVerify(EmailCodeScene scene, String email, String code);
}

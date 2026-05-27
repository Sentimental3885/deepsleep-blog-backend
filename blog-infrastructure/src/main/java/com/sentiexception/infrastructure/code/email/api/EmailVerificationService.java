package com.sentiexception.infrastructure.code.email.api;

import com.sentiexception.infrastructure.code.exception.EmailVerificationException;

public interface EmailVerificationService {

    /**
     * 给用户发送验证码
     * @param scene 业务类型对象，用于指定需要验证码的业务
     * @param email 用户邮箱
     */
    void sendEmailCode(EmailCodeScene scene, String email);

    /**
     * 校验用户输入的验证码是否正确，并在验证成功后发放手机号验证令牌
     * @param scene 业务类型对象，用于指定需要验证码的业务
     * @param email 用户手机号
     * @param code 用户输入的验证码
     * @throws EmailVerificationException 当验证失败，抛出异常
     */
    void checkSmsCode(EmailCodeScene scene, String email, String code);

}

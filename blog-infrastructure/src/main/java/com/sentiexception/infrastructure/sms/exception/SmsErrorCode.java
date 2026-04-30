package com.sentiexception.infrastructure.sms.exception;

public enum SmsErrorCode {

    /**
     * 对同一手机号的验证码发送过于频繁
     */
    SEND_TOO_FREQUENTLY,

    /**
     * 还未对改手机号发送验证码
     */
    CODE_NOT_EXISTS,

    /**
     * 验证码错误
     */
    CODE_INCORRECT,

    /**
     * 验证码错误重试次数过多
     */
    FAILED_ATTEMPTS_TOO_MUCH,

    /**
     * 验证通过令牌校验失败
     */
    INVALID_TOKEN
}

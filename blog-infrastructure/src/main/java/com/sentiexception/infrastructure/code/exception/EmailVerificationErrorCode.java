package com.sentiexception.infrastructure.code.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EmailVerificationErrorCode {

    SEND_TOO_FREQUENTLY("对同一邮箱的验证码发送过于频繁"),

    CODE_NOT_EXISTS("还未对该邮箱发送验证码"),

    CODE_INCORRECT("验证码错误"),

    FAILED_ATTEMPTS_TOO_MUCH("验证码错误");

    private final String msg;
}

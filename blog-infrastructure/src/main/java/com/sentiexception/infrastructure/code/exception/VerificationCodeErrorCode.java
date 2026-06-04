package com.sentiexception.infrastructure.code.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum VerificationCodeErrorCode {

    SEND_TOO_FREQUENTLY("对同一目标的验证码发送过于频繁"),

    CODE_NOT_EXISTS("还未对该目标发送验证码"),

    CODE_INCORRECT("验证码错误"),

    FAILED_ATTEMPTS_TOO_MUCH("验证码校验失败次数过多");

    private final String msg;
}

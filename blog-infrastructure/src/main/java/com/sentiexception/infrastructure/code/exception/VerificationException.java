package com.sentiexception.infrastructure.code.exception;

import lombok.Getter;

public class VerificationException extends RuntimeException {

    @Getter
    private final VerificationCodeErrorCode errorCode;

    private static final String VERIFICATION_EXCEPTION_MESSAGE = "验证码校验过程内异常";

    public VerificationException(VerificationCodeErrorCode errorCode) {
        super(VERIFICATION_EXCEPTION_MESSAGE);
        this.errorCode = errorCode;
    }
}

package com.sentiexception.infrastructure.code.exception;

import lombok.Getter;

public class EmailVerificationException extends RuntimeException {

    @Getter
    private final EmailVerificationErrorCode errorCode;

    private static final String EMAIL_VERIFICATION_EXCEPTION_MESSAGE = "验证码校验过程内异常";

    public EmailVerificationException(EmailVerificationErrorCode errorCode) {
        super(EMAIL_VERIFICATION_EXCEPTION_MESSAGE);
        this.errorCode = errorCode;
    }
}

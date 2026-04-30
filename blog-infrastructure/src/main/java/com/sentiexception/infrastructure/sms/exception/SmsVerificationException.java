package com.sentiexception.infrastructure.sms.exception;

import lombok.Getter;

public class SmsVerificationException extends RuntimeException {

    @Getter
    private final SmsErrorCode smsErrorCode;

    private static final String SMS_VERIFICATION_EXCEPTION_MESSAGE = "验证码校验过程内异常";

    public SmsVerificationException(SmsErrorCode smsErrorCode) {
        super(SMS_VERIFICATION_EXCEPTION_MESSAGE);
        this.smsErrorCode = smsErrorCode;
    }
}

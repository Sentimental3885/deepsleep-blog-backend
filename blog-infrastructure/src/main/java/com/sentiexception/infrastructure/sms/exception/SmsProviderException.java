package com.sentiexception.infrastructure.sms.exception;

public class SmsProviderException extends RuntimeException {
    public SmsProviderException(String message) {
        super(message);
    }
}

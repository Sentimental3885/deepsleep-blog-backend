package com.sentiexception.infrastructure.exception;

public class OssDeleteException extends RuntimeException {
    public OssDeleteException(String message, Throwable cause) {
        super(message, cause);
    }
}

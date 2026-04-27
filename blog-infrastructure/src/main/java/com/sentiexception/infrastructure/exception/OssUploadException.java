package com.sentiexception.infrastructure.exception;

public class OssUploadException extends RuntimeException {
    public OssUploadException(String message, Throwable cause) {
        super(message, cause);
    }
}

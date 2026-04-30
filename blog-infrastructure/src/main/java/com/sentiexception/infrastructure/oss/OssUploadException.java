package com.sentiexception.infrastructure.oss;

public class OssUploadException extends RuntimeException {
    public OssUploadException(String message, Throwable cause) {
        super(message, cause);
    }
}

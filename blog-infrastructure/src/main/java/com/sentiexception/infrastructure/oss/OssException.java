package com.sentiexception.infrastructure.oss;

public class OssException extends RuntimeException {
    public OssException(String message, Throwable cause) {
        super(message, cause);
    }
}

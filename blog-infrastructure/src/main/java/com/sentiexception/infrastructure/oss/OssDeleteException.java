package com.sentiexception.infrastructure.oss;

public class OssDeleteException extends RuntimeException {
    public OssDeleteException(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.sentiexception.infrastructure.sms.core;

import java.security.SecureRandom;
import java.util.Base64;

public class SmsRandomGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public String generateSmsCode() {
        int code = SECURE_RANDOM.nextInt(900000) + 100000;
        return String.valueOf(code);
    }

    public String generateSmsToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
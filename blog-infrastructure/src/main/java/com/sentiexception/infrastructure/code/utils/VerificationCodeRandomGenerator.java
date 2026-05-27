package com.sentiexception.infrastructure.code.utils;

import java.security.SecureRandom;
import java.util.Base64;

public class VerificationCodeRandomGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public String generateCode() {
        int code = SECURE_RANDOM.nextInt(900000) + 100000;
        return String.valueOf(code);
    }

    public String generateToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
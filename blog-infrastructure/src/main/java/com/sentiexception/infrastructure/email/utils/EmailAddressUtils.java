package com.sentiexception.infrastructure.email.utils;

import java.util.regex.Pattern;

public final class EmailAddressUtils {

    private EmailAddressUtils() {
    }

    /**
     * 一个适合业务系统使用的邮箱格式正则。
     * <p>
     * 支持：
     * - user@example.com
     * - user.name@example.com
     * - user_name@example.com
     * - user+tag@example.com
     * - user-name@example.co.jp
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^(?=.{1,254}$)" +
                    "(?=.{1,64}@)" +
                    "[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+" +
                    "(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*" +
                    "@" +
                    "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+" +
                    "[A-Za-z]{2,63}$"
    );

    public static boolean isValid(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static String normalize(String email) {
        if (email == null) {
            return null;
        }

        return email.trim();
    }
}
package com.sentiexception.user.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum UserRole {

    ADMIN(0, "管理员"),
    USER(1, "普通用户");

    @EnumValue
    private final Integer code;
    private final String desc;

    public static UserRole of(Integer code) {
        if (code == null) {
            return USER;
        }
        return Arrays.stream(values())
                .filter(role -> role.code.equals(code))
                .findFirst()
                .orElse(USER);
    }
}
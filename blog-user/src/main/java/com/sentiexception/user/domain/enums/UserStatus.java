package com.sentiexception.user.domain.enums;
import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum UserStatus {

    NORMAL(0, "正常"),
    BANNED(1, "已封禁"),
    DELETED(2, "已删除");

    @EnumValue
    private final Integer code;
    private final String desc;

    public static UserStatus of(Integer code) {
        if (code == null) {
            return NORMAL;
        }
        return Arrays.stream(values())
                .filter(status -> status.code.equals(code))
                .findFirst()
                .orElse(NORMAL);
    }
}
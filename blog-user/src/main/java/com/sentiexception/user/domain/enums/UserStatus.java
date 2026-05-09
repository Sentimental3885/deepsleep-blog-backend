package com.sentiexception.user.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserStatus {

    NORMAL(0, "正常"),
    BANNED(1, "已封禁"),
    DELETED(2, "已删除");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static UserStatus of(Integer code) {
        for (UserStatus status : values()) {
            if (status.code.equals(code)) return status;
        }
        throw new IllegalArgumentException("无效用户状态编号：" + code);
    }
}
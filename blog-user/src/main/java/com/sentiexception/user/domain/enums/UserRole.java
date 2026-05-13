package com.sentiexception.user.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.sentiexception.framework.security.context.Role;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserRole {

    ADMIN(0, "管理员"),
    USER(1, "普通用户");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static UserRole of(Integer code) {
        if (code == null) return USER;
        for (UserRole role : values()) {
            if (role.code.equals(code)) return role;
        }
        throw new IllegalArgumentException("无效的用户角色编号：" + code);
    }

    public static UserRole of(Role role) {
        if (role == null) return USER;
        return switch(role) {
            case ADMIN -> ADMIN;
            case USER -> USER;
        };
    }

    public Role toRole() {
        return switch(this) {
            case ADMIN -> Role.ADMIN;
            case USER -> Role.USER;
        };
    }
}
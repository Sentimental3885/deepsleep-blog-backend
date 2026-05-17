package com.sentiexception.admin.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum AdminOperationType {

    BAN_USER(1, "封禁用户"),
    UNBAN_USER(2, "解封用户"),
    CHANGE_USER_ROLE(3, "修改用户角色"),
    RESET_USER_PASSWORD(4, "重置用户密码"),
    DELETE_USER(5, "删除用户"),

    PIN_ARTICLE(20, "置顶文章"),
    UNPIN_ARTICLE(21, "取消置顶文章"),
    BLOCK_ARTICLE(22, "屏蔽文章"),
    UNBLOCK_ARTICLE(23, "取消屏蔽文章"),
    DELETE_ARTICLE(24, "删除文章"),

    DELETE_COMMENT(40, "删除评论"),
    BLOCK_COMMENT(41, "屏蔽评论"),
    UNBLOCK_COMMENT(42, "取消屏蔽评论")
    ;

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String desc;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static AdminOperationType of(Integer code) {
        if (code == null) throw new IllegalArgumentException("操作类型编号不能为空");
        for (AdminOperationType value : values()) {
            if (value.code.equals(code)) return value;
        }
        throw new IllegalArgumentException("非法操作类型编号");
    }
}
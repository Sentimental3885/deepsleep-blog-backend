package com.sentiexception.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BizCode {

    // 通用业务码
    OK(200, "成功", 200),
    BAD_REQUEST(400, "请求错误", 400),
    UNAUTHORIZED(401, "未登录/token失效", 401),
    FORBIDDEN(403, "无权限", 403),
    NOT_FOUNT(404, "资源不存在", 404),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误", 500),

    USERNAME_HAS_EXIST(1, "用户名已存在", 400),
    INVALID_REFRESH_TOKEN(2, "Refresh token不合法或已过期", 400),
    BAD_CREDENTIAL(3, "用户名或密码错误", 403),
    USER_NOT_FOUND(4, "用户不存在", 404),
    USER_NOT_AVAILABLE(5, "用户状态异常，无法继续操作", 403)
    ;


    private final Integer code;
    private final String msg;
    private final Integer httpStatus;
}

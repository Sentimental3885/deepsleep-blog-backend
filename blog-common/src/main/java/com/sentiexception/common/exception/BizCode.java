package com.sentiexception.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BizCode {

    // 通用业务码
    OK(0, "成功", 200),
    BAD_REQUEST(400, "请求错误", 400),
    FORBIDDEN(403, "无权限", 403),
    NOT_FOUNT(404, "资源不存在", 404),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误", 500),

    // 认证授权业务码 11xxx
    // 鉴权相关：110xx
    UNAUTHORIZED(11000, "未登录或认证失败", 401),
    AUTH_USER_NOT_FOUND(11001, "用户不存在", 404),
    AUTH_ACCESS_TOKEN_MISSING(11002, "缺少Access Token", 401),
    AUTH_ACCESS_TOKEN_INVALID(11003, "AccessToken 无效", 401),
    AUTH_ACCESS_TOKEN_EXPIRED(11004, "Access Token已过期", 401),
    AUTH_INVALID_REFRESH_TOKEN(11005, "Refresh token无效或已过期", 400),
    AUTH_TOKEN_VERSION_EXPIRED(10006, "登陆状态已过期，请重新登陆", 403),
    AUTH_USER_NOT_AVAILABLE(11007, "用户状态异常，无法继续操作", 403),
    AUTH_ADMIN_REQUIRED(11008, "需要管理员权限", 403),
    // 登录相关：111xx
    LOGIN_BAD_CREDENTIAL(11100, "用户名或密码错误", 403),

    // 用户模块业务码 12xxx
    USER_NOT_FOUND(12000, "用户不存在", 404),
    USERNAME_HAS_EXIST(12001, "用户名已存在", 400),

    // 内容模块业务码 13xxx
    // 文章业务码 130xx
    ARTICLE_NOT_FOUND(13000, "文章不存在", 404),
    ARTICLE_STATUS_INVALID(13003, "文章状态非法", 400),
    ARTICLE_NOT_PUBLISHED(13004, "文章未发布", 403),
    ARTICLE_BLOCKED(13005, "文章已被屏蔽", 403),
    ARTICLE_DELETED(13006, "文章已删除", 410),
    NOT_ARTICLE_AUTHOR(13007, "不是文章作者", 403),
    ARTICLE_ALREADY_PUBLISHED(13008, "文章已发布", 409),
    ARTICLE_ALREADY_DRAFT(13009, "文章已是草稿", 409),
    ARTICLE_ALREADY_BLOCKED(13010, "文章已被屏蔽", 409),
    ARTICLE_ALREADY_PINNED(13011, "文章已置顶", 409),
    ARTICLE_NOT_PINNED(13012, "文章未置顶", 409),
    ARTICLE_CANNOT_EDIT(13013, "当前文章不能编辑", 403),
    ARTICLE_CANNOT_DELETE(13014, "当前文章不能删除", 403),

    // 分类业务码131xx
    CATEGORY_NOT_FOUND(13100, "分类不存在", 404),
    CATEGORY_INVALID(13101, "文章分类非法", 400),

    // 标签业务码132xx
    TAG_NOT_FOUND(13200, "标签不存在", 404),
    TAG_INVALID(13201, "文章标签非法", 400),


    ;



    private final Integer code;
    private final String msg;
    private final Integer httpStatus;
}

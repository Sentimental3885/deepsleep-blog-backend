package com.sentiexception.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BizCode {

    // 通用业务码
    OK(0, "成功", 200),
    BAD_REQUEST(400, "请求错误", 400),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误", 500),

    // 认证授权业务码 11xxx
    // 鉴权相关：110xx
    UNAUTHORIZED(11000, "未登录或认证失败", 401),
    AUTH_USER_NOT_FOUND(11001, "用户不存在", 404),
    AUTH_ACCESS_TOKEN_MISSING(11002, "缺少Access Token", 401),
    AUTH_ACCESS_TOKEN_INVALID(11003, "AccessToken 无效", 401),
    AUTH_ACCESS_TOKEN_EXPIRED(11004, "Access Token已过期", 401),
    AUTH_INVALID_REFRESH_TOKEN(11005, "Refresh token无效或已过期", 400),
    AUTH_TOKEN_VERSION_EXPIRED(11006, "登陆状态已过期，请重新登陆", 403),
    AUTH_USER_NOT_AVAILABLE(11007, "用户状态异常，无法继续操作", 403),
    AUTH_ADMIN_REQUIRED(11008, "需要管理员权限", 403),
    // 登录相关：111xx
    LOGIN_BAD_CREDENTIAL(11100, "用户名或密码错误", 403),

    // 用户模块业务码 12xxx
    USER_NOT_FOUND(12000, "用户不存在", 404),
    USERNAME_HAS_EXIST(12001, "用户名已存在", 400),
    PHONE_HAS_EXIST(12002, "手机号已被绑定", 400),
    EMAIL_HAS_EXIST(12003, "邮箱已被绑定", 400),

    USER_PROFILE_NOT_FOUND(12009, "用户资料不存在", 404),
    USER_PROFILE_UPDATE_FAILED(12010, "用户资料更新失败", 500),

    USER_IMAGE_FILE_EMPTY(12999, "用户图片不能为空", 400),
    USER_IMAGE_FILE_TOO_LARGE(12999, "用户图片过大", 400),
    USER_IMAGE_FILE_TYPE_NOT_SUPPORT(12999, "用户图片格式不支持", 400),
    USER_IMAGE_UPLOAD_FAILED(12999, "用户图片上传失败！", 500),

    USER_OLD_PASSWORD_INCORRECT(12014, "原密码错误", 400),
    USER_NEW_PASSWORD_SAME_AS_OLD(12015, "新密码不能与原密码相同", 400),
    USER_PASSWORD_UPDATE_FAILED(12016, "密码修改失败", 500),
    USER_PASSWORD_RESET_FAILED(12017, "密码重置失败", 500),

    USER_CANNOT_OPERATE_SELF(12018, "不能对自己执行该操作", 400),
    USER_CANNOT_BAN_SELF(12019, "不能封禁自己", 400),
    USER_CANNOT_DELETE_SELF(12020, "不能删除自己", 400),
    USER_CANNOT_CHANGE_OWN_ROLE(12021, "不能修改自己的角色", 400),

    USER_CANNOT_OPERATE_ADMIN(12022, "不能操作管理员用户", 403),
    USER_CANNOT_DELETE_ADMIN(12023, "不能删除管理员用户", 403),
    USER_CANNOT_BAN_ADMIN(12024, "不能封禁管理员用户", 403),
    USER_ADMIN_ROLE_REQUIRED(12025, "需要管理员权限", 403),

    USER_ALREADY_BANNED(12026, "用户已被封禁", 400),
    USER_NOT_BANNED(12027, "用户未被封禁", 400),
    USER_ALREADY_DELETED(12028, "用户已被删除", 400),

    USER_QUERY_PARAM_INVALID(12034, "用户查询参数非法", 400),
    USER_TOKEN_VERSION_UPDATE_FAILED(12036, "用户登录状态版本更新失败", 500),
    USER_DEFAULT_PROFILE_CREATE_FAILED(12037, "默认用户资料创建失败", 500),
    USER_DEFAULT_AVATAR_CREATE_FAILED(12038, "默认头像创建失败", 500),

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

    // 交互模块验证码14xxx
    // 评论业务码141xx
    COMMENT_NOT_FOUND(14100, "评论不存在", 404),
    COMMENT_BLOCKED(14101, "评论已被屏蔽",403),
    COMMENT_DELETED(14102, "评论已被删除", 410),
    COMMENT_NO_PERMISSION(14103, "只有评论作者可以删除评论", 403),
    COMMENT_ADMIN_REQUIRED(14104, "需要管理员权限", 403),

    UPLOAD_SIZE_TOO_LARGE(19999, "请求/请求文件体积过大", 400)
    ;



    private final Integer code;
    private final String msg;
    private final Integer httpStatus;
}

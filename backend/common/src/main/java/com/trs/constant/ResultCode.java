package com.trs.constant;

import lombok.Getter;

/**
 * 返回结果码枚举
 *
 * @author czh
 * @since 2026-08-10
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    USER_NOT_FOUND(1001, "用户不存在"),
    PASSWORD_ERROR(1002, "密码错误"),
    TOKEN_EXPIRED(1003, "令牌已过期"),
    ENDPOINT_NOT_FOUND(2001, "端点不存在"),
    ENDPOINT_ALREADY_PUBLISHED(2002, "端点已发布"),
    ENDPOINT_NOT_PUBLISHED(2003, "端点未发布"),
    ENDPOINT_PATH_CONFLICT(2004, "端点路径冲突");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

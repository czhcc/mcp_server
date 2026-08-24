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
    ENDPOINT_PATH_CONFLICT(2004, "端点路径冲突"),
    TOOL_NOT_FOUND(3001, "工具不存在"),
    TOOL_NAME_CONFLICT(3002, "工具名称冲突"),
    TOOL_VERSION_NOT_FOUND(3003, "工具版本不存在"),
    TOOL_PUBLISH_VERSION_REQUIRED(3004, "请选择要发布的版本"),
    SCRIPT_EXECUTION_ERROR(3005, "脚本执行错误"),
    SCRIPT_SECURITY_VIOLATION(3006, "脚本安全限制"),
    TOOL_VERSION_CANNOT_DELETE_PUBLISHED(3007, "不能删除正在发布的版本"),

    API_KEY_NOT_FOUND(4001, "API Key不存在"),
    API_KEY_INVALID(4002, "API Key无效或已禁用"),
    API_KEY_EXPIRED(4003, "API Key已过期"),
    API_KEY_ACCESS_DENIED(4004, "API Key无权访问该Endpoint"),
    API_KEY_NAME_CONFLICT(4005, "API Key名称已存在"),

    DATASOURCE_NOT_FOUND(5001, "数据源不存在"),
    DATASOURCE_NAME_CONFLICT(5002, "数据源名称已存在");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

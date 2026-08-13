package com.trs.mcp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Groovy 脚本执行结果封装
 * <p>
 * 脚本可返回以下格式:
 * <ul>
 *   <li>纯数据 → 默认 OK</li>
 *   <li>[Result.OK, "message", data] → 成功</li>
 *   <li>[Result.OK, "message", data, warnings] → 成功 + 警告</li>
 *   <li>[Result.FAIL, "message", data, warnings] → 失败</li>
 *   <li>Map {code, message, data, warnings} → 结构化</li>
 * </ul>
 * <p>
 * 脚本中可用的注入变量:
 * <ul>
 *   <li>业务参数: 按 {@code ToolParam.name} 注入</li>
 *   <li>{@code _mate}: MCP 调用上下文(来自请求 _meta)</li>
 *   <li>{@code Result}: 结果码常量 {@code Result.OK}/{@code Result.FAIL}</li>
 *   <li>{@code rest}: REST 客户端,可调用
 *       {@code rest(method, url, body, headers)},
 *       返回 {@code [status, body, json]};详见 {@link ScriptRestHelper}</li>
 * </ul>
 *
 * @author czh
 * @since 2026-08-11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScriptResult {

    public static final String CODE_OK = "OK";
    public static final String CODE_FAIL = "FAIL";

    private String code;
    private String message;
    private Object data;
    private List<String> warnings;
    private String stdout;

    public boolean isSuccess() {
        return CODE_OK.equals(code);
    }

    public static ScriptResult ok(Object data) {
        return ScriptResult.builder()
                .code(CODE_OK)
                .message("成功")
                .data(data)
                .warnings(List.of())
                .stdout("")
                .build();
    }

    public static ScriptResult ok(String message, Object data) {
        return ScriptResult.builder()
                .code(CODE_OK)
                .message(message)
                .data(data)
                .warnings(List.of())
                .stdout("")
                .build();
    }

    public static ScriptResult fail(String message) {
        return ScriptResult.builder()
                .code(CODE_FAIL)
                .message(message)
                .data(null)
                .warnings(List.of())
                .stdout("")
                .build();
    }

    public static ScriptResult fail(String message, Object data) {
        return ScriptResult.builder()
                .code(CODE_FAIL)
                .message(message)
                .data(data)
                .warnings(List.of())
                .stdout("")
                .build();
    }
}

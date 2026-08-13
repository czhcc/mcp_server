package com.trs.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import groovy.json.JsonSlurper;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Groovy 脚本内可调用的 REST 客户端辅助类。
 * <p>
 * 通过 {@code GroovyToolExecutor} 注入到脚本 Binding 中,变量名为 {@code rest}。
 * 脚本中可直接以闭包形式调用:
 * <pre>{@code
 * def result = rest("GET", "http://localhost:8080/api/person/1001")
 * def result = rest("POST", "http://localhost:8080/api/blacklist/check", [name: "张三"])
 * def result = rest("POST", url, body, [Authorization: "Bearer xxx"])
 * println result.status   // HTTP 状态码,网络异常为 -1
 * println result.body     // 响应体原始字符串
 * println result.json     // 响应体解析后的 JSON 对象(Map/List),解析失败为 null
 * }</pre>
 * <p>
 * 通过实现 {@code call(...)} 方法,Groovy 运行时会将该实例视作可调用对象(callable),
 * 因此脚本里 {@code rest("GET", url)} 实际上派发到 {@link #call(String, String, Object, Map)}。
 * <p>
 * 内部使用 JDK 内置 {@link HttpClient},由框架侧持有,不受 Groovy 脚本沙箱
 * (SecureASTCustomizer) 对 {@code java.net.**}/{@code java.io.**} 的导入限制影响。
 *
 * @author czh
 * @since 2026-08-11
 */
@Slf4j
public class ScriptRestHelper {

    public static final int ERROR_STATUS = -1;

    private static final String DEFAULT_CONTENT_TYPE = "application/json";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final long REQUEST_TIMEOUT_SECONDS = 30;

    private static final JsonSlurper JSON_SLURPER = new JsonSlurper();

    private String authToken;

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    /**
     * 调用 REST 接口(GET,无请求体)。
     *
     * @param method HTTP 方法,如 {@code "GET"} / {@code "POST"}
     * @param url    请求地址
     * @return 响应封装,包含 {@code status}/{@code body}/{@code json}
     */
    public Map<String, Object> call(String method, String url) {
        return call(method, url, null, null);
    }

    /**
     * 调用 REST 接口(带请求体,无自定义 Header)。
     *
     * @param method HTTP 方法
     * @param url    请求地址
     * @param body   请求体对象;{@code null} 表示无请求体,
     *               {@code String} 直接作为原始正文,
     *               其他对象序列化为 JSON
     * @return 响应封装,包含 {@code status}/{@code body}/{@code json}
     */
    public Map<String, Object> call(String method, String url, Object body) {
        return call(method, url, body, null);
    }

    /**
     * 调用 REST 接口(带请求体与自定义 Header)。
     * <p>
     * 网络异常、URL 非法、超时等情况下不会抛出异常,而是返回
     * {@code {status: -1, body: "错误描述", json: null}},便于脚本以统一方式处理失败。
     *
     * @param method  HTTP 方法(大小写不敏感)
     * @param url     请求地址
     * @param body    请求体对象,可空
     * @param headers 自定义请求头,可空;为空时仅使用默认 {@code Content-Type: application/json}
     * @return 响应封装,结构为:
     *         <ul>
     *           <li>{@code status}: HTTP 状态码(int),网络异常为 -1</li>
     *           <li>{@code body}:   响应体原始字符串,失败时为错误描述</li>
     *           <li>{@code json}:   响应体解析后的 JSON 对象(Map/List);响应体为空或解析失败为 null</li>
     *         </ul>
     */
    public Map<String, Object> call(String method, String url, Object body, Map<?, ?> headers) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS));

            builder.header("Content-Type", DEFAULT_CONTENT_TYPE);

            if (authToken != null && !authToken.isBlank()) {
                builder.header("Authorization", "Bearer " + authToken);
            }

            if (headers != null) {
                headers.forEach((k, v) -> {
                    if (k != null && v != null) {
                        builder.header(k.toString(), v.toString());
                    }
                });
            }

            HttpRequest.BodyPublisher bodyPublisher = toBodyPublisher(body);
            builder.method(method.toUpperCase(), bodyPublisher);

            HttpResponse<String> response = HTTP_CLIENT.send(
                    builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            result.put("status", response.statusCode());
            result.put("body", response.body());
            result.put("json", parseJsonSafe(response.body()));
            return result;

        } catch (Exception e) {
            log.warn("Script REST call failed: {} {} - {}", method, url, e.getMessage());
            result.put("status", ERROR_STATUS);
            result.put("body", e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            result.put("json", null);
            return result;
        }
    }

    /**
     * 将任意 body 对象转换为 HttpRequest.BodyPublisher。
     *
     * @param body null / String / 其他对象
     * @return BodyPublisher
     */
    private HttpRequest.BodyPublisher toBodyPublisher(Object body) {
        if (body == null) {
            return HttpRequest.BodyPublishers.noBody();
        }
        if (body instanceof String s) {
            return HttpRequest.BodyPublishers.ofString(s, StandardCharsets.UTF_8);
        }
        try {
            return HttpRequest.BodyPublishers.ofString(
                    MAPPER.writeValueAsString(body),
                    StandardCharsets.UTF_8
            );
        } catch (Exception e) {
            // 退回原始 toString,避免序列化失败中断调用
            return HttpRequest.BodyPublishers.ofString(String.valueOf(body), StandardCharsets.UTF_8);
        }
    }

    /**
     * 安全解析 JSON。空串或非法 JSON 返回 null,不抛异常。
     *
     * @param text 响应体原始字符串
     * @return 解析后的对象(Map/List/Number/String/Boolean),或 null
     */
    private Object parseJsonSafe(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return JSON_SLURPER.parseText(text);
        } catch (Exception e) {
            return null;
        }
    }
}

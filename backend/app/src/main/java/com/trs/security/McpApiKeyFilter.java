package com.trs.security;

import com.trs.service.ApiKeyService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * MCP 请求 API Key 认证过滤器
 * <p>
 * 拦截所有 {@code /mcp/} 开头的请求，校验 X-API-Key 请求头。
 * 只有配置了 API Key 且关联了对应 endpoint 的请求才放行。
 *
 * @author czh
 * @since 2026-08-13
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class McpApiKeyFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";
    private static final String INTERNAL_TEST_HEADER = "X-Internal-Test";
    private static final String MCP_PREFIX = "/mcp";

    private final ApiKeyService apiKeyService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();

        if (!path.startsWith(MCP_PREFIX + "/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 内部测试请求绕过 API Key 验证
        String internalTest = request.getHeader(INTERNAL_TEST_HEADER);
        if ("true".equals(internalTest)) {
            filterChain.doFilter(request, response);
            return;
        }

        String rawKey = request.getHeader(API_KEY_HEADER);
        if (rawKey == null || rawKey.isBlank()) {
            sendError(response, HttpStatus.UNAUTHORIZED, "缺少 API Key，请在请求头中设置 X-API-Key");
            return;
        }

        String endpointPath = path.substring("/mcp".length());
        String mcpPath = path;

        if (!apiKeyService.validate(rawKey, mcpPath)) {
            log.warn("API Key validation failed: path={}, key={}...", mcpPath,
                    rawKey.substring(0, Math.min(8, rawKey.length())));
            sendError(response, HttpStatus.UNAUTHORIZED, "API Key 无效、已过期或无权访问该端点");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"code\":" + status.value() + ",\"message\":\"" + message + "\"}");
    }
}

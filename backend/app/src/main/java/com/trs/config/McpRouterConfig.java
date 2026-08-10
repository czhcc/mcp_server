package com.trs.config;

import com.trs.mcp.McpEndpointRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * MCP路由配置
 * <p>
 * 注册一个统一的委托路由函数，将MCP请求动态分发到当前已发布的端点。
 *
 * @author czh
 * @since 2026-08-10
 */
@Configuration
@RequiredArgsConstructor
public class McpRouterConfig {

    private final McpEndpointRegistry mcpEndpointRegistry;

    @Bean
    public RouterFunction<ServerResponse> mcpRouterFunction() {
        return mcpEndpointRegistry.getDelegatingRouterFunction();
    }
}

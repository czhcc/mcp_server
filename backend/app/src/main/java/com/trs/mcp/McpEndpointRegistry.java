package com.trs.mcp;

import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcStreamableServerTransportProvider;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP端点动态注册中心
 * <p>
 * 管理运行时动态发布/停止的MCP服务端点。每个发布的端点对应一个独立的
 * {@link McpSyncServer} 和 {@link WebMvcStreamableServerTransportProvider}，
 * 通过 {@link #getDelegatingRouterFunction()} 暴露统一的委托路由。
 *
 * @author czh
 * @since 2026-08-10
 */
@Component
@Slf4j
public class McpEndpointRegistry {

    private final Map<String, ServerEntry> activeServers = new ConcurrentHashMap<>();

    /**
     * 发布端点：创建并启动MCP服务
     *
     * @param path        端点路径，例如 /mcp/search
     * @param name        端点名称
     * @param description 端点描述
     */
    public synchronized void publish(String path, String name, String description) {
        if (activeServers.containsKey(path)) {
            log.warn("Endpoint already published: {}", path);
            return;
        }

        WebMvcStreamableServerTransportProvider transport = WebMvcStreamableServerTransportProvider.builder()
                .mcpEndpoint(path)
                .build();

        McpSchema.Tool tool = McpSchema.Tool.builder()
                .name(normalizeToolName(path))
                .description(description != null && !description.isBlank() ? description : name)
                .inputSchema(Map.of("type", "object", "properties", Map.of()))
                .build();

        McpServerFeatures.SyncToolSpecification toolSpec = new McpServerFeatures.SyncToolSpecification(
                tool,
                (exchange, request) -> {
                    String resultText = name + ": " + (description != null ? description : "");
                    return McpSchema.CallToolResult
                            .builder(List.of(new McpSchema.TextContent(resultText)))
                            .build();
                });

        McpSyncServer server = McpServer.sync(transport)
                .serverInfo(name, "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder()
                        .tools(true)
                        .logging()
                        .build())
                .tools(List.of(toolSpec))
                .build();

        activeServers.put(path, new ServerEntry(path, server, transport));
        log.info("MCP endpoint published: {}", path);
    }

    /**
     * 停止端点：关闭并移除MCP服务
     *
     * @param path 端点路径
     */
    public synchronized void stop(String path) {
        ServerEntry entry = activeServers.remove(path);
        if (entry != null) {
            try {
                entry.server().close();
            } catch (Exception e) {
                log.warn("Error closing MCP server for path {}: {}", path, e.getMessage());
            }
            log.info("MCP endpoint stopped: {}", path);
        }
    }

    /**
     * 检查端点是否已发布
     *
     * @param path 端点路径
     * @return 是否已发布
     */
    public boolean isPublished(String path) {
        return activeServers.containsKey(path);
    }

    /**
     * 获取所有已发布端点的路径
     *
     * @return 路径列表
     */
    public List<String> getPublishedPaths() {
        return new ArrayList<>(activeServers.keySet());
    }

    /**
     * 创建委托路由函数，将请求动态分发到当前已发布的MCP服务
     *
     * @return 委托RouterFunction
     */
    public RouterFunction<ServerResponse> getDelegatingRouterFunction() {
        return request -> {
            String requestPath = request.path();
            for (ServerEntry entry : activeServers.values()) {
                if (matchesEndpoint(requestPath, entry.path())) {
                    RouterFunction<ServerResponse> rf = entry.transport().getRouterFunction();
                    if (rf != null) {
                        Optional<HandlerFunction<ServerResponse>> matched = rf.route(request);
                        if (matched.isPresent()) {
                            return matched;
                        }
                    }
                }
            }
            return Optional.empty();
        };
    }

    private boolean matchesEndpoint(String requestPath, String endpointPath) {
        return requestPath.equals(endpointPath) || requestPath.startsWith(endpointPath + "/");
    }

    private String normalizeToolName(String path) {
        String cleaned = path.replaceAll("[^a-zA-Z0-9]", "_").replaceAll("^_+|_+$", "");
        return cleaned.isEmpty() ? "default_tool" : cleaned;
    }

    private record ServerEntry(String path, McpSyncServer server, WebMvcStreamableServerTransportProvider transport) {
    }
}

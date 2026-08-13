package com.trs.mcp;

import com.trs.entity.Tool;
import com.trs.entity.ToolParam;
import com.trs.entity.ToolVersion;
import com.trs.service.ToolCallLogService;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.McpSyncServerExchange;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcStreamableServerTransportProvider;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP端点动态注册中心
 * <p>
 * 管理运行时动态发布/停止的MCP服务端点。每个发布的端点对应一个独立的
 * {@link McpSyncServer}，可注册多个工具（每个工具绑定一个 Groovy 脚本版本）。
 *
 * @author czh
 * @since 2026-08-10
 */
@Component
@Slf4j
public class McpEndpointRegistry {

    private final Map<String, ServerEntry> activeServers = new ConcurrentHashMap<>();
    private final GroovyToolExecutor groovyToolExecutor;
    private final ToolCallLogService toolCallLogService;

    public McpEndpointRegistry(GroovyToolExecutor groovyToolExecutor,
                               ToolCallLogService toolCallLogService) {
        this.groovyToolExecutor = groovyToolExecutor;
        this.toolCallLogService = toolCallLogService;
    }

    public synchronized void publish(Long endpointId, String path, String name, String description,
                                      List<Tool> tools, Map<Long, ToolVersion> publishedVersions,
                                      Map<Long, List<ToolParam>> paramsByVersion) {
        if (activeServers.containsKey(path)) {
            log.info("Endpoint already published, re-registering: {}", path);
            stop(path);
        }

        WebMvcStreamableServerTransportProvider transport = WebMvcStreamableServerTransportProvider.builder()
                .mcpEndpoint(path)
                .build();

        List<McpServerFeatures.SyncToolSpecification> toolSpecs = new ArrayList<>();
        for (Tool tool : tools) {
            ToolVersion version = publishedVersions.get(tool.getPublishedVersionId());
            if (version == null) {
                log.warn("Skip tool {} - no published version", tool.getName());
                continue;
            }
            List<ToolParam> params = paramsByVersion.getOrDefault(version.getId(), List.of());
            toolSpecs.add(buildToolSpec(endpointId, name, path, tool, version, params));
        }

        McpSyncServer server = McpServer.sync(transport)
                .serverInfo(name, "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder()
                        .tools(true)
                        .logging()
                        .build())
                .tools(toolSpecs)
                .build();

        activeServers.put(path, new ServerEntry(path, server, transport));
        log.info("MCP endpoint published: {} with {} tools", path, toolSpecs.size());
    }

    private McpServerFeatures.SyncToolSpecification buildToolSpec(Long endpointId, String endpointName,
                                                                   String endpointPath,
                                                                   Tool tool, ToolVersion version,
                                                                   List<ToolParam> params) {
        Map<String, Object> properties = new LinkedHashMap<>();
        List<String> requiredParams = new ArrayList<>();

        for (ToolParam param : params) {
            Map<String, Object> propDef = new LinkedHashMap<>();
            propDef.put("type", param.getDataType());
            if (param.getDescription() != null && !param.getDescription().isBlank()) {
                propDef.put("description", param.getDescription());
            }
            properties.put(param.getName(), propDef);
            if (Boolean.TRUE.equals(param.getRequired())) {
                requiredParams.add(param.getName());
            }
        }

        Map<String, Object> inputSchema = new LinkedHashMap<>();
        inputSchema.put("type", "object");
        inputSchema.put("properties", properties);
        if (!requiredParams.isEmpty()) {
            inputSchema.put("required", requiredParams);
        }

        McpSchema.Tool mcpTool = McpSchema.Tool.builder()
                .name(tool.getName())
                .description(tool.getDescription())
                .inputSchema(inputSchema)
                .build();

        return new McpServerFeatures.SyncToolSpecification(
                mcpTool,
                (exchange, request) -> {
                    Map<String, Object> mate = extractMate(exchange, request);
                    long startTime = System.currentTimeMillis();
                    ScriptResult scriptResult = groovyToolExecutor.execute(
                            version, params, request.arguments(), mate);
                    long durationMs = System.currentTimeMillis() - startTime;

                    String textContent = formatTextOutput(scriptResult);
                    boolean isError = !scriptResult.isSuccess();

                    Map<String, Object> structured = new LinkedHashMap<>();
                    structured.put("code", scriptResult.getCode());
                    structured.put("message", scriptResult.getMessage());
                    structured.put("data", scriptResult.getData());
                    structured.put("warnings", scriptResult.getWarnings() != null
                            ? scriptResult.getWarnings() : List.of());

                    Map<String, Object> loggableMeta = new LinkedHashMap<>(mate);
                    loggableMeta.remove("exchange");

                    toolCallLogService.recordCall(
                            endpointId, endpointName, endpointPath,
                            tool.getId(), tool.getName(),
                            request.arguments(), loggableMeta, scriptResult, durationMs, null);

                    return McpSchema.CallToolResult.builder()
                            .addTextContent(textContent)
                            .structuredContent(structured)
                            .isError(isError)
                            .build();
                }
        );
    }

    /**
     * 从 MCP 请求中提取 _meta 元数据作为 _mate 上下文
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> extractMate(McpSyncServerExchange exchange, McpSchema.CallToolRequest request) {
        Map<String, Object> mate = new HashMap<>();
        if (exchange != null) {
            mate.put("exchange", exchange);
        }
        if (request != null) {
            if (request.meta() != null) {
                mate.putAll(request.meta());
            } else if (request.arguments() != null) {
                Object meta = request.arguments().get("_meta");
                if (meta instanceof Map) {
                    mate.putAll((Map<String, Object>) meta);
                }
            }
        }
        return mate;
    }

    private String formatTextOutput(ScriptResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append(result.getMessage());
        if (result.getData() != null) {
            sb.append("\n").append(result.getData().toString());
        }
        if (result.getWarnings() != null && !result.getWarnings().isEmpty()) {
            sb.append("\nWarnings: ").append(String.join(", ", result.getWarnings()));
        }
        return sb.toString();
    }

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

    public boolean isPublished(String path) {
        return activeServers.containsKey(path);
    }

    public List<String> getPublishedPaths() {
        return new ArrayList<>(activeServers.keySet());
    }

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

    private record ServerEntry(String path, McpSyncServer server,
                               WebMvcStreamableServerTransportProvider transport) {
    }
}

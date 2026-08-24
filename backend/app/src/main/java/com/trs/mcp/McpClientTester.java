package com.trs.mcp;

import com.trs.service.dto.EndpointTestResult;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * MCP客户端测试器
 * <p>
 * 以MCP客户端身份连接到已发布的端点，获取工具集并返回结果。
 *
 * @author czh
 * @since 2026-08-10
 */
@Component
@Slf4j
public class McpClientTester {

    private final String baseUrl;

    public McpClientTester(@Value("${mcp.tester.base-url:http://localhost:${server.port:8080}}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * 以MCP客户端身份连接端点并获取工具集
     *
     * @param mcpPath 完整MCP路径，例如 /mcp/search
     * @return 测试结果，包含工具列表或错误信息
     */
    public EndpointTestResult test(String mcpPath) {
        String url = baseUrl + mcpPath;
        log.info("Testing MCP endpoint: {}", url);

        McpSyncClient client = null;
        try {
            var transport = HttpClientStreamableHttpTransport.builder(baseUrl)
                    .endpoint(mcpPath)
                    .httpRequestCustomizer((requestBuilder, method, uri, body, context) ->
                            requestBuilder.header("X-Internal-Test", "true"))
                    .build();

            var clientInfo = McpSchema.Implementation.builder("mcp-platform-tester", "1.0.0")
                    .build();

            client = McpClient.sync(transport)
                    .clientInfo(clientInfo)
                    .requestTimeout(Duration.ofSeconds(10))
                    .build();

            client.initialize();

            McpSchema.ListToolsResult result = client.listTools();

            List<EndpointTestResult.ToolInfo> tools = new ArrayList<>();
            if (result.tools() != null) {
                for (McpSchema.Tool tool : result.tools()) {
                    tools.add(EndpointTestResult.ToolInfo.builder()
                            .name(tool.name())
                            .description(tool.description())
                            .build());
                }
            }

            log.info("MCP endpoint test succeeded: {}, found {} tools", url, tools.size());
            return EndpointTestResult.builder()
                    .success(true)
                    .mcpUrl(url)
                    .tools(tools)
                    .build();
        } catch (Exception e) {
            log.warn("MCP endpoint test failed: {} - {}", url, e.getMessage());
            return EndpointTestResult.builder()
                    .success(false)
                    .mcpUrl(url)
                    .errorMessage(e.getMessage())
                    .tools(List.of())
                    .build();
        } finally {
            if (client != null) {
                try {
                    client.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}

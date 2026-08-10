package com.trs;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MCP工具管理平台启动类测试
 * 
 * @author czh
 * @since 2026-08-10
 */
@SpringBootTest
@ActiveProfiles("test")
class McpPlatformApplicationTest {

    /**
     * 测试应用上下文加载
     */
    @Test
    void contextLoads() {
        assertTrue(true, "应用上下文加载成功");
    }
}

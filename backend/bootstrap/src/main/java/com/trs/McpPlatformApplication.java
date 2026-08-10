package com.trs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MCP工具管理平台启动类
 * 
 * @author czh
 * @since 2026-08-10
 */
@SpringBootApplication(scanBasePackages = "com.trs")
public class McpPlatformApplication {

    /**
     * 主入口方法
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(McpPlatformApplication.class, args);
    }
}

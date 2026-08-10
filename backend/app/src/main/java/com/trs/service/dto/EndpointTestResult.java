package com.trs.service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;

/**
 * 端点测试结果
 *
 * @author czh
 * @since 2026-08-10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EndpointTestResult {

    private boolean success;
    private String mcpUrl;
    private String errorMessage;
    private List<ToolInfo> tools;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ToolInfo {
        private String name;
        private String description;
    }
}

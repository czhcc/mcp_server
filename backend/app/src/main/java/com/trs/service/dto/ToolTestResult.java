package com.trs.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工具测试结果 DTO
 *
 * @author czh
 * @since 2026-08-11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToolTestResult {

    private boolean success;
    private String code;
    private String message;
    private Object data;
    private java.util.List<String> warnings;
    private String stdout;
    private String errorMessage;
    private String executedScript;
}

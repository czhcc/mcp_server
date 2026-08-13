package com.trs.service;

import com.trs.entity.ToolCallLog;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 工具调用日志服务接口
 *
 * @author czh
 * @since 2026-08-13
 */
public interface ToolCallLogService {

    void recordCall(Long endpointId, String endpointName, String endpointPath,
                    Long toolId, String toolName,
                    Map<String, Object> arguments, Map<String, Object> meta,
                    com.trs.mcp.ScriptResult result,
                    long durationMs, String errorMessage);
}

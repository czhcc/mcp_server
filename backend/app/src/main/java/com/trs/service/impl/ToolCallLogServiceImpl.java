package com.trs.service.impl;

import com.trs.entity.ToolCallLog;
import com.trs.mcp.ScriptResult;
import com.trs.repository.ToolCallLogRepository;
import com.trs.service.ToolCallLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 工具调用日志服务实现类
 *
 * @author czh
 * @since 2026-08-13
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ToolCallLogServiceImpl implements ToolCallLogService {

    private final ToolCallLogRepository toolCallLogRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void recordCall(Long endpointId, String endpointName, String endpointPath,
                           Long toolId, String toolName,
                           Map<String, Object> arguments, Map<String, Object> meta,
                           ScriptResult result,
                           long durationMs, String errorMessage) {
        try {
            ToolCallLog logEntry = ToolCallLog.builder()
                    .endpointId(endpointId)
                    .endpointName(endpointName)
                    .endpointPath(endpointPath)
                    .toolId(toolId)
                    .toolName(toolName)
                    .inputArguments(toJson(arguments))
                    .metaContent(toJson(meta))
                    .resultCode(result != null ? result.getCode() : null)
                    .resultMessage(result != null ? truncate(result.getMessage(), 2000) : null)
                    .resultData(result != null ? toJson(result.getData()) : null)
                    .success(result != null && result.isSuccess())
                    .durationMs(durationMs)
                    .errorMessage(errorMessage != null ? truncate(errorMessage, 2000) : null)
                    .build();
            toolCallLogRepository.save(logEntry);
        } catch (Exception e) {
            log.error("Failed to record tool call log: {}", e.getMessage());
        }
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return String.valueOf(obj);
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}

package com.trs.controller;

import com.trs.entity.ToolCallLog;
import com.trs.repository.ToolCallLogRepository;
import com.trs.util.Result;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 工具调用日志控制器
 *
 * @author czh
 * @since 2026-08-13
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class ToolCallLogController {

    private final ToolCallLogRepository toolCallLogRepository;

    @GetMapping("/tool-call-logs")
    public Result<PageResult<ToolCallLog>> list(
            @RequestParam(required = false) Long endpointId,
            @RequestParam(required = false) String toolName,
            @RequestParam(required = false) Boolean success,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100));
        Page<ToolCallLog> result = toolCallLogRepository.findByFilters(
                endpointId, toolName, success, startTime, endTime, pageRequest);

        return Result.success(PageResult.<ToolCallLog>builder()
                .content(result.getContent())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .number(result.getNumber())
                .size(result.getSize())
                .build());
    }

    @Data
    @Builder
    public static class PageResult<T> {
        private java.util.List<T> content;
        private long totalElements;
        private int totalPages;
        private int number;
        private int size;
    }
}

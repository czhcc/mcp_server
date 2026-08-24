package com.trs.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * SQL执行结果
 *
 * @author czh
 * @since 2026-08-24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SqlExecutionResult {

    private boolean success;

    private boolean hasResultSet;

    private List<String> columns;

    private List<List<Object>> rows;

    private int affectedRows;

    private long durationMs;

    private String errorMessage;
}

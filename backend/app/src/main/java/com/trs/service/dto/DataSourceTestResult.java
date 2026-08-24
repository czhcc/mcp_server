package com.trs.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 数据源连接测试结果
 *
 * @author czh
 * @since 2026-08-24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataSourceTestResult {

    private boolean success;

    private String message;
}

package com.trs.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 工具调用日志实体类
 * <p>
 * 记录每次MCP工具调用的完整信息，包括传入参数、返回结果、执行耗时和成功/失败状态。
 *
 * @author czh
 * @since 2026-08-13
 */
@Entity
@Table(name = "tool_call_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToolCallLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "endpoint_id")
    private Long endpointId;

    @Column(name = "endpoint_name", length = 200)
    private String endpointName;

    @Column(name = "endpoint_path", length = 200)
    private String endpointPath;

    @Column(name = "tool_id")
    private Long toolId;

    @Column(name = "tool_name", nullable = false, length = 100)
    private String toolName;

    @Column(name = "input_arguments", columnDefinition = "TEXT")
    private String inputArguments;

    @Column(name = "meta_content", columnDefinition = "TEXT")
    private String metaContent;

    @Column(name = "result_code", length = 20)
    private String resultCode;

    @Column(name = "result_message", columnDefinition = "TEXT")
    private String resultMessage;

    @Column(name = "result_data", columnDefinition = "TEXT")
    private String resultData;

    @Column(name = "success", nullable = false)
    private Boolean success;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

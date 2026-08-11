package com.trs.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 工具脚本版本实体类
 * <p>
 * 每次修改工具脚本时创建新版本，发布时指定具体版本号。
 *
 * @author czh
 * @since 2026-08-11
 */
@Entity
@Table(name = "tool_versions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToolVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tool_id", nullable = false)
    private Long toolId;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(name = "script_content", columnDefinition = "TEXT")
    private String scriptContent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
